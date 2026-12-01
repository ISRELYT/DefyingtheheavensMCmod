package com.example.defyingtheheavens.client.cinematic;

import com.example.defyingtheheavens.CinematicTimes;
import com.example.defyingtheheavens.ModDimensions;
import com.example.defyingtheheavens.PlayerCultivation;
import com.example.defyingtheheavens.Realm;
import com.example.defyingtheheavens.Stage;
import com.example.defyingtheheavens.TwoPaths;
import com.example.defyingtheheavens.client.HudCorner;
import com.example.defyingtheheavens.client.fx.Fx;
import com.example.defyingtheheavens.client.fx.FxTextures;
import com.example.defyingtheheavens.client.fx.HeightField;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * A stage flourish (the breakthrough brief §7.18; the plan's step B4, 2026-11-23): a new stage within a realm that has a cinematic, in
 * about six seconds, with no camera taken: the player keeps their view, controls and HUD. Threads of light converge on them, a ring pulses
 * out at their feet, a short pillar of light flashes up about 20 blocks with a chord, and the realm's own motif shows; on their own screen
 * a small title at the top ("Heavenly Being · Mid"). Everyone near sees it in the world from where they stand.
 * <p>
 * Heavenly Being's motif: the brief's is the golden soul's mane flaring over the head, but the user cut the mane (2026-11-22), so it is the
 * user's own gold strands from the film's end ("gold ... and bright like the pillar light not see through") flaring round the player.
 * Its ticks are film ticks, each CinematicTimes.PACE of the world's (the user's pace, for every breakthrough). In the Netherworld its light
 * takes the ghost path's palette, as the film's does (Fx#cold).
 */
public final class StageFlourish {
	/** Its length in film ticks (4 seconds as written, 6 on screen at the pace). */
	static final int LENGTH = 80;
	/** The pillar's flash, the ring's pulse and the chord (film ticks). */
	private static final int STRIKE = 30;
	private static final int THREADS = 12, STRANDS = 10;
	private static final float PILLAR_HEIGHT = 20;
	private static final float[] GOLD = {0.953f, 0.635f, 0.196f}, GOLD_LIGHT = {0.992f, 0.82f, 0.408f}, CREAM = {0.992f, 0.984f, 0.831f},
			ORANGE = {0.902f, 0.506f, 0.055f}, AMBER_BODY = {0.75f, 0.38f, 0.08f};

	/** One playing: whose, where it began, from when; where it is now and the ground there; whether its chord has sounded. */
	static final class Flourish {
		final int entityId;
		final UUID player;
		final Realm realm;
		final Stage stage;
		final TwoPaths.Path path;
		final Vec3 at;
		final float facing;
		final long start, seed;
		final ResourceKey<Level> world;
		final boolean cold;
		/**
		 * Where it is drawn this frame ({@code placed} once it has been): at its player's feet while this client sees them, so it goes with
		 * one who walks or flies on (B4's gate, round 1: it stayed where it began); else where it began. Kept as numbers, so following
		 * allocates nothing a frame.
		 */
		double x, y, z;
		boolean placed;
		/** The ground round it this frame: the terrain's (read again once they have moved a block and a half), or level at their feet when they stand in the air. */
		HeightField ground;
		private HeightField terrain, air;
		private double terrainX = Double.NaN, terrainZ = Double.NaN;
		/** The title on the player's own screen and its width, and its realm and stage apart (when it goes on two lines), made once. */
		Component title, realmLine, stageLine;
		int titleWidth, realmWidth, stageWidth;
		boolean chorded;

		Flourish(int entityId, UUID player, Realm realm, Stage stage, TwoPaths.Path path, Vec3 at, float facing, long start, long seed,
				 ResourceKey<Level> world, boolean cold) {
			this.entityId = entityId;
			this.player = player;
			this.realm = realm;
			this.stage = stage;
			this.path = path;
			this.at = at;
			this.facing = facing;
			this.start = start;
			this.seed = seed;
			this.world = world;
			this.cold = cold;
		}

		/** Film ticks since it began, the partial tick included (the world's clock, at the pace). */
		float age(float partial) {
			Minecraft mc = Minecraft.getInstance();
			return mc.level == null ? 0 : Math.max(0, ((mc.level.getGameTime() - start) + partial) / (float) CinematicTimes.PACE);
		}

		/** Its light's clock (FilmLight, step L): {@link #age} at the tick, held where the server sets the world's clock back. */
		private float lightAge = Float.NEGATIVE_INFINITY;

		/** Film ticks for its light, read once a client tick: never going back (as Playing#lightTicks). */
		float lightAge() {
			return lightAge = Math.max(lightAge, age(0));
		}

		/** Where it is now ({@link #x}, {@link #y}, {@link #z}) and the ground there ({@link #ground}), at {@code partial}. */
		void follow(Minecraft mc, float partial) {
			net.minecraft.world.entity.Entity e = mc.level.getEntity(entityId);
			if (e != null && e.isAlive() && e.getUUID().equals(player)) {
				x = Mth.lerp(partial, e.xo, e.getX());
				y = Mth.lerp(partial, e.yo, e.getY());
				z = Mth.lerp(partial, e.zo, e.getZ());
			} else if (!placed) { // never seen here: where it began; once seen, where they were last (B4's gate, round 2: it jumped back)
				x = at.x;
				y = at.y;
				z = at.z;
			}
			placed = true;
			double dx = x - terrainX, dz = z - terrainZ;
			if (terrain == null || !(dx * dx + dz * dz < 2.25)) {
				// 12 each way: the ring's pulse reaches 10.5, and they may have moved up to 1.5 since it was read.
				terrain = HeightField.of(mc.level, x, y, z, 12);
				terrainX = x;
				terrainZ = z;
			}
			// Standing in the air (flying, on a mount), the ring, the pillar's foot and the strands are at their feet, not the ground below.
			if (y > terrain.at(x, z) + 1.5) {
				if (air == null) air = HeightField.flat(y);
				else air.level(y);
				ground = air;
			} else ground = terrain;
		}
	}

	private static final List<Flourish> ACTIVE = new ArrayList<>();

	/** The server's word: a flourish begins for {@code player}, seen by this client (theirs or a watcher's). One a player at a time. */
	static void begin(int entityId, UUID player, Realm realm, Stage stage, TwoPaths.Path path, Vec3 at, float facing, long start, long seed) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;
		ACTIVE.removeIf(f -> f.player.equals(player));
		boolean cold = mc.level.dimension().equals(ModDimensions.NETHERWORLD); // the ghost path's palette there, as the film's (Place)
		ACTIVE.add(new Flourish(entityId, player, realm, stage, path, at, facing, start, seed, mc.level.dimension(), cold));
	}

	/** Each client tick: the ended let go, and the chord sounded at the strike (from where it happens; at the player for their own). */
	static void tick() {
		Minecraft mc = Minecraft.getInstance();
		if (ACTIVE.isEmpty()) return;
		if (mc.level == null) {
			ACTIVE.clear();
			return;
		}
		ACTIVE.removeIf(f -> !f.world.equals(mc.level.dimension()) || f.age(0) >= LENGTH);
		for (Flourish f : ACTIVE) {
			if (f.chorded || f.age(0) < STRIKE) continue;
			f.chorded = true;
			// A chord: a bell's root, its major third and its fifth, with the amethyst's shimmer over them.
			double x = f.placed ? f.x : f.at.x, y = (f.placed ? f.y : f.at.y) + 1, z = f.placed ? f.z : f.at.z;
			mc.level.playLocalSound(x, y, z, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 0.9f, 0.84f, false);
			mc.level.playLocalSound(x, y, z, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 0.7f, 1.06f, false);
			mc.level.playLocalSound(x, y, z, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 0.7f, 1.26f, false);
			mc.level.playLocalSound(x, y, z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0f, 1.0f, false);
			mc.level.playLocalSound(x, y, z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.5f, 1.4f, false);
		}
	}

	/** Every flourish dropped (the world left, a failure). */
	static void clear() {
		ACTIVE.clear();
	}

	/**
	 * The flourishes' light in this world (step L: FilmLight), at each one's player as it ticks: the pillar's line of light from the feet
	 * up at the strike, thinning as the pillar thins, then the strands' glow round the body as they flare and settle.
	 */
	static void lights(Minecraft mc, List<FilmLight.Light> out) {
		if (ACTIVE.isEmpty() || mc.level == null) return;
		for (Flourish f : ACTIVE) {
			if (!f.world.equals(mc.level.dimension())) continue;
			float t = f.lightAge(), lt = t - STRIKE;
			if (lt < 0 || t >= LENGTH) continue;
			net.minecraft.world.entity.Entity e = mc.level.getEntity(f.entityId);
			Vec3 at = e != null && e.isAlive() && e.getUUID().equals(f.player) ? e.position() : f.placed ? new Vec3(f.x, f.y, f.z) : f.at;
			float pillar = lt > 20 ? 0 : Math.min(lt / 2f, 1) * (1 - smooth(4, 20, lt));
			float strands = Math.min(smooth(0, 6, lt), 1 - smooth(LENGTH - STRIKE - 18, LENGTH - STRIKE, lt));
			// Its pillar holds its light 3 blocks round (its fire and the glow at its foot); the strands round the body, 1.
			FilmLight.column(out, at, 0, 16, 15 * pillar, 3);
			FilmLight.point(out, at, 1.0, 9 * strands, 1);
		}
	}

	/** Whether one is playing in this world (the effects' layer is drawn then). */
	static boolean wants() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || ACTIVE.isEmpty()) return false;
		for (Flourish f : ACTIVE) if (f.world.equals(mc.level.dimension())) return true;
		return false;
	}

	/** Into the effects' layer (FxLayer's painter): every flourish in this world, covering light first, then light. */
	static void paint(WorldRenderContext context) {
		CinematicClient.safely(() -> {
			Minecraft mc = Minecraft.getInstance();
			if (mc.level == null) return;
			float partial = context.tickDelta();
			try {
				for (Flourish f : ACTIVE) {
					if (!f.world.equals(mc.level.dimension())) continue;
					float t = f.age(partial);
					if (t >= LENGTH) continue;
					f.follow(mc, partial);
					Fx.cold = f.cold ? 1 : 0;
					strands(f, t, true);
					threads(f, t);
					ring(f, t);
					pillar(f, t);
					strands(f, t, false);
				}
				Fx.end();
			} finally {
				Fx.cold = 0;
			}
		});
	}

	private static float smooth(float from, float to, float t) {
		return Ease.SMOOTH.between(t, from, to);
	}

	/**
	 * Threads of light from round about and above, each racing in along its curve to the chest (0 to the strike). Near the camera they
	 * fade, so the player's own first-person view is never crossed by one close up (B4's gate, round 1: one thick thread across the view).
	 */
	private static void threads(Flourish f, float t) {
		if (t >= STRIKE + 4) return;
		double cx = f.x, cy = f.y + 0.9, cz = f.z;
		float fadeOut = 1 - smooth(STRIKE - 2, STRIKE + 4, t);
		for (int pass = 0; pass < 2; pass++) {
			if (pass == 0) Fx.begin(FxTextures.RIBBON, Fx.Mode.LIGHT, 1.0f);
			else Fx.begin(FxTextures.RIBBON, Fx.Mode.HEAT, 2.0f);
			for (int i = 0; i < THREADS; i++) {
				double a = (i + GreyBox.h(f.seed, i, 201) * 0.6) * Math.PI * 2 / THREADS, far = 7 + GreyBox.h(f.seed, i, 202) * 6;
				double high = 10 + GreyBox.h(f.seed, i, 203) * 9;
				double sx = cx + Math.cos(a) * far, sy = cy + high, sz = cz + Math.sin(a) * far;
				double bx = cx + Math.cos(a + 0.3) * far * 0.8, by = cy + high * 0.15, bz = cz + Math.sin(a + 0.3) * far * 0.8;
				float begin = GreyBox.h(f.seed, i, 204) * 10, dur = 14 + GreyBox.h(f.seed, i, 205) * 6;
				float head = Mth.clamp((t - begin) / dur, 0, 1.5f), tail = head - 0.55f;
				if (head <= 0 || tail >= 1) continue;
				float u0 = Math.max(0, tail), u1 = Math.min(1, head);
				float width = pass == 0 ? 2.4f : 0.5f;
				float base = (pass == 0 ? 0.25f : 0.9f) * fadeOut;
				float[] c = i % 3 == 0 ? GOLD : ORANGE;
				Fx.path();
				for (int k = 0; k <= 24; k++) {
					float u = u0 + (u1 - u0) * k / 24;
					double kk = 1 - u;
					double x = sx * kk * kk + bx * 2 * kk * u + cx * u * u, y = sy * kk * kk + by * 2 * kk * u + cy * u * u,
							z = sz * kk * kk + bz * 2 * kk * u + cz * u * u;
					float along = (u - u0) / Math.max(1.0E-3f, u1 - u0);
					double ex = x - Fx.camX, ey = y - Fx.camY, ez = z - Fx.camZ;
					float near = Mth.clamp((float) (Math.sqrt(ex * ex + ey * ey + ez * ez) - 0.8) / 2.2f, 0, 1);
					Fx.point(x, y, z, width * (0.3f + 0.7f * (1 - u)), u * 3 - t * 0.1f, c[0], c[1], c[2], base * along * near);
				}
				Fx.ribbon();
			}
		}
	}

	/**
	 * The ring pulsing out at the feet at the strike, to about 10 blocks, a second just behind it, and the ground lit warm inside them: gold
	 * and wide enough to read from 24 blocks off by day (B4's gate, round 1: out to 7 blocks and faint, it was seen by nobody).
	 */
	private static void ring(Flourish f, float t) {
		float lt = t - STRIKE;
		if (lt < 0 || lt > 31) return;
		float glow = Math.min(lt / 2f, 1) * (1 - Ease.SMOOTH.apply(Math.min(lt / 18f, 1)));
		if (glow > 0.01f) {
			Fx.begin(FxTextures.RING, Fx.Mode.LIGHT, 1.0f);
			Fx.groundRing(f.ground, f.x, f.z, 0, 4.5f, 48, 6, 0, 0.04f, GOLD[0], GOLD[1], GOLD[2], 0.45f * glow, 0);
		}
		pulse(f, lt, 1);
		pulse(f, lt - 5, 0.55f);
	}

	/**
	 * One ring of the pulse, {@code lt} film ticks after it set out, at {@code strength}: out to 10 blocks over 26 ticks, fading as it goes;
	 * and a low wall of light standing on its leading edge, so it reads from the side as well (B4's round 2 working session: from 24 blocks
	 * a ring on the ground is seen nearly edge-on, a thin line), fainter for the camera standing in it.
	 */
	private static void pulse(Flourish f, float lt, float strength) {
		if (lt < 0 || lt > 26) return;
		float k = Ease.CUBIC_OUT.apply(lt / 26f), r = 0.8f + 9.2f * k, a = (1 - Ease.SMOOTH.apply(lt / 26f)) * strength;
		Fx.begin(FxTextures.RING, Fx.Mode.LIGHT, 1.0f);
		Fx.groundRing(f.ground, f.x, f.z, Math.max(0, r - 2.4f), r + 0.5f, 64, 6, lt * 0.02f, 0.06f, GOLD[0], GOLD[1], GOLD[2], 0, 0.9f * a);
		Fx.begin(FxTextures.RING, Fx.Mode.HEAT, 1.8f);
		Fx.groundRing(f.ground, f.x, f.z, Math.max(0, r - 0.7f), r + 0.2f, 64, 6, lt * 0.02f, 0.08f, GOLD_LIGHT[0], GOLD_LIGHT[1],
				GOLD_LIGHT[2], 0.3f * a, a);
		Fx.begin(FxTextures.FLOW, Fx.Mode.LIGHT, 1.0f);
		Fx.groundWall(f.ground, f.x, f.z, r + 0.2f, 1.2f * (1 - 0.5f * k), 64, 8, lt * 0.03f, GOLD[0], GOLD[1], GOLD[2],
				0.6f * a * (1 - 0.5f * insideness(f)), 0);
	}

	/**
	 * The short pillar of light about 20 blocks high: up in two ticks at the strike, thinning away over sixteen. Gold through, its core
	 * gold-white, so it reads gold against a day sky (B4's gate, round 1: with a cream core it read white). A camera standing in it (the
	 * player's own, in the first person) sees instead a wall of light round them that brightens only well above their eyes, so the view
	 * ahead stays clear and the light is seen going up (round 1: faint at the bottom, it still veiled the whole first-person screen); a
	 * camera passing through its edge sees one give way to the other.
	 */
	private static void pillar(Flourish f, float t) {
		float lt = t - STRIKE;
		if (lt < 0 || lt > 20) return;
		float a = Math.min(lt / 2f, 1) * (1 - smooth(4, 20, lt));
		if (a <= 0.01f) return;
		double foot = f.ground.at(f.x, f.z);
		float rise = Math.min(1, 0.25f + lt / 3f), inside = insideness(f);
		if (inside > 0.01f) {
			Fx.begin(FxTextures.FLOW, Fx.Mode.LIGHT, 1.0f);
			Fx.groundWall(f.ground, f.x, f.z, 2.6f, PILLAR_HEIGHT * rise, 32, 5, -lt * 0.08f, GOLD[0], GOLD[1], GOLD[2], 0, 0.3f * a * inside);
		}
		if (inside >= 0.99f) return;
		float out = a * (1 - inside);
		// A wide gold body round a gold-white core that the heat ramp keeps short of white (round 2's working session: at 2.2 it still read
		// white-yellow from 24 blocks by day).
		Fx.begin(FxTextures.FLOW, Fx.Mode.LIGHT, 1.0f);
		Fx.tube(f.x, f.z, foot, foot + PILLAR_HEIGHT * rise, 1.9f, 1.1f, 12, 2, -lt * 0.1f, 2 - lt * 0.1f, GOLD[0], GOLD[1], GOLD[2],
				0.75f * out, 1.5f, 0.2f);
		Fx.begin(FxTextures.FLOW, Fx.Mode.HEAT, 1.5f);
		Fx.tube(f.x, f.z, foot, foot + PILLAR_HEIGHT * rise, 0.55f, 0.3f, 12, 2, -lt * 0.12f, 2 - lt * 0.12f, GOLD_LIGHT[0], GOLD_LIGHT[1],
				GOLD_LIGHT[2], 0.75f * out, 2.5f, 0.3f);
		Fx.begin(FxTextures.GLOW, Fx.Mode.LIGHT, 1.0f);
		Fx.sprite(f.x, foot + 0.4, f.z, 2.6f, 0, GOLD[0], GOLD[1], GOLD[2], 0.55f * out);
	}

	/**
	 * Heavenly Being's motif: the gold strands (the film's end, the user's change) flaring up round the player after the strike and
	 * settling away: a covering amber body, gold flame along each, and a white-hot core; and, but for the player's own first-person view, a
	 * warm glow at the chest, as the film's aura has.
	 */
	private static void strands(Flourish f, float t, boolean cover) {
		float lt = t - STRIKE;
		if (lt < 0 || lt > LENGTH - STRIKE) return;
		float a = Math.min(smooth(0, 6, lt), 1 - smooth(LENGTH - STRIKE - 18, LENGTH - STRIKE, lt));
		float flare = 1 + 0.6f * (1 - smooth(0, 14, lt));
		if (a <= 0.01f) return;
		float inside = insideness(f), far = farness(f);
		if (cover) {
			Fx.begin(FxTextures.RIBBON, Fx.Mode.COVER, 1);
			for (int i = 0; i < STRANDS; i++) strand(f, lt, i, 1.0f, flare, inside, far, AMBER_BODY, 0.8f * a, 0.4f);
			return;
		}
		Fx.begin(FxTextures.FLOW, Fx.Mode.HEAT, 1.25f);
		for (int i = 0; i < STRANDS; i++) strand(f, lt, i, 1.0f, flare, inside, far, GOLD, 0.62f * a, 0.5f);
		Fx.begin(FxTextures.RIBBON, Fx.Mode.HEAT, 1.9f);
		for (int i = 0; i < STRANDS; i++) strand(f, lt, i, 0.3f, flare, inside, far, CREAM, 0.5f * a, 0.65f);
		if (inside >= 0.99f) return;
		Fx.begin(FxTextures.GLOW, Fx.Mode.LIGHT, 1.0f);
		Fx.sprite(f.x, f.y + 0.8, f.z, 1.3f + 1.4f * far, 0, GOLD_LIGHT[0], GOLD_LIGHT[1], GOLD_LIGHT[2], (0.22f + 0.23f * far) * a * (1 - inside));
	}

	/**
	 * How far this frame's camera stands in the flourish's middle: 1 for the player's own in the first person, 0 from 2.2 blocks off,
	 * smooth between, so a camera crossing the edge sees the inside form ease into the outside one (B4's gate, round 1: a hard test at 1.5
	 * blocks, and every strand jumped in one frame). Inside, the strands stand in a ring two blocks round the camera instead of hugging it,
	 * so they frame the view rather than cover it, and the pillar is a wall round it.
	 */
	private static float insideness(Flourish f) {
		double dx = Fx.camX - f.x, dz = Fx.camZ - f.z;
		return 1 - smooth(1.0f, 2.2f, (float) Math.sqrt(dx * dx + dz * dz));
	}

	/** How far off this frame's camera is: 0 within 6 blocks, 1 from 24 on; the strands and glow grow with it, so a watcher sees more than a glint (B4's gate, round 1). */
	private static float farness(Flourish f) {
		double dx = Fx.camX - f.x, dy = Fx.camY - (f.y + 1), dz = Fx.camZ - f.z;
		return smooth(6, 24, (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
	}

	/**
	 * One strand: rising from round the player's feet and leaning in as it climbs, swaying; taller while it flares. The ten stand round the
	 * way the player faced as it began with that way itself between two of them, so a first-person view looking on keeps its middle clear.
	 */
	private static void strand(Flourish f, float lt, int i, float width, float flare, float inside, float far, float[] c, float alpha, float fall) {
		// Minecraft's yaw: the view runs along (-sin, cos) in x and z, so at (cos, sin) the angle is the yaw plus a quarter turn.
		double ahead = Math.toRadians(f.facing) + Math.PI / 2;
		double a = ahead + (i + 0.5) * Math.PI * 2 / STRANDS + (GreyBox.h(f.seed, i, 209) - 0.5) * 0.4;
		float spread = GreyBox.h(f.seed, i, 210);
		double rr = Mth.lerp(inside, 0.55f + 0.15f * spread, 2.1f + 0.4f * spread);
		width *= Mth.lerp(inside, 1 + 1.2f * far, 1.4f);
		alpha *= Mth.lerp(inside, 1, 0.75f);
		float height = (1.5f + 0.8f * GreyBox.h(f.seed, i, 211)) * flare * Mth.lerp(inside, 1 + 0.5f * far, 1.3f);
		double y0 = f.y + 0.05;
		Fx.path();
		for (int k = 0; k <= 8; k++) {
			float q = k / 8f;
			double sway = Mth.sin(lt * 0.15f + i * 1.3f + q * 4) * 0.12 * q;
			double x = f.x + Math.cos(a + sway) * rr * (1 - 0.35 * q), z = f.z + Math.sin(a + sway) * rr * (1 - 0.35 * q);
			Fx.point(x, y0 + q * height, z, Mth.lerp(q, 0.22f, 0.04f) * width, q * 2 - lt * 0.06f, c[0], c[1], c[2], alpha * (1 - q * fall));
		}
		Fx.ribbon();
	}

	/** The title's gold and the dark edge round it, so it reads over a bright day sky as over the night (B4's gate, round 1: pale on pale). */
	private static final int TITLE = 0xF2BE4A, TITLE_EDGE = 0x2B1A06;

	/**
	 * On the player's own screen over their HUD: the stage reached, small at the top, fading in after the strike and out; under the boss
	 * bars when any show, as the mod's HUD keeps clear of them (HudCorner; B4's gate, round 1: it lay over the first bar), and clear of the
	 * top-left stack (round 2: a long stage name ran over the Health bar).
	 */
	public static void hud(GuiGraphics g, float partial) {
		if (ACTIVE.isEmpty()) return; // (before the lambda: this runs on every HUD frame of the game)
		CinematicClient.safely(() -> {
			Minecraft mc = Minecraft.getInstance();
			if (mc.player == null || CinematicClient.own() != null) return;
			for (Flourish f : ACTIVE) {
				if (!f.player.equals(mc.player.getUUID())) continue;
				float t = f.age(partial);
				float a = Math.min(smooth(STRIKE - 8, STRIKE + 4, t), 1 - smooth(LENGTH - 14, LENGTH, t));
				if (a <= 0.02f) return;
				if (f.title == null) {
					// Every path's as the heaven path's: its realm's own name (the Body Path's are its own: BodyPath#realmName; the ghost and
					// Demon Paths' the heaven path's), a middle dot, the stage, split realm over stage where one line won't clear the stack
					// (B4's gate, round 3's note: the other paths read "... - Mid" and never split; the user: "Yes, fix both", 2026-11-23).
					Component realm = f.path == TwoPaths.Path.BODY ? com.example.defyingtheheavens.BodyPath.realmName(f.realm) : f.realm.getDisplayName();
					f.title = Component.empty().append(realm).append(" · ").append(f.stage.getDisplayName());
					f.titleWidth = mc.font.width(f.title);
					f.realmLine = realm;
					f.realmWidth = mc.font.width(realm);
					f.stageLine = f.stage.getDisplayName();
					f.stageWidth = mc.font.width(f.stageLine);
				}
				int alpha = Math.max(4, Math.round(a * 255)) << 24, edge = Math.max(4, Math.round(a * 0.8f * 255)) << 24;
				int top = HudCorner.bossBottom > 0 ? HudCorner.bossBottom + 6 : 12, line = Math.round(mc.font.lineHeight * TITLE_SCALE) + 1;
				float middle = g.guiWidth() / 2f;
				// On one line where it clears the top-left stack beside it; else the realm over the stage, each centred, where both do; else
				// under the stack's foot (B4's gate, round 2: "Heavenly Being · Grand Perfection" ran over the Health bar on a 427-wide GUI).
				if (clears(middle, f.titleWidth, top, top + line)) {
					titleLine(g, mc, f.title, f.titleWidth, middle, top, alpha, edge);
				} else if (f.stageLine != null && clears(middle, f.realmWidth, top, top + line) && clears(middle, f.stageWidth, top + line, top + 2 * line)) {
					titleLine(g, mc, f.realmLine, f.realmWidth, middle, top, alpha, edge);
					titleLine(g, mc, f.stageLine, f.stageWidth, middle, top + line, alpha, edge);
				} else {
					titleLine(g, mc, f.title, f.titleWidth, middle, Math.max(top, HudCorner.foot() + HudCorner.CLEAR), alpha, edge);
				}
				return;
			}
		});
	}

	/** The title's size over the GUI's own text. */
	private static final float TITLE_SCALE = 1.5f;

	/** Whether a line of the title {@code width} across (unscaled) centred on {@code middle} clears the top-left stack between rows {@code top} and {@code bottom}. */
	private static boolean clears(float middle, int width, int top, int bottom) {
		return middle - width * TITLE_SCALE / 2 >= HudCorner.rightOver(top, bottom) + HudCorner.CLEAR;
	}

	/** One line of the title centred on {@code middle}, its top at GUI row {@code top}: gold, with a dark edge a pixel round it. */
	private static void titleLine(GuiGraphics g, Minecraft mc, Component text, int width, float middle, int top, int alpha, int edge) {
		int x = -width / 2;
		g.pose().pushPose();
		g.pose().translate(middle, top, 0);
		g.pose().scale(TITLE_SCALE, TITLE_SCALE, 1);
		g.drawString(mc.font, text, x - 1, 0, edge | TITLE_EDGE, false);
		g.drawString(mc.font, text, x + 1, 0, edge | TITLE_EDGE, false);
		g.drawString(mc.font, text, x, -1, edge | TITLE_EDGE, false);
		g.drawString(mc.font, text, x, 1, edge | TITLE_EDGE, false);
		g.drawString(mc.font, text, x, 0, alpha | TITLE, false);
		g.pose().popPose();
	}

	private StageFlourish() {}
}
