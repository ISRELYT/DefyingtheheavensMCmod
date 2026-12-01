package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.AstralPlanets;
import com.example.defyingtheheavens.DefyingTheHeavens;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Space's sky (ModDimensions#ASTRAL_VOID): everything there is to see in the Astral Realm, from where the eye truly is.
 * <ul>
 *   <li>behind it all, the nebulae and the galactic band (PlanetPainter#nebula), and a field of stars too far to reach,
 *   crowding along the band, white, blue, gold and red: steady in space (no air to twinkle through), twinkling from a planet's land;</li>
 *   <li>every star system's sun (AstralPlanets.Star): a point of its colour, brighter the nearer and larger; near enough, its face
 *   and corona;</li>
 *   <li>every planet: a lit dot far off, its painted face, air and rings once it shows (PlanetDraw), nearest drawn last.</li>
 * </ul>
 * From a planet's land (AstralSurfaceSky) the same is drawn turned to that planet's sky.
 */
final class AstralSky implements DimensionRenderingRegistry.SkyRenderer {
	private static final int FIELD = 6500;
	private static long fieldSeed = Long.MIN_VALUE;
	private static float[] field;

	@Override
	public void render(WorldRenderContext context) {
		if (context.world() == null || context.camera() == null) return;
		AstralPlanets planets = AstralPlanets.get();
		try {
			PlanetTextures.frame();
			Matrix4f pose = context.matrixStack().last().pose();
			Vec3 eye = context.camera().getPosition();
			float time = context.world().getGameTime() + context.tickDelta();
			RenderSystem.depthMask(false);
			RenderSystem.disableDepthTest();
			RenderSystem.enableBlend();
			if (planets != null) {
				backdrop(pose, planets.seed(), time, 1f, true);
				universe(pose, planets, eye, pixelsPerRadian(), 1f, 1f, planets.nearestStar(eye).index(), null, Double.MAX_VALUE, time);
			}
		} catch (Exception e) {
			DefyingTheHeavens.LOGGER.error("Astral sky rendering failed", e);
		} finally {
			restore();
		}
	}

	/** Back to how the level's own drawing expects things; the depth the sky used is cleared for the world. */
	static void restore() {
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableBlend();
		RenderSystem.enableCull();
		RenderSystem.enableDepthTest();
		RenderSystem.depthFunc(515);
		RenderSystem.depthMask(true);
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.clear(256, Minecraft.ON_OSX);
	}

	/** Screen pixels to a radian of view, near the middle. */
	static double pixelsPerRadian() {
		Minecraft mc = Minecraft.getInstance();
		double fov = Math.toRadians(mc.options.fov().get());
		return mc.getWindow().getHeight() / (2 * Math.tan(fov / 2));
	}

	/** Bodies are drawn within this much (radians) past the screen's corners: the view's widening with speed, and a turn mid-frame. */
	private static final double VIEW_MARGIN = Math.toRadians(20);

	/** The half-angle from the view's middle within which bodies are drawn ({@link #inView}): the screen's half-diagonal, and {@link #VIEW_MARGIN}. */
	static double viewCone(double ppr) {
		Minecraft mc = Minecraft.getInstance();
		return Math.atan(Math.hypot(mc.getWindow().getWidth(), mc.getWindow().getHeight()) / 2 / Math.max(1, ppr)) + VIEW_MARGIN;
	}

	/**
	 * Whether {@code offset} (from the eye, in space's own coordinates, turned to the view by {@code pose}) lies within {@code cone} of the
	 * view's middle, give or take {@code reach} (its own angular size and what it wears round it). Since space became a ball round home
	 * (2026-11-24), twice the planets and four times the stars' small faces lie within drawing size from home, and each was drawn every
	 * frame wherever it lay, behind the eye too: the sky at home overran the frame-time budget (the brief's §6.4) by up to 0.35 ms.
	 */
	static boolean inView(Matrix4f pose, Vec3 offset, double reach, double cone) {
		org.joml.Vector3f v = pose.transformDirection(new org.joml.Vector3f((float) offset.x, (float) offset.y, (float) offset.z));
		double length = v.length();
		if (length < 1.0e-6) return true;
		return Math.acos(Mth.clamp(-v.z / length, -1, 1)) <= cone + reach;
	}

	/**
	 * In space, the nebulae at this share of their painted strength (the Astral brief's Part B: "about 35% of now" to start; at 35% they
	 * couldn't be seen at a frame's size, their lanes lost: Checkpoint B, round 1's visual review).
	 */
	private static final float SPACE_NEBULA = 0.5f;
	/** In space, only the field's brightest this many stars (of {@link #FIELD}), none brighter than {@link #BACKDROP_MAX}. */
	private static final int SPACE_FIELD = 2000;
	/**
	 * The brightest a field star may be in space, well under the dimmest real star's point (StarDraw#point's floor, {@link #pointFloor}).
	 * The nebula's own painted specks aren't held to it: the checker reads the backdrop's brightest points at some 0.25 to 0.32 (Checkpoint
	 * B, round 3), about half the dimmest real star's, so nothing painted passes for a star one could fly to.
	 */
	static final float BACKDROP_MAX = 0.15f;
	private static long orderSeed = Long.MIN_VALUE;
	private static int[] order;

	/**
	 * The nebulae and the far stars, {@code alpha} of their full brightness. In {@code space} the calm sky of the brief's Part B: the
	 * nebulae at {@link #SPACE_NEBULA}, only the field's brightest {@link #SPACE_FIELD} stars, most a pixel or less (the sub-pixel ones
	 * fading rather than drawn larger), none brighter than {@link #BACKDROP_MAX}, steady (no air to twinkle through). From a planet's land at
	 * night, the rich sky: the whole field, twinkling.
	 */
	static void backdrop(Matrix4f pose, long seed, float time, float alpha, boolean space) {
		if (alpha <= 0.01f) return;
		ResourceLocation nebula = PlanetTextures.nebula(seed);
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		RenderSystem.disableCull();
		if (nebula != null) {
			float nebulaAlpha = alpha * (space ? SPACE_NEBULA : 1f) * PlanetTextures.nebulaFade();
			RenderSystem.defaultBlendFunc();
			RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
			RenderSystem.setShaderTexture(0, nebula);
			buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
			int lon = 64, lat = 32;
			for (int j = 0; j < lat; j++) {
				for (int i = 0; i < lon; i++) {
					skyVertex(buffer, pose, i, j, lon, lat, nebulaAlpha);
					skyVertex(buffer, pose, i, j + 1, lon, lat, nebulaAlpha);
					skyVertex(buffer, pose, i + 1, j + 1, lon, lat, nebulaAlpha);
					skyVertex(buffer, pose, i + 1, j, lon, lat, nebulaAlpha);
				}
			}
			BufferUploader.drawWithShader(buffer.end());
		}
		float[] stars = field(seed);
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
		RenderSystem.setShaderTexture(0, PlanetTextures.glow());
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		if (space) {
			int[] brightest = fieldOrder(seed, stars);
			double ppr = pixelsPerRadian();
			for (int n = 0; n < SPACE_FIELD; n++) {
				int o = brightest[n] * 8;
				double t = (stars[o + 3] - 0.16) / 0.75; // 0 the faintest of the field, 1 the brightest (a rare few past it)
				double px = 0.45 + 0.9 * Math.pow(Mth.clamp(t, 0, 2.2), 1.3);
				double drawn = Math.max(1.2, px);
				float fade = (float) Math.min(1, (px / drawn) * (px / drawn));
				float top = Math.max(stars[o + 4], Math.max(stars[o + 5], stars[o + 6]));
				float k = BACKDROP_MAX * (0.35f + 0.65f * (float) Math.min(1, t)) * fade * alpha / Math.max(top, 1e-3f);
				PlanetDraw.texturedQuad(buffer, pose, new Vec3(stars[o], stars[o + 1], stars[o + 2]).scale(95), drawn / ppr * 95, stars[o + 4] * k,
						stars[o + 5] * k, stars[o + 6] * k, 1);
			}
		} else {
			for (int i = 0; i < FIELD; i++) {
				int o = i * 8;
				float twinkle = 0.82f + 0.18f * Mth.sin(time * 0.05f + stars[o + 7]);
				float k = twinkle * alpha;
				if (horizonFill != null) k *= fill(stars[o], stars[o + 1], stars[o + 2]);
				PlanetDraw.texturedQuad(buffer, pose, new Vec3(stars[o], stars[o + 1], stars[o + 2]).scale(95), stars[o + 3], stars[o + 4] * k,
						stars[o + 5] * k, stars[o + 6] * k, 1);
			}
		}
		BufferUploader.drawWithShader(buffer.end());
		RenderSystem.defaultBlendFunc();
		RenderSystem.enableCull();
	}

	/** The rich sky (the Great Void's and the small worlds' own, as they always were). */
	static void backdrop(Matrix4f pose, long seed, float time, float alpha) {
		backdrop(pose, seed, time, alpha, false);
	}

	/** The field's stars, brightest (largest) first. */
	private static int[] fieldOrder(long seed, float[] stars) {
		if (order != null && orderSeed == seed) return order;
		Integer[] idx = new Integer[FIELD];
		for (int i = 0; i < FIELD; i++) idx[i] = i;
		java.util.Arrays.sort(idx, (a, b) -> Float.compare(stars[b * 8 + 3], stars[a * 8 + 3]));
		int[] out = new int[FIELD];
		for (int i = 0; i < FIELD; i++) out[i] = idx[i];
		order = out;
		orderSeed = seed;
		return out;
	}

	private static void skyVertex(BufferBuilder buffer, Matrix4f pose, int i, int j, int lon, int lat, float alpha) {
		double a = (i / (double) lon * 2 - 1) * Math.PI, b = (j / (double) lat - 0.5) * Math.PI;
		float x = (float) (Math.cos(b) * Math.cos(a) * 100), y = (float) (Math.sin(b) * 100), z = (float) (Math.cos(b) * Math.sin(a) * 100);
		if (horizonFill != null) alpha *= fill(x / 100.0, y / 100.0, z / 100.0);
		buffer.vertex(pose, x, y, z).uv(i / (float) lon, 1 - j / (float) lat).color(1f, 1f, 1f, alpha).endVertex();
	}

	/**
	 * Under a shader pack, drawn into the sky layer over its finished frame (CorpseSky#packBodies): the world's up in the frame the universe
	 * is drawn in. Set, the backdrop and the stars are drawn with only the share of their light the pack's own sky pass leaves out toward the
	 * horizon ({@link #packFill}); null, whole.
	 */
	static Vec3 horizonFill;

	/**
	 * By day from a corpse realm's land (CorpseSky#sky), with {@link #horizonFill} set: the backdrop under the horizon alone, in the body's
	 * own shadow, whole from some 10 degrees down, none from 3 up (round 6's visual review of Part F: from the hand's edge by day, a plain
	 * blue sky over a plain, no drop to be felt).
	 */
	static boolean dayFill;

	/**
	 * With {@link #dayFill}: which ways round the land has ended within sight ({@code dayOpen}, ways evenly round from the land's east toward
	 * its south: 1 ended, 0 on), and the land's east and south in the frame the universe is drawn in. The backdrop shows only those ways
	 * (round 7's takes: laid all round, past the drawn land inland the land seemed to float on night by day). Null: all ways.
	 */
	static float[] dayOpen;
	static Vec3 dayEast, daySouth;

	/** The share of the backdrop's light shown toward the way (x, y, z) of the frame it's drawn in (a unit): #packFill's, and #dayOpen's. */
	private static float fill(double x, double y, double z) {
		float k = packFill(x * horizonFill.x + y * horizonFill.y + z * horizonFill.z);
		if (!dayFill || dayOpen == null || k <= 0) return k;
		double angle = Math.atan2(x * daySouth.x + y * daySouth.y + z * daySouth.z, x * dayEast.x + y * dayEast.y + z * dayEast.z);
		double at = Mth.positiveModulo(angle / (Math.PI * 2), 1.0) * dayOpen.length;
		int i = (int) at;
		return k * (float) Mth.lerp(at - i, dayOpen[i % dayOpen.length], dayOpen[(i + 1) % dayOpen.length]);
	}

	/**
	 * From a corpse realm's land (CorpseSky#sky): its own system's planets lost in its sun's glare as they near it, none on its face, whole
	 * some two and a half of its radii off, neither crossing its face black nor dimming its glare (round 6's visual review of Part F: two
	 * planets crossing it side by side made the sun a cartoon face). The planets' own skies keep their eclipses.
	 */
	static boolean lostInGlare;

	/**
	 * The share of a sky texture's light that Complementary Reimagined's own sky pass (its gbuffers_skytextured: a custom sky's light times
	 * smoothstep1(sqrt1(up)), sqrt1(x) = x (2 - x)) leaves out at {@code up} (the view's height, -1 to 1): all of it under the horizon, none
	 * high up. Part F's round 3 visual review: under the user's pack the night's edge, looking out level, showed no stars at all.
	 */
	static float packFill(double up) {
		if (dayFill) return (float) (1 - StarDraw.smooth(-0.17, 0.05, up));
		if (up <= 0) return 1;
		double s = Math.min(1, up) * (2 - Math.min(1, up));
		return (float) (1 - s * s * (3 - 2 * s));
	}

	/** The far star field for {@code seed}: per star its direction, size, colour and twinkle phase (8 floats). */
	private static float[] field(long seed) {
		if (field != null && fieldSeed == seed) return field;
		RandomSource r = RandomSource.create(seed ^ 0x57A4F1E1DL);
		Vec3 pole = PlanetPainter.galacticPole(seed);
		Vec3 a = pole.cross(new Vec3(1, 0, 0)).normalize(), b = pole.cross(a).normalize();
		float[] out = new float[FIELD * 8];
		for (int i = 0; i < FIELD; i++) {
			Vec3 dir;
			if (r.nextFloat() < 0.45f) {
				// Crowding the galaxy's band.
				double t = r.nextDouble() * Math.PI * 2;
				dir = a.scale(Math.cos(t)).add(b.scale(Math.sin(t))).add(pole.scale(r.nextGaussian() * 0.12)).normalize();
			} else {
				double z = r.nextDouble() * 2 - 1, t = r.nextDouble() * Math.PI * 2, s = Math.sqrt(1 - z * z);
				dir = new Vec3(s * Math.cos(t), z, s * Math.sin(t));
			}
			double bright = Math.pow(r.nextDouble(), 3.2);
			float size = (float) (0.16 + bright * 0.75 + (r.nextFloat() < 0.012f ? 0.9 : 0));
			float k = (float) (0.35 + 0.65 * Math.min(1, bright * 2 + 0.2));
			float[] colour = temperature(r.nextFloat());
			int o = i * 8;
			out[o] = (float) dir.x;
			out[o + 1] = (float) dir.y;
			out[o + 2] = (float) dir.z;
			out[o + 3] = size;
			out[o + 4] = colour[0] * k;
			out[o + 5] = colour[1] * k;
			out[o + 6] = colour[2] * k;
			out[o + 7] = r.nextFloat() * 100;
		}
		field = out;
		fieldSeed = seed;
		return out;
	}

	/** A star's colour by its heat: most white or gold, some blue-white, orange or red. */
	private static float[] temperature(float t) {
		if (t < 0.12f) return new float[] {0.68f, 0.78f, 1f};
		if (t < 0.5f) return new float[] {1f, 0.98f, 0.95f};
		if (t < 0.76f) return new float[] {1f, 0.92f, 0.74f};
		if (t < 0.92f) return new float[] {1f, 0.78f, 0.55f};
		return new float[] {1f, 0.6f, 0.48f};
	}

	private record Near(double distance, Runnable draw, Vec3 star, double angular, double raw) {
		/** A planet among the near bodies (no star's way). */
		Near(double distance, Runnable draw) {
			this(distance, draw, null, 0, 0);
		}
	}

	/**
	 * Whether a star the way {@code dir} (from the eye), {@code angular} its half-angle, {@code raw} away, lies wholly behind one of
	 * {@code discs} ({x, y, z, half-angle, distance}: the planets a shader pack's layer covers by the full night, nearer than it).
	 */
	private static boolean behindDiscs(List<double[]> discs, Vec3 dir, double angular, double raw) {
		if (discs.isEmpty()) return false;
		double length = dir.length();
		if (length < 1.0e-9) return false;
		for (double[] p : discs) {
			if (p[4] >= raw) continue;
			double cos = (dir.x * p[0] + dir.y * p[1] + dir.z * p[2]) / length;
			if (Math.acos(Mth.clamp(cos, -1, 1)) + angular <= p[3]) return true;
		}
		return false;
	}

	/** Dev (the capture harness): the real stars left out behind planets in a shader pack's own pass, the last frame. */
	static volatile int devLeftOut;
	/** The corpse realm whose land the eye stands on, left out of the universe drawn from it (CorpseSky), or -1. */
	static int skipCorpse = -1;
	/**
	 * The star drawn at its true size whatever ownSystem finds (CorpseSky: the corpse's own, its sun), or -1. A corpse hangs past its system's
	 * last planet, where by nearness against each system's reach a neighbour's star could be taken for its own and drawn at its true size: a
	 * blazing disc in its night sky, larger than its own sun by day (round 2's visual review of Part F).
	 */
	static int ownStarOverride = -1;

	/**
	 * A star drawn as its point this frame: its core's share ({@code alpha}), its halo's ({@code halo}: on through the crossfade into the face
	 * and fading as the face grows to {@link #HALO_UNTIL}), its true distance (the nearest few get spikes) and how near it is (larger points).
	 */
	private record Point(AstralPlanets.Star star, Vec3 offset, double diameter, float alpha, float halo, float floor, double distance, float near) {}

	/**
	 * A star's point keeps its halo round its face until the face is this many px across, fading from StarDraw#FACE_FULL: the halo, the
	 * corona's size by then, hands the light round the face over to the corona (brightened while the face is that small,
	 * StarDraw#coronaGain). Kept to 24 px, the size from which the corona's proportion is held: lingering to 40, it lifted the corona's
	 * reading there (the fixes' first captures).
	 */
	static final double HALO_UNTIL = 24;

	/**
	 * A star showing its face this frame: the way to it, its face's half-angle and that angle's cosine, its true distance, how far its
	 * face is in.
	 */
	private record Face(Vec3 dir, double angular, double cos, double distance, double share) {}

	/** How much of a point lying {@code distance} off along {@code offset} the nearer stars' faces hide: 0 none, 1 all (a face fully in). */
	private static double behindFaces(List<Face> faces, Vec3 offset, double distance) {
		return behindFaces(faces, offset, distance, 0);
	}

	/**
	 * How much of a body {@code radius} across (its half-angle, radians) lying {@code distance} off along {@code offset} the nearer stars'
	 * faces hide: only a body wholly inside a face's disc is hidden (a large planet half behind a star shows its other half: hidden by its
	 * middle alone, a planet beside a star at its own distance vanished whole in a frame, Checkpoint B's 80-degree fly-in). What overlaps
	 * a face's edge keeps the drawing order (the nearer drawn over the farther).
	 */
	private static double behindFaces(List<Face> faces, Vec3 offset, double distance, double radius) {
		if (faces.isEmpty()) return 0;
		double length = offset.length(), hidden = 0;
		if (length <= 0) return 0;
		for (Face f : faces) {
			if (f.distance() >= distance) continue;
			double cos = (offset.x * f.dir().x + offset.y * f.dir().y + offset.z * f.dir().z) / length;
			if (cos <= f.cos()) continue; // its middle outside the face
			if (radius > 0 && Math.acos(Math.min(1, cos)) + radius > f.angular()) continue; // over the face's edge
			hidden = Math.max(hidden, f.share());
		}
		return hidden;
	}

	/**
	 * How much of a body {@code half} across (its half-angle, radians) lying {@code distance} off along {@code offset} lies on the faces of
	 * stars farther than it: 0 none, 1 its disc wholly on them.
	 */
	private static double beforeFaces(List<Face> faces, Vec3 offset, double distance, double half) {
		if (faces.isEmpty() || half <= 0) return 0;
		double length = offset.length(), covered = 0;
		if (length <= 0) return 0;
		Vec3 dir = offset.scale(1 / length);
		for (Face f : faces) {
			if (f.distance() <= distance) continue;
			double gap = Math.acos(Mth.clamp(dir.dot(f.dir()), -1, 1));
			if (gap >= f.angular() + half) continue;
			covered += StarDraw.overlap(f.angular(), half, gap) / (Math.PI * half * half) * f.share();
		}
		return Math.min(1, covered);
	}

	/**
	 * How much of a body lying {@code distance} off along {@code offset} shows by the glare of the nearest star's face beyond it
	 * (#lostInGlare): none with its middle on the face, whole from two and a half of the face's radii off its middle, eased between.
	 */
	private static float glareShare(List<Face> faces, Vec3 offset, double distance) {
		double length = offset.length();
		if (faces.isEmpty() || length <= 0) return 1;
		Vec3 dir = offset.scale(1 / length);
		double radii = Double.POSITIVE_INFINITY;
		for (Face f : faces) {
			if (f.distance() <= distance) continue;
			radii = Math.min(radii, Math.acos(Mth.clamp(dir.dot(f.dir()), -1, 1)) / Math.max(1e-9, f.angular()));
		}
		return (float) StarDraw.smooth(1.0, 2.5, radii);
	}

	/** The face of a star farther than a body {@code half} across lying {@code distance} off along {@code offset} that its disc covers most of, or null. */
	private static Face frontOf(List<Face> faces, Vec3 offset, double distance, double half) {
		double length = offset.length();
		if (faces.isEmpty() || length <= 0) return null;
		Vec3 dir = offset.scale(1 / length);
		Face best = null;
		double most = 0;
		for (Face f : faces) {
			if (f.distance() <= distance) continue;
			double gap = Math.acos(Mth.clamp(dir.dot(f.dir()), -1, 1));
			if (gap >= f.angular() + half) continue;
			double shared = StarDraw.overlap(f.angular(), half, gap);
			if (shared > most) {
				most = shared;
				best = f;
			}
		}
		return best;
	}

	/** This many of the nearest stars drawn as points wear diffraction spikes (the brief's Part B: "the nearest few"; four went unseen). */
	private static final int SPIKED = 6;

	/**
	 * Another system's planets fade in by their size on screen (px across), from the first to the second: no pop-in at any one distance
	 * (the brief's Part A; they used to appear all at once at 12,000 blocks). One's own system's show from a third of a pixel.
	 */
	private static final double OTHER_FROM = 2.5, OTHER_FULL = 8, OWN_FROM = 0.35, OWN_FULL = 1.5;

	/**
	 * Every star and planet as seen from {@code eye} (in space's own coordinates, under the current pose's rotation), but
	 * {@code skip} (the planet one stands on). The star and planets of system {@code own} show at {@code alpha}, everything beyond
	 * at {@code farAlpha} (from a planet's land by day: its own sun and sister planets, but not the far stars); nothing shows
	 * larger than {@code maxAngular} across (radians, half-width: a planet's land keeps a near star from filling its sky, the
	 * whole star shrunk alike: face, corona and glare). {@code time}: the game's ticks, the clock a star's surface turns by.
	 * <p>
	 * A star is a point of light while it's under StarDraw#POINT_ONLY px across, its face (StarDraw) once it's over
	 * StarDraw#FACE_FULL, the two crossfading between; the glare of every star with a face goes on last, over everything.
	 */
	static void universe(Matrix4f pose, AstralPlanets planets, Vec3 eye, double ppr, float alpha, float farAlpha, int own, AstralPlanets.Planet skip,
			double maxAngular, float time) {
		universe(pose, planets, eye, ppr, alpha, farAlpha, own, skip, maxAngular, time, Bodies.ALL, 1f, null, false);
	}

	/**
	 * What {@link #universe} draws: everything; or, under a shader pack on a planet's land, the stars but the planet's own sun (into the
	 * pack's own sky pass, which draws its sun and keeps the mod's stars well: {@code STARS}), or the planets and moons alone (into the layer
	 * over the pack's finished sky, their light added, by the full night their discs hiding the pack's frame behind them: {@code PLANETS}; in
	 * its pass they came out as dark discs, or as its sky). A star not drawn still hides what's behind its face, and every body is still
	 * known to Star Sight.
	 */
	enum Bodies { ALL, STARS, PLANETS }

	/**
	 * {@link #universe}, drawing {@code which} of it, the planets' bodies hiding {@code occlude} of what lies behind them (1 in space and by
	 * night; less by day from a planet's land; before a star's face, as much as covers it); from a planet's land with air, {@code air}: the air
	 * before each planet fills its body (PlanetDraw#planet). {@code cover}: into the layer over a shader pack's frame by the full night, each
	 * planet's disc in the layer's alpha too, hiding the pack's frame behind it (PlanetDraw#cover).
	 */
	static void universe(Matrix4f pose, AstralPlanets planets, Vec3 eye, double ppr, float alpha, float farAlpha, int own, AstralPlanets.Planet skip,
			double maxAngular, float time, Bodies which, float occlude, PlanetDraw.Airlight air, boolean cover) {
		List<Near> near = new ArrayList<>();
		List<StarDraw.Glare> glares = new ArrayList<>();
		List<StarDraw.Shade> shades = new ArrayList<>();
		List<StarDraw.Small> small = new ArrayList<>();
		// The face's own shader only where it draws as it should: without a pack, or in the layer over the pack's finished frame.
		boolean full = !com.example.defyingtheheavens.client.compat.ShaderPacks.inUse() || SkyLayer.drawing();
		boolean sprites = StarDraw.spritesReady(full);
		float seconds = time / 20f;
		// Your own system, and how far you're in it (ownSystem): its sun and planets at their true size.
		double[] inside = ownStarOverride >= 0 ? new double[] {ownStarOverride, 1} : ownSystem(planets, eye);
		int ownStar = (int) inside[0];
		double ownWeight = inside[1];
		double viewCone = viewCone(ppr);
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
		RenderSystem.setShaderTexture(0, PlanetTextures.glow());
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		StarSight.beginFrame();
		List<Point> points = new ArrayList<>();
		List<Face> faces = new ArrayList<>();
		// Each system's share of its true size this frame (StarDraw#sizeShare), worked out once for its star and all its planets.
		double[] shares = systemShares(planets.stars().size());
		for (AstralPlanets.Star star : planets.stars()) {
			Vec3 rawOffset = star.pos().subtract(eye);
			// Its size as drawn: the true one near it, a speck from afar (StarDraw#sizeShare), and the true one anywhere in your own system
			// (ownSystem); from a planet's ground, that planet's own sun its true size (eased, an outer planet's sun showed at a tenth of it:
			// Checkpoint B, round 2's technical review; there's no flying from it to another there, so no step).
			double eased = StarDraw.sizeShare(rawOffset.length() / star.radius());
			if (star.index() == ownStar && ownWeight > 0 && eased < 1) eased = Math.exp(Math.log(eased) * (1 - ownWeight));
			double sizeShare = skip != null && star.index() == skip.system() ? 1 : eased;
			shares[star.index()] = sizeShare;
			boolean mine = star.index() == own;
			float a = mine ? 1f : farAlpha;
			if (a <= 0.01f) continue;
			double radius = star.radius() * sizeShare;
			Vec3 offset = clampSize(rawOffset, radius, maxAngular);
			double distance = offset.length();
			double angular = StarDraw.angular(radius, distance);
			double diameter = 2 * StarDraw.screenRadius(angular, ppr);
			double share = StarDraw.faceShare(diameter);
			StarSight.drawn(com.example.defyingtheheavens.AstralVisits.STAR, star.index(), offset, Math.max(3, diameter / 2), pose);
			// The point: its core fades as the face comes in (POINT_ONLY to FACE_FULL); its halo stays through that and fades as the face grows
			// on, handing the light round the star over to the corona (round 2's reviews: gone at once, a bare dot and a 22% dip).
			double halo = diameter < StarDraw.FACE_FULL ? 1 : 1 - StarDraw.smooth(StarDraw.FACE_FULL, HALO_UNTIL, diameter);
			if (which == Bodies.PLANETS || which == Bodies.STARS && mine) {
				// Not drawn here (the pack's sun is the planet's own; the stars are in the pack's own sky pass), but what lies behind its face
				// stays hidden.
				if (share > 0) faces.add(new Face(offset.scale(1 / distance), angular, Math.cos(angular), rawOffset.length(), share));
				continue;
			}
			if (share < 1 || halo > 0) {
				// The nearer ones a little larger (round 2's visual review: a thread of equal beads).
				float nearness = (float) (1 - StarDraw.smooth(Math.log(40), Math.log(400), Math.log(Math.max(1, rawOffset.length() / star.radius()))));
				points.add(new Point(star, offset, diameter, a * (float) (1 - share), a * (float) halo, pointFloor(star, rawOffset.length()),
						rawOffset.length(), nearness));
			}
			if (share > 0) {
				faces.add(new Face(offset.scale(1 / distance), angular, Math.cos(angular), rawOffset.length(), share));
				// A small face with the others in one go; a large one, the real sphere, in its place among the near bodies. The disc whole
				// until the sphere is fully in, its corona handing over to the sphere's.
				double sphere = StarDraw.sphereShare(diameter / 2);
				// The disc whole under the sphere; where there's no sphere (a shader pack's own passes: StarDraw#star lays its soft disc
				// instead), the share the sphere would take, or the two discs doubled the face's light (round 3's technical review). Neither
				// drawn well outside the view (its corona reaching 2.6 faces: inView).
				boolean seen = inView(pose, offset, angular * 3, viewCone);
				// Into the layer over a shader pack's sky (#horizonFill), its face too only the share the pack's own pass leaves out (round
				// 4's technical review, S14: a neighbour's face was drawn there whole a second time, with a glare).
				float af = horizonFill == null ? a : a * packFill(offset.normalize().dot(horizonFill));
				if (af <= 0.01f) continue;
				if (sphere < 1 && seen) small.add(new StarDraw.Small(star, offset, angular, (float) (af * share * (1 - sphere)), (float) (af * share * (full ? 1 : 1 - sphere))));
				if (sphere > 0 && seen) near.add(new Near(distance, () -> StarDraw.star(pose, star, radius, offset, ppr, af * (float) sphere, share, seconds, full),
						offset, angular, rawOffset.length()));
				if (full) glares.add(new StarDraw.Glare(star, offset, angular, (float) (af * share)));
			}
		}
		// What a nearer star's face covers doesn't show through it: a small face is drawn as light added to what lies behind (Checkpoint B's
		// close frames: a far star's point lay on Taiyang's face as it came in).
		List<Point> shown = new ArrayList<>(points.size());
		for (Point p : points) {
			double hidden = behindFaces(faces, p.offset(), p.distance());
			if (hidden >= 0.999) continue;
			shown.add(hidden <= 0 ? p : new Point(p.star(), p.offset(), p.diameter(), p.alpha() * (float) (1 - hidden), p.halo() * (float) (1 - hidden),
					p.floor(), p.distance(), p.near()));
		}
		points = shown;
		// Into the layer over a shader pack's sky (#horizonFill): only what its own pass leaves out toward the horizon.
		if (horizonFill != null) {
			List<Point> filled = new ArrayList<>(points.size());
			for (Point p : points) {
				float w = packFill(p.offset().normalize().dot(horizonFill));
				if (w > 0.01f) filled.add(new Point(p.star(), p.offset(), p.diameter(), p.alpha() * w, p.halo() * w, p.floor(), p.distance(), p.near()));
			}
			points = filled;
		}
		// The real stars' points: faint diffraction spikes on the nearest few still points (not a face's lingering halo) and on the one
		// Star Sight has picked out.
		List<Point> cores = new ArrayList<>(points.size());
		for (Point p : points) if (p.alpha() > 0.05f) cores.add(p);
		// Whole on the nearest six, fading out by half again the sixth's distance: a star coming into the six grows its spikes over a
		// second or more of flight, never switches them on (round 3's check: an approaching star's spikes appeared in one frame, its light
		// up half; faded by rank instead, to the ninth nearest, the ranks lay so close that the fade still took a tick). The sixth's
		// distance itself eased over half a second or so: it jumps whenever a near star's point turns into its face or back (Checkpoint B,
		// round 3's technical review: every star in the fade band changed with it in one tick).
		double spikedWithin = easedReach(nearest(cores, SPIKED)), spikedFade = spikedWithin * 1.5;
		int sighted = StarSight.sightedStar();
		float[] spikes = new float[points.size()];
		for (int i = 0; i < points.size(); i++) {
			Point p = points.get(i);
			float nearest = p.distance() <= spikedWithin ? 1f : spikedFade <= spikedWithin ? 0f : (float) (1 - StarDraw.smooth(spikedWithin, spikedFade, p.distance()));
			// The sighted star's come in as its marker does (StarSight#spikes: they came on in a frame, round 3's technical review).
			float sight = StarSight.spikes(p.star().index());
			// Fading with the point itself as its face comes in (cut at a share of 0.05, they went in a tick).
			spikes[i] = Math.max(nearest, sight) * (float) StarDraw.smooth(0, 0.1, p.alpha());
			// In a shader pack's own pass, once the planets are known (behind one the layer covers, a star isn't drawn: below).
			if (!sprites && which != Bodies.STARS) StarDraw.point(buffer, pose, p.star(), p.offset(), p.diameter(), ppr, p.alpha(), p.halo(), p.floor(), spikes[i], p.near(), false);
		}
		// The planets the layer will cover by the full night (PlanetDraw#cover): in a shader pack's own pass the real stars behind them are
		// left out, point, halo and face (DNF round 5's technical review: the layer takes a star's point out of a planet's dark side, but a
		// face or a glow larger than its ring was laid back on it).
		List<double[]> discs = new ArrayList<>();
		List<AstralPlanets.Planet> all = new ArrayList<>(planets.planets().size() + 1);
		all.add(planets.overworld());
		all.addAll(planets.planets());
		for (AstralPlanets.Planet planet : all) {
			if (planet == skip) continue;
			Vec3 raw = planet.pos().subtract(eye);
			double rawDistance = raw.length();
			AstralPlanets.Star star = planets.star(planet.system());
			// A planet shrinks with its star's system seen from afar (StarDraw#sizeShare), the system a speck until one nears it; and is its
			// true size near it, wherever its star is (an outer planet, past 8 of its star's radii, showed at a share of its size from beside
			// it: Checkpoint B, round 1's technical review).
			double share = star == null ? 1 : Math.max(shares[star.index()], StarDraw.sizeShare(rawDistance / star.radius()));
			double radius = planet.radius() * share;
			double rawPixels = radius / rawDistance * ppr * 2;
			boolean mine = planet.system() == own;
			if (rawPixels < (mine ? OWN_FROM : OTHER_FROM)) continue;
			// Another system's planets come in by their size on screen, as they grow nearer; one's own from a speck.
			float fade = (float) (mine ? StarDraw.smooth(OWN_FROM, OWN_FULL, rawPixels) : StarDraw.smooth(OTHER_FROM, OTHER_FULL, rawPixels));
			// From a corpse realm's land, lost in its sun's glare as it nears it (#lostInGlare).
			float glare = lostInGlare && mine ? glareShare(faces, raw, rawDistance) : 1;
			fade *= glare;
			// Wholly behind a nearer star's face, hidden by it (the small faces' light is added to what lies behind them).
			double half = Math.asin(Math.min(1, radius / rawDistance));
			float present = fade * (float) (1 - behindFaces(faces, raw, rawDistance, half));
			float a = (mine ? alpha : farAlpha) * present;
			if (a <= 0.01f) continue;
			double before = mine ? beforeFaces(faces, raw, rawDistance, half) : 0;
			// Where the system's own sun isn't drawn (a shader pack's sky has its own), one mostly before its face isn't either: added to the
			// pack's sky its night side is nothing and its backlit air a bright ring round nothing (DNF's pack take).
			if (which != Bodies.ALL && before > 0.5) continue;
			// How much of what lies behind it its body hides (PlanetDraw#planet), where the air before it doesn't fill it: by day from a planet's
			// land its unlit side hides nothing of the day sky, the air before it lit (laid on the sky at a share of its light it was a disc
			// darker than the sky: DNF round 1's visual review); before a farther star's face, the share of its disc on the face (an eclipse:
			// through one crossing its star the face had shown, a grey disc in the star's middle).
			float body = mine ? Math.max(Math.min(a, occlude), (float) (before * fade)) : Math.min(a, occlude);
			Vec3 offset = clampSize(raw, radius, maxAngular);
			// Drawn as a planet of the size it shows: its own radius scaled into the drawn distance (PlanetDraw keeps its angle from the ratio).
			Vec3 drawn = share >= 0.999 ? offset : offset.scale(1 / share);
			double distance = offset.length();
			double pixels = radius / distance * ppr * 2;
			Vec3 sun = star == null ? new Vec3(0, 1, 0) : star.pos().subtract(planet.pos()).normalize();
			if (glare >= 1) shades.add(new StarDraw.Shade(offset, radius * distance / rawDistance));
			StarSight.drawn(com.example.defyingtheheavens.AstralVisits.PLANET, planet.index(), offset, Math.max(3, pixels / 2), pose);
			// Well outside the view, not drawn (its air and rings within three of its radii: inView); its shade and mark are noted above.
			if (!inView(pose, offset, Math.asin(Math.min(1, radius / distance)) * 3, viewCone)) continue;
			// In a shader pack's own sky pass nothing of it is drawn: it's all in the layer laid over the pack's frame (Bodies#PLANETS), which
			// by the full night hides what lies behind it there ({@code cover}). Laid in the pack's pass a body came out as the pack's
			// blue-grey sky (DNF round 3's technical review) or left no mark (round 4's first takes). What the layer will cover is noted.
			if (which == Bodies.STARS) {
				if (occlude >= 1 && pixels >= 3) {
					discs.add(new double[] {raw.x / rawDistance, raw.y / rawDistance, raw.z / rawDistance, Math.asin(Math.min(1, radius / distance)), rawDistance});
				}
				continue;
			}
			if (pixels < 3) {
				PlanetDraw.dot(buffer, pose, planet, offset, sun, pixels, ppr, a);
			} else {
				// From a planet's land with air its body is filled with the air before it, black on the face of a star behind it.
				Face eclipse = air == null ? null : frontOf(faces, raw, rawDistance, half);
				float fill = air == null ? body : present;
				Vec3 faceDir = eclipse == null ? null : eclipse.dir();
				double faceAngular = eclipse == null ? 0 : eclipse.angular();
				near.add(new Near(distance, () -> {
					// Under a shader pack by the full night: its disc into the layer's alpha first, hiding the pack's frame behind it.
					if (cover) PlanetDraw.cover(pose, planet, drawn, pixels, present);
					PlanetDraw.planet(pose, planet, drawn, sun, pixels, a, fill, air, faceDir, faceAngular);
				}));
			}
		}
		// The Decaying Corpse Realms (Part F): as the planets, by their size seen from here (their systems' share), a speck when small,
		// their bodies among the near bodies when large; in a shader pack's own pass none (they're in the layer over it, as the planets).
		if (which != Bodies.STARS) {
			double day = PlanetDraw.worldDay();
			for (AstralPlanets.Corpse corpse : planets.corpses()) {
				if (corpse.index() == skipCorpse) continue; // the one under the eye (CorpseSky draws its flank itself)
				Vec3 raw = corpse.pos().subtract(eye);
				double rawDistance = raw.length();
				AstralPlanets.Star star = planets.star(corpse.system());
				double share = star == null ? 1 : Math.max(shares[star.index()], StarDraw.sizeShare(rawDistance / star.radius()));
				double length = corpse.length() * share;
				double rawPixels = length / rawDistance * ppr;
				boolean mine = corpse.system() == own;
				if (rawPixels < (mine ? OWN_FROM : OTHER_FROM)) continue;
				float fade = (float) (mine ? StarDraw.smooth(OWN_FROM, OWN_FULL, rawPixels) : StarDraw.smooth(OTHER_FROM, OTHER_FULL, rawPixels));
				float a = (mine ? alpha : farAlpha) * fade * (float) (1 - behindFaces(faces, raw, rawDistance, Math.asin(Math.min(1, length / 2 / rawDistance))));
				if (a <= 0.01f) continue;
				Vec3 offset = clampSize(raw, length / 2, maxAngular);
				double distance = offset.length();
				double drawnLength = length * distance / rawDistance;
				double pixels = drawnLength / distance * ppr;
				// Its shade on a star's glare: as wide as its body reaches (round 2's takes: a star behind a hand's finger, past a shade of 0.3
				// of its length, had its glare laid over the finger).
				shades.add(new StarDraw.Shade(offset, drawnLength * 0.5));
				StarSight.drawn(com.example.defyingtheheavens.AstralVisits.CORPSE, corpse.index(), offset, Math.max(3, pixels / 2), pose);
				if (!inView(pose, offset, Math.asin(Math.min(1, drawnLength / distance)), viewCone)) continue;
				if (pixels < 3) {
					CorpseDraw.dot(buffer, pose, offset, pixels, ppr, a);
				} else {
					Vec3 sun = star == null ? null : star.pos().subtract(corpse.pos()).normalize();
					near.add(new Near(distance, () -> {
						// Under a shader pack by the full night: its body into the layer's alpha first, as a planet's disc (PlanetDraw#cover).
						if (cover) CorpseDraw.cover(pose, corpse, offset, drawnLength, day, a);
						CorpseDraw.draw(pose, corpse, offset, drawnLength, sun, day, a);
					}));
				}
			}
		}
		// The real stars behind the planets the layer covers (a shader pack's own pass by the full night: none elsewhere).
		boolean[] behind = new boolean[points.size()];
		int leftOut = 0;
		for (int i = 0; i < points.size(); i++) {
			Point p = points.get(i);
			behind[i] = behindDiscs(discs, p.offset(), 0, p.distance());
			if (behind[i]) leftOut++;
			else if (!sprites && which == Bodies.STARS) StarDraw.point(buffer, pose, p.star(), p.offset(), p.diameter(), ppr, p.alpha(), p.halo(), p.floor(), spikes[i], p.near(), false);
		}
		if (!discs.isEmpty()) {
			int before = small.size() + near.size();
			small.removeIf(s -> behindDiscs(discs, s.offset(), s.angular(), s.star().pos().subtract(eye).length()));
			near.removeIf(n -> n.star() != null && behindDiscs(discs, n.star(), n.angular(), n.raw()));
			leftOut += before - small.size() - near.size();
		}
		if (which == Bodies.STARS) devLeftOut = leftOut;
		BufferUploader.drawWithShader(buffer.end());
		if (sprites && StarDraw.useSprites(true)) {
			// The real stars' points, halos, spikes and hearts all through star_glow, with no cut (StarDraw#HALO and the rest).
			buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
			for (int i = 0; i < points.size(); i++) {
				if (behind[i]) continue;
				Point p = points.get(i);
				StarDraw.point(buffer, pose, p.star(), p.offset(), p.diameter(), ppr, p.alpha(), p.halo(), p.floor(), spikes[i], p.near(), true);
				StarDraw.pointCore(buffer, pose, p.star(), p.offset(), p.diameter(), ppr, p.alpha(), p.floor(), p.near(), true);
			}
			BufferUploader.drawWithShader(buffer.end());
		} else {
			// The real stars' points' hearts, in a batch of their own (StarDraw#pointCore).
			RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
			RenderSystem.setShaderTexture(0, StarDraw.pointTexture());
			buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
			for (int i = 0; i < points.size(); i++) {
				if (behind[i]) continue;
				Point p = points.get(i);
				StarDraw.pointCore(buffer, pose, p.star(), p.offset(), p.diameter(), ppr, p.alpha(), p.floor(), p.near(), false);
			}
			BufferUploader.drawWithShader(buffer.end());
		}
		StarDraw.smallFaces(pose, small, seconds, full, ppr);
		near.sort(Comparator.comparingDouble(Near::distance).reversed());
		for (Near n : near) n.draw.run();
		StarDraw.glares(pose, glares, shades);
		// The course's way, noted whether or not its body was drawn this frame (a far planet too small to draw froze its mark: round 2's
		// technical review).
		StarSight.noteCourse(planets, eye, pose);
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
	}

	private static double[] shares = new double[0];

	/** The frame's array of each system's size share, {@code count} long (kept between frames: no new one each frame). */
	private static double[] systemShares(int count) {
		if (shares.length != count) shares = new double[count];
		return shares;
	}

	/** The spikes' reach as last eased ({@link #easedReach}), and when (System#nanoTime). */
	private static double spikeReach = -1;
	private static long spikeReachAt;

	/**
	 * The spikes' reach, {@code target} eased toward over about half a second (in log, so near and far move alike): one frame's jump in the
	 * sixth nearest point's distance becomes a fade (drawn twice in a frame, under a shader pack, the second time moves it no further).
	 */
	private static double easedReach(double target) {
		long now = System.nanoTime();
		if (spikeReach <= 0 || target <= 0 || target >= Double.MAX_VALUE / 2) {
			spikeReach = target >= Double.MAX_VALUE / 2 ? -1 : target;
			spikeReachAt = now;
			return target;
		}
		double dt = Math.min(1, (now - spikeReachAt) / 1e9);
		spikeReachAt = now;
		spikeReach = Math.exp(Math.log(spikeReach) + (Math.log(target) - Math.log(spikeReach)) * (1 - Math.exp(-dt / 0.35)));
		return spikeReach;
	}

	/** Each star's reach (blocks): its outermost planet's distance from it and that planet's air, never under StarDraw#TRUE_WITHIN radii. */
	private static double[] reaches = new double[0];
	private static long reachesSeed = Long.MIN_VALUE;

	private static double[] reaches(AstralPlanets planets) {
		if (reaches.length == planets.stars().size() && reachesSeed == planets.seed()) return reaches;
		double[] out = new double[planets.stars().size()];
		for (AstralPlanets.Star s : planets.stars()) out[s.index()] = s.radius() * StarDraw.TRUE_WITHIN;
		List<AstralPlanets.Planet> all = new ArrayList<>(planets.planets());
		all.add(planets.overworld());
		for (AstralPlanets.Planet p : all) {
			AstralPlanets.Star s = planets.star(p.system());
			if (s == null) continue;
			out[s.index()] = Math.max(out[s.index()], p.pos().distanceTo(s.pos()) + p.atmosphere());
		}
		reaches = out;
		reachesSeed = planets.seed();
		return out;
	}

	/** Past its reach a system eases back to the speck its sun shows from afar by this many times its reach (StarDraw#sizeShare). */
	private static final double OWN_EASE = 2;

	/**
	 * Your own system from {@code eye}, and how far you're in it: {index, weight}, the weight 1 anywhere within its reach (its outermost
	 * planet's orbit), easing to 0 by {@link #OWN_EASE} times it (in log); -1 and 0 if none. Its sun and planets show at their true size
	 * as far as the weight goes (the user's word, 2026-11-24: "no easing inside your own system": an outer planet's sun was its true size
	 * from the planet's ground and a tenth of it from its orbit just above, round 3's technical review). It is the system you're deepest
	 * in (the least distance from its star over its reach): systems' reaches overlap where an outer planet strays toward a neighbour, and
	 * where two are about as deep, the weight goes to 0 between them so neither sun jumps as the other takes over.
	 */
	static double[] ownSystem(AstralPlanets planets, Vec3 eye) {
		double[] reach = reaches(planets);
		double q1 = Double.MAX_VALUE, q2 = Double.MAX_VALUE;
		int best = -1;
		for (AstralPlanets.Star s : planets.stars()) {
			double q = s.pos().distanceTo(eye) / reach[s.index()];
			if (q < q1) {
				q2 = q1;
				q1 = q;
				best = s.index();
			} else if (q < q2) {
				q2 = q;
			}
		}
		if (best < 0 || q1 >= OWN_EASE) return new double[] {-1, 0};
		double weight = (1 - StarDraw.smooth(0, Math.log(OWN_EASE), Math.log(Math.max(1, q1)))) * StarDraw.smooth(0, 0.15, q2 - q1);
		return new double[] {best, weight};
	}

	/** How far off the {@code count}-th nearest of {@code points} lies (all of them, if there are no more): without sorting them all. */
	private static double nearest(List<Point> points, int count) {
		if (points.size() <= count) return Double.MAX_VALUE;
		double[] best = new double[count];
		java.util.Arrays.fill(best, Double.MAX_VALUE);
		for (Point p : points) {
			double d = p.distance();
			if (d >= best[count - 1]) continue;
			int i = count - 1;
			while (i > 0 && best[i - 1] > d) {
				best[i] = best[i - 1];
				i--;
			}
			best[i] = d;
		}
		return best[count - 1];
	}

	/**
	 * The least light a star's point carries at {@code distance}: brighter the nearer and the larger, never so faint it could pass for the
	 * backdrop's own points.
	 */
	private static float pointFloor(AstralPlanets.Star star, double distance) {
		// From 0.65 (the farthest: over four times the field stars' brightest, BACKDROP_MAX, and about twice the nebula's brightest
		// specks) up to whole for a near, large one.
		double near = Mth.clamp((star.radius() / distance * 40 - 0.05) / 0.95, 0, 1);
		return (float) (0.65 + 0.35 * Math.pow(near, 0.6));
	}

	/** {@code offset} pushed farther along its way, if need be, so a body {@code radius} across shows no larger than {@code maxAngular}. */
	private static Vec3 clampSize(Vec3 offset, double radius, double maxAngular) {
		if (maxAngular >= Math.PI) return offset;
		double distance = offset.length();
		double need = radius / Math.tan(maxAngular);
		return distance >= need ? offset : offset.scale(need / distance);
	}
}
