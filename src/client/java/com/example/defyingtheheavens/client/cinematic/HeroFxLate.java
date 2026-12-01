package com.example.defyingtheheavens.client.cinematic;

import com.example.defyingtheheavens.DefyingTheHeavens;
import com.example.defyingtheheavens.SkinEyes;
import com.example.defyingtheheavens.client.fx.Fx;
import com.example.defyingtheheavens.client.fx.FxPost;
import com.example.defyingtheheavens.client.fx.FxTextures;
import com.example.defyingtheheavens.client.fx.HeightField;
import com.example.defyingtheheavens.client.LotusPose;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/**
 * The hero's elements drawn for real, the second half (the VFX plan's step B2b: Acts 4 to 7), into the effects' layer as {@link HeroFx}
 * draws the first half's, every place a function of the elapsed (film) tick, the seed and the start, so every viewer sees the same.
 * <ul>
 * <li>{@code vortex}: where the pillar meets the storm, turning crimson and plum cloud winding in to a pink-white core with a white spark.</li>
 * <li>{@code tendrils}: eight thick golden tendrils arcing from the vortex down to the ground about 12 blocks round the player, waving,
 * lighting the ground where they land; a thin red thread from the player's head to the core.</li>
 * <li>{@code soul}: the player's soul: born in a white-hot star at their head, small and violet, sitting there with red flame wisps; it
 * climbs into the pillar and grows to life size, golden fire takes it and it burns to gold: the player's own shape and skin as light,
 * runes flowing inside it, red-gold streaks rising behind, embers; its eyes shut. After the blast it stands above the body, its eyes
 * opening violet as it cools to the soul's violet, and sinks into the head.</li>
 * <li>{@code orb}, {@code prism}: it collapses into a white-hot orb with a rainbow rim that bursts into split-colour rays and rainbow
 * streaks, then a ring of white.</li>
 * <li>{@code star}, {@code flare}, {@code suck_in}: the orb risen into the vortex as a star of eight rays with a long level flare,
 * growing, lighting the land; everything pulled in toward it before it bursts.</li>
 * <li>{@code shockwave}: the star bursting (whipping tendrils, a pink-violet fringe) and a ring racing out over the land to 80 blocks,
 * a wall of dust behind it.</li>
 * <li>{@code fire_wall}: a wall of fire sweeping outward across the land, lighting the ground ahead of it.</li>
 * <li>{@code vortex_ring}: the storm blown open: its deck a ring of cloud round a hole of clear sky, rim lit by the blast, receding, and
 * gone in two ticks as the renewal passes.</li>
 * <li>{@code eye}: the soul's eye opening in an extreme close-up: the lid lifting, a violet slit widening to an almond, a violet streak
 * flicking out of it and sparks drifting.</li>
 * <li>{@code sign}: the obsession named before the tribulation written on the soul's chest as its sign (CinematicClient.Playing#obsession).</li>
 * <li>{@code merge_glow}: the soul sinking into the head, a soft swell of light.</li>
 * <li>{@code aura_rings}: a violet aura bursting outward in crackling rings.</li>
 * <li>{@code pillar_violet}, {@code nebula}: a violet-white pillar into a sky of swirling violet, pink and blue, sparks drifting down.</li>
 * <li>{@code renewal}: a glowing ring racing out across the land to the horizon, petals and leaves lifting behind it.</li>
 * <li>{@code aura}: a violet aura flowing round the seated player at the end.</li>
 * </ul>
 */
public final class HeroFxLate {
	public static final Set<String> KINDS = Set.of("vortex", "tendrils", "soul", "orb", "prism", "star", "flare", "suck_in", "shockwave",
			"fire_wall", "vortex_ring", "eye", "sign", "merge_glow", "aura_rings", "pillar_violet", "nebula", "renewal", "aura");

	// The palette: the vortex's crimson and plum (the reference's), gold, the soul's violets (the mod's own), the nebula's.
	private static final float[] CRIMSON = {0.62f, 0.24f, 0.22f}, PLUM = {0.40f, 0.23f, 0.28f}, DEEP_RED = {0.40f, 0.17f, 0.17f},
			CORE_PINK = {0.97f, 0.69f, 0.70f}, THREAD_RED = {0.85f, 0.16f, 0.09f},
			GOLD = {0.953f, 0.635f, 0.196f}, GOLD_LIGHT = {0.992f, 0.82f, 0.408f}, CREAM = {0.992f, 0.984f, 0.831f},
			ORANGE = {0.902f, 0.506f, 0.055f}, EMBER = {0.92f, 0.36f, 0.10f}, STREAK_RED = {0.95f, 0.30f, 0.12f},
			AMBER = {0.95f, 0.55f, 0.12f}, AMBER_BODY = {0.75f, 0.38f, 0.08f}, RUNE_GOLD = {0.975f, 0.71f, 0.29f},
			SMALL_BODY = {0.28f, 0.16f, 0.42f}, SHUT_EYE = {0.12f, 0.06f, 0.02f}, FRINGE = {0.78f, 0.42f, 0.82f}, WHITE = {1, 1, 1},
			FACE_EDGE = {0.6f, 0.36f, 0.14f}, FACE = {0.75f, 0.49f, 0.21f}, FACE_LIGHT = {0.82f, 0.58f, 0.26f}, BROW = {0.3f, 0.16f, 0.05f}, LID = {0.2f, 0.11f, 0.04f},
			HAIR_LIGHT = {0.98f, 0.86f, 0.8f}, RENEW_FLAME = {0.98f, 0.62f, 0.25f},
			FIRE = {0.55f, 0.17f, 0.03f}, FLAME = {0.98f, 0.49f, 0.08f}, DUST = {0.34f, 0.29f, 0.24f},
			STORM = {0.125f, 0.118f, 0.14f}, STORM_LOW = {0.2f, 0.19f, 0.23f},
			VIOLET = {0.48f, 0.37f, 0.71f}, LAVENDER = {0.66f, 0.58f, 0.91f}, SOUL = {0.58f, 0.34f, 0.88f}, SOUL_LIGHT = {0.71f, 0.48f, 1.0f},
			ELECTRIC = {0.80f, 0.86f, 1.0f},
			NEB_VIOLET = {0.34f, 0.29f, 0.57f}, NEB_PINK = {0.67f, 0.36f, 0.40f}, NEB_BLUE = {0.37f, 0.53f, 0.58f},
			LEAF = {0.36f, 0.62f, 0.22f}, PETAL_PINK = {0.95f, 0.66f, 0.74f};
	/** The nebula's three layers: violet, pink and blue, saturated (a pale mix of them read as pink-white). */
	private static final float[][] NEBULA = {{0.45f, 0.2f, 0.85f}, {0.85f, 0.25f, 0.55f}, {0.2f, 0.45f, 0.9f}};

	private HeroFxLate() {}

	/** One element of the second half, in the cover pass (cloud, smoke, the eye's own colours) or the light pass. */
	static void element(WorldRenderContext ctx, CinematicClient.Playing p, HeroFx.State st, Sequence.Element e, float t, boolean cover) {
		float lt = t - e.from(), life = e.to() - e.from();
		switch (e.kind()) {
			case "vortex" -> vortex(p, lt, life, cover);
			case "tendrils" -> { if (!cover) tendrils(p, st, lt, life); }
			case "soul" -> soul(p, t, cover);
			case "orb" -> { if (!cover) orb(p, lt, life); }
			case "prism" -> { if (!cover) prism(p, lt, life); }
			case "star" -> { if (!cover) star(p, t, lt, life); }
			case "flare" -> { if (!cover) flare(p, t, lt, life); }
			case "suck_in" -> { if (!cover) suckIn(p, t, lt, life); }
			case "shockwave" -> shockwave(p, st, lt, life, cover);
			case "fire_wall" -> fireWall(p, st, lt, life, cover);
			case "vortex_ring" -> cloudRing(p, t, lt, life, cover);
			case "eye" -> eye(p, t, lt, life, cover);
			case "sign" -> { if (!cover) sign(p, t, lt, life); }
			case "merge_glow" -> { if (!cover) mergeGlow(p, lt, life); }
			case "aura_rings" -> auraRings(p, lt, life, cover);
			case "pillar_violet" -> violetPillar(p, st, lt, life, cover);
			case "nebula" -> nebula(p, lt, life, cover);
			case "renewal" -> renewal(p, st, lt, life, cover);
			case "aura" -> aura(p, lt, life, cover);
			default -> { }
		}
	}

	// --- Helpers ---

	/** Eased in over {@code in} ticks and out over {@code out}: nothing pops. */
	private static float fade(float lt, float life, float in, float out) {
		return Mth.clamp(Math.min(in <= 0 ? 1 : lt / in, out <= 0 ? 1 : (life - lt) / out), 0, 1);
	}

	/** How bright a white flash is drawn: half with Flashes: Reduced (CinematicSettings), as the white-out turns a warm glow there. */
	private static float flash() {
		return CinematicSettings.reducedFlashes ? 0.5f : 1;
	}

	private static float smooth(float e0, float e1, float x) {
		float k = Mth.clamp((x - e0) / (e1 - e0), 0, 1);
		return k * k * (3 - 2 * k);
	}

	private static final float[] OFFSET = new float[3];

	/**
	 * An offset in the player's frame (CinematicCamera#local), in one array kept for it (the render thread's alone: nothing made anew each
	 * frame); read at once by the call it is passed to.
	 */
	private static float[] offset(float x, float y, float z) {
		OFFSET[0] = x;
		OFFSET[1] = y;
		OFFSET[2] = z;
		return OFFSET;
	}

	/** One pixel of a player's model at its 0.9375 scale, in blocks: a skin's face pixels on the soul's face. */
	private static final float PIXEL = 0.9375f / 16;

	/** How far eye {@code side} (+1 the soul's right, -1 its left) sits across from the face's middle, at full size (SkinEyes). */
	private static float eyeAcross(SkinEyes.Eyes eyes, int side) {
		return (4 - (side > 0 ? eyes.right() : eyes.left())) * PIXEL;
	}

	/** How high the eyes sit against the head's middle, at full size (below it negative). */
	private static float eyeUp(SkinEyes.Eyes eyes) {
		return (4 - eyes.row()) * PIXEL;
	}

	/**
	 * Where the eyes of {@code p}'s player are on their skin (the brief §6.3; B3, 2026-11-22: B2b put every soul's at the standard
	 * spots): found from the skin as the game holds it ({@link #readEyes}), kept in its state, read again only if the skin it wears
	 * changes (the default skin is worn until a downloaded one arrives); the standard spots until the skin can be had.
	 */
	private static SkinEyes.Eyes eyes(CinematicClient.Playing p, ResourceLocation skin) {
		HeroFx.State st = HeroFx.state(p);
		if (skin != null && !skin.equals(st.eyesOf)) {
			SkinEyes.Eyes read = readEyes(skin);
			if (read != null) {
				st.eyes = read;
				st.eyesOf = skin;
				DefyingTheHeavens.LOGGER.info("[DTH-CINEMATIC] the soul's eyes, from the skin {}: columns {} and {} of row {}{}", skin, read.right(),
						read.left(), read.row(), read == SkinEyes.STANDARD ? " (the standard spots)" : "");
			}
		}
		return st.eyes != null ? st.eyes : SkinEyes.STANDARD;
	}

	/**
	 * The eyes in {@code skin}'s pixels (SkinEyes), read back from the texture the game draws it with (a high-resolution skin taken at the
	 * classic 64 by 64); the standard spots if it can't be read; null while it isn't there to read yet (asked again next frame). Before
	 * any batch is begun with it, so nothing pending is drawn wrongly.
	 */
	private static SkinEyes.Eyes readEyes(ResourceLocation skin) {
		try {
			// (Never the one-argument getTexture: for a skin not yet registered it would register an empty one in its place.)
			net.minecraft.client.renderer.texture.AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(skin, null);
			if (texture == null) return null;
			Fx.end();
			RenderSystem.bindTexture(texture.getId());
			int w = com.mojang.blaze3d.platform.GlStateManager._getTexLevelParameter(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0, org.lwjgl.opengl.GL11.GL_TEXTURE_WIDTH);
			int h = com.mojang.blaze3d.platform.GlStateManager._getTexLevelParameter(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0, org.lwjgl.opengl.GL11.GL_TEXTURE_HEIGHT);
			if (w == 0) return null; // (registered, its pixels not sent yet)
			if (w < 64 || w != h || w % 64 != 0) return SkinEyes.STANDARD; // (a 64 by 32 skin is made square as it loads)
			try (com.mojang.blaze3d.platform.NativeImage image = new com.mojang.blaze3d.platform.NativeImage(w, h, false)) {
				image.downloadTexture(0, false);
				int k = w / 64;
				int[] argb = new int[64 * 64];
				for (int y = 0; y < 64; y++) {
					for (int x = 0; x < 64; x++) {
						int abgr = image.getPixelRGBA(x * k, y * k);
						argb[y * 64 + x] = abgr & 0xFF00FF00 | (abgr & 0xFF) << 16 | abgr >> 16 & 0xFF;
					}
				}
				return SkinEyes.find(argb, 64);
			}
		} catch (RuntimeException e) {
			DefyingTheHeavens.LOGGER.warn("[DTH-CINEMATIC] couldn't read the skin {} for its eyes: the standard spots", skin, e);
			return SkinEyes.STANDARD;
		}
	}

	private static float[] mix(float[] a, float[] b, float f) {
		return new float[] {Mth.lerp(f, a[0], b[0]), Mth.lerp(f, a[1], b[1]), Mth.lerp(f, a[2], b[2])};
	}

	private static double ground(CinematicClient.Playing p) {
		return p.probe.groundY();
	}

	private static double top(CinematicClient.Playing p) {
		return p.probe.topY();
	}

	/** What hangs at the pillar's top grows with its height (sized for a pillar 40 blocks tall, as the grey box's were). */
	private static float scale(CinematicClient.Playing p) {
		return Math.max(1, (float) ((top(p) - ground(p)) / 40));
	}

	/** The vortex's heart, where the star rises to (GreyBox#starPos). */
	static Vec3 core(CinematicClient.Playing p) {
		return new Vec3(p.at.x, top(p) - 7 * scale(p), p.at.z);
	}

	/**
	 * The land's height at (x, z): the heights read as the film began near it, the world's own heightmap further out, treetops included
	 * (under them, the renewal ring and its flame ran beneath the forest's canopy, hidden from the aerial shot); where no chunk is loaded,
	 * the ground's height where the film began (the heightmap there is the world's floor: a ring sank under the land at the loaded edge).
	 */
	private static double land(HeightField field, CinematicClient.Playing p, double x, double z) {
		if (Math.abs(x - p.at.x) < 30 && Math.abs(z - p.at.z) < 30) return field.at(x, z);
		Minecraft mc = Minecraft.getInstance();
		int bx = Mth.floor(x), bz = Mth.floor(z);
		if (mc.level == null || !mc.level.hasChunk(bx >> 4, bz >> 4)) return ground(p);
		return mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, bx, bz);
	}

	/** A ring lying over the land about the player from r0 to r1 (u round it, v across it), as Fx#groundRing but out past the heights read. */
	private static void landRing(HeightField field, CinematicClient.Playing p, float r0, float r1, int sides, float uTimes, float uShift, float lift,
								 float[] c, float a0, float a1) {
		if (r1 <= 0 || a0 <= 0 && a1 <= 0) return;
		double x = p.at.x, z = p.at.z;
		for (int i = 0; i < sides; i++) {
			double t0 = i * Math.PI * 2 / sides, t1 = (i + 1) * Math.PI * 2 / sides;
			double c0 = Math.cos(t0), s0 = Math.sin(t0), c1 = Math.cos(t1), s1 = Math.sin(t1);
			float u0 = uShift + uTimes * i / sides, u1 = uShift + uTimes * (i + 1) / sides;
			double ax = x + c0 * r0, az = z + s0 * r0, bx = x + c0 * r1, bz = z + s0 * r1;
			double cx = x + c1 * r1, cz = z + s1 * r1, dx = x + c1 * r0, dz = z + s1 * r0;
			Fx.v(ax, land(field, p, ax, az) + lift, az, u0, 0, c[0], c[1], c[2], a0);
			Fx.v(bx, land(field, p, bx, bz) + lift, bz, u0, 1, c[0], c[1], c[2], a1);
			Fx.v(cx, land(field, p, cx, cz) + lift, cz, u1, 1, c[0], c[1], c[2], a1);
			Fx.v(dx, land(field, p, dx, dz) + lift, dz, u1, 0, c[0], c[1], c[2], a0);
		}
	}

	/** A wall standing on the land round the player at {@code radius}, {@code height} tall (u round it, v from its foot up), as Fx#groundWall. */
	private static void landWall(HeightField field, CinematicClient.Playing p, float radius, float height, int sides, float uTimes, float uShift,
								 float[] c, float aFoot, float aTop) {
		if (radius <= 0 || height <= 0 || aFoot <= 0 && aTop <= 0) return;
		double x = p.at.x, z = p.at.z;
		for (int i = 0; i < sides; i++) {
			double t0 = i * Math.PI * 2 / sides, t1 = (i + 1) * Math.PI * 2 / sides;
			double ax = x + Math.cos(t0) * radius, az = z + Math.sin(t0) * radius, bx = x + Math.cos(t1) * radius, bz = z + Math.sin(t1) * radius;
			float u0 = uShift + uTimes * i / sides, u1 = uShift + uTimes * (i + 1) / sides;
			double ya = land(field, p, ax, az), yb = land(field, p, bx, bz);
			Fx.v(ax, ya, az, u0, 0, c[0], c[1], c[2], aFoot);
			Fx.v(bx, yb, bz, u1, 0, c[0], c[1], c[2], aFoot);
			Fx.v(bx, yb + height, bz, u1, 1, c[0], c[1], c[2], aTop);
			Fx.v(ax, ya + height, az, u0, 1, c[0], c[1], c[2], aTop);
		}
	}

	/**
	 * How much of a wall racing out over the land at radius {@code r} is drawn for this camera: all of it for the film's own camera; for a
	 * watcher half of it, fading out from 12 blocks off them to 2 (by their level distance from the wall), so a wall passing through them
	 * doesn't wash their whole view for a moment (B2b's technical review, round 1: 0.73 to 0.81 mean brightness for two ticks).
	 */
	private static float passing(CinematicClient.Playing p, float r) {
		if (CinematicClient.own() == p) return 1;
		// (And half as bright for a watcher as for the film: the wall's rise and fall round them was a flash, round 2's working capture.)
		return 0.5f * smooth(2, 12, (float) Math.abs(Math.hypot(Fx.camX - p.at.x, Fx.camZ - p.at.z) - r));
	}

	/** A flat square at (x, y, z) lying in the plane facing along (fx, fy, fz), {@code w} by {@code h}, the texture's v0..v1 across its height. */
	private static void facing(double x, double y, double z, double fx, double fz, float w, float h, float v0, float v1, float[] c, float a) {
		double rx = fz, rz = -fx; // the plane's right (level)
		double rl = Math.sqrt(rx * rx + rz * rz);
		if (rl < 1.0E-6) return;
		rx /= rl;
		rz /= rl;
		double hw = w / 2, hh = h / 2;
		Fx.v(x - rx * hw, y - hh, z - rz * hw, 0, v1, c[0], c[1], c[2], a);
		Fx.v(x + rx * hw, y - hh, z + rz * hw, 1, v1, c[0], c[1], c[2], a);
		Fx.v(x + rx * hw, y + hh, z + rz * hw, 1, v0, c[0], c[1], c[2], a);
		Fx.v(x - rx * hw, y + hh, z - rz * hw, 0, v0, c[0], c[1], c[2], a);
	}

	/** As {@link #facing}, its texture's u0..u1 across and v0..v1 down (u0 = u1, v0 = v1: one place of it, an even colour). */
	private static void facingUV(double x, double y, double z, double fx, double fz, float w, float h, float u0, float u1, float v0, float v1,
								 float[] c, float a) {
		double rx = fz, rz = -fx;
		double rl = Math.sqrt(rx * rx + rz * rz);
		if (rl < 1.0E-6) return;
		rx /= rl;
		rz /= rl;
		double hw = w / 2, hh = h / 2;
		Fx.v(x - rx * hw, y - hh, z - rz * hw, u0, v1, c[0], c[1], c[2], a);
		Fx.v(x + rx * hw, y - hh, z + rz * hw, u1, v1, c[0], c[1], c[2], a);
		Fx.v(x + rx * hw, y + hh, z + rz * hw, u1, v0, c[0], c[1], c[2], a);
		Fx.v(x - rx * hw, y + hh, z - rz * hw, u0, v0, c[0], c[1], c[2], a);
	}

	// --- Act 4: the soul sea ---

	/** The vortex: two dark bodies of turning cloud, crimson light on its arms, a pink-white core and a white spark; opening over 30 ticks. */
	private static void vortex(CinematicClient.Playing p, float lt, float life, boolean cover) {
		float s = scale(p), open = Ease.CUBIC_OUT.between(lt, 0, 30), f = fade(lt, life, 6, 6) * open;
		if (f <= 0) return;
		double x = p.at.x, z = p.at.z, y = top(p);
		if (cover) {
			// (Wide: looked up into from under it, shot 11, the reference's crimson fills the frame round the core.) Its body deep crimson
			// and plum cloud, turning two ways.
			Fx.begin(FxTextures.SWIRL, Fx.Mode.COVER, 1);
			Fx.flat(x, y - 1.5 * s, z, 22 * s * open, lt * 0.004f, 0.30f, 0.07f, 0.08f, 0.9f * f);
			Fx.flat(x, y - 2.6 * s, z, 15 * s * open, -lt * 0.006f + 1.1f, 0.22f, 0.10f, 0.15f, 0.8f * f);
			return;
		}
		// Its arms lit crimson and plum, the main mass of it (B2b's art review, round 1: a pale core a third of the frame wide over a thin
		// crimson rim read as the vortex inverted).
		// (Two layers, held low: three bright ones piled up at the middle into a pink-white glow, round 2's working capture.)
		Fx.begin(FxTextures.SWIRL, Fx.Mode.LIGHT, 1.1f);
		Fx.flat(x, y - 3.0 * s, z, 20 * s * open, lt * 0.006f + 0.4f, CRIMSON[0], CRIMSON[1], CRIMSON[2], 0.55f * f);
		Fx.flat(x, y - 3.6 * s, z, 13 * s * open, -lt * 0.009f + 2.0f, 0.5f, 0.2f, 0.3f, 0.32f * f);
		// A small pink-white core with a white spark, held well under white.
		Vec3 c = core(p);
		float flicker = 0.9f + 0.1f * Mth.sin(lt * 0.9f) * Mth.sin(lt * 0.37f + 1.2f);
		Fx.begin(FxTextures.GLOW, Fx.Mode.HEAT, 1.2f);
		Fx.sprite(c.x, c.y, c.z, 1.5f * s * open, 0, CORE_PINK[0], CORE_PINK[1], CORE_PINK[2], 0.45f * f * flicker);
		Fx.sprite(c.x, c.y, c.z, 0.4f * s * open, 0, CREAM[0], CREAM[1], CREAM[2], 0.75f * f * flicker);
	}

	/** Eight golden tendrils from the vortex's rim down to the ground about 12 blocks round the player, waving; the red thread to the core. */
	private static void tendrils(CinematicClient.Playing p, HeroFx.State st, float lt, float life) {
		float s = scale(p), f = fade(lt, life, 4, 15);
		if (f <= 0) return;
		float grow = Ease.CUBIC_OUT.between(lt, 0, 26);
		// From close round the core (as the reference's spread from its heart, like a spider's legs), arcing out past where they land
		// and down to the ground: a cage round the player.
		double y0 = core(p).y + 0.5 * s;
		int points = 26;
		// Seen from far off (the wide shots) a tendril must still read: its width grows with the distance.
		float far = (float) Math.max(1, Fx.distanceTo(p.at.x, (y0 + ground(p)) / 2, p.at.z) / 30);
		Fx.begin(FxTextures.FLOW, Fx.Mode.HEAT, 1.25f);
		for (int i = 0; i < 8; i++) {
			// Each its own: how thick, how far it bulges, how it bends and waves (B2b's art review, round 1: eight identical striped bars
			// with squared ends, white spokes where they crossed the core).
			float thick = 0.7f + 0.6f * GreyBox.h(p.seed, i, 71), bend = 0.05f + 0.3f * GreyBox.h(p.seed, i, 72);
			float sway = 0.6f + 0.9f * GreyBox.h(p.seed, i, 73);
			double a = i * Math.PI / 4 + (GreyBox.h(p.seed, i, 70) - 0.5) * 0.3;
			double ax = p.at.x + Math.cos(a) * 2.2 * s, az = p.at.z + Math.sin(a) * 2.2 * s;
			double b = a + 0.35, bx = p.at.x + Math.cos(b) * 12, bz = p.at.z + Math.sin(b) * 12;
			double by = st.ground.at(bx, bz);
			double out = Math.max(18 * s, 20) * (0.85 + 0.3 * GreyBox.h(p.seed, i, 74)); // the arc bulges well out past its landing, and droops
			double mx = p.at.x + Math.cos(a + bend) * out, mz = p.at.z + Math.sin(a + bend) * out, my = Mth.lerp(0.3, y0, by);
			int shown = Math.max(2, Math.round(points * grow));
			Fx.path();
			for (int k = 0; k < shown; k++) {
				float u = (float) k / (points - 1);
				double q0 = (1 - u) * (1 - u), q1 = 2 * u * (1 - u), q2 = u * u; // a quadratic curve through the bulge
				double px = q0 * ax + q1 * mx + q2 * bx, py = q0 * y0 + q1 * my + q2 * by, pz = q0 * az + q1 * mz + q2 * bz;
				// Waving slowly, most in the middle, the ends held.
				double wave = Math.sin(u * Math.PI) * (0.9 * s * sway) * Mth.sin(lt * 0.06f + i * 1.7f + u * 3.2f);
				px += Math.cos(a + Math.PI / 2) * wave;
				pz += Math.sin(a + Math.PI / 2) * wave;
				// Thin where it leaves the core and where it lands, thickest a third of the way down: soft ends, never squared.
				float taper = smooth(0, 0.12f, u) * (1 - smooth(0.82f, 1, u));
				float width = Mth.lerp(u, 1.3f * s, 0.55f) * far * thick * (0.25f + 0.75f * taper);
				float tip = k == shown - 1 && grow < 1 ? 1.25f : 1; // the growing head brightest
				Fx.point(px, py, pz, width, u * 3 - lt * 0.05f, GOLD[0], GOLD[1], GOLD[2], 0.55f * f * tip * (0.15f + 0.85f * taper));
			}
			Fx.ribbon();
		}
		// Where each lands, the ground lit.
		float landed = smooth(18, 26, lt);
		if (landed > 0) {
			Fx.begin(FxTextures.GLOW, Fx.Mode.LIGHT, 1.2f);
			for (int i = 0; i < 8; i++) {
				double b = i * Math.PI / 4 + (GreyBox.h(p.seed, i, 70) - 0.5) * 0.3 + 0.35;
				double bx = p.at.x + Math.cos(b) * 12, bz = p.at.z + Math.sin(b) * 12;
				Fx.flat(bx, st.ground.at(bx, bz) + 0.06, bz, 2.8f, 0, ORANGE[0], ORANGE[1], ORANGE[2], 0.4f * f * landed);
			}
		}
		// A thin red thread from the player's head to the vortex's core.
		Vec3 c = core(p);
		float thread = smooth(4, 14, lt) * f;
		if (thread > 0) {
			Fx.begin(FxTextures.RIBBON, Fx.Mode.LIGHT, 1.3f);
			Fx.path();
			for (int k = 0; k <= 8; k++) {
				float u = k / 8f;
				double y = Mth.lerp(u, p.at.y + 1.6, c.y);
				float w = 0.1f * (float) Math.max(1, Fx.distanceTo(p.at.x, y, p.at.z) / 20);
				Fx.point(p.at.x, y, p.at.z, w, u * 4 - lt * 0.1f, THREAD_RED[0], THREAD_RED[1], THREAD_RED[2], 0.7f * thread);
			}
			Fx.ribbon();
		}
	}

	// --- The soul ---

	private static PlayerModel<Player> wide, slim;

	private static PlayerModel<Player> model(boolean slimModel) {
		Minecraft mc = Minecraft.getInstance();
		if (slimModel) {
			if (slim == null) slim = new PlayerModel<>(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER_SLIM), true);
			return slim;
		}
		if (wide == null) wide = new PlayerModel<>(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
		return wide;
	}

	/** The model posed seated in the lotus (as the body below it), or standing, arms a little out; every layer following. */
	private static void pose(PlayerModel<Player> m, boolean standing, float t) {
		// A model is a child's until told otherwise (EntityModel#young defaults to true; the renderer sets it for each entity): drawn so,
		// its body was halved and its head sat where the chest should be.
		m.young = false;
		m.riding = false;
		m.crouching = false;
		m.attackTime = 0;
		if (!standing) {
			LotusPose.applyWithLayers(m);
		} else {
			m.head.resetPose();
			m.body.resetPose();
			m.rightArm.resetPose();
			m.leftArm.resetPose();
			m.rightLeg.resetPose();
			m.leftLeg.resetPose();
			float sway = 0.04f * Mth.sin(t * 0.11f);
			m.rightArm.zRot = 0.16f + sway;
			m.leftArm.zRot = -0.16f - sway;
			m.rightArm.xRot = m.leftArm.xRot = -0.06f;
			m.head.xRot = -0.04f;
			m.leftPants.copyFrom(m.leftLeg);
			m.rightPants.copyFrom(m.rightLeg);
			m.leftSleeve.copyFrom(m.leftArm);
			m.rightSleeve.copyFrom(m.rightArm);
			m.jacket.copyFrom(m.body);
		}
		m.hat.copyFrom(m.head);
	}

	/** Takes a model's vertices (camera-relative, as its pose put them) into the open batch, its UVs mapped by the pass. */
	private static final class Into implements VertexConsumer {
		float u0, v0, uScale = 1, vScale = 1, r, g, b, a;
		/** How much light a face keeps turned square to the camera (a body of light is brightest at its rim). 1: the same everywhere. */
		float rim = 1;

		@Override
		public void vertex(float x, float y, float z, float red, float green, float blue, float alpha, float u, float v, int overlay, int light,
						   float nx, float ny, float nz) {
			float k = a;
			if (rim < 1) {
				float len = Mth.sqrt(x * x + y * y + z * z);
				float square = len < 1.0E-4f ? 1 : Math.abs((x * nx + y * ny + z * nz) / len);
				k *= rim + (1 - rim) * (1 - square);
			}
			Fx.v(x + Fx.camX, y + Fx.camY, z + Fx.camZ, u0 + u * uScale, v0 + v * vScale, r, g, b, k);
		}

		@Override
		public VertexConsumer vertex(double x, double y, double z) {
			return this;
		}

		@Override
		public VertexConsumer color(int red, int green, int blue, int alpha) {
			return this;
		}

		@Override
		public VertexConsumer uv(float u, float v) {
			return this;
		}

		@Override
		public VertexConsumer overlayCoords(int u, int v) {
			return this;
		}

		@Override
		public VertexConsumer uv2(int u, int v) {
			return this;
		}

		@Override
		public VertexConsumer normal(float x, float y, float z) {
			return this;
		}

		@Override
		public void endVertex() {
		}

		@Override
		public void defaultColor(int red, int green, int blue, int alpha) {
		}

		@Override
		public void unsetDefaultColor() {
		}
	}

	private static final Into INTO = new Into();

	/** The pose the model is placed with (one, pushed and popped each draw: nothing made anew each frame). */
	private static final PoseStack POSE = new PoseStack();

	/** The model drawn into the open batch at {@code feet}, facing {@code yaw}, {@code size} its scale (as the player renderer places one). */
	private static void drawModel(PlayerModel<Player> m, Vec3 feet, float yaw, float size) {
		POSE.pushPose();
		try {
			POSE.translate(feet.x - Fx.camX, feet.y - Fx.camY, feet.z - Fx.camZ);
			POSE.mulPose(Axis.YP.rotationDegrees(180.0f - yaw));
			float k = size * 0.9375f;
			POSE.scale(-k, -k, k);
			POSE.translate(0, -1.501, 0);
			m.renderToBuffer(POSE, INTO, 0xF000F0, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
		} finally {
			POSE.popPose();
		}
	}

	/**
	 * The model drawn with its back faces culled and the batch drawn at once: one layer of light or colour where the body is, not every
	 * face of every cube added up (drawn whole, front and back faces and both of the skin's layers, the soul burnt to white). Its outer
	 * layer (hat, jacket, sleeves, trousers) only when {@code outer}: the skin's own picture has it; a plain colour or the runes would
	 * cover the body twice.
	 */
	private static void drawFront(PlayerModel<Player> m, Vec3 feet, float yaw, float size, boolean outer) {
		if (!outer) m.hat.visible = m.jacket.visible = m.leftSleeve.visible = m.rightSleeve.visible = m.leftPants.visible = m.rightPants.visible = false;
		RenderSystem.enableCull();
		try {
			drawModel(m, feet, yaw, size);
			Fx.end();
		} finally {
			RenderSystem.disableCull(); // as FxLayer leaves it for everything drawn into the layer
			m.hat.visible = m.jacket.visible = m.leftSleeve.visible = m.rightSleeve.visible = m.leftPants.visible = m.rightPants.visible = true;
		}
	}

	/** Where the soul's head is at {@code t}: its middle (seated in the lotus, its head 10 pixels lower). */
	static Vec3 soulHead(CinematicClient.Playing p, float t) {
		float size = GreyBox.soulScale(t);
		return GreyBox.soulFeet(p, t).add(0, (t >= HeroFxLate.STANDS ? 1.64 : 1.05) * size, 0);
	}

	/** From when the soul, reformed after the blast, stands. */
	static final float STANDS = 556;

	/**
	 * The soul: violet and small at first (white-hot, red flame wisps), burning to gold as it grows; gold standing after the blast,
	 * cooling to violet before it sinks into the head. The player's own shape and skin as light, runes flowing in it, the streaks rising
	 * behind it and embers; its eyes shut until they open violet as it cools (630).
	 */
	private static void soul(CinematicClient.Playing p, float t, boolean cover) {
		float size = GreyBox.soulScale(t);
		if (size <= 0.01f) return;
		Vec3 feet = GreyBox.soulFeet(p, t);
		boolean standing = t >= STANDS;
		// Gone into the head as it reaches it (664), the merge's swell peaking there (the art review, round 1: the glow peaked while the soul
		// still stood above, and it stood on the head after).
		float born = smooth(366, 372, t), gone = t >= 658 ? 1 - Ease.CUBIC_IN.between(t, 658, 667) : 1;
		float back = t >= STANDS && t < 590 ? smooth(STANDS, STANDS + 6, t) : 1; // reformed as the white-out clears
		float alpha = born * gone * back;
		if (alpha <= 0.01f) return;
		// Its colour: violet; burnt to amber gold as the fire takes it (405-425); amber standing; cooled to the soul's violet (630-650).
		float gold = t < 590 ? smooth(405, 425, t) : 1 - smooth(630, 650, t);
		float[] colour = t < 590 ? mix(VIOLET, AMBER, gold) : mix(SOUL, AMBER, gold);
		Vec3 head = soulHead(p, t);
		double yaw = Math.toRadians(p.facing);
		double fx = -Math.sin(yaw), fz = Math.cos(yaw);
		if (cover) {
			// Its body: a see-through amber (violet while small; the soul's violet as it cools), covering a little of what is behind it, so
			// it reads against a noon sky as well as the dark (light alone washed out there: a watcher 24 blocks off saw nothing of it).
			Minecraft mc = Minecraft.getInstance();
			Entity entity = mc.level == null ? null : mc.level.getEntity(p.entityId);
			AbstractClientPlayer owner = entity instanceof AbstractClientPlayer found ? found : null;
			PlayerModel<Player> m = model(owner != null && "slim".equals(owner.getModelName()));
			pose(m, standing, t);
			// Amber, it is most of the golden soul's colour (the reference's likeness is a body of orange-gold, its light at its edges).
			float[] body = mix(SMALL_BODY, AMBER_BODY, gold);
			Fx.begin(FxTextures.SOFT, Fx.Mode.COVER, 1);
			INTO.u0 = INTO.v0 = 0.5f;
			INTO.uScale = INTO.vScale = 0; // the soft texture's even middle: one colour all over
			INTO.r = body[0];
			INTO.g = body[1];
			INTO.b = body[2];
			// (Light enough to see through: the art review, round 1, found the close-up soul solid at 0.55.)
			INTO.a = Mth.lerp(gold, 0.3f, 0.34f) * alpha;
			INTO.rim = 1;
			drawFront(m, feet, p.facing, size * (1 + 0.015f * Mth.sin(t * 0.2f)), false);
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		Entity entity = mc.level == null ? null : mc.level.getEntity(p.entityId);
		AbstractClientPlayer owner = entity instanceof AbstractClientPlayer found ? found : null;
		ResourceLocation skin = owner == null ? null : owner.getSkinTextureLocation();
		SkinEyes.Eyes found = eyes(p, skin);
		PlayerModel<Player> m = model(owner != null && "slim".equals(owner.getModelName()));
		pose(m, standing, t);
		float breathe = 1 + 0.015f * Mth.sin(t * 0.2f);
		float bodySize = size * breathe;
		// Close to a camera, under a block off: no haze or streaks across the face. (Shot 13, about a block and a quarter off, keeps them;
		// the art review, round 1, found them gone there.)
		float dist = (float) Fx.distanceTo(head.x, head.y, head.z);
		float near = Mth.clamp((dist - 0.45f) / 0.6f, 0, 1);
		// A close-up it fills (shot 13 and nearer): the frame's bloom halved, or its body blooms to twice its brightness, cream.
		FxPost.bloomAtMost(Mth.lerp((1 - smooth(1.5f, 4, dist)) * alpha, 1, 0.5f));
		// The small soul is white-hot (its light stronger); the golden one a body of light, see-through, never burnt out flat, brightest
		// at its edges (one layer of faces each: drawFront).
		float heat = Mth.lerp(smooth(395, 420, t), 0.85f, 0.6f);
		if (skin != null) {
			Fx.beginSkin(skin, 1.3f);
			INTO.u0 = INTO.v0 = 0;
			INTO.uScale = INTO.vScale = 1;
			INTO.r = colour[0];
			INTO.g = colour[1];
			INTO.b = colour[2];
			INTO.a = heat * alpha;
			INTO.rim = 0.16f; // brightest at its edges, so it reads as a body of light, not a flat card
			drawFront(m, feet, p.facing, bodySize, true);
		}
		// Light flowing up inside it, soft streams (the art review, round 1: the runes alone read as crisp decals on its faces).
		Fx.begin(FxTextures.FLOW, Fx.Mode.LIGHT, 1.3f);
		INTO.u0 = 0.37f;
		INTO.v0 = -t * 0.012f;
		INTO.uScale = INTO.vScale = 2;
		INTO.r = colour[0];
		INTO.g = colour[1];
		INTO.b = colour[2];
		INTO.a = 0.16f * gold * alpha;
		INTO.rim = 0.4f;
		drawFront(m, feet, p.facing, bodySize * 0.99f, false);
		// Runes flowing up inside it (a faint pattern: stronger, they read as blotches of yellow-white over the whole body).
		float runes = Mth.lerp(gold, 0.1f, 0.1f) * (t >= 630 ? 1 - 0.6f * smooth(630, 645, t) : 1);
		Fx.begin(FxTextures.RUNES, Fx.Mode.LIGHT, 1.4f);
		INTO.u0 = 0.13f;
		INTO.v0 = t * 0.006f;
		INTO.uScale = INTO.vScale = 3;
		INTO.r = RUNE_GOLD[0];
		INTO.g = RUNE_GOLD[1];
		INTO.b = RUNE_GOLD[2];
		INTO.a = runes * alpha;
		INTO.rim = 1;
		if (gold < 0.5f) { // violet runes on the violet soul
			INTO.r = LAVENDER[0];
			INTO.g = LAVENDER[1];
			INTO.b = LAVENDER[2];
		}
		drawFront(m, feet, p.facing, bodySize * 1.004f, false);
		// Its halo: soft light round the head, the chest and the seat.
		Fx.begin(FxTextures.GLOW, Fx.Mode.LIGHT, 1.0f);
		Vec3 chest = feet.add(0, (standing ? 1.1 : 0.62) * size, 0);
		Fx.sprite(head.x, head.y, head.z, 0.55f * size, 0, colour[0], colour[1], colour[2], 0.18f * alpha * near);
		Fx.sprite(chest.x, chest.y, chest.z, 0.85f * size, 0, colour[0], colour[1], colour[2], 0.15f * alpha * near);
		// The small soul's own white-violet glow (B2b round 2: in shot 12's close orbit its light was under 2% of the frame, and the head
		// lit gold beside it the brightest thing there).
		float small = alpha * (1 - gold) * (t < 450 ? 1 : 0);
		if (small > 0.01f) {
			Fx.sprite(chest.x, chest.y, chest.z, 2.8f * size, 0, SOUL_LIGHT[0], SOUL_LIGHT[1], SOUL_LIGHT[2], 0.8f * small);
			// A soft body of violet round it, so violet, not its red wisps, is the light round it (round 2's final set: pinkish-grey), kept
			// faint enough that its shape shows through.
			Fx.begin(FxTextures.SOFT, Fx.Mode.LIGHT, 1.0f);
			Fx.sprite(chest.x, chest.y, chest.z, 1.7f * size, 0, SOUL_LIGHT[0], SOUL_LIGHT[1], SOUL_LIGHT[2], 0.4f * small);
			Fx.begin(FxTextures.GLOW, Fx.Mode.HEAT, 1.2f);
			Fx.sprite(chest.x, chest.y, chest.z, 0.8f * size, 0, LAVENDER[0], LAVENDER[1], LAVENDER[2], 0.7f * small);
		}
		// Its eyes shut: two dark lines across the face, over its light, until they open violet as it cools (630; the eye's close-up that
		// opened them in shot 17 was cut at the user's word, 2026-11-22).
		if (t < 630 && size > 0.6f) {
			Fx.begin(FxTextures.SOFT, Fx.Mode.COVER, 1);
			for (int side = -1; side <= 1; side += 2) {
				// (Two clear dark lines: the art review, round 1, could not read a face at shot 13's distance.)
				Vec3 eye = CinematicCamera.local(p, head, offset(eyeAcross(found, side) * size, eyeUp(found) * size, 0.244f * size));
				facing(eye.x, eye.y, eye.z, fx, fz, 0.13f * size, 0.035f * size, 0.42f, 0.58f, SHUT_EYE, 0.95f * alpha);
			}
		}
		// Born in a white-hot star at the head (366-376): eight rays and a core, shrinking into the small soul.
		float star = t < 380 ? smooth(362, 366, t) * (1 - smooth(370, 380, t)) : 0;
		if (star > 0) {
			float bright = star * flash();
			Fx.begin(FxTextures.RAYS, Fx.Mode.HEAT, 1.5f);
			Fx.sprite(head.x, head.y, head.z, 1.3f * star, t * 0.02f, CREAM[0], CREAM[1], CREAM[2], 0.8f * bright);
			Fx.begin(FxTextures.GLOW, Fx.Mode.HEAT, 1.5f);
			Fx.sprite(head.x, head.y, head.z, 0.45f * star, 0, CREAM[0], CREAM[1], CREAM[2], 0.85f * bright);
		}
		// The small soul's red flame wisps (365-410), and the golden fire that takes it (400-430).
		float wisps = (1 - smooth(400, 415, t)) * alpha;
		float fire = smooth(398, 408, t) * (1 - smooth(424, 434, t)) * alpha;
		if (wisps > 0 || fire > 0) {
			Fx.begin(FxTextures.PUFF, Fx.Mode.LIGHT, 1.3f);
			for (int i = 0, n = HeroFx.count(14); i < n; i++) {
				float ph = (t * 0.045f + GreyBox.h(p.seed, i, 80)) % 1f;
				double ang = GreyBox.h(p.seed, i, 81) * Math.PI * 2;
				double rr = (0.15 + 0.25 * GreyBox.h(p.seed, i, 82)) * size * (1 + ph);
				double y = feet.y + (0.2 + ph * 1.3) * size * (standing ? 1.6 : 1);
				float sz = (0.12f + 0.12f * (1 - ph)) * size;
				float a = (float) Math.sin(ph * Math.PI);
				if (wisps > 0) Fx.sprite(feet.x + Math.cos(ang) * rr, y, feet.z + Math.sin(ang) * rr, sz, ph * 3, EMBER[0], EMBER[1] * 0.6f, EMBER[2], 0.5f * a * wisps);
				if (fire > 0) Fx.sprite(feet.x + Math.cos(ang) * rr * 1.6, y, feet.z + Math.sin(ang) * rr * 1.6, sz * 1.7f, ph * 2 + i, FLAME[0], FLAME[1], FLAME[2], 0.38f * a * fire);
			}
		}
		float golden = smooth(418, 432, t) * (t >= 630 ? 1 - 0.5f * smooth(630, 650, t) : 1) * alpha * near;
		if (golden <= 0) return;
		// (No mane of light streaming up from its head: the user's word after watching B2b, 2026-11-22, "lets remove the hair from the
		// golden soul floating above the player".)
		// Red-gold streaks rising behind it, and embers drifting.
		double bx = feet.x - Fx.camX, bz = feet.z - Fx.camZ, bl = Math.sqrt(bx * bx + bz * bz);
		bx = bl < 1.0E-6 ? 0 : bx / bl;
		bz = bl < 1.0E-6 ? 0 : bz / bl;
		Fx.begin(FxTextures.STREAK, Fx.Mode.LIGHT, 1.3f);
		for (int i = 0, n = HeroFx.count(14); i < n; i++) {
			float ph = (t * 0.03f + GreyBox.h(p.seed, i, 84)) % 1f;
			double off = (GreyBox.h(p.seed, i, 85) - 0.5) * 1.8 * size;
			double x = feet.x + bx * 0.7 * size + bz * off, z = feet.z + bz * 0.7 * size - bx * off;
			double y0 = feet.y + ph * 2.6 * size * (standing ? 1.3 : 1);
			float k = GreyBox.h(p.seed, i, 86);
			Fx.streak(x, y0, z, x, y0 + 0.9 * size, z, 0.1f * size, Mth.lerp(k, STREAK_RED[0], GOLD[0]), Mth.lerp(k, STREAK_RED[1], GOLD[1]),
					Mth.lerp(k, STREAK_RED[2], GOLD[2]), 0.7f * golden * (float) Math.sin(ph * Math.PI));
		}
		Fx.begin(FxTextures.SPARK, Fx.Mode.LIGHT, 1.4f);
		for (int i = 0, n = HeroFx.count(20); i < n; i++) {
			float ph = (t * 0.02f + GreyBox.h(p.seed, i, 87)) % 1f;
			double ang = GreyBox.h(p.seed, i, 88) * Math.PI * 2 + ph;
			double rr = (0.5 + 0.8 * GreyBox.h(p.seed, i, 89)) * size;
			Fx.sprite(feet.x + Math.cos(ang) * rr, feet.y + ph * 2.4 * size, feet.z + Math.sin(ang) * rr, 0.05f * size, 0,
					EMBER[0], EMBER[1], EMBER[2], 0.7f * golden * (float) Math.sin(ph * Math.PI));
		}
		// Its eyes, violet, opening as it cools to violet (628 on).
		float eyes = smooth(628, 634, t) * gone;
		if (eyes > 0) {
			Fx.begin(FxTextures.GLOW, Fx.Mode.LIGHT, 1.4f);
			for (int side = -1; side <= 1; side += 2) {
				Vec3 eye = CinematicCamera.local(p, head, offset(eyeAcross(found, side) * size, eyeUp(found) * size, 0.25f * size));
				Fx.sprite(eye.x, eye.y, eye.z, 0.07f * size, 0, SOUL_LIGHT[0], SOUL_LIGHT[1], SOUL_LIGHT[2], 0.8f * eyes);
			}
		}
	}

	// --- Act 5: ignition ---

	/** Where the soul collapsed: its chest at the moment it did. */
	private static Vec3 heart(CinematicClient.Playing p) {
		return GreyBox.soulFeet(p, 450).add(0, 0.9, 0);
	}

	/** The soul collapsed into a white-hot orb with a rainbow rim (split colours), its first rays coming. */
	private static void orb(CinematicClient.Playing p, float lt, float life) {
		Vec3 c = heart(p);
		float k = Ease.CUBIC_OUT.between(lt, 0, 8), f = fade(lt, life, 1, 4);
		float size = 0.25f + 0.85f * k;
		Fx.begin(FxTextures.GLOW, Fx.Mode.HEAT, 1.3f);
		Fx.sprite(c.x, c.y, c.z, size, 0, CREAM[0], CREAM[1], CREAM[2], 0.8f * f * flash());
		// The rainbow rim hugging the white (the glow's bright middle is about half its square: the rim there, not round its faint edge).
		Fx.begin(FxTextures.RING, Fx.Mode.LIGHT, 1.3f);
		Fx.sprite(c.x, c.y, c.z, size * 0.64f, 0, 1.0f, 0.25f, 0.2f, 0.38f * f);
		Fx.sprite(c.x, c.y, c.z, size * 0.6f, 0, 0.3f, 1.0f, 0.4f, 0.3f * f);
		Fx.sprite(c.x, c.y, c.z, size * 0.56f, 0, 0.35f, 0.45f, 1.0f, 0.38f * f);
		if (lt > 2) {
			Fx.begin(FxTextures.RAYS, Fx.Mode.LIGHT, 1.2f);
			Fx.sprite(c.x, c.y, c.z, size * 2.2f, lt * 0.03f, CREAM[0], CREAM[1], CREAM[2], 0.45f * smooth(2, 6, lt) * f);
		}
	}

	/** The prismatic burst: rays in split colours, rainbow streaks flying out; then a second flash, a ring of white and a haze. */
	private static void prism(CinematicClient.Playing p, float lt, float life) {
		Vec3 c = heart(p);
		float u = Mth.clamp(lt / life, 0, 1), f = fade(lt, life, 1, 3);
		float size = 1.4f + 3.2f * Ease.CUBIC_OUT.apply(u);
		// The rays split into their colours: red, green and blue turned and sized apart, white only where they cross (B2b's art review,
		// round 2: laid almost on one another they summed to plain white rays, only the thin rim split).
		Fx.begin(FxTextures.RAYS, Fx.Mode.LIGHT, 1.25f);
		Fx.sprite(c.x, c.y, c.z, size, 0.13f, 1.0f, 0.3f, 0.25f, 0.6f * (1 - u) * f);
		Fx.sprite(c.x, c.y, c.z, size * 1.1f, 0, 0.35f, 1.0f, 0.45f, 0.5f * (1 - u) * f);
		Fx.sprite(c.x, c.y, c.z, size * 1.22f, -0.13f, 0.4f, 0.5f, 1.0f, 0.6f * (1 - u) * f);
		Fx.begin(FxTextures.STREAK, Fx.Mode.LIGHT, 1.3f);
		for (int i = 0, n = HeroFx.count(18); i < n; i++) {
			double a = i * Math.PI * 2 / n + GreyBox.h(p.seed, i, 90) * 0.3;
			float hue = i / (float) n;
			int rgb = Mth.hsvToRgb(hue, 0.65f, 1.0f);
			float len = (0.6f + 2.6f * Ease.CUBIC_OUT.apply(u)) * (0.7f + 0.6f * GreyBox.h(p.seed, i, 91));
			double up = Math.sin(a), side = Math.cos(a);
			double ex = c.x + Fx.leftX * side * len + Fx.upX * up * len, ey = c.y + Fx.leftY * side * len + Fx.upY * up * len,
					ez = c.z + Fx.leftZ * side * len + Fx.upZ * up * len;
			double sx = c.x + (ex - c.x) * 0.35, sy = c.y + (ey - c.y) * 0.35, sz = c.z + (ez - c.z) * 0.35;
			Fx.streak(sx, sy, sz, ex, ey, ez, 0.08f, (rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f, 0.6f * (1 - u) * f);
		}
		// The second flash (from 6 ticks in): a ring of white racing out round the soul and a white haze, both gone in 4 ticks.
		float flash = lt >= 6 ? (float) Math.sin(Math.PI * Mth.clamp((lt - 6) / 4f, 0, 1)) * flash() : 0;
		if (flash > 0) {
			Fx.begin(FxTextures.RING, Fx.Mode.HEAT, 1.3f);
			Fx.sprite(c.x, c.y, c.z, 0.8f + 2.4f * Mth.clamp((lt - 6) / 4f, 0, 1), 0, CREAM[0], CREAM[1], CREAM[2], 0.75f * flash);
			Fx.begin(FxTextures.GLOW, Fx.Mode.LIGHT, 1.0f);
			Fx.sprite(c.x, c.y, c.z, 5.5f, 0, CREAM[0], CREAM[1], CREAM[2], 0.3f * flash);
		}
	}

	/** The star: the orb risen into the vortex's heart, a core, a halo and eight rays, growing, its rays turning and flickering before the blast. */
	private static void star(CinematicClient.Playing p, float t, float lt, float life) {
		float s = scale(p), u = Mth.clamp(lt / life, 0, 1), k = Ease.CUBIC_IN.apply(u), f = fade(lt, life, 4, 0);
		Vec3 c = GreyBox.starPos(p, t);
		float restless = smooth(500, 516, t);
		float flicker = 1 - 0.12f * restless * (0.5f + 0.5f * Mth.sin(t * 1.3f));
		// Sized to read from the wide shot (some 150 blocks off): gold rays reaching a quarter of the frame and on toward half as it grows
		// (the art review, round 1: white and a tenth of the frame, where the reference's is gold and spans half).
		Fx.begin(FxTextures.GLOW, Fx.Mode.LIGHT, 1.1f);
		Fx.sprite(c.x, c.y, c.z, (14 + 26 * k) * s, 0, GOLD[0], GOLD[1], GOLD[2], 0.38f * f);
		Fx.begin(FxTextures.RAYS, Fx.Mode.LIGHT, 1.35f);
		Fx.sprite(c.x, c.y, c.z, (14 + 30 * k) * s, lt * 0.004f + restless * (t - 500) * 0.03f, GOLD_LIGHT[0], GOLD_LIGHT[1], GOLD_LIGHT[2], 0.8f * f * flicker);
		Fx.begin(FxTextures.GLOW, Fx.Mode.HEAT, 1.4f);
		Fx.sprite(c.x, c.y, c.z, (1.6f + 2.6f * k) * s, 0, CREAM[0], CREAM[1], CREAM[2], 0.9f * f);
		// Its light on the land below: broad and soft, gold under it and orange further out, growing with it (the art review, round 1: the
		// land stayed a black silhouette through the whole shot).
		// Faint for a watcher (their noon grass, ungraded, turned lemon-cream under it), and eased out through the suck-in rather than
		// gone at the blast (its going was a flash for a watcher).
		// For the film's own camera, wider and nearly twice as strong (B2b's art review, round 2: the land still near black under the grown
		// star from the wide shot).
		boolean own = CinematicClient.own() == p;
		float pool = f * (own ? 1 : 0.25f) * (1 - smooth(520, 528, t)), wide = own ? 1.3f : 1, strong = own ? 1.8f : 1;
		Fx.begin(FxTextures.SOFT, Fx.Mode.LIGHT, 1.0f);
		Fx.flat(p.at.x, ground(p) + 0.12, p.at.z, (45 + 25 * k) * s * wide, 0, ORANGE[0], ORANGE[1], ORANGE[2],
				Math.min(1, (0.08f + 0.14f * k) * strong) * pool);
		Fx.flat(p.at.x, ground(p) + 0.14, p.at.z, (18 + 16 * k) * s * wide, 0, GOLD_LIGHT[0], GOLD_LIGHT[1], GOLD_LIGHT[2],
				Math.min(1, (0.2f + 0.3f * k) * strong) * pool);
		// And for the film's own camera, warm light rising off the land under it: seen from the wide shot's low angle, light laid flat on
		// the ground is a thin strip, so the lit land reads as a glow standing over it, the trees and hills dark against it.
		if (own) {
			float kc = CinematicCamera.heightScale(p);
			Fx.begin(FxTextures.GLOW, Fx.Mode.LIGHT, 1.0f);
			Fx.sprite(p.at.x, ground(p) + 8 * kc, p.at.z, (44 + 30 * k) * kc, 0, ORANGE[0], ORANGE[1], ORANGE[2], (0.34f + 0.36f * k) * pool);
		}
	}

	/** The star's long level flare (across the screen), growing with it. */
	private static void flare(CinematicClient.Playing p, float t, float lt, float life) {
		float s = scale(p), u = Mth.clamp(lt / life, 0, 1), k = Ease.CUBIC_IN.apply(u), f = fade(lt, life, 6, 0);
		Vec3 c = GreyBox.starPos(p, t);
		float len = (24 + 50 * k) * s, w = (0.35f + 0.4f * k) * s;
		// Level on the screen: along the camera's left, two streaks bright where they meet at the star.
		double lx = Fx.leftX, ly = Fx.leftY, lz = Fx.leftZ;
		Fx.begin(FxTextures.STREAK, Fx.Mode.HEAT, 1.3f);
		for (int side = -1; side <= 1; side += 2) {
			Fx.streak(c.x + lx * len * side, c.y + ly * len * side, c.z + lz * len * side, c.x, c.y, c.z, w, GOLD_LIGHT[0], GOLD_LIGHT[1], GOLD_LIGHT[2], 0.7f * f);
		}
	}

	/** Before the blast: everything pulled in toward the star, streaks rushing to it from all round. */
	private static void suckIn(CinematicClient.Playing p, float t, float lt, float life) {
		float s = scale(p), u = Mth.clamp(lt / life, 0, 1), f = fade(lt, life, 2, 1);
		Vec3 c = GreyBox.starPos(p, t);
		Fx.begin(FxTextures.STREAK, Fx.Mode.LIGHT, 1.3f);
		for (int i = 0, n = HeroFx.count(40); i < n; i++) {
			double a = GreyBox.h(p.seed, i, 20) * Math.PI * 2, el = (GreyBox.h(p.seed, i, 21) - 0.5) * 2.4;
			double r = (22 * (1 - Ease.CUBIC_IN.apply(u)) + 1.5) * s;
			double dx = Math.cos(a) * Math.cos(el), dy = Math.sin(el), dz = Math.sin(a) * Math.cos(el);
			double len = 3 * s;
			Fx.streak(c.x + dx * (r + len), c.y + dy * (r + len), c.z + dz * (r + len), c.x + dx * r, c.y + dy * r, c.z + dz * r,
					0.12f * s, CREAM[0], CREAM[1], CREAM[2], 0.75f * f);
		}
	}

	/**
	 * The blast: the star bursting (its core swelling, whipping tendrils with a pink-violet fringe, gone in ten ticks), and a ring racing out
	 * over the land to 80 blocks (its body a wall of dust in the cover pass).
	 */
	private static void shockwave(CinematicClient.Playing p, HeroFx.State st, float lt, float life, boolean cover) {
		float s = scale(p), u = Mth.clamp(lt / life, 0, 1), f = fade(lt, life, 0, 6);
		float r = 80 * Ease.CUBIC_OUT.apply(u);
		if (cover) {
			Fx.begin(FxTextures.CLOUD, Fx.Mode.COVER, 1);
			landWall(st.ground, p, Math.max(0, r - 1.5f), 0.6f + 2.6f * (1 - u), 64, 10, lt * 0.01f, DUST, 0.55f * (1 - u) * f, 0);
			return;
		}
		Fx.begin(FxTextures.FLAME_BAND, Fx.Mode.HEAT, 1.35f);
		landRing(st.ground, p, Math.max(0, r - 6f), r, 72, 12, -lt * 0.02f, 0.15f, ORANGE, 0.2f * (1 - u) * f, 0.9f * (1 - u * 0.6f) * f);
		// The land lit by the burst: broad gold light over it, fading as the burst goes (B2b's art review, round 2: the land stayed near
		// black under the blast). A watcher's is far fainter (their noon grass, ungraded).
		float landLit = (1 - smooth(0, 14, lt)) * flash() * (CinematicClient.own() == p ? 1 : 0.2f);
		if (landLit > 0) {
			float k = CinematicCamera.heightScale(p); // the land in the wide shot's view, scaled as its camera is
			Fx.begin(FxTextures.SOFT, Fx.Mode.LIGHT, 1.0f);
			Fx.flat(p.at.x, ground(p) + 0.16, p.at.z, 95 * k, 0, GOLD[0], GOLD[1], GOLD[2], 0.35f * landLit);
			Fx.flat(p.at.x, ground(p) + 0.18, p.at.z, 45 * k, 0, GOLD_LIGHT[0], GOLD_LIGHT[1], GOLD_LIGHT[2], 0.45f * landLit);
		}
		// The star's burst, filling the sky over the wide shot: its core swelling hot gold-white to a third of the frame, a gold haze round
		// it (B2b's art review, round 1: a soft white glow that hardly grew read as the climax's thinnest moment).
		float burst = 1 - Mth.clamp(lt / 10f, 0, 1);
		if (burst > 0) {
			Vec3 c = GreyBox.starPos(p, 528);
			float swell = Ease.CUBIC_OUT.between(lt, 0, 5);
			float seen = CinematicClient.own() == p ? 1 : 0.45f; // gentler for a watcher (its swell and going were flashes for them)
			Fx.begin(FxTextures.GLOW, Fx.Mode.LIGHT, 1.0f);
			Fx.sprite(c.x, c.y, c.z, (24 + 70 * swell) * s, 0, GOLD[0], GOLD[1], GOLD[2], 0.4f * burst * flash() * seen);
			Fx.begin(FxTextures.GLOW, Fx.Mode.HEAT, 1.7f);
			Fx.sprite(c.x, c.y, c.z, (8 + 42 * swell) * s, 0, GOLD_LIGHT[0], GOLD_LIGHT[1], GOLD_LIGHT[2], 0.95f * burst * flash() * seen);
			// Whipping tendrils of fire flung out from it, each its own (length, curl, which way, thickness, a wobble): thick and tapering, a
			// gold-orange body (the heat ramp runs its middle white-hot) on a wider pink-violet fringe (the art review: six thin identical
			// line loops before).
			for (int pass = 0; pass < 2; pass++) {
				Fx.begin(FxTextures.FLOW, pass == 0 ? Fx.Mode.LIGHT : Fx.Mode.HEAT, 1.3f);
				for (int i = 0; i < 14; i++) {
					float len = 0.55f + 0.75f * GreyBox.h(p.seed, i, 93), curl = (0.6f + 1.6f * GreyBox.h(p.seed, i, 94)) * (GreyBox.h(p.seed, i, 96) < 0.5f ? 1 : -1);
					float thick = 0.6f + 0.8f * GreyBox.h(p.seed, i, 95);
					double a0 = i * Math.PI * 2 / 14 + GreyBox.h(p.seed, i, 92) * 0.5;
					Fx.path();
					for (int k = 0; k <= 14; k++) {
						float q = k / 14f;
						double rr = q * (14 + 60 * swell) * s * len;
						double a = a0 + curl * Math.pow(q, 1.3) + Mth.sin(q * 6 + lt * 0.8f + i) * 0.12 * q;
						double x = c.x + (Fx.leftX * Math.cos(a) + Fx.upX * Math.sin(a)) * rr, y = c.y + (Fx.leftY * Math.cos(a) + Fx.upY * Math.sin(a)) * rr,
								z = c.z + (Fx.leftZ * Math.cos(a) + Fx.upZ * Math.sin(a)) * rr;
						// Thin in the core, thickest a quarter of the way out, tapering to a point.
						float taper = (float) Math.pow(1 - q, 0.8) * Math.min(1, q * 5);
						float w = (pass == 0 ? 5.0f : 2.4f) * s * thick * taper;
						float[] col = pass == 0 ? FRINGE : FLAME;
						Fx.point(x, y, z, w, q * 2 - lt * 0.1f, col[0], col[1], col[2], (pass == 0 ? 0.4f : 0.75f) * burst * (1 - q * 0.4f));
					}
					Fx.ribbon();
				}
			}
		}
	}

	/**
	 * A wall of fire sweeping outward across the land from the blast: a deep orange body (cover), white-hot at its foot (light), lighting
	 * the ground ahead of it and the land it has just passed.
	 */
	private static void fireWall(CinematicClient.Playing p, HeroFx.State st, float lt, float life, boolean cover) {
		float u = Mth.clamp(lt / life, 0, 1);
		boolean own = CinematicClient.own() == p;
		// A towering wall, as the reference's stands several times the trees' height: 52 blocks at first for the film's own camera, 135
		// blocks off, its upper part still showing (the art reviews: round 1, a small ring far below in the film's wide shot; round 2, "no
		// frame shows a wall of fire and light crossing the land"), scaled as the wide shot's camera is. A watcher's is lower, at half, and
		// fades as it nears them (passing).
		float r = 3 + 67 * Ease.CUBIC_OUT.apply(u), h = own ? (52f - 36f * u) * CinematicCamera.heightScale(p) : 16f - 8f * u;
		float f = fade(lt, life, 2, 8) * passing(p, r);
		if (cover) {
			Fx.begin(FxTextures.FLAME_BAND, Fx.Mode.COVER, 1);
			landWall(st.ground, p, r, h, 72, 9, lt * 0.03f, FIRE, (own ? 0.8f : 0.7f) * f, own ? 0.15f * f : 0);
			return;
		}
		Fx.begin(FxTextures.FLAME_BAND, Fx.Mode.HEAT, 1.3f);
		landWall(st.ground, p, r, h * 0.9f, 72, 9, lt * 0.03f, FLAME, (own ? 0.85f : 0.7f) * f, (own ? 0.2f : 0.05f) * f);
		// Its light on the land: orange ahead of it, and for the film's own camera gold on the land it has just passed, fading behind it.
		// (The soft texture's middle column, the same all the way round: see renewal.)
		Fx.begin(FxTextures.SOFT, Fx.Mode.LIGHT, 1.0f);
		landRing(st.ground, p, r, r + 8, 64, 0, 0.5f, 0.1f, ORANGE, 0.35f * f, 0);
		if (own) landRing(st.ground, p, Math.max(0, r - 22), r, 64, 0, 0.5f, 0.1f, GOLD, 0, 0.6f * f);
	}

	/**
	 * The storm blown open: its deck (the same cloud, height and drift as HeroFx's) now a ring round a hole of clear sky, the hole torn
	 * wide in 30 ticks and widening on, its rim lit by the blast; the ring receding as the renewal passes and gone in two ticks (733-735).
	 */
	private static void cloudRing(CinematicClient.Playing p, float t, float lt, float life, boolean cover) {
		if (!p.probe.openSky()) return;
		double up = top(p) - ground(p);
		double far = Minecraft.getInstance().gameRenderer.getDepthFar() * 0.95;
		float radius = (float) Math.min(Math.max(420, up * 3.3), Math.sqrt(Math.max(far * far - up * up, 64 * 64)));
		float s = scale(p);
		// Torn open in the blast's first ticks, before the white-out rises (the art review, round 1: only a faint circle showed in the
		// film's own shot), then widening slowly on.
		float hole = 55 * s * Ease.CUBIC_OUT.between(lt, 0, 14) + 0.25f * s * Math.max(0, lt - 14)
				+ radius * 0.9f * Ease.CUBIC_IN.between(t, 700, 733);
		float alpha = 1 - smooth(733, 735, t); // gone in two ticks, with the grade's dark sky (its note said two; it took four)
		if (alpha <= 0 || hole >= radius) return;
		if (cover) {
			Fx.begin(FxTextures.CLOUD, Fx.Mode.COVER, 1);
			// (The deck's own colours where it plays: HeroFx#storm.)
			deckRing(p.at.x, top(p) - 0.5, p.at.z, hole, radius, 1 / 115f, t * 0.0004f, HeroFx.storm(p, false), alpha);
			deckRing(p.at.x, top(p) - 4.0, p.at.z, hole * 1.05f, radius * 0.9f, 1 / 60f, -t * 0.0006f + 0.37f, HeroFx.storm(p, true), 0.45f * alpha);
			return;
		}
		// The rim lit by the blast, fading: a bright gold edge on an orange band of torn cloud.
		float lit = (1 - smooth(540, 575, t)) * alpha;
		if (lit > 0) {
			Fx.begin(FxTextures.CLOUD, Fx.Mode.LIGHT, 1.4f);
			Fx.levelRing(p.at.x, top(p) - 4.4, p.at.z, hole * 0.95f, hole * 1.6f, 64, 6, t * 0.002f, ORANGE[0], ORANGE[1], ORANGE[2], 0.9f * lit, 0);
			// (The soft texture's middle column, the same all the way round: see renewal.)
			Fx.begin(FxTextures.SOFT, Fx.Mode.LIGHT, 1.5f);
			Fx.levelRing(p.at.x, top(p) - 4.5, p.at.z, hole * 0.95f, hole * 1.25f, 64, 0, 0.5f, GOLD_LIGHT[0], GOLD_LIGHT[1], GOLD_LIGHT[2], 0, lit);
		}
	}

	/** A cloud layer from r0 to r1 at height y, laid as HeroFx's deck (its texture flat in the world), its inner edge soft and its outer fading. */
	private static void deckRing(double x, double y, double z, float r0, float r1, float scale, float drift, float[] c, float alpha) {
		int rings = 10, sides = 48;
		for (int k = 0; k < rings; k++) {
			float a = r0 + (r1 - r0) * k / rings, b = r0 + (r1 - r0) * (k + 1) / rings;
			float aa = alpha * ringAlpha(a, r0, r1), ab = alpha * ringAlpha(b, r0, r1);
			for (int i = 0; i < sides; i++) {
				double t0 = i * Math.PI * 2 / sides, t1 = (i + 1) * Math.PI * 2 / sides;
				deckVertex(x, y, z, Math.cos(t0) * a, Math.sin(t0) * a, scale, drift, c, aa);
				deckVertex(x, y, z, Math.cos(t0) * b, Math.sin(t0) * b, scale, drift, c, ab);
				deckVertex(x, y, z, Math.cos(t1) * b, Math.sin(t1) * b, scale, drift, c, ab);
				deckVertex(x, y, z, Math.cos(t1) * a, Math.sin(t1) * a, scale, drift, c, aa);
			}
		}
	}

	private static float ringAlpha(float r, float r0, float r1) {
		return smooth(r0, r0 + Math.max(8, (r1 - r0) * 0.12f), r) * (1 - smooth(r1 * 0.72f, r1, r));
	}

	private static void deckVertex(double x, double y, double z, double dx, double dz, float scale, float drift, float[] c, float a) {
		Fx.v(x + dx, y, z + dz, (float) (dx * scale) + drift, (float) (dz * scale) + drift * 0.6f, c[0], c[1], c[2], a);
	}

	// --- Act 6: awakening ---

	/**
	 * Where the standing soul's right eye is (shot 17 looks at it: heavenly_being.json): its skin's eye row, 1.61 blocks up a standing
	 * player's 0.9375-scaled model, a pixel and a half off the middle, just before the face.
	 */
	private static Vec3 eyeAt(CinematicClient.Playing p, float t) {
		float size = GreyBox.soulScale(t);
		SkinEyes.Eyes found = HeroFx.state(p).eyes != null ? HeroFx.state(p).eyes : SkinEyes.STANDARD;
		return CinematicCamera.local(p, GreyBox.soulFeet(p, t), offset(eyeAcross(found, 1) * size, (1.64f + eyeUp(found)) * size, 0.236f * size));
	}

	/**
	 * The eye opening in close-up: shut (its lid a dark line), then from 10 ticks in the lid lifts over 5, a violet slit with violet rim light
	 * widening to the almond (its own colours, drawn over); then a violet streak flicks out from its inner corner, the iris pulses and
	 * sparks drift.
	 */
	private static void eye(CinematicClient.Playing p, float t, float lt, float life, boolean cover) {
		// Held to the cut (the shot ends with the element): faded out, the soul's own body showed blown up for its last ticks.
		float f = fade(lt, life, 2, 0);
		float open = Ease.CUBIC_OUT.between(lt, 10, 15);
		Vec3 c = eyeAt(p, t);
		double yaw = Math.toRadians(p.facing), fx = -Math.sin(yaw), fz = Math.cos(yaw);
		double x = c.x + fx * 0.004, z = c.z + fz * 0.004;
		float w = 0.17f, h = 0.085f;
		// All drawn in the light pass, after the soul's own light (its element comes first), so the face and the eye cover that light.
		if (cover) return;
		// Only for the close-up's camera: a watcher would see a gold card bigger than the head in front of the soul's face.
		f *= 1 - smooth(1.2f, 2.2f, (float) Fx.distanceTo(c.x, c.y, c.z));
		if (f <= 0.01f) return;
		// The face fills the frame: its bloom kept to a quarter, or the face washes out to cream and lifts the eye's dark outline with it.
		FxPost.bloomAtMost(Mth.lerp(f, 1, 0.25f));
		// The face round it, smooth gold to past the frame's edges (as the reference's close-up: no skin's pixels blown up this near), a
		// softer warm light at its middle. Its colours are set for that quarter bloom (each comes out about a third brighter: the face
		// orange-gold, about 235, 165, 70).
		// (Some depth, the art reviews: round 1, a flat field; round 2, "a flat lens-shaped emblem on a plain orange field ... a blurred bar
		// for a brow". Now: darker toward the frame's edges, the skin's glow round the eye, faint veins of light in the skin, a brow of fine
		// hairs on a soft dark arc with its shadow under it, the lid's crease, the lids lit violet, and hair of light falling past at the side.)
		double rx = fz, rz = -fx; // across the face (level), as facing()
		Fx.begin(FxTextures.SOFT, Fx.Mode.COVER, 1);
		facingUV(x - fx * 0.002, c.y + 0.02, z - fz * 0.002, fx, fz, 1.2f, 0.8f, 0.5f, 0.5f, 0.5f, 0.5f, FACE_EDGE, f);
		facing(x - fx * 0.0015, c.y + 0.02, z - fz * 0.0015, fx, fz, 1.0f, 0.7f, 0, 1, FACE, 0.8f * f);
		facing(x - fx * 0.0012, c.y + 0.01, z - fz * 0.0012, fx, fz, 0.6f, 0.4f, 0, 1, FACE_LIGHT, 0.45f * f);
		// Faint veins of light running through the skin, drifting slowly (the reference's golden skin).
		Fx.begin(FxTextures.FLOW, Fx.Mode.LIGHT, 1.0f);
		facingUV(x - fx * 0.0011, c.y + 0.02, z - fz * 0.0011, fx, fz, 1.0f, 0.7f, 0.1f, 1.7f, 0.3f + lt * 0.003f, 1.4f + lt * 0.003f, GOLD_LIGHT,
				0.08f * f);
		// The brow: a soft dark arc (its shadow falling toward the lid), and over it short hairs running along it, tilted up.
		Fx.begin(FxTextures.SOFT, Fx.Mode.COVER, 1);
		Fx.path();
		for (int i = 0; i <= 16; i++) {
			float s = -1.25f + 2.45f * i / 16;
			Fx.point(x + rx * s * w * 0.5 - fx * 0.0009, c.y + 0.07 + 0.02 * (1 - 0.6 * s * s), z + rz * s * w * 0.5 - fz * 0.0009,
					0.042f * (1 - 0.3f * Math.abs(s - 0.1f)), 0.5f, BROW[0], BROW[1], BROW[2], 0.32f * f);
		}
		Fx.ribbonOnPlane(fx, 0, fz);
		Fx.begin(FxTextures.STREAK, Fx.Mode.COVER, 1);
		for (int i = 0; i < 44; i++) {
			float s = -1.2f + 2.35f * GreyBox.h(p.seed, i, 120);
			float tilt = 0.2f + 0.35f * GreyBox.h(p.seed, i, 121), len = 0.014f + 0.016f * GreyBox.h(p.seed, i, 122);
			double hx = x + rx * s * w * 0.5 - fx * 0.0008, hz = z + rz * s * w * 0.5 - fz * 0.0008;
			double hy = c.y + 0.068 + 0.02 * (1 - 0.6 * s * s) + (GreyBox.h(p.seed, i, 123) - 0.5) * 0.016;
			double along = len * Mth.cos(tilt);
			Fx.streak(hx, hy, hz, hx + rx * along, hy + len * Mth.sin(tilt), hz + rz * along, 0.0045f, BROW[0], BROW[1], BROW[2],
					(0.45f + 0.35f * GreyBox.h(p.seed, i, 124)) * f);
		}
		// The lid's crease: a fine dark arc over the eye.
		Fx.begin(FxTextures.RIBBON, Fx.Mode.COVER, 1);
		Fx.path();
		for (int i = 0; i <= 14; i++) {
			float s = -1.05f + 2.0f * i / 14;
			Fx.point(x + rx * s * w * 0.5 - fx * 0.0007, c.y + h * 0.38 + h * 0.28 * (1 - s * s), z + rz * s * w * 0.5 - fz * 0.0007, 0.005f, 0.5f,
					LID[0], LID[1], LID[2], (0.3f + 0.25f * open) * f);
		}
		Fx.ribbonOnPlane(fx, 0, fz);
		// Hair of light falling past at the side, a pale flowing column (the reference's, at the frame's edge).
		double sideX = -Math.cos(yaw), sideZ = -Math.sin(yaw);
		double colX = x + sideX * 0.31 + fx * 0.02, colZ = z + sideZ * 0.31 + fz * 0.02;
		Fx.begin(FxTextures.FLOW, Fx.Mode.COVER, 1);
		facingUV(colX, c.y, colZ, fx, fz, 0.2f, 1.2f, 0, 1, -lt * 0.012f, 2 - lt * 0.012f, HAIR_LIGHT, 0.45f * f);
		Fx.begin(FxTextures.FLOW, Fx.Mode.LIGHT, 1.2f);
		facingUV(colX + fx * 0.001, c.y, colZ + fz * 0.001, fx, fz, 0.15f, 1.2f, 0.2f, 0.8f, -lt * 0.015f, 2 - lt * 0.015f, HAIR_LIGHT, 0.4f * f);
		// The eye itself, its own colours: a dark almond, the iris a deep violet-blue under the lid.
		Fx.begin(FxTextures.EYE, Fx.Mode.COVER, 1);
		if (open > 0.02f) facing(x, c.y, z, fx, fz, w, h * open, 0.5f - 0.5f * open, 0.5f + 0.5f * open, WHITE, f);
		// The lid's edge: a dark line, the slit's top as it opens; gone once the almond's own dark rim is there (a second line above it
		// read as a second brow).
		Fx.begin(FxTextures.SOFT, Fx.Mode.COVER, 1);
		facing(x + fx * 0.001, c.y + h * open * 0.42, z + fz * 0.001, fx, fz, w * 0.96f, 0.012f, 0.45f, 0.55f, LID,
				0.9f * f * (1 - smooth(0.6f, 1, open)));
		// The lids lit violet: a fine line of violet light along the upper lid's edge and a fainter one along the lower (the reference's rim
		// light; no light over the iris: added there, it washed its violet to a pale lilac-pink).
		float lit = smooth(10, 11, lt) * f;
		if (open > 0.02f && lit > 0) {
			Fx.begin(FxTextures.RIBBON, Fx.Mode.LIGHT, 1.3f);
			for (int side = 1; side >= -1; side -= 2) {
				Fx.path();
				for (int i = 0; i <= 20; i++) {
					float s = -0.95f + 1.9f * i / 20;
					float edge = Math.min(0.74f * (float) Math.pow(Math.max(0, 1 - s * s), 0.85), open);
					Fx.point(x + rx * s * w * 0.5 + fx * 0.0012, c.y + side * h * 0.5f * edge, z + rz * s * w * 0.5 + fz * 0.0012, 0.0055f, 0.5f,
							SOUL_LIGHT[0], SOUL_LIGHT[1], SOUL_LIGHT[2], (side > 0 ? 0.8f : 0.35f) * lit);
				}
				Fx.ribbonOnPlane(fx, 0, fz);
			}
		}
		// Motes of light drifting over the face (soft points, not dashes).
		Fx.begin(FxTextures.GLOW, Fx.Mode.LIGHT, 1.2f);
		for (int i = 0, n = HeroFx.count(10); i < n; i++) {
			float ph = (lt * 0.012f + GreyBox.h(p.seed, i, 125)) % 1f;
			double mx = (GreyBox.h(p.seed, i, 126) - 0.5) * 0.7, my = (GreyBox.h(p.seed, i, 127) - 0.5) * 0.36 + ph * 0.06;
			Fx.sprite(x + rx * mx + fx * 0.01, c.y + my, z + rz * mx + fz * 0.01, 0.005f + 0.004f * GreyBox.h(p.seed, i, 128), 0,
					CREAM[0], CREAM[1], CREAM[2], 0.7f * (float) Math.sin(ph * Math.PI) * f);
		}
		if (lt < 16) return;
		float after = lt - 16;
		// The streak flicking out sideways from the inner corner (toward the face's middle and on past it).
		double ox = -Math.cos(yaw), oz = -Math.sin(yaw); // the soul's right
		float reach = Ease.CUBIC_OUT.between(after, 0, 8) * 1.4f, fadeOut = 1 - smooth(8, 22, after);
		double sx = x + ox * 0.06, sz = z + oz * 0.06;
		// Pink-violet light, not the heat ramp (through it the streak ran white, as the reference's lightning never does).
		Fx.begin(FxTextures.STREAK, Fx.Mode.LIGHT, 1.3f);
		Fx.streak(sx + ox * reach, c.y + 0.01, sz + oz * reach, sx, c.y, sz, 0.03f, 0.6f, 0.3f, 1.0f, 0.9f * fadeOut * f);
		// Sparks drifting from it: soft points of lavender light.
		Fx.begin(FxTextures.GLOW, Fx.Mode.LIGHT, 1.3f);
		for (int i = 0, n = HeroFx.count(12); i < n; i++) {
			float ph = (after * 0.03f + GreyBox.h(p.seed, i, 95)) % 1f;
			double a = GreyBox.h(p.seed, i, 96) * Math.PI * 2;
			double d = 0.04 + ph * 0.35;
			Fx.sprite(x + ox * Math.cos(a) * d + fx * 0.02, c.y + Math.sin(a) * d * 0.6 + ph * 0.1, z + oz * Math.cos(a) * d + fz * 0.02, 0.007f, 0,
					LAVENDER[0], LAVENDER[1], LAVENDER[2], 0.75f * (float) Math.sin(ph * Math.PI) * f);
		}
	}

	/** The obsession's sign: runes gathering into it on the soul's chest, then the sign itself, gold cooling to the soul's violet. */
	private static void sign(CinematicClient.Playing p, float t, float lt, float life) {
		float f = fade(lt, life, 2, 4), size = GreyBox.soulScale(t);
		Vec3 feet = GreyBox.soulFeet(p, t);
		double yaw = Math.toRadians(p.facing), fx = -Math.sin(yaw), fz = Math.cos(yaw);
		Vec3 chest = CinematicCamera.local(p, feet.add(0, 1.15 * size, 0), offset(0, 0, 0.16f * size));
		// The runes gathering (the first 8 ticks): motes of gold flying in from round the body.
		float gather = Ease.CUBIC_IN.between(lt, 0, 8);
		if (gather < 1) {
			Fx.begin(FxTextures.SPARK, Fx.Mode.HEAT, 1.3f);
			for (int i = 0, n = HeroFx.count(18); i < n; i++) {
				double a = GreyBox.h(p.seed, i, 97) * Math.PI * 2, el = (GreyBox.h(p.seed, i, 98) - 0.5) * 2.2;
				double r = (0.9 * size) * (1 - gather);
				Fx.sprite(chest.x + Math.cos(a) * Math.cos(el) * r, chest.y + Math.sin(el) * r, chest.z + Math.sin(a) * Math.cos(el) * r, 0.03f, 0,
						GOLD_LIGHT[0], GOLD_LIGHT[1], GOLD_LIGHT[2], 0.8f * f);
			}
		}
		float show = Ease.BACK_OUT.apply(Mth.clamp((lt - 5) / 6f, 0, 1));
		if (show <= 0) return;
		ResourceLocation tex = switch (p.obsession) {
			case 0 -> FxTextures.SIGN_LONGEVITY;
			case 1 -> FxTextures.SIGN_FORTUNE;
			case 2 -> FxTextures.SIGN_MERIT;
			case 3 -> FxTextures.SIGN_ENLIGHTENMENT;
			default -> FxTextures.SIGN_SEAL;
		};
		float[] c = mix(GOLD_LIGHT, SOUL_LIGHT, smooth(8, 20, lt));
		Fx.begin(FxTextures.GLOW, Fx.Mode.LIGHT, 1.0f);
		Fx.sprite(chest.x, chest.y, chest.z, 0.45f * size * show, 0, c[0], c[1], c[2], 0.3f * f);
		Fx.begin(tex, Fx.Mode.HEAT, 1.35f);
		facing(chest.x + fx * 0.01, chest.y, chest.z + fz * 0.01, fx, fz, 0.62f * size * show, 0.62f * size * show, 0, 1, c, 0.85f * f);
	}

	// --- Act 7: return and renewal ---

	/** The soul sinking into the head: a soft gold-white swell over 20 ticks (gentle, never a hard flash), light running down into it. */
	private static void mergeGlow(CinematicClient.Playing p, float lt, float life) {
		float swell = (float) Math.sin(Math.PI * Mth.clamp(lt / 20f, 0, 1));
		// Its glow just before the head toward whoever looks (a sprite at the head's middle is half hidden in it: the layer keeps the
		// world's depth, the body's too).
		Vec3 inHead = p.at.add(0, 1.05, 0);
		double tx = Fx.camX - inHead.x, ty = Fx.camY - inHead.y, tz = Fx.camZ - inHead.z, tl = Math.sqrt(tx * tx + ty * ty + tz * tz);
		Vec3 head = tl < 1.0E-6 ? inHead : inHead.add(tx / tl * 0.45, ty / tl * 0.45, tz / tl * 0.45);
		// Soft gold light, not the heat ramp (through it the swell was a white ball on the face).
		Fx.begin(FxTextures.GLOW, Fx.Mode.LIGHT, 1.3f);
		Fx.sprite(head.x, head.y, head.z, 0.6f + 1.8f * swell, 0, 0.99f, 0.9f, 0.62f, 0.62f * swell);
		float run = 1 - smooth(10, 18, lt);
		if (run > 0) {
			Fx.begin(FxTextures.STREAK, Fx.Mode.LIGHT, 1.2f);
			for (int i = 0; i < 6; i++) {
				double off = (i - 2.5) * 0.09;
				double y0 = inHead.y + 2.6 - ((lt * 0.12 + i * 0.17) % 1) * 2.2;
				Fx.streak(inHead.x + off, y0 + 0.8, inHead.z, inHead.x + off, y0, inHead.z, 0.04f, GOLD_LIGHT[0], GOLD_LIGHT[1], GOLD_LIGHT[2], 0.5f * run);
			}
		}
	}

	/**
	 * A violet aura bursting outward from the body as the soul comes home: four rings racing out from the chest one after another, each a
	 * thick wavering band of violet light on a wide soft glow, standing in the camera's own plane (the reference's tunnel of crackling rings
	 * round the seated player), blue-white arcs crackling along it; a violet body under the light, so they read on a noon sky; violet light
	 * on the ground round the player and on the player. (The art reviews: round 1, one thin line and a few scratches; round 2, "two thin
	 * flat hoops on the ground", laid level, and nothing of them for the observer by day.)
	 */
	private static void auraRings(CinematicClient.Playing p, float lt, float life, boolean cover) {
		Vec3 c = p.at.add(0, 0.85, 0);
		for (int k = 0; k < 4; k++) {
			float q = Mth.clamp((lt - k * 4) / 18f, 0, 1);
			if (q <= 0 || q >= 1) continue;
			// Out to about three and a half blocks: rings seen whole round the body in shot 19's medium shot (larger, they ran past the
			// frame and under the ground and read as bolts down its sides).
			float r = 0.5f + 3.1f * Ease.CUBIC_OUT.apply(q), a = 0.85f * (1 - q) * smooth(0, 0.06f, q), wide = 0.7f * (1 - 0.45f * q);
			if (cover) {
				// Its body: a violet band under the light (on a noon sky, light alone read as white).
				Fx.begin(FxTextures.RIBBON, Fx.Mode.COVER, 1);
				auraRing(c, r, k, lt, wide * 1.3f, SOUL, 0.4f * a);
				continue;
			}
			// Violet light, not the heat ramp (through it the ring ran white): the glow, then the band.
			Fx.begin(FxTextures.RIBBON, Fx.Mode.LIGHT, 1.2f);
			auraRing(c, r, k, lt, wide * 2.4f, SOUL, 0.35f * a);
			Fx.begin(FxTextures.RIBBON, Fx.Mode.LIGHT, 1.6f);
			auraRing(c, r, k, lt, wide, SOUL_LIGHT, a);
			// Arcs crackling along it: jagged runs in its plane, each a few ticks, at new places as they flicker.
			int beat = (int) (lt * 0.8f);
			Fx.begin(FxTextures.STREAK, Fx.Mode.LIGHT, 1.5f);
			for (int i = 0, n = HeroFx.count(28); i < n; i++) {
				double ang = GreyBox.h(p.seed, beat * 31 + i + k * 97, 99) * Math.PI * 2;
				double px = ringX(c, ang, r), py = ringY(c, ang, r), pz = ringZ(c, ang, r);
				for (int j = 0; j < 4; j++) {
					ang += (GreyBox.h(p.seed, beat * 7 + i * 3 + j, 100) - 0.3) * 0.22;
					double nr = r + (GreyBox.h(p.seed, beat * 5 + i * 3 + j, 101) - 0.5) * 0.6;
					double nx = ringX(c, ang, nr), ny = ringY(c, ang, nr), nz = ringZ(c, ang, nr);
					Fx.streak(px, py, pz, nx, ny, nz, 0.06f, ELECTRIC[0], ELECTRIC[1], ELECTRIC[2], 0.85f * a);
					px = nx;
					py = ny;
					pz = nz;
				}
			}
		}
		if (cover) return;
		// Violet light on the ground round the player, spreading with the rings, and on the player.
		float glow = smooth(0, 3, lt) * (1 - smooth(18, 30, lt));
		if (glow <= 0) return;
		Fx.begin(FxTextures.SOFT, Fx.Mode.LIGHT, 1.0f);
		Fx.flat(p.at.x, ground(p) + 0.08, p.at.z, 3 + 5 * Ease.CUBIC_OUT.between(lt, 0, 20), 0, SOUL_LIGHT[0], SOUL_LIGHT[1], SOUL_LIGHT[2],
				0.45f * glow);
		Fx.begin(FxTextures.GLOW, Fx.Mode.LIGHT, 1.0f);
		Fx.sprite(c.x, c.y, c.z, 1.4f, 0, LAVENDER[0], LAVENDER[1], LAVENDER[2], 0.3f * glow);
	}

	/** One aura ring round {@code c} in the camera's plane (its left and up), its radius waving along it and in time, as the reference's. */
	private static void auraRing(Vec3 c, float r, int k, float lt, float width, float[] col, float a) {
		if (a <= 0) return;
		Fx.path();
		for (int i = 0; i <= 72; i++) {
			double ang = i * Math.PI * 2 / 72;
			// (Smooth waves, not jagged: with a fine third wave they read as lightning.)
			double rr = r * (1 + 0.06 * Math.sin(5 * ang + lt * 0.7 + k * 1.3) + 0.03 * Math.sin(11 * ang - lt * 1.3 + k));
			Fx.point(ringX(c, ang, rr), ringY(c, ang, rr), ringZ(c, ang, rr), width, i / 8f + lt * 0.05f, col[0], col[1], col[2], a);
		}
		Fx.ribbonOnPlane(Fx.lookX, Fx.lookY, Fx.lookZ);
	}

	// A point at angle a, radius r, round c in the camera's plane.
	private static double ringX(Vec3 c, double a, double r) {
		return c.x + (Fx.leftX * Math.cos(a) + Fx.upX * Math.sin(a)) * r;
	}

	private static double ringY(Vec3 c, double a, double r) {
		return c.y + (Fx.leftY * Math.cos(a) + Fx.upY * Math.sin(a)) * r;
	}

	private static double ringZ(Vec3 c, double a, double r) {
		return c.z + (Fx.leftZ * Math.cos(a) + Fx.upZ * Math.sin(a)) * r;
	}

	/**
	 * The violet pillar: a pink-white sphere glowing at the top first, then (from 3 ticks in) a violet-white column from the player into the
	 * sky, the ground at its foot and the player lit violet, sparks drifting down it; thinning and fading from 15 ticks in.
	 */
	private static void violetPillar(CinematicClient.Playing p, HeroFx.State st, float lt, float life, boolean cover) {
		float s = scale(p), f = fade(lt, life, 0, 8);
		Vec3 c = core(p);
		float on = Ease.EXPO_OUT.between(lt, 3, 8), thin = 1 - 0.7f * smooth(15, 25, lt);
		// From the crown of the head (in shot 20b's low shot at its foot, a column from the ground swallowed the player it lights).
		double y0 = p.at.y + 1.6, y1 = top(p) - 2 * s;
		float far = (float) Math.max(1, Math.sqrt(Fx.distanceTo(p.at.x, (y0 + y1) / 2, p.at.z) / 25));
		// (A little thicker, its sphere larger, its light on the land wider: B2b's art review, round 2, "thin, its sphere is barely a point",
		// and no frame showed it lighting the player.)
		if (cover) {
			// Its body's violet, covering a little of the sky behind it: light alone, added to a noon sky, read as a white column.
			if (on <= 0) return;
			// (Narrow where it leaves the head, widening as it rises: wide at its foot, it ended in a hard flat rim over the player.)
			Fx.begin(FxTextures.FLOW, Fx.Mode.COVER, 1);
			Fx.tube(p.at.x, p.at.z, y0, y1, 0.5f * on * thin * far, 2.0f * on * thin * far, 14, 3, -lt * 0.08f, (float) (y1 - y0) / 18 - lt * 0.08f,
					0.42f, 0.26f, 0.74f, 0.45f * f, 1.2f, 0.6f);
			return;
		}
		float sphere = smooth(0, 3, lt) * (1 - smooth(6, 12, lt));
		if (sphere > 0) {
			Fx.begin(FxTextures.GLOW, Fx.Mode.HEAT, 1.4f);
			Fx.sprite(c.x, c.y, c.z, 6f * s * sphere, 0, 0.98f, 0.86f, 0.95f, 0.8f * sphere);
		}
		if (on <= 0) return;
		Fx.begin(FxTextures.FLOW, Fx.Mode.HEAT, 1.25f);
		Fx.tube(p.at.x, p.at.z, y0, y1, 0.5f * on * thin * far, 2.0f * on * thin * far, 14, 3, -lt * 0.08f, (float) (y1 - y0) / 18 - lt * 0.08f,
				0.72f, 0.52f, 1.0f, 0.5f * f, 1.6f, 0.6f);
		Fx.tube(p.at.x, p.at.z, y0, y1, 0.2f * on * thin * far, 0.6f * on * thin * far, 10, 2, -lt * 0.12f, (float) (y1 - y0) / 12 - lt * 0.12f,
				0.98f, 0.95f, 1.0f, 0.55f * f, 1.2f, 0.5f);
		// A soft glow at the crown, where it leaves the head.
		Fx.begin(FxTextures.GLOW, Fx.Mode.HEAT, 1.3f);
		Fx.sprite(p.at.x, y0, p.at.z, 0.9f * on * thin, 0, LAVENDER[0], LAVENDER[1], LAVENDER[2], 0.6f * on * f);
		double foot = st.ground.at(p.at.x, p.at.z);
		Fx.begin(FxTextures.SOFT, Fx.Mode.LIGHT, 1.0f);
		Fx.flat(p.at.x, foot + 0.06, p.at.z, 20, 0, SOUL[0], SOUL[1], SOUL[2], 0.25f * on * f);
		Fx.begin(FxTextures.GLOW, Fx.Mode.LIGHT, 1.1f);
		Fx.flat(p.at.x, foot + 0.07, p.at.z, 9f, 0, SOUL_LIGHT[0], SOUL_LIGHT[1], SOUL_LIGHT[2], 0.55f * on * f);
		Fx.sprite(p.at.x, p.at.y + 0.8, p.at.z, 2.4f, 0, LAVENDER[0], LAVENDER[1], LAVENDER[2], 0.4f * on * f);
		Fx.begin(FxTextures.SPARK, Fx.Mode.LIGHT, 1.3f);
		for (int i = 0, n = HeroFx.count(30); i < n; i++) {
			float ph = (lt * 0.02f + GreyBox.h(p.seed, i, 103)) % 1f;
			double a = GreyBox.h(p.seed, i, 104) * Math.PI * 2, rr = 1.5 + 3 * GreyBox.h(p.seed, i, 105);
			Fx.sprite(p.at.x + Math.cos(a) * rr, Mth.lerp(ph, y1, y0 + 1), p.at.z + Math.sin(a) * rr, 0.06f * far, 0,
					LAVENDER[0], LAVENDER[1], LAVENDER[2], 0.7f * (float) Math.sin(ph * Math.PI) * on * f);
		}
	}

	/**
	 * The nebula where the vortex was: a dark violet body (cover) under swirls of violet, pink and blue light turning at their own speeds,
	 * blooming in 10 ticks and fading to dark over the last 20.
	 */
	private static void nebula(CinematicClient.Playing p, float lt, float life, boolean cover) {
		if (!p.probe.openSky()) return;
		float s = scale(p), f = fade(lt, life, 10, 20);
		if (f <= 0) return;
		double x = p.at.x, z = p.at.z, y = top(p);
		if (cover) {
			Fx.begin(FxTextures.SWIRL, Fx.Mode.COVER, 1);
			Fx.flat(x, y - 1, z, 50 * s, lt * 0.002f, 0.10f, 0.07f, 0.16f, 0.55f * f);
			return;
		}
		// Saturated violet, pink and blue, turning at their own speeds, each held well under white where they cross (the art review, round 1:
		// a pale pink-white mass, no blue, no sparks).
		Fx.begin(FxTextures.SWIRL, Fx.Mode.LIGHT, 1.3f);
		for (int k = 0; k < 3; k++) {
			float[] c = NEBULA[k];
			// (0.34 each: at 0.42, where all three crossed, they bloomed to near white, round 2's art review.)
			Fx.flat(x, y - (1.5 + k * 1.5) * s, z, (42 - k * 10) * s, lt * (0.003f + k * 0.002f) * (k % 2 == 0 ? 1 : -1) + k * 2.1f, c[0], c[1], c[2], 0.34f * f);
		}
		// A wide, slow pink haze under them (the swirl's own round mask: a repeating cloud texture on a square showed its square's edge).
		Fx.flat(x, y - 2.2 * s, z, 52 * s, lt * 0.0012f + 4.0f, NEB_PINK[0], NEB_PINK[1], NEB_PINK[2], 0.12f * f);
		// Sparks twinkling in it, drifting down.
		Fx.begin(FxTextures.SPARK, Fx.Mode.LIGHT, 1.4f);
		for (int i = 0, n = HeroFx.count(48); i < n; i++) {
			double a = GreyBox.h(p.seed, i, 113) * Math.PI * 2, d = Math.sqrt(GreyBox.h(p.seed, i, 114)) * 40 * s;
			float twinkle = 0.5f + 0.5f * Mth.sin(lt * (0.3f + 0.4f * GreyBox.h(p.seed, i, 115)) + i);
			double sy = y - (2 + 4 * GreyBox.h(p.seed, i, 116)) * s - lt * 0.04 * s;
			Fx.sprite(x + Math.cos(a) * d, sy, z + Math.sin(a) * d, 0.35f * s, 0, LAVENDER[0], LAVENDER[1], LAVENDER[2], 0.8f * twinkle * f);
		}
	}

	/**
	 * Renewal: a glowing ring racing out across the land to the horizon (the cloud ring recedes and the colour floods back with it: the
	 * grade), petals and leaves lifting behind it.
	 */
	private static void renewal(CinematicClient.Playing p, HeroFx.State st, float lt, float life, boolean cover) {
		float u = Mth.clamp(lt / life, 0, 1), f = fade(lt, life, 2, 3);
		// Across the field in sight of the aerial shot through most of it (under 50 blocks out until past its middle), then a dash to the
		// horizon in its last third.
		float r = 3 + 45 * Ease.SMOOTH.apply(u) + 185 * (float) Math.pow(u, 5);
		if (cover) {
			// Petals and leaves lifting just behind the ring (those near enough to be seen).
			Fx.begin(FxTextures.PETAL, Fx.Mode.COVER, 1);
			for (int i = 0, n = HeroFx.count(70); i < n; i++) {
				double a = GreyBox.h(p.seed, i, 106) * Math.PI * 2;
				float behind = 2 + 14 * GreyBox.h(p.seed, i, 107);
				float d = r - behind;
				if (d < 2 || d > 70) continue;
				double px = p.at.x + Math.cos(a) * d, pz = p.at.z + Math.sin(a) * d;
				float rise = Mth.clamp(behind / 16f, 0, 1);
				double py = land(st.ground, p, px, pz) + 0.3 + rise * 3.5;
				float[] c = GreyBox.h(p.seed, i, 108) < 0.55f ? LEAF : PETAL_PINK;
				// Drawn larger the further the camera stands (a petal 0.16 blocks across was a pixel or two from the aerial shot 60 blocks
				// off): about 6 pixels wide from anywhere past 12 blocks.
				float far = (float) Math.max(1, Fx.distanceTo(px, py, pz) / 12);
				Fx.sprite(px, py, pz, 0.16f * far, lt * 0.2f + i, c[0], c[1], c[2], 0.85f * f * (1 - rise * 0.5f));
			}
			return;
		}
		// The ring a band of flame on the land with a low wall of it standing at its edge (the reference's ring of fire; flat alone, from the
		// aerial shot 40 blocks up it read as faint patches where the land rose), and warm light spilling behind it.
		f *= passing(p, r);
		Fx.begin(FxTextures.FLAME_BAND, Fx.Mode.HEAT, 1.5f);
		landRing(st.ground, p, Math.max(0, r - 9), r, 96, 18, -lt * 0.03f, 0.2f, RENEW_FLAME, 0.2f * f, 1.0f * f);
		landWall(st.ground, p, r, 3.6f, 96, 18, lt * 0.04f, RENEW_FLAME, 0.8f * f, 0);
		// The land just passed glowing warm behind it: a bright band close behind the ring (a thin one, seen from the aerial shot, was a
		// sliver under the dark sky; a broad one spread thin and dull as the ring grew), and a faint wide afterglow.
		// (The soft texture is a round glow: its middle column only, the same all the way round, soft across. Laid once round the ring, its
		// u from 0 to 1, it lit one side of the ring and left the other dark: B2b round 2's second final set.)
		Fx.begin(FxTextures.SOFT, Fx.Mode.LIGHT, 1.4f);
		landRing(st.ground, p, Math.max(0, r - 14), r, 64, 0, 0.5f, 0.1f, GOLD, 0.15f * f, 0.9f * f);
		landRing(st.ground, p, Math.max(0, r - 34), Math.max(0, r - 14), 64, 0, 0.5f, 0.09f, GOLD, 0, 0.15f * f);
		// Its leading edge a bright line of pale gold, so its brightest light is a clear gold, not soft light spread over dark grass (the
		// same set: from the aerial shot the ring's hottest 2% read a dull gold, at the palette's limit).
		landRing(st.ground, p, Math.max(0, r - 2.5f), r, 64, 0, 0.5f, 0.12f, GOLD_LIGHT, 0.5f * f, 0.85f * f);
	}

	/**
	 * The hero shot: a golden aura flowing round the seated player, rising like flame, a soft light at the chest, sparks lifting.
	 * (Gold, bright as the pillar's light and not see-through: the user, 2026-11-22, "the strands are gold instead of purple. and bright
	 * like the pillar light not see through". It was violet light alone, at half strength. Now each strand is a covering body of deep amber
	 * under its light, as the violet pillar's is (light alone, added to a noon sky, reads white and lets the sky through), then gold flame
	 * through the heat ramp round a thin cream core: the pillar's own recipe, its body kept gold and only its core white.)
	 */
	private static void aura(CinematicClient.Playing p, float lt, float life, boolean cover) {
		float f = fade(lt, life, 8, 10);
		if (cover) {
			Fx.begin(FxTextures.RIBBON, Fx.Mode.COVER, 1);
			for (int i = 0; i < 10; i++) auraStrand(p, lt, i, 1.0f, AMBER_BODY, 0.82f * f, 0.4f);
			return;
		}
		// Gold flame along each strand (the heat ramp keeps its body gold), then its narrow white-hot core.
		Fx.begin(FxTextures.FLOW, Fx.Mode.HEAT, 1.25f);
		for (int i = 0; i < 10; i++) auraStrand(p, lt, i, 1.0f, GOLD, 0.62f * f, 0.5f);
		Fx.begin(FxTextures.RIBBON, Fx.Mode.HEAT, 1.9f);
		for (int i = 0; i < 10; i++) auraStrand(p, lt, i, 0.3f, CREAM, 0.5f * f, 0.65f);
		Fx.begin(FxTextures.GLOW, Fx.Mode.LIGHT, 1.0f);
		Fx.sprite(p.at.x, p.at.y + 0.75, p.at.z, 1.3f, 0, GOLD_LIGHT[0], GOLD_LIGHT[1], GOLD_LIGHT[2], 0.22f * f);
		Fx.begin(FxTextures.SPARK, Fx.Mode.LIGHT, 1.2f);
		for (int i = 0, n = HeroFx.count(16); i < n; i++) {
			float ph = (lt * 0.025f + GreyBox.h(p.seed, i, 112)) % 1f;
			double a = GreyBox.h(p.seed, i, 113) * Math.PI * 2, rr = 0.4 + 0.6 * GreyBox.h(p.seed, i, 114);
			Fx.sprite(p.at.x + Math.cos(a) * rr, p.at.y + 0.2 + ph * 2.2, p.at.z + Math.sin(a) * rr, 0.04f, 0,
					GOLD_LIGHT[0], GOLD_LIGHT[1], GOLD_LIGHT[2], 0.6f * (float) Math.sin(ph * Math.PI) * f);
		}
	}

	/**
	 * One of the aura's ten strands as a ribbon: rising from round the seated player and leaning in as it climbs, swaying; its width
	 * scaled by {@code width}, its alpha falling by {@code fall} toward its tip. The same strand for its covering body, its light and its
	 * core, so the three layers lie exactly on one another.
	 */
	private static void auraStrand(CinematicClient.Playing p, float lt, int i, float width, float[] c, float alpha, float fall) {
		double a = i * Math.PI * 2 / 10 + GreyBox.h(p.seed, i, 109) * 0.4;
		double rr = 0.55 + 0.15 * GreyBox.h(p.seed, i, 110);
		float height = 1.5f + 0.8f * GreyBox.h(p.seed, i, 111);
		Fx.path();
		for (int k = 0; k <= 8; k++) {
			float q = k / 8f;
			double sway = Mth.sin(lt * 0.15f + i * 1.3f + q * 4) * 0.12 * q;
			double x = p.at.x + Math.cos(a + sway) * rr * (1 - 0.35 * q), z = p.at.z + Math.sin(a + sway) * rr * (1 - 0.35 * q);
			Fx.point(x, p.at.y + 0.05 + q * height, z, Mth.lerp(q, 0.22f, 0.04f) * width, q * 2 - lt * 0.06f, c[0], c[1], c[2],
					alpha * (1 - q * fall));
		}
		Fx.ribbon();
	}
}
