package com.example.defyingtheheavens.client.cinematic;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * A film's sounds as this client hears them (step B3, the brief §6.8), from its cue sheet ({@link Sequence#sounds}) on the film's own
 * clock, so they keep the pace. The player's own film hears its cues at the listener (all but those kept for watchers, "own": false),
 * and its music: the film's soundtrack, the mod's own sounds, cut into pieces that each start on the film's clock so a stutter can't carry
 * it out of step. Vanilla's music is held off while the film plays (CinematicClient stops the Music channel every tick), so the
 * soundtrack plays on the Master channel at the player's Music volume instead: the Music slider still sets it, and at 0 it is off.
 * Someone watching from outside hears only the cues marked "outside" (the pillar's strike, the blast, the violet pillar), from where they
 * happen, fading out within about 80 blocks, and never the music. Every cue eases in and out; a skip, an end, the world left or a failure
 * silences them all at once, so nothing sounds after the hand-back. The effects play as ambient sound (the Ambient/Environment volume).
 */
public final class CinematicSound {
	/** Each playing film's cues, by their index in the sheet, once started. */
	private static final Map<UUID, Map<Integer, Cue>> STARTED = new HashMap<>();
	/** Each playing film's pieces of music begun again after the sound engine dropped them (once each at most). */
	private static final Map<UUID, java.util.Set<Integer>> RESTARTED = new HashMap<>();
	/** Each playing film's pieces of music the sound engine has been seen to hold: only a piece it held can have been dropped. */
	private static final Map<UUID, java.util.Set<Integer>> HELD = new HashMap<>();
	/**
	 * How far a watcher hears an outside cue (blocks): its loudness falls off to nothing there, worked out here each tick (B3's gate, round
	 * 1: the sound engine fixes a sound's reach from its loudness as it starts, so a cue easing in from nothing reached only 16 blocks).
	 */
	private static final float OUTSIDE_REACH = 80;
	/**
	 * How late (film ticks) a single sound may still begin: later (someone who came into sight mid-film, a stall), it is left out, for
	 * heard from its start out of its moment it would be wrong (B3's gate, round 1). A loop has no start to miss, and begins whenever.
	 */
	private static final int LATE = 4;
	/** A piece of music begun again eases in over this many film ticks. */
	private static final int RESTART_FADE = 20;

	private CinematicSound() {}

	/** Each client tick, for every film this client plays: the cues whose moment has come begun. */
	static void tick(CinematicClient.Playing p, boolean own) {
		float t = p.elapsed(0);
		Map<Integer, Cue> started = STARTED.computeIfAbsent(p.player, k -> new HashMap<>());
		List<Sequence.Cue> cues = p.seq.sounds;
		net.minecraft.client.sounds.SoundManager sounds = Minecraft.getInstance().getSoundManager();
		for (int i = 0; i < cues.size(); i++) {
			Sequence.Cue c = cues.get(i);
			Cue playing = started.get(i);
			if (playing != null) {
				// The player's own piece of music dropped by the sound engine (F3+T reloads it, stopping every sound) with a good while of it
				// still to run: begun again, easing in, once (B3's gate, round 1: it stayed silent until the next piece). The game's sound
				// engine can't start a piece part-way, so it begins from its start, until the next piece takes over on its hit. Only a piece
				// the engine was seen to hold, and not after its own length has played (CinematicTimes#musicBegunAgain; B3's gate, round 2).
				if (c.music() && own) {
					boolean heldNow = sounds.isActive(playing);
					java.util.Set<Integer> held = HELD.computeIfAbsent(p.player, k -> new java.util.HashSet<>());
					java.util.Set<Integer> again = RESTARTED.computeIfAbsent(p.player, k -> new java.util.HashSet<>());
					if (heldNow) held.add(i);
					long played = net.minecraft.Util.getMillis() - playing.begun;
					if (com.example.defyingtheheavens.CinematicTimes.musicBegunAgain(held.contains(i), heldNow, again.contains(i), t, c.from(), c.to(), played)) {
						again.add(i);
						Cue anew = new Cue(p, c, SoundEvent.createVariableRangeEvent(c.sound()), own, t);
						started.put(i, anew);
						sounds.play(anew);
						if (com.example.defyingtheheavens.DevTools.ENABLED) {
							com.example.defyingtheheavens.DefyingTheHeavens.LOGGER.info("[DTH-CINEMATIC] sound {} begun again at film t{}: the sound engine had dropped it after {} s of it",
									c.sound(), String.format(java.util.Locale.ROOT, "%.1f", t), String.format(java.util.Locale.ROOT, "%.1f", played / 1000f));
						}
					}
				}
				continue;
			}
			if (t < c.from() || t >= c.to()) continue;
			if (!own && !c.outside()) continue;
			if (own && !c.own()) continue;
			if (!c.loop() && !c.music() && t - c.from() > LATE) continue;
			// A watcher's cue is not begun while it would reach them as nothing (past OUTSIDE_REACH): it would be silent, but the engine
			// still tells subtitle listeners of every sound it starts (B3's gate, round 2). A loop begins once they come within reach.
			float heard = 1;
			if (!own) {
				Vec3 at = where(p, c, p.story(t));
				heard = reach(p, c, at.x, at.y, at.z, Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());
				if (heard <= 0) continue;
			}
			SoundEvent sound = BuiltInRegistries.SOUND_EVENT.get(c.sound());
			if (sound == null) {
				// The mod's own sounds (the film's music) aren't registered: the sound engine finds them by name in the mod's sounds.json.
				if (!c.sound().getNamespace().equals(com.example.defyingtheheavens.DefyingTheHeavens.MOD_ID)) continue;
				sound = SoundEvent.createVariableRangeEvent(c.sound());
				if (com.example.defyingtheheavens.DevTools.ENABLED && Minecraft.getInstance().getSoundManager().getSoundEvent(c.sound()) == null) {
					com.example.defyingtheheavens.DefyingTheHeavens.LOGGER.warn("[DTH-CINEMATIC] sound {} is in no sounds.json", c.sound());
				}
			}
			Cue instance = new Cue(p, c, sound, own, Float.NaN);
			started.put(i, instance);
			Minecraft.getInstance().getSoundManager().play(instance);
			// For the capture tool's check of the cue sheet against the film's clock, and of how much of each cue reaches a watcher (by
			// distance alone: 1 where it happens): a development game only.
			if (com.example.defyingtheheavens.DevTools.ENABLED) {
				com.example.defyingtheheavens.DefyingTheHeavens.LOGGER.info("[DTH-CINEMATIC] sound {} at film t{} (cue {}-{}, {})", c.sound(),
						String.format(java.util.Locale.ROOT, "%.1f", t), c.from(), c.to(),
						own ? "own" : String.format(java.util.Locale.ROOT, "outside, %.2f of it reaching this watcher", heard));
				com.example.defyingtheheavens.client.VfxRecorder.cue(c.sound().toString(), c.from(), t, own, heard);
			}
		}
	}

	/** Where a watcher hears cue {@code c} from at film tick {@code t}: at what it follows (the player, the soul, the star, the pillar's top). */
	private static Vec3 where(CinematicClient.Playing p, Sequence.Cue c, float t) {
		return switch (c.follows()) {
			case "soul" -> GreyBox.soulFeet(p, t);
			case "star" -> GreyBox.starPos(p, t);
			case "top" -> new Vec3(p.at.x, p.probe.topY(), p.at.z);
			default -> p.at;
		};
	}

	/**
	 * How much of cue {@code c}, sounding at ({@code x}, {@code y}, {@code z}), reaches a watcher's {@code ear}, by distance alone: all of it
	 * where it happens, falling off in a straight line to nothing {@link #OUTSIDE_REACH} blocks off. A cue at the pillar's top is the
	 * pillar's own sound, heard down its whole length: it still sounds from above, but its distance is to the nearest point of the pillar
	 * between its foot and its top (B3's gate, round 2: measured from the top, the pillar's hum was some 130 blocks from a watcher on the
	 * ground, and nobody heard it).
	 */
	private static float reach(CinematicClient.Playing p, Sequence.Cue c, double x, double y, double z, Vec3 ear) {
		if ("top".equals(c.follows())) y = Mth.clamp(ear.y, Math.min(p.at.y, y), Math.max(p.at.y, y));
		double dx = x - ear.x, dy = y - ear.y, dz = z - ear.z;
		return 1 - (float) Math.min(1, Math.sqrt(dx * dx + dy * dy + dz * dz) / OUTSIDE_REACH);
	}

	/** The film of {@code player} over (its end, a skip, the server's word, the world left, a failure): its sounds stopped at once. */
	static void stop(UUID player) {
		RESTARTED.remove(player);
		HELD.remove(player);
		Map<Integer, Cue> started = STARTED.remove(player);
		if (started == null) return;
		// (Counted by the sound engine: a single sound that has played out is no longer active, though nothing stopped it.)
		net.minecraft.client.sounds.SoundManager sounds = Minecraft.getInstance().getSoundManager();
		int sounding = 0;
		for (Cue c : started.values()) {
			if (sounds.isActive(c)) sounding++;
			c.silence();
			sounds.stop(c);
		}
		if (com.example.defyingtheheavens.DevTools.ENABLED) {
			com.example.defyingtheheavens.DefyingTheHeavens.LOGGER.info("[DTH-CINEMATIC] sounds stopped: {} still sounding, {} cued", sounding, started.size());
		}
	}

	/** Every film's sounds stopped. */
	static void stopAll() {
		for (UUID player : new ArrayList<>(STARTED.keySet())) stop(player);
	}

	/** One cue sounding: its loudness eased by the film's clock, its place where what it follows is (for a watcher). */
	private static final class Cue extends AbstractTickableSoundInstance {
		private final CinematicClient.Playing p;
		private final Sequence.Cue cue;
		private final boolean own;
		/** The film tick a piece of music was begun again at (it eases in from there), or NaN: begun on its cue. */
		private final float again;
		/** When it began, by the real clock (ms): how long a piece of music has played, whatever the film's clock did meanwhile. */
		final long begun = net.minecraft.Util.getMillis();

		Cue(CinematicClient.Playing p, Sequence.Cue cue, SoundEvent sound, boolean own, float again) {
			// The music on the Master channel (scaled by the Music volume in level()): the film's hold on vanilla music stops the Music channel.
			super(sound, cue.music() ? SoundSource.MASTER : SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
			this.p = p;
			this.cue = cue;
			this.own = own;
			this.again = again;
			this.looping = cue.loop();
			this.delay = 0;
			this.pitch = cue.pitch();
			// The player's own film: at the listener, never fading with distance (the film's sound, as its music would be). A watcher's: from
			// where it happens, its falloff with distance worked out in level() (the engine's own would be fixed by its loudness at the start).
			this.relative = own;
			this.attenuation = SoundInstance.Attenuation.NONE;
			place();
			this.volume = level();
		}

		/**
		 * Its loudness now: eased in from its start and out to its end (film ticks); a watcher's falling off with distance, to nothing
		 * {@link #OUTSIDE_REACH} blocks off ({@link #reach}).
		 */
		private float level() {
			float t = p.elapsed(0);
			float in = cue.fadeIn() <= 0 ? 1 : Mth.clamp((t - cue.from()) / cue.fadeIn(), 0, 1);
			if (!Float.isNaN(again)) in = Math.min(in, Mth.clamp((t - again) / RESTART_FADE, 0, 1));
			float out = cue.fadeOut() <= 0 ? 1 : Mth.clamp((cue.to() - t) / cue.fadeOut(), 0, 1);
			float v = Math.max(0.0001f, cue.volume() * in * out);
			if (cue.music()) return v * Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.MUSIC);
			if (own) return v;
			return Math.max(0.0001f, Math.min(1, v) * reach(p, cue, x, y, z, Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()));
		}

		/** Where it sounds: at the listener for the player's own film; for a watcher, at what it follows. */
		private void place() {
			if (own) {
				x = y = z = 0;
				return;
			}
			Vec3 at = where(p, cue, p.story(p.elapsed(0))); // where the soul or the star is at the story's moment (the short's: Playing#story)
			x = at.x;
			y = at.y;
			z = at.z;
		}

		void silence() {
			stop();
		}

		@Override
		public void tick() {
			float t = p.elapsed(0);
			if (t >= cue.to() || t >= p.length) {
				stop();
				return;
			}
			place();
			volume = level();
		}
	}
}
