package com.example.defyingtheheavens.client.cinematic;

import com.example.defyingtheheavens.Realm;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The films' light (step L, 2026-11-23, the user: "yes I do want it to light the players face and the effects like the pillar and stuff
 * should light up the area too if that's possible"): what a breakthrough film's lights and a stage flourish's give off, as the game's own
 * block light, on every client that sees them. Nothing is placed in the world: the light is added as the game reads its block light, for
 * the land as it is built (RenderChunkRegionMixin, whatever renderer reads it; Sodium's own reading, SodiumLightDataMixin), for particles
 * and block entities (LevelRendererMixin) and for every body as it is drawn (EntityRendererMixin), so the player's face and the land round
 * the pillar are lit, as a torch lights them. Solid blocks keep their own light (none), as the game's smooth lighting needs.
 * <p>
 * Each light is a point, or an upright line (a pillar), whose level (0 to 15, as the game's) holds over its own width ({@link Light#flat}:
 * a big fire, the pillar's or the blast's, is as bright across it as at its middle) and falls by one a block beyond it; its strength
 * follows its effect's own moment (the lessons: a light tied to an element's whole life stays on past its moment), and a short version's
 * light eases in and out with the rest of its picture (HeroFx#storyFade). Light passes through blocks, as every drawn light does.
 * (Step L's first final set: from a point the game's fall-off left the land round the pillar barely lit from 24 blocks at night, the
 * levels that show at night, 6 and up, reaching only 7 blocks round and the pillar's own glow covering most of them.)
 * <p>
 * The land holds its light as it was last built, so it is built again round a light as the light changes: at most every
 * {@link #REBUILD_TICKS} ticks while any changes, at once when the last one goes.
 */
public final class FilmLight {
	/**
	 * One light: (x, z) and an upright line from {@code y0} to {@code y1} (a point when equal), at {@code level} (0 to 15), which holds
	 * {@code flat} blocks out from it before it falls.
	 */
	record Light(double x, double y0, double y1, double z, int level, double flat) {
		/** Its level at the block (bx, by, bz): one less a block beyond its width, measured from the block's middle. */
		int at(int bx, int by, int bz) {
			double dx = bx + 0.5 - x, dz = bz + 0.5 - z, cy = by + 0.5;
			double dy = cy < y0 ? y0 - cy : cy > y1 ? cy - y1 : 0;
			double reach = level + flat, d2 = dx * dx + dy * dy + dz * dz;
			if (d2 >= reach * reach) return 0;
			return level - (int) Math.max(0, Math.sqrt(d2) - flat);
		}

		/** How far it reaches: its width and its fall-off. */
		double reach() {
			return level + flat;
		}
	}

	private static final Light[] NONE = new Light[0];
	/** What the land and bodies are lit by now (read by the building threads too: a new array each time, never changed in place). */
	private static volatile Light[] lights = NONE;
	/** The ticks the land is built again at most once in, while lights change (the pillar's fade steps a level about every two). */
	private static final int REBUILD_TICKS = 3;
	private static int sinceRebuild;
	/** Whether the films give light: always, but for the capture harness's runs of the same moment without it (step L's sheets). */
	public static boolean enabled = true;
	/** How often the land, as it was built, read a film's light (development builds only: the hooks count it), for the development log. */
	public static final java.util.concurrent.atomic.AtomicLong LAND_LIT = new java.util.concurrent.atomic.AtomicLong();

	/**
	 * The film's light at block (x, y, z): its level (0: none). Called for every block the game builds or lights, from any thread: with no
	 * film playing, one read.
	 */
	public static int at(int x, int y, int z) {
		Light[] ls = lights;
		if (ls.length == 0) return 0;
		int best = 0;
		for (Light l : ls) best = Math.max(best, l.at(x, y, z));
		return best;
	}

	/** Each client tick: the lights of what plays now, and the land built again round those that changed. */
	static void tick() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) {
			lights = NONE;
			return;
		}
		List<Light> now = new ArrayList<>();
		if (enabled) {
			for (CinematicClient.Playing p : CinematicClient.playing()) {
				if (!p.world.equals(mc.level.dimension())) continue;
				film(p, now);
			}
			StageFlourish.lights(mc, now);
		}
		Light[] next = now.toArray(NONE), last = lights;
		sinceRebuild++;
		if (same(next, last)) return;
		// The last light gone: at once, so the land is never left lit after its film; else at most every few ticks.
		if (next.length > 0 && sinceRebuild < REBUILD_TICKS) return;
		lights = next;
		sinceRebuild = 0;
		int marked = rebuild(mc, last, next);
		if (com.example.defyingtheheavens.DevTools.ENABLED) {
			int top = 0;
			for (Light l : next) top = Math.max(top, l.level);
			com.example.defyingtheheavens.DefyingTheHeavens.LOGGER.info("[DTH-LIGHT] {} light(s), the brightest {}, {} section(s) marked; the land built lit {} time(s) since",
					next.length, top, marked, LAND_LIT.getAndSet(0));
		}
	}

	private static boolean same(Light[] a, Light[] b) {
		if (a.length != b.length) return false;
		for (int i = 0; i < a.length; i++) {
			Light x = a[i], y = b[i];
			if (x.level != y.level || x.flat != y.flat || Math.abs(x.x - y.x) > 0.25 || Math.abs(x.z - y.z) > 0.25 || Math.abs(x.y0 - y.y0) > 0.25
					|| Math.abs(x.y1 - y.y1) > 0.25) return false;
		}
		return true;
	}

	/** Every chunk section within reach of a light, before or after, built again (vanilla's and Sodium's own renderers both hear it). @return how many */
	private static int rebuild(Minecraft mc, Light[] before, Light[] after) {
		Set<Long> sections = new HashSet<>();
		// Only the world's own sections (the game's view wraps any other height round onto unrelated ones: step L's review, round 1). While
		// a light shines, only those in view: within the render distance of the PLAYER, whom vanilla's view is centred on
		// (LevelRenderer#setupRender -> ViewArea#repositionCamera), not the camera, which a film can put 150 blocks away (the view
		// wraps the rest round onto sections it does show; a section that comes into view later is built then, with the light as it is:
		// step L's technical reviews, rounds 2 and 3). When the last light goes, every section the old lights reached, with no limit, so a
		// film skipped, stopped or dropped never leaves land lit (round 3).
		int minY = mc.level.getMinSection(), maxY = mc.level.getMaxSection() - 1;
		Vec3 centre = mc.player != null ? mc.player.position() : mc.gameRenderer.getMainCamera().getPosition();
		int view = mc.options.getEffectiveRenderDistance(), cx = Mth.floor(centre.x) >> 4, cz = Mth.floor(centre.z) >> 4;
		boolean all = after.length == 0;
		int xLo = all ? Integer.MIN_VALUE : cx - view, xHi = all ? Integer.MAX_VALUE : cx + view;
		int zLo = all ? Integer.MIN_VALUE : cz - view, zHi = all ? Integer.MAX_VALUE : cz + view;
		for (Light[] ls : new Light[][] {before, after}) {
			for (Light l : ls) {
				double r = l.reach();
				int x0 = Math.max(xLo, (int) Math.floor(l.x - r) >> 4), x1 = Math.min(xHi, (int) Math.floor(l.x + r) >> 4);
				int y0 = Math.max(minY, (int) Math.floor(l.y0 - r) >> 4), y1 = Math.min(maxY, (int) Math.floor(l.y1 + r) >> 4);
				int z0 = Math.max(zLo, (int) Math.floor(l.z - r) >> 4), z1 = Math.min(zHi, (int) Math.floor(l.z + r) >> 4);
				for (int sx = x0; sx <= x1; sx++) {
					for (int sy = y0; sy <= y1; sy++) {
						for (int sz = z0; sz <= z1; sz++) {
							if (sections.add(((long) sx & 0x3FFFFF) << 42 | ((long) sy & 0xFFFFF) << 22 | ((long) sz & 0x3FFFFF))) {
								mc.levelRenderer.setSectionDirty(sx, sy, sz);
							}
						}
					}
				}
			}
		}
		return sections.size();
	}

	/** A point light at {@code at} raised by {@code up}, at {@code level} (rounded; none under 1), holding {@code flat} blocks round it. */
	static void point(List<Light> out, Vec3 at, double up, float level, double flat) {
		int l = Math.round(Math.min(15, level));
		if (l >= 1) out.add(new Light(at.x, at.y + up, at.y + up, at.z, l, flat));
	}

	/** An upright line of light over (at.x, at.z) from {@code from} to {@code to} blocks over {@code at}, holding {@code flat} blocks round it. */
	static void column(List<Light> out, Vec3 at, double from, double to, float level, double flat) {
		int l = Math.round(Math.min(15, level));
		if (l >= 1) out.add(new Light(at.x, at.y + from, at.y + to, at.z, l, flat));
	}

	/** 0 before {@code a}, easing up to 1 by {@code b}, 1 to {@code c}, easing down to 0 by {@code d} (story ticks). */
	static float env(float t, float a, float b, float c, float d) {
		if (t <= a || t >= d) return 0;
		if (t < b) return Ease.SMOOTH.between(t, a, b);
		if (t > c) return 1 - Ease.SMOOTH.between(t, c, d);
		return 1;
	}

	/**
	 * A film's lights at its story's tick, each tied to its moment (the hero film's: Heavenly Being; a realm whose film has no table here
	 * gives none). Its clock is the world's at the tick (Playing#elapsed: the frame's own clock is the camera's to keep).
	 */
	private static void film(CinematicClient.Playing p, List<Light> out) {
		if (p.realm != Realm.HEAVENLY_BEING) return;
		float own = p.lightTicks(), t = p.story(own), fade = HeroFx.storyFade(p, own);
		if (fade <= 0) return;
		Vec3 at = p.at;
		// The runic array under the seated player, gold, from its waking to its fading: it lights the blink's face from below (15: at 10
		// the face read barely above a silhouette under the film's opening darkness, step L's working round; at 13 a dim face, a third of
		// full brightness, step L's visual review, round 1), and the ground across its disc (3 blocks: its rings' reach).
		point(out, at, 0.5, 15 * fade * env(t, 33, 45, 112, 125), 3);
		// The gathering and the absorption: the body glowing as the threads and the streaks pour into it (12: at 9 the seated body stayed a
		// black shape in the blaze of gold, step L's visual review, round 1).
		point(out, at, 1.0, 12 * fade * env(t, 110, 140, 200, 214), 1);
		// The violet heartbeat in the body.
		point(out, at, 1.0, 8 * fade * env(t, 208, 212, 236, 242), 0);
		// The pillar of fire from the feet up: the land round it lit at the strike, thinning as the pillar thins. Its fire and the glow on
		// the ground at its foot are blocks wide, so it is as bright 5 blocks out as at its middle. It burns as the drawn pillar does
		// (HeroFx#pillar): whole to 332, narrowing to a fifth of itself by 352 (a ghost of a beam), gone with it by 385. (Out by 345, the
		// grass at its foot went dark while the column still burned whole: step L's visual review, round 2.)
		column(out, at, 0, 24, 15 * fade * env(t, 240, 242, 365, 385) * (1 - 0.8f * Ease.SMOOTH.between(t, 332, 352)), 5);
		// The small soul burning to gold as it climbs.
		if (t > 368 && t < 454) point(out, HeroFxLate.soulHead(p, t), 0, 9 * fade * env(t, 368, 400, 440, 454), 0);
		// The orb and the star's birth where the soul collapsed.
		point(out, GreyBox.soulFeet(p, 450), 0.9, 12 * fade * env(t, 450, 456, 512, 528), 2);
		// The blast: the land lit wide for a moment from its core, then the fire wall's light round the feet as it races out (6 blocks: the
		// wall's first reach).
		point(out, at, 1.0, 15 * fade * env(t, 527, 529, 534, 562), 6);
		// The golden soul standing above the body after the blast, its glow on the body and the land under it.
		if (t > 558 && t < 668) point(out, HeroFxLate.soulHead(p, t), 0, 10 * fade * env(t, 558, 575, 650, 668), 1);
		// The merge's swell and the aura's rings round the body.
		point(out, at, 1.0, 12 * fade * env(t, 654, 664, 680, 693), 2);
		// The violet pillar.
		column(out, at, 0, 24, 13 * fade * env(t, 675, 680, 695, 705), 3);
		// The renewal setting out from the feet.
		point(out, at, 0.5, 8 * fade * env(t, 700, 705, 718, 735), 3);
		// The gold strands round the player at the end: their face lit in the hero shot.
		point(out, at, 1.0, 11 * fade * env(t, 735, 745, 780, 790), 2);
	}

	private FilmLight() {}
}
