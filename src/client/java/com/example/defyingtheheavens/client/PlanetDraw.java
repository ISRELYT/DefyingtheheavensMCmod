package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.AstralPlanets;
import com.example.defyingtheheavens.DefyingTheHeavens;
import com.example.defyingtheheavens.PlanetDay;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.level.GameRules;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

/**
 * Draws the Astral Realm's planets and stars into a sky (AstralSky in space, AstralSurfaceSky from a planet's land), each where it
 * truly lies but brought in to {@link #SHELL} blocks from the eye and shrunk alike, so it looks just as it would at its true
 * distance yet stays inside the view (the far plane can be as near as 128 blocks). Drawn far to near; each planet clears the depth
 * buffer first, so its own sphere and rings hide each other rightly while nearer planets lie over farther ones.
 * <ul>
 *   <li>a planet: its painted face (PlanetTextures) on a sphere fine enough for its size on screen, a plain shaded sphere until the
 *   painting is ready, turned to the hour (PlanetDay#frame: the planets turn once a day) and lit by the planet_face shader by the
 *   hour of each of its places (where the mod's shaders can't draw, under a shader pack's own passes: its colours, shaded by its
 *   star at each point); its air's glow round the rim and over the limb, lit on the sun's side, the whole rim lit when the sun is
 *   behind it; its rings, lit on either face and dark in its shadow;</li>
 *   <li>a planet too small to show its face: a dot of its colour, as lit as the eye sees it.</li>
 * </ul>
 * The stars are StarDraw's.
 */
final class PlanetDraw {
	/** How far from the eye things are drawn, at most. */
	static final double SHELL = 80;
	/** The planet_face shader (null until it's loaded). */
	private static ShaderInstance faceShader;
	/** The same, its light added to what's behind it (planet_face_add: a planet by day, the air before it lit: {@link #planet}). */
	private static ShaderInstance faceShaderAdd;
	/** Vanilla's position_color with its light added (planet_plain_add): a planet whose face isn't painted yet, from a planet's land. */
	private static ShaderInstance plainShaderAdd;
	/** A body in one colour, its alpha joining what's there (planet_solid): a planet's disc in the layer's alpha ({@link #cover}). */
	private static ShaderInstance solidShader;

	/** The body-in-one-colour program (planet_solid), or null before it's loaded: a corpse realm's body in the layer's alpha too (CorpseDraw). */
	static ShaderInstance solidShader() {
		return solidShader;
	}
	/**
	 * Dev only (the capture harness's before-and-after, 2026-11-28): planets drawn as before they turned, unturned, the light painted into
	 * their faces from their stars (PlanetPainter#paint), so the shader's look can be set beside the painter's from one session.
	 */
	public static volatile boolean devPaintedLight;

	static void register() {
		CoreShaderRegistrationCallback.EVENT.register(context -> {
			context.register(DefyingTheHeavens.id("planet_face"), DefaultVertexFormat.POSITION_TEX_COLOR, s -> faceShader = s);
			context.register(DefyingTheHeavens.id("planet_face_add"), DefaultVertexFormat.POSITION_TEX_COLOR, s -> faceShaderAdd = s);
			context.register(DefyingTheHeavens.id("planet_plain_add"), DefaultVertexFormat.POSITION_COLOR, s -> plainShaderAdd = s);
			context.register(DefyingTheHeavens.id("planet_solid"), DefaultVertexFormat.POSITION_COLOR, s -> solidShader = s);
		});
	}

	/**
	 * The air before a planet seen from a planet's land with air (DNF round 3): the sky's gradient as SkyDome lays it (its zenith, horizon
	 * and nadir colours and band), the way up in space's axes, and {@code dim}, how much of it the night's backdrop leaves (its nebula laid
	 * over it toward black at the night's share). A planet's unlit side is that colour: the air before it is lit, what lies behind it hidden.
	 */
	record Airlight(float[] zenith, float[] horizon, float[] nadir, float band, Vec3 up, float dim) {
		/** The sky's own colour the way {@code dir} goes (space's axes, from the eye). */
		float[] at(Vec3 dir) {
			double length = dir.length();
			double up = length <= 0 ? 0 : Mth.clamp(dir.dot(this.up) / length, -1, 1);
			float[] c = SkyDome.gradientAt((float) Math.toDegrees(Math.asin(up)), zenith, horizon, nadir, band);
			return new float[] {c[0] * dim, c[1] * dim, c[2] * dim};
		}
	}

	/** The world's day time as the client has it now, a frame's share of a tick on while the days go by (PlanetDay: the planets' turn). */
	static double worldDay() {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) return 0;
		boolean turning = level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT);
		return level.getLevelData().getDayTime() + (turning ? Minecraft.getInstance().getFrameTime() : 0);
	}

	/** A planet's colour as a dot, by kind. */
	private static final Map<AstralPlanets.Kind, Integer> DOT = new HashMap<>();

	static {
		int[] colours = {0x5C8AA0, 0x6A8C78, 0x3C6CC0, 0xD4B880, 0xC07A4C, 0xD8E6F0, 0x4C8A5A, 0x9C7CA0, 0x6A3828, 0x9A948C,
				0xC4AEE8, 0x5A7058, 0x9A9894, 0xD6A8C8, 0xA8A060, 0x5A7A70};
		AstralPlanets.Kind[] kinds = AstralPlanets.Kind.values();
		for (int i = 0; i < kinds.length; i++) DOT.put(kinds[i], colours[i]);
	}

	/** A kind's colour as a dot (0xRRGGBB): the colour it reads as from afar (Star Sight's marks too). */
	static int dotColour(AstralPlanets.Kind kind) {
		return DOT.getOrDefault(kind, 0x808080);
	}

	/**
	 * A planet seen from the eye: {@code offset} from the eye to its centre (true blocks), {@code sun} the way from it to its star,
	 * {@code pixels} its size on screen (diameter), its light at {@code alpha} (1 in space; less by day from a planet's land) and its body
	 * hiding {@code body} of what lies behind it. The current pose is the eye's rotation only.
	 * <ul>
	 *   <li>From a planet's land with air ({@code air}: DNF round 3): its body filled with the air before it (the sky's own colour there,
	 *   what lies behind hidden; black on the face of a star behind it, {@code faceDir} and its half-angle {@code faceAngular}: an eclipse),
	 *   then its light added (planet_face_add; planet_plain_add while its face isn't painted): its unlit side is the sky's, by day and at
	 *   dusk alike, as the Moon's, and no star shows through it.</li>
	 *   <li>Where its body and its light differ otherwise: its body in black at its share, then its light added.</li>
	 *   <li>Else in one pass (in space, by night, on an airless world): as solid as the more of the two.</li>
	 * </ul>
	 */
	static void planet(Matrix4f pose, AstralPlanets.Planet planet, Vec3 offset, Vec3 sun, double pixels, float alpha, float body, Airlight air,
			Vec3 faceDir, double faceAngular) {
		double distance = offset.length();
		double scale = Math.min(1, SHELL / distance);
		Vec3 centre = offset.scale(scale);
		double radius = planet.radius() * scale;
		Vec3 view = offset.normalize();
		PlanetLooks.Look look = PlanetLooks.of(planet);

		// Its own depth, for its rings only (behind it where it hides them): a sphere with its back faces culled can't cover itself, so a
		// planet without rings needs none (a depth clear for every planet in sight cost each frame; most of them have no rings).
		if (planet.rings()) {
			RenderSystem.clear(256, Minecraft.ON_OSX);
			RenderSystem.enableDepthTest();
			RenderSystem.depthFunc(515);
			RenderSystem.depthMask(true);
		} else {
			RenderSystem.disableDepthTest();
			RenderSystem.depthMask(false);
		}
		RenderSystem.enableCull();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		// As few points as keep its outline round (a twelve-sided one is off a circle by a fifth of a pixel at 12 px across): the far
		// systems' planets, a few pixels each, come in by the dozen.
		int segments = pixels < 12 ? 12 : pixels < 40 ? 24 : pixels < 220 ? 48 : pixels < 700 ? 80 : 128;
		if (devPaintedLight) {
			paintedSphere(pose, centre, radius, segments, PlanetTextures.devLitPainting(planet, sun, PlanetTextures.widthFor(pixels)), alpha);
		} else {
			PlanetTextures.Face face = PlanetTextures.planet(planet, PlanetTextures.widthFor(pixels), pixels);
			// Turned to the hour: the land where it's noon toward its star.
			AstralPlanets planets = AstralPlanets.get();
			double day = worldDay();
			PlanetDay.Frame frame = planets == null ? null : PlanetDay.frame(planets, planet, day);
			boolean full = !com.example.defyingtheheavens.client.compat.ShaderPacks.inUse() || SkyLayer.drawing();
			boolean adds = full && plainShaderAdd != null && (face == null || faceShader != null && faceShaderAdd != null);
			if (air != null && adds) {
				// The air before it, then its light (DNF round 3: laid in black at the night's share, its unlit side was darker than the dusk sky).
				airBody(pose, centre, radius, segments, body, frame, air, faceDir, faceAngular);
				sphere(pose, centre, radius, segments, face, planet, sun, alpha, frame, day, true);
			} else if (Math.abs(body - alpha) > 0.004f && adds) {
				// Two passes wherever its body and its light differ: by day its body hides less than its light shows; before a star's face
				// more (an eclipse: laid in one pass at its light's share it let the face through, a grey disc: DNF round 2's first take).
				if (body > 0.004f) silhouette(pose, centre, radius, segments, body, frame);
				sphere(pose, centre, radius, segments, face, planet, sun, alpha, frame, day, true);
			} else {
				sphere(pose, centre, radius, segments, face, planet, sun, Math.max(alpha, body), frame, day, false);
			}
		}

		// The rings: behind the planet where its sphere hides them, over it where they pass in front.
		if (planet.rings()) {
			RenderSystem.depthMask(false);
			RenderSystem.disableCull();
			rings(pose, centre, radius, planet, look, sun, alpha);
			RenderSystem.enableCull();
		}
		// Its air, over everything of it.
		RenderSystem.depthMask(false);
		RenderSystem.disableDepthTest();
		if (look.atmosphereStrength() > 0 && pixels > 6) {
			double apparent = radius * distance / Math.sqrt(Math.max(1, distance * distance - planet.radius() * planet.radius()));
			halo(pose, centre, apparent, view, look, sun, alpha);
		}
		RenderSystem.defaultBlendFunc();
	}

	/** A planet too small to show its face: a soft dot of its colour, lit as much as the eye sees of its day side. */
	static void dot(BufferBuilder buffer, Matrix4f pose, AstralPlanets.Planet planet, Vec3 offset, Vec3 sun, double pixels, double pixelsPerRadian, float alpha) {
		double distance = offset.length();
		Vec3 dir = offset.scale(1 / distance);
		double phase = (1 - dir.dot(sun)) / 2; // the share of its lit face toward the eye
		int colour = DOT.getOrDefault(planet.kind(), 0x808080);
		float bright = (float) (0.15 + 0.85 * phase) * Math.min(1, (float) pixels) * alpha;
		double size = Math.max(pixels, 1.6) * 1.6 / pixelsPerRadian * SHELL;
		quad(buffer, pose, dir.scale(SHELL), size, PlanetLooks.r(colour) * bright, PlanetLooks.g(colour) * bright, PlanetLooks.b(colour) * bright, 1);
	}

	// --- Shapes ---

	private static final Map<Integer, float[][]> TRIG = new HashMap<>();

	/** Sines and cosines round the sphere for {@code segments} longitudes: [cos lon, sin lon, cos lat, sin lat]. */
	private static float[][] trig(int segments) {
		return TRIG.computeIfAbsent(segments, n -> {
			float[][] t = new float[4][n + 1];
			for (int i = 0; i <= n; i++) {
				double lon = (i / (double) n * 2 - 1) * Math.PI;
				t[0][i] = (float) Math.cos(lon);
				t[1][i] = (float) Math.sin(lon);
			}
			int rows = n / 2;
			for (int j = 0; j <= rows; j++) {
				double lat = (j / (double) rows - 0.5) * Math.PI;
				t[2][j] = (float) Math.cos(lat);
				t[3][j] = (float) Math.sin(lat);
			}
			return t;
		});
	}

	/**
	 * The planet's sphere, turned by {@code frame} (its own axes in space at the hour; null: unturned): its painted face lit by the
	 * planet_face shader by the hour of each place on its land (world day time {@code day}); where the mod's shaders can't draw, its colours
	 * shaded by its star at each point; until the face is painted, a plain one in its colour so shaded. Faces outward (culled from within).
	 */
	private static void sphere(Matrix4f pose, Vec3 centre, double radius, int segments, PlanetTextures.Face face, AstralPlanets.Planet planet, Vec3 sun,
			float alpha, PlanetDay.Frame frame, double day, boolean added) {
		float[][] t = trig(segments);
		int rows = segments / 2;
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		int colour = DOT.getOrDefault(planet.kind(), 0x808080);
		// The mod's own shader only where it draws as it should: without a pack, or in the layer over the pack's finished frame (AstralSky).
		boolean full = !com.example.defyingtheheavens.client.compat.ShaderPacks.inUse() || SkyLayer.drawing();
		boolean shaded = face != null && full && faceShader != null;
		boolean textured = face != null;
		if (shaded) {
			PlanetLooks.Look look = PlanetLooks.of(planet);
			boolean crystal = planet.kind() == AstralPlanets.Kind.CRYSTAL;
			// Its light added to what's behind it (by day: planet), else laid over it.
			ShaderInstance shader = added && faceShaderAdd != null ? faceShaderAdd : faceShader;
			shader.safeGetUniform("DayStart").set((float) PlanetDay.dayStart(planet, day));
			shader.safeGetUniform("CloudColour").set(PlanetLooks.r(look.cloudColour()), PlanetLooks.g(look.cloudColour()), PlanetLooks.b(look.cloudColour()));
			shader.safeGetUniform("CloudCover").set((float) look.cloudCover());
			shader.safeGetUniform("AirColour").set(PlanetLooks.r(look.atmosphere()), PlanetLooks.g(look.atmosphere()), PlanetLooks.b(look.atmosphere()));
			shader.safeGetUniform("AirStrength").set((float) look.atmosphereStrength());
			shader.safeGetUniform("GlowColour").set(crystal ? 0.75f : 1.0f, crystal ? 0.6f : 0.42f, crystal ? 1.0f : 0.12f);
			RenderSystem.setShader(() -> shader);
			RenderSystem.setShaderTexture(0, face.colours());
			RenderSystem.setShaderTexture(1, face.relief());
			buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		} else if (textured) {
			RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
			RenderSystem.setShaderTexture(0, face.colours());
			buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		} else {
			// Not painted yet: its colour, lit by its star (its light added where it's to be: planet_plain_add).
			if (added && plainShaderAdd != null) RenderSystem.setShader(() -> plainShaderAdd);
			else RenderSystem.setShader(GameRenderer::getPositionColorShader);
			buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
		}
		for (int j = 0; j < rows; j++) {
			for (int i = 0; i < segments; i++) {
				// Counter-clockwise from outside: up a latitude, along, back down.
				vertex(buffer, pose, centre, radius, t, i, j, segments, rows, textured, shaded, colour, sun, alpha, frame);
				vertex(buffer, pose, centre, radius, t, i, j + 1, segments, rows, textured, shaded, colour, sun, alpha, frame);
				vertex(buffer, pose, centre, radius, t, i + 1, j + 1, segments, rows, textured, shaded, colour, sun, alpha, frame);
				vertex(buffer, pose, centre, radius, t, i + 1, j, segments, rows, textured, shaded, colour, sun, alpha, frame);
			}
		}
		BufferUploader.drawWithShader(buffer.end());
		if (shaded) RenderSystem.setShaderTexture(1, 0);
	}

	/**
	 * A planet's disc into the layer's alpha alone, at {@code alpha} (SkyLayer, under a shader pack, by the full night): where it says so
	 * the pack's frame is laid back without its points of light (sky_layer_cover), so the mod's stars behind the planet are hidden and
	 * what's left is the sky where it stands (its haze and clouds low down: DNF round 4's reviews), the planet's light added on it as the
	 * layer draws it. A body couldn't be laid in the pack's own pass:
	 * Iris swaps vanilla's position_color there for the pack's sky program, which painted its blue-grey sky into the bodies by night (DNF
	 * round 3's technical review), and neither a sky texture nor the mod's own program in black left any mark there (round 4's first
	 * takes). Its colour isn't written (the layer's mask: SkyLayer#onWorldEnd); its alpha joins what's there (planet_solid's blend). Not
	 * drawn while planet_solid isn't loaded. {@code offset} and {@code pixels} as {@link #planet}'s.
	 */
	static void cover(Matrix4f pose, AstralPlanets.Planet planet, Vec3 offset, double pixels, float alpha) {
		if (solidShader == null) return;
		SkyLayer.noteCover();
		double distance = offset.length();
		double scale = Math.min(1, SHELL / distance);
		int segments = pixels < 12 ? 12 : pixels < 40 ? 24 : pixels < 220 ? 48 : pixels < 700 ? 80 : 128;
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.enableCull();
		RenderSystem.enableBlend();
		// planet_solid.json's blend set here too: vanilla skips a shader's blend that was the last one applied.
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
				GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
		RenderSystem.colorMask(false, false, false, true);
		try {
			silhouette(pose, offset.scale(scale), planet.radius() * scale, segments, alpha, null, solidShader);
		} finally {
			RenderSystem.colorMask(true, true, true, false); // the layer's own mask: its colours, not its alpha
			RenderSystem.defaultBlendFunc();
		}
	}

	/**
	 * A planet's body filled with the air before it at {@code alpha}, its points as the sphere's ({@link #planet}): at each the sky's own
	 * colour the way it lies ({@code air}), black where it lies on the face of a star behind it ({@code faceDir}, half-angle
	 * {@code faceAngular}: an eclipse, even one that covers part of the face).
	 */
	private static void airBody(Matrix4f pose, Vec3 centre, double radius, int segments, float alpha, PlanetDay.Frame frame, Airlight air,
			Vec3 faceDir, double faceAngular) {
		float[][] t = trig(segments);
		int rows = segments / 2;
		double faceCos = faceDir == null ? 2 : Math.cos(faceAngular);
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
		for (int j = 0; j < rows; j++) {
			for (int i = 0; i < segments; i++) {
				// As the sphere's: counter-clockwise from outside, turned as it is, so its outline is the sphere's.
				airVertex(buffer, pose, centre, radius, t, i, j, alpha, frame, air, faceDir, faceCos);
				airVertex(buffer, pose, centre, radius, t, i, j + 1, alpha, frame, air, faceDir, faceCos);
				airVertex(buffer, pose, centre, radius, t, i + 1, j + 1, alpha, frame, air, faceDir, faceCos);
				airVertex(buffer, pose, centre, radius, t, i + 1, j, alpha, frame, air, faceDir, faceCos);
			}
		}
		BufferUploader.drawWithShader(buffer.end());
	}

	private static void airVertex(BufferBuilder buffer, Matrix4f pose, Vec3 centre, double radius, float[][] t, int i, int j, float alpha,
			PlanetDay.Frame frame, Airlight air, Vec3 faceDir, double faceCos) {
		float cl = t[2][j], sl = t[3][j], co = t[0][i], so = t[1][i];
		double nx = cl * co, ny = sl, nz = cl * so;
		if (frame != null) {
			Vec3 turned = frame.toSpace(new Vec3(nx, ny, nz));
			nx = turned.x;
			ny = turned.y;
			nz = turned.z;
		}
		Vec3 at = new Vec3(centre.x + nx * radius, centre.y + ny * radius, centre.z + nz * radius);
		boolean onFace = faceDir != null && at.normalize().dot(faceDir) > faceCos;
		float[] c = onFace ? new float[3] : air.at(at);
		buffer.vertex(pose, (float) at.x, (float) at.y, (float) at.z).color(c[0], c[1], c[2], alpha).endVertex();
	}

	/** A planet's body in black at {@code alpha}, its points as the sphere's ({@link #planet}: what it hides, its light added after it). */
	private static void silhouette(Matrix4f pose, Vec3 centre, double radius, int segments, float alpha, PlanetDay.Frame frame) {
		silhouette(pose, centre, radius, segments, alpha, frame, null);
	}

	/** The same through {@code shader} (a position_color program; null: vanilla's). */
	private static void silhouette(Matrix4f pose, Vec3 centre, double radius, int segments, float alpha, PlanetDay.Frame frame, ShaderInstance shader) {
		float[][] t = trig(segments);
		int rows = segments / 2;
		if (shader == null) RenderSystem.setShader(GameRenderer::getPositionColorShader);
		else RenderSystem.setShader(() -> shader);
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
		for (int j = 0; j < rows; j++) {
			for (int i = 0; i < segments; i++) {
				// As the sphere's: counter-clockwise from outside; black (no colour, so no light).
				vertex(buffer, pose, centre, radius, t, i, j, segments, rows, false, false, 0, Vec3.ZERO, alpha, frame);
				vertex(buffer, pose, centre, radius, t, i, j + 1, segments, rows, false, false, 0, Vec3.ZERO, alpha, frame);
				vertex(buffer, pose, centre, radius, t, i + 1, j + 1, segments, rows, false, false, 0, Vec3.ZERO, alpha, frame);
				vertex(buffer, pose, centre, radius, t, i + 1, j, segments, rows, false, false, 0, Vec3.ZERO, alpha, frame);
			}
		}
		BufferUploader.drawWithShader(buffer.end());
	}

	/** Dev only ({@link #devPaintedLight}): the sphere unturned, its painting's light its own (as before the planets turned). */
	private static void paintedSphere(Matrix4f pose, Vec3 centre, double radius, int segments, net.minecraft.resources.ResourceLocation painting, float alpha) {
		float[][] t = trig(segments);
		int rows = segments / 2;
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
		RenderSystem.setShaderTexture(0, painting);
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		for (int j = 0; j < rows; j++) {
			for (int i = 0; i < segments; i++) {
				int[][] corners = {{i, j}, {i, j + 1}, {i + 1, j + 1}, {i + 1, j}};
				for (int[] c : corners) {
					float cl = t[2][c[1]], sl = t[3][c[1]], co = t[0][c[0]], so = t[1][c[0]];
					buffer.vertex(pose, (float) (centre.x + cl * co * radius), (float) (centre.y + sl * radius), (float) (centre.z + cl * so * radius))
							.uv(c[0] / (float) segments, 1 - c[1] / (float) rows).color(1f, 1f, 1f, alpha).endVertex();
				}
			}
		}
		BufferUploader.drawWithShader(buffer.end());
	}

	private static void vertex(BufferBuilder buffer, Matrix4f pose, Vec3 centre, double radius, float[][] t, int i, int j, int segments, int rows,
			boolean textured, boolean shaded, int colour, Vec3 sun, float alpha, PlanetDay.Frame frame) {
		float cl = t[2][j], sl = t[3][j], co = t[0][i], so = t[1][i];
		// The point in the planet's own axes (as its land and its painting lie), then in space's as it has turned.
		double nx = cl * co, ny = sl, nz = cl * so;
		if (frame != null) {
			Vec3 turned = frame.toSpace(new Vec3(nx, ny, nz));
			nx = turned.x;
			ny = turned.y;
			nz = turned.z;
		}
		float x = (float) (centre.x + nx * radius), y = (float) (centre.y + ny * radius), z = (float) (centre.z + nz * radius);
		// At most 1: a vertex's colour is bytes, and over 1 it wraps to black (round 1's technical review: a dark hole under the star).
		float lit = shaded ? 1f : Math.min(1f, 0.03f + Math.max(0, (float) (nx * sun.x + ny * sun.y + nz * sun.z)));
		if (textured) {
			buffer.vertex(pose, x, y, z).uv(i / (float) segments, 1 - j / (float) rows).color(lit, lit, lit, alpha).endVertex();
		} else {
			buffer.vertex(pose, x, y, z).color(PlanetLooks.r(colour) * lit, PlanetLooks.g(colour) * lit, PlanetLooks.b(colour) * lit, alpha).endVertex();
		}
	}

	/** The air's glow: a ring outside the rim fading out, and a haze inside it thickening to the limb; lit on the sun's side. */
	private static void halo(Matrix4f pose, Vec3 centre, double apparent, Vec3 view, PlanetLooks.Look look, Vec3 sun, float alpha) {
		Vec3 right = view.cross(new Vec3(0, 1, 0));
		if (right.lengthSqr() < 1e-6) right = view.cross(new Vec3(1, 0, 0));
		right = right.normalize();
		Vec3 up = right.cross(view).normalize();
		float r = PlanetLooks.r(look.atmosphere()), g = PlanetLooks.g(look.atmosphere()), b = PlanetLooks.b(look.atmosphere());
		double backlit = 0.8 * Math.pow(Math.max(0, view.dot(sun)), 5);
		double outer = apparent * (1 + look.atmosphereThickness() * 1.7), inner = apparent * 0.78;
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		RenderSystem.disableCull();
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
		int n = 96;
		for (int i = 0; i < n; i++) {
			double a0 = i / (double) n * Math.PI * 2, a1 = (i + 1) / (double) n * Math.PI * 2;
			Vec3 d0 = right.scale(Math.cos(a0)).add(up.scale(Math.sin(a0))), d1 = right.scale(Math.cos(a1)).add(up.scale(Math.sin(a1)));
			float k0 = (float) ((smooth(-0.35, 0.45, d0.dot(sun)) + backlit) * look.atmosphereStrength() * alpha);
			float k1 = (float) ((smooth(-0.35, 0.45, d1.dot(sun)) + backlit) * look.atmosphereStrength() * alpha);
			// Each at most 1: a vertex's colour is bytes, and over 1 it wraps to nothing (2026-11-28, round 1's visual review: where the
			// star stands behind a planet, its sunward glow and the backlit rim together passed 1, and the rim's glow broke off in a step).
			float out0 = Math.min(1f, k0 * 0.85f), out1 = Math.min(1f, k1 * 0.85f), in0 = Math.min(1f, k0 * 0.55f), in1 = Math.min(1f, k1 * 0.55f);
			// Outside the rim.
			colour(buffer, pose, centre.add(d0.scale(apparent * 0.995)), r, g, b, out0);
			colour(buffer, pose, centre.add(d0.scale(outer)), r, g, b, 0);
			colour(buffer, pose, centre.add(d1.scale(outer)), r, g, b, 0);
			colour(buffer, pose, centre.add(d1.scale(apparent * 0.995)), r, g, b, out1);
			// Over the limb, thickening toward it.
			colour(buffer, pose, centre.add(d0.scale(inner)), r, g, b, 0);
			colour(buffer, pose, centre.add(d0.scale(apparent * 0.995)), r, g, b, in0);
			colour(buffer, pose, centre.add(d1.scale(apparent * 0.995)), r, g, b, in1);
			colour(buffer, pose, centre.add(d1.scale(inner)), r, g, b, 0);
		}
		BufferUploader.drawWithShader(buffer.end());
		RenderSystem.enableCull();
	}

	/** The planet's rings, in their tilted plane: lit on either face, dark where the planet's shadow falls across them. */
	private static void rings(Matrix4f pose, Vec3 centre, double radius, AstralPlanets.Planet planet, PlanetLooks.Look look, Vec3 sun, float alpha) {
		Vec3 normal = new Vec3(Math.sin(look.ringTiltZ()), Math.cos(look.ringTiltX()) * Math.cos(look.ringTiltZ()), Math.sin(look.ringTiltX())).normalize();
		Vec3 a = normal.cross(new Vec3(1, 0, 0));
		if (a.lengthSqr() < 1e-6) a = normal.cross(new Vec3(0, 0, 1));
		a = a.normalize();
		Vec3 b = normal.cross(a).normalize();
		float light = (float) (0.3 + 0.7 * Math.abs(normal.dot(sun)));
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
		RenderSystem.setShaderTexture(0, PlanetTextures.rings(planet, look));
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		int n = 128;
		double in = look.ringInner(), out = look.ringOuter();
		for (int i = 0; i < n; i++) {
			double a0 = i / (double) n * Math.PI * 2, a1 = (i + 1) / (double) n * Math.PI * 2;
			Vec3 d0 = a.scale(Math.cos(a0)).add(b.scale(Math.sin(a0))), d1 = a.scale(Math.cos(a1)).add(b.scale(Math.sin(a1)));
			ringVertex(buffer, pose, centre, radius, d0, in, 0, light, sun, alpha);
			ringVertex(buffer, pose, centre, radius, d0, out, 1, light, sun, alpha);
			ringVertex(buffer, pose, centre, radius, d1, out, 1, light, sun, alpha);
			ringVertex(buffer, pose, centre, radius, d1, in, 0, light, sun, alpha);
		}
		BufferUploader.drawWithShader(buffer.end());
	}

	private static void ringVertex(BufferBuilder buffer, Matrix4f pose, Vec3 centre, double radius, Vec3 dir, double reach, float u, float light, Vec3 sun,
			float alpha) {
		Vec3 p = dir.scale(reach); // in the planet's radii
		double along = p.dot(sun);
		boolean shaded = along < 0 && p.subtract(sun.scale(along)).lengthSqr() < 1;
		float k = shaded ? light * 0.12f : light;
		Vec3 at = centre.add(p.scale(radius));
		buffer.vertex(pose, (float) at.x, (float) at.y, (float) at.z).uv(u, 0.5f).color(k, k, k, alpha).endVertex();
	}

	/** A camera-facing square of side {@code size} round {@code at}, plain colour (a soft dot: drawn with the glow texture). */
	static void quad(BufferBuilder buffer, Matrix4f pose, Vec3 at, double size, float r, float g, float b, float a) {
		texturedQuad(buffer, pose, at, size, r, g, b, a);
	}

	/** A camera-facing square of side {@code size} round {@code at}, the whole texture on it. */
	static void texturedQuad(BufferBuilder buffer, Matrix4f pose, Vec3 at, double size, float r, float g, float b, float a) {
		Vec3 view = at.normalize();
		Vec3 right = view.cross(new Vec3(0, 1, 0));
		if (right.lengthSqr() < 1e-6) right = view.cross(new Vec3(1, 0, 0));
		right = right.normalize().scale(size / 2);
		Vec3 up = right.cross(view).normalize().scale(size / 2);
		Vec3 p0 = at.subtract(right).subtract(up), p1 = at.add(right).subtract(up), p2 = at.add(right).add(up), p3 = at.subtract(right).add(up);
		buffer.vertex(pose, (float) p0.x, (float) p0.y, (float) p0.z).uv(0, 1).color(r, g, b, a).endVertex();
		buffer.vertex(pose, (float) p1.x, (float) p1.y, (float) p1.z).uv(1, 1).color(r, g, b, a).endVertex();
		buffer.vertex(pose, (float) p2.x, (float) p2.y, (float) p2.z).uv(1, 0).color(r, g, b, a).endVertex();
		buffer.vertex(pose, (float) p3.x, (float) p3.y, (float) p3.z).uv(0, 0).color(r, g, b, a).endVertex();
	}

	private static void colour(BufferBuilder buffer, Matrix4f pose, Vec3 at, float r, float g, float b, float a) {
		buffer.vertex(pose, (float) at.x, (float) at.y, (float) at.z).color(r, g, b, a).endVertex();
	}

	static double smooth(double from, double to, double x) {
		double t = Mth.clamp((x - from) / (to - from), 0, 1);
		return t * t * (3 - 2 * t);
	}

	private PlanetDraw() {}
}
