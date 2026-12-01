package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.DefyingTheHeavens;
import com.example.defyingtheheavens.TribulationCloud;
import com.example.defyingtheheavens.client.fx.Fx;
import com.example.defyingtheheavens.client.fx.FxLayer;
import com.example.defyingtheheavens.client.fx.FxTextures;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * The tribulation's storm in the breakthrough film's own look (the user, 2026-11-22: "i like the rolling clouds rather than the blocky ones
 * we had before ... make them the new tribulation clouds"). It has two layers of dark cloud rolling past each other (the film's storm
 * deck), with rings of billows under them turning opposite ways (the film's billows), lit from inside by its lightning.
 * <ul>
 * <li>Its size is its realm's ({@link TribulationCloud#stormScale}); a lifespan tribulation's grows with it.</li>
 * <li>It gathers from its middle out as it forms, as the old storm did.</li>
 * <li>The heavens' storm is the dark grey of a storm by the sky's own light. The Netherworld's (the ghost path's) is dark teal, lit cyan.</li>
 * </ul>
 * It is drawn into the effects' layer ({@link FxLayer}), so it looks the same with a shader pack or without, and hides behind hills. A
 * survived tribulation's storm thins away ({@link TribulationCloud#presence}); into the breakthrough's film it lingers while the film's own
 * storm forms above it, so the one storm carries over. If the effects can't be drawn here (their shader missing, or a failure), the old
 * storm is drawn instead ({@link TribulationCloudRenderer}).
 */
public final class TribulationStorm {
	/** The storms seen this frame (a fixed array: nothing allocated each frame; B3, 2026-11-22). */
	private static final int MOST = 16;
	private static final TribulationCloud[] SEEN = new TribulationCloud[MOST];
	private static int seen;
	/** Set if drawing a storm here ever fails: the old storm is drawn from then on (a storm never ends anyone's film). */
	private static boolean broken;
	/** The storm's colour this frame (one storm at a time: nothing allocated each frame). */
	private static final float[] COLOUR = new float[3];
	/** Its lightning's light on the cloud: the heavens' blue-white (kept low: added light on cloud read as a white blob), the Netherworld's cyan. */
	private static final float[] FLASH = {0.55f, 0.66f, 1.0f}, GHOST_FLASH = {0.35f, 0.9f, 0.85f};
	/**
	 * The billows' four rings: the middle's and the inner ring's hanging low (the underside's lumps), then the rim's low and high (a wall of
	 * rolling cloud, so the storm reads as a dark mass from the side and from afar, not a thin disc). Per ring: how many (and how many more
	 * each realm), how far out, how big, how high against the storm's height (below its middle negative), its shade, and which way it turns.
	 * At the rim they overlap well (29 billows a third of the storm wide round a circle five and a half wide at Heavenly Being): no dots.
	 */
	private static final int[] RING_COUNT = {6, 12, 20, 18}, RING_PER_TIER = {1, 2, 3, 3};
	private static final float[] RING_FRAC = {0.18f, 0.5f, 0.86f, 0.78f}, RING_HALF = {0.2f, 0.17f, 0.15f, 0.16f},
			RING_HEIGHT = {-0.7f, -0.5f, -0.1f, 1.3f}, RING_SHADE = {0.75f, 0.8f, 0.85f, 1.05f}, RING_TURN = {1, -1, 1, -1};

	private TribulationStorm() {}

	public static void register() {
		FxLayer.painter(TribulationStorm::wants, TribulationStorm::paint);
	}

	/** The failure-safety test's end (development only): the painter trusted again after its forced failure, for the runs that follow. */
	public static void devMend() {
		if (com.example.defyingtheheavens.DevTools.ENABLED) broken = false;
	}

	/** The frame's storms let go (their clouds no longer held). */
	private static void forget() {
		java.util.Arrays.fill(SEEN, 0, seen, null);
		seen = 0;
	}

	/**
	 * TribulationCloudRenderer: the storm is drawn here, into the effects' layer (true: its renderer draws nothing). The storms are found by
	 * the layer itself (see {@link #paint}), not where the world draws its entities: vanilla draws an entity only once its own chunk section
	 * is built on that client, and a storm stands some fifty blocks over its cultivator, out of the view of a watcher looking level at them,
	 * so with no shader pack a watcher never saw it (B3's gate, round 1; Sodium, under a pack, has no such rule).
	 */
	static boolean takes(TribulationCloud cloud, float partialTick) {
		return !broken && Fx.ready();
	}

	/** Whether a storm is near enough this frame's camera to be drawn (the layer is drawn then). */
	private static boolean wants() {
		if (broken || !Fx.ready()) return false;
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return false;
		Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
		for (Entity e : mc.level.entitiesForRendering()) {
			if (e instanceof TribulationCloud c && !c.isRemoved() && c.shouldRenderAtSqrDistance(c.distanceToSqr(cam))) return true;
		}
		return false;
	}

	/**
	 * The effects' layer: every storm in sight (the level's own, near enough and in the frame's view by the whole storm's bounds), their
	 * bodies of cloud first, then their lightning's light.
	 */
	private static void paint(WorldRenderContext context) {
		forget();
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;
		Vec3 cam = context.camera().getPosition();
		Frustum frustum = context.frustum();
		for (Entity e : mc.level.entitiesForRendering()) {
			if (seen >= MOST) break;
			if (!(e instanceof TribulationCloud c) || c.isRemoved() || !c.shouldRenderAtSqrDistance(c.distanceToSqr(cam))) continue;
			if (frustum != null && !frustum.isVisible(c.getBoundingBoxForCulling())) continue;
			SEEN[seen++] = c;
		}
		float pt = context.tickDelta();
		try {
			for (int pass = 0; pass < 2; pass++) {
				for (int i = 0; i < seen; i++) storm(SEEN[i], pt, pass == 0);
			}
			// The failure-safety test (development only): the painter failing part-way, so the old storm is drawn from then on.
			if (seen > 0 && Fx.devThrowNow("storm")) throw new IllegalStateException("[DTH-FX] dev: the storm's painter throws (the failure-safety test)");
			Fx.end();
		} catch (RuntimeException e) {
			broken = true;
			DefyingTheHeavens.LOGGER.error("[DTH-FX] the tribulation's rolling storm failed: the old storm is drawn from now on", e);
		} finally {
			forget();
		}
	}

	private static void storm(TribulationCloud c, float pt, boolean cover) {
		float form = c.formationAge(pt);
		float gather = smooth(0, 60, form);                   // spreading from the middle out, over three seconds
		float shown = smooth(0, 30, form) * c.presence(pt);   // thickening as it gathers, thinning as it clears
		if (shown <= 0.002f) return;
		int tier = c.stormTier();
		float grown = c.growth() - 1;
		float scale = c.stormScale();
		// The old storm's height for its realm and growth, and its body's middle at the same height above the cultivator.
		float tall = (1.5f + tier * 0.18f) * (1 + grown * 0.5f);
		Vec3 at = c.getPosition(pt);
		double base = at.y + 3 * tall;
		float radius = 26 * scale * (0.3f + 0.7f * gather);
		double time = c.level().getGameTime() + pt;
		long seed = c.getUUID().getLeastSignificantBits(); // the same billows for everyone who sees it
		if (cover) {
			colour(c, pt, tier, grown);
			// Two layers of cloud rolling past each other (the film's deck): its dark underside, and its top turning the other way.
			Fx.begin(FxTextures.CLOUD, Fx.Mode.COVER, 1);
			disc(at.x, base - 0.2 * tall, at.z, radius * 0.95f, 1 / (9 * scale), (float) (-time * 0.0011) + 0.37f,
					COLOUR[0] * 0.8f, COLOUR[1] * 0.8f, COLOUR[2] * 0.8f, 0.95f * shown);
			disc(at.x, base + 1.8 * tall, at.z, radius * 0.9f, 1 / (14 * scale), (float) (time * 0.0007), COLOUR[0] * 1.05f, COLOUR[1] * 1.05f,
					COLOUR[2] * 1.05f, 0.9f * shown);
			// Its billows (the film's): the underside's lumps hanging low, and at the rim a wall of them, low and high, the rings turning
			// opposite ways, each breathing, gathering from the middle out.
			Fx.begin(FxTextures.PUFF, Fx.Mode.COVER, 1);
			for (int ring = 0; ring < RING_COUNT.length; ring++) {
				int n = RING_COUNT[ring] + tier * RING_PER_TIER[ring];
				for (int i = 0; i < n; i++) billow(seed, ring, i, n, at, base, radius, tall, form, time, shown, null, 0);
			}
			return;
		}
		// Its lightning lighting it from inside: the underside lit as the film's deck is by the pillar's fire (its own texture laid as
		// light), and the low billows glowing; blue-white and low, so the cloud stays cloud.
		float flash = c.flashStrength() * shown;
		if (flash <= 0.002f) return;
		float[] lit = c.isGhost() ? GHOST_FLASH : FLASH;
		Fx.begin(FxTextures.CLOUD, Fx.Mode.LIGHT, 1.0f);
		disc(at.x, base - 0.25 * tall, at.z, radius * 0.6f, 1 / (9 * scale), (float) (-time * 0.0011) + 0.37f, lit[0], lit[1], lit[2], 0.28f * flash);
		Fx.begin(FxTextures.PUFF, Fx.Mode.LIGHT, 1.0f);
		for (int ring = 0; ring < 2; ring++) {
			int n = RING_COUNT[ring] + tier * RING_PER_TIER[ring];
			for (int i = 0; i < n; i++) billow(seed, ring, i, n, at, base, radius, tall, form, time, shown, lit, flash);
		}
	}

	/**
	 * The storm's colour into COLOUR: the heavens' a dark grey by the sky's own light (darker for the higher realms, and as a lifespan
	 * storm grows), the Netherworld's dark teal.
	 */
	private static void colour(TribulationCloud c, float pt, int tier, float grown) {
		float darker = (float) Math.max(0.35, 1.0 - grown * 0.18);
		if (c.isGhost()) {
			float k = (1 - tier * 0.08f) * darker;
			COLOUR[0] = 0.11f * k;
			COLOUR[1] = 0.25f * k;
			COLOUR[2] = 0.24f * k;
			return;
		}
		Vec3 sky = ((ClientLevel) c.level()).getCloudColor(pt);
		float k = Math.max(0.1f, 0.42f - tier * 0.04f) * darker;
		COLOUR[0] = (float) sky.x * k;
		COLOUR[1] = (float) sky.y * k;
		COLOUR[2] = (float) sky.z * k;
	}

	/**
	 * Billow {@code i} of {@code ring}: spaced round its ring with a jitter, drifting round (the rings turning opposite ways), bobbing and
	 * breathing, each its own shade; with {@code glow} (the lightning's colour), its light instead, as bright as {@code flash}.
	 */
	private static void billow(long seed, int ring, int i, int n, Vec3 at, double base, float radius, float tall, float form, double time,
							   float shown, float[] glow, float flash) {
		int id = ring * 64 + i;
		float h1 = hash(seed, id, 1), h2 = hash(seed, id, 2), h3 = hash(seed, id, 3), h4 = hash(seed, id, 4);
		float delay = ring * 10 + h3 * 15;
		float grow = smooth(delay, delay + 30, form); // the middle first, the rim last
		if (grow <= 0) return;
		double a = (i + 0.6 * h1) * Math.PI * 2 / n + time * 0.0018 * RING_TURN[ring];
		double r = radius * RING_FRAC[ring] * (0.9 + 0.2 * h2);
		float breathe = 1 + 0.07f * Mth.sin((float) (time * 0.04 + id * 1.7));
		float half = radius * RING_HALF[ring] * (0.8f + 0.4f * h4) * breathe * (0.5f + 0.5f * grow);
		double y = base + tall * RING_HEIGHT[ring] * (0.8 + 0.4 * h2) + Mth.sin((float) (time * 0.03 + id)) * 0.3 * tall;
		float spin = (float) (time * 0.004 * ((id % 3) - 1)) + id;
		double x = at.x + Math.cos(a) * r, z = at.z + Math.sin(a) * r;
		if (glow != null) {
			Fx.sprite(x, y, z, half, spin, glow[0], glow[1], glow[2], 0.16f * flash * grow);
			return;
		}
		float shade = RING_SHADE[ring] * (0.9f + 0.2f * h3);
		Fx.sprite(x, y, z, half, spin, COLOUR[0] * shade, COLOUR[1] * shade, COLOUR[2] * shade, 0.92f * shown * grow);
	}

	/** A layer of cloud at height y: a disc of rings, its texture laid flat across it (repeating every 1/scale blocks), its edge fading. */
	private static void disc(double x, double y, double z, float radius, float scale, float drift, float r, float g, float b, float alpha) {
		int rings = 6, sides = 40;
		for (int k = 0; k < rings; k++) {
			float r0 = radius * k / rings, r1 = radius * (k + 1) / rings;
			float a0 = alpha * (1 - smooth(0.62f, 1, r0 / radius)), a1 = alpha * (1 - smooth(0.62f, 1, r1 / radius));
			for (int i = 0; i < sides; i++) {
				double t0 = i * Math.PI * 2 / sides, t1 = (i + 1) * Math.PI * 2 / sides;
				vertex(x, y, z, Math.cos(t0) * r0, Math.sin(t0) * r0, scale, drift, r, g, b, a0);
				vertex(x, y, z, Math.cos(t0) * r1, Math.sin(t0) * r1, scale, drift, r, g, b, a1);
				vertex(x, y, z, Math.cos(t1) * r1, Math.sin(t1) * r1, scale, drift, r, g, b, a1);
				vertex(x, y, z, Math.cos(t1) * r0, Math.sin(t1) * r0, scale, drift, r, g, b, a0);
			}
		}
	}

	private static void vertex(double x, double y, double z, double dx, double dz, float scale, float drift, float r, float g, float b, float a) {
		Fx.v(x + dx, y, z + dz, (float) (dx * scale) + drift, (float) (dz * scale) + drift * 0.6f, r, g, b, a);
	}

	private static float smooth(float from, float to, float x) {
		float u = Mth.clamp((x - from) / (to - from), 0, 1);
		return u * u * (3 - 2 * u);
	}

	/** A number from 0 to 1 that is always the same for the same storm, billow and use. */
	private static float hash(long seed, int id, int salt) {
		long h = seed ^ (id * 0x9E3779B97F4A7C15L) ^ (salt * 0xC2B2AE3D27D4EB4FL);
		h ^= h >>> 33;
		h *= 0xff51afd7ed558ccdL;
		h ^= h >>> 33;
		h *= 0xc4ceb9fe1a85ec53L;
		h ^= h >>> 33;
		return (h >>> 40) / (float) (1L << 24);
	}
}
