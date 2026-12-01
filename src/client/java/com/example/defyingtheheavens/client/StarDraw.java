package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.AstralPlanets;
import com.example.defyingtheheavens.AstralRealm;
import com.example.defyingtheheavens.DefyingTheHeavens;
import com.example.defyingtheheavens.ModDimensions;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.List;

/**
 * A star as the Astral Realm shows it (the user's ask, 2026-11-23, the Astral brief's Part A): one body that only grows and gains detail as
 * one comes near, from a speck to its corona's heart, never changing what it is.
 * <ul>
 *   <li><b>Its size</b> is its true angle, {@code asin(R / d)}, within {@link #TRUE_WITHIN} of its radii and within the reach of the
 *   system one is deepest in (AstralSky#ownSystem: the user's word, 2026-11-24, "no easing inside your own system"; where reaches overlap,
 *   as over most of the galaxy, a neighbour can be the deeper one, and what "your own system" means there waits for the user's word);
 *   farther, a share of it easing down to a speck by {@link #SPECK_AT} ({@link #sizeShare}: kept by the user's word that day).</li>
 *   <li><b>A speck, then a face.</b> Under {@link #POINT_ONLY} px across it is a point of light; up to {@link #FACE_FULL} px the point fades
 *   as the face, corona and glare come in, the point's light matched to the face's so nothing jumps.</li>
 *   <li><b>Its face</b> is a real sphere, drawn as the planets are (brought in to the shell and shrunk alike, so its angle is exact; off the
 *   screen's middle it shows the perspective's true stretch), its surface by the {@code star_surface} shader: a white-hot heart, a warm
 *   limb, granulation fixed on the sphere, faculae, a slow turn; no spots (the user's word).</li>
 *   <li><b>Its corona</b> reaches {@link #CORONA} times the face's radius on screen whatever the distance: a soft rim and thin streamers
 *   turning, worked out per pixel by the {@code star_glow} shader (from a texture, its faint reaches came in visible steps).</li>
 *   <li><b>Prominences:</b> nearer than about 30 radii, two to four broad, low arches of glowing gas rise off the limb and fall back.</li>
 *   <li><b>Its glare</b> is drawn in screen space round its place on screen, last of all, never capped: stronger the larger it shows, gone
 *   when it is off screen, dimmed by as much of its disc as a planet hides; by {@code star_glow} too.</li>
 *   <li><b>Its heat</b>: within 3 radii the screen's edges warm and shimmer; at 1.6, where it burns (AstralRealm#STAR_HEAT), they glow.</li>
 * </ul>
 * Under a shader pack the sky is drawn again over the pack's finished frame (SkyLayer) and the face is drawn whole there; in the pack's own
 * passes, and on a planet's ground under a pack, it is a soft disc of the same size and colour (no shader of the mod's own there).
 * <p>
 * Every soft light here (the halo, the spikes, the point's core, the small faces, the prominences, the corona and the glare) goes through
 * the mod's own star_glow where it can: vanilla's textured shader throws away every pixel under a tenth, so a glow drawn through it ends
 * in a hard rim (Checkpoint B, round 3's reviews). The textures are kept for a pack's own passes.
 */
final class StarDraw {
	/** Across on screen (px): below this a star is only its point of light. */
	static final double POINT_ONLY = 1.5;
	/** ...and from this, only its face. */
	static final double FACE_FULL = 6;
	/** The corona's outer edge, in the face's radius on screen. */
	static final double CORONA = 2.6;
	/**
	 * A face's radius on screen (px) from which it is the real sphere by the shader, fully from the second; smaller, a soft disc of the
	 * same size and colour, all such stars drawn in one go (most of the galaxy's stars are a few pixels across from anywhere in it, and a
	 * sphere apiece cost a frame some 80 ms: measured 2026-11-23, astral:star partA, 115 ms a frame against 33).
	 */
	static final double SPHERE_FROM = 8, SPHERE_FULL = 14;
	/** Granulation cells across a star's radius, fixed on the sphere (60 read as scales from 1.7 radii: partA's first frames). */
	private static final float CELLS = 110f;
	/** Nearer than this many radii a star's prominences show. */
	private static final double PROMINENCE_REACH = 30;

	private static ShaderInstance shader, glowShader;
	private static ResourceLocation corona, glare, disc, band, point;
	/** star_glow's shapes (its GlowShape uniform): the corona, the glare, and the sprites (each one's shape in its vertices' alpha). */
	private static final float GLOW_CORONA = 0, GLOW_GLARE = 1, GLOW_SPRITE = 2;
	/**
	 * The sprites' shapes, as their vertices' alpha (eighths) under {@link #GLOW_SPRITE}: a point's halo, a spike, a point's core, a small
	 * face, a prominence's cross-section. Through star_glow, with no cut: vanilla's textured shader throws away every pixel under a tenth, so
	 * each of these drawn through it ended in a hard rim (Checkpoint B, round 3's reviews). The textures stay for a shader pack's own passes.
	 */
	static final float HALO = 1 / 8f, SPIKE = 2 / 8f, CORE = 3 / 8f, DISC = 4 / 8f, BAND = 5 / 8f;

	/** Sets star_glow up to draw sprites ({@link #HALO} and the rest), if it can: false where there's no shader of the mod's own. */
	static boolean useSprites(boolean full) {
		return useGlow(GLOW_SPRITE, full);
	}

	/** Whether {@link #useSprites} would: the mod's shaders drawing ({@code full}) and star_glow loaded. */
	static boolean spritesReady(boolean full) {
		return full && glowShader != null;
	}

	static void register() {
		CoreShaderRegistrationCallback.EVENT.register(context -> {
			context.register(DefyingTheHeavens.id("star_surface"), DefaultVertexFormat.POSITION_COLOR_NORMAL, s -> shader = s);
			context.register(DefyingTheHeavens.id("star_glow"), DefaultVertexFormat.POSITION_TEX_COLOR, s -> glowShader = s);
		});
	}

	/**
	 * Draws with star_glow ({@code shape}: a corona or a glare) where it can: true when it's set; false (no shader of the mod's own here:
	 * a shader pack's own passes) and the caller uses the texture instead.
	 */
	private static boolean useGlow(float shape, boolean full) {
		if (!full || glowShader == null) return false;
		glowShader.safeGetUniform("GlowShape").set(shape);
		glowShader.safeGetUniform("GlowCorona").set((float) CORONA);
		RenderSystem.setShader(() -> glowShader);
		return true;
	}

	// --- Sizes ---

	/** A star's angular radius (radians) seen from {@code distance} (true blocks) off its middle. */
	static double angular(double radius, double distance) {
		return Math.asin(Math.min(1, radius / Math.max(distance, radius)));
	}

	/** Within this many of a star's radii, it and its planets show at their true size; by {@link #SPECK_AT} they are specks. */
	static final double TRUE_WITHIN = 8, SPECK_AT = 40;
	/** At {@link #SPECK_AT} radii and beyond, a body shows at this share of its true size. */
	private static final double SPECK_SHARE = 0.06;

	/**
	 * The share of its true size a body shows at, seen from {@code rho} of its star's radii off that star: the whole within
	 * {@link #TRUE_WITHIN}, falling smoothly (in log) to {@link #SPECK_SHARE} by {@link #SPECK_AT}, that share beyond.
	 * <p>
	 * Why (2026-11-23, my call against the brief's "the true angular radius for everything"): this realm's stars are vast beside the gaps
	 * between them (a sun of 900 at 16,000 blocks is 6 degrees across), so at their true size every neighbouring sun and its planets fill
	 * the sky as discs 20 to 135 px wide (astral:star partA's frames), where the brief wants a star "a speck" until one flies to it. Near
	 * a star, the size is the true one; flying in from afar, a speck grows smoothly into it, never jumping (a 1.07% step a tick grows the
	 * drawn size by at most some 4%). The user kept it (2026-11-24), with one's own system shown true throughout (AstralSky#ownSystem).
	 */
	static double sizeShare(double rho) {
		// Most bodies are far past SPECK_AT or within TRUE_WITHIN: no logarithms for them (this runs for every star and planet each frame).
		if (rho <= TRUE_WITHIN) return 1;
		if (rho >= SPECK_AT) return SPECK_SHARE;
		return Math.exp(LOG_SPECK_SHARE * smooth(LOG_TRUE_WITHIN, LOG_SPECK_AT, Math.log(rho)));
	}

	private static final double LOG_TRUE_WITHIN = Math.log(TRUE_WITHIN), LOG_SPECK_AT = Math.log(SPECK_AT), LOG_SPECK_SHARE = Math.log(SPECK_SHARE);

	/** Its radius on screen (px), {@code ppr} pixels to the radian at the screen's middle (never past a 1.45 rad half-angle). */
	static double screenRadius(double angular, double ppr) {
		return Math.tan(Math.min(angular, 1.45)) * ppr;
	}

	/** How much of a star {@code diameter} px across is its face: 0 the point alone, 1 the face alone. */
	static double faceShare(double diameter) {
		return smooth(POINT_ONLY, FACE_FULL, diameter);
	}

	/** How much of a face {@code facePx} in radius on screen is the real sphere (the rest, the soft disc). */
	static double sphereShare(double facePx) {
		return smooth(SPHERE_FROM, SPHERE_FULL, facePx);
	}

	// --- Small faces ---

	/**
	 * A star whose face is small on screen: drawn with all the others in one go ({@link #smallFaces}). {@code alpha}: its corona's share
	 * (handing over to the sphere's as the sphere comes in); {@code discAlpha}: its disc's, whole until the sphere is fully in (the sphere is
	 * laid over it with ordinary blending: faded out under it, the face's heart dipped to 75% midway, a grey disc in a bright rim:
	 * Checkpoint B, round 2's technical review).
	 */
	record Small(AstralPlanets.Star star, Vec3 offset, double angular, float alpha, float discAlpha) {}

	/**
	 * Every small face: their discs in one batch, then their coronas in another, each as the sphere's would be in size and colour. {@code ppr}:
	 * pixels to the radian (a small corona's gain goes by its face's size on screen).
	 */
	static void smallFaces(Matrix4f pose, List<Small> small, float seconds, boolean full, double ppr) {
		if (small.isEmpty()) return;
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		RenderSystem.disableCull();
		boolean sprites = useSprites(full);
		if (!sprites) {
			RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
			RenderSystem.setShaderTexture(0, discTexture());
		}
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		for (Small s : small) {
			Vec3 dir = s.offset.normalize();
			double shell = PlanetDraw.SHELL * 0.995;
			double size = 2 * Math.tan(Math.min(s.angular, 1.45)) * shell;
			// As the sphere's face: near-white at its heart, its colour toward the limb (the shape darkens the limb a little itself).
			float r = mix(1f, PlanetLooks.r(s.star.colour()), 0.3f), g = mix(0.985f, PlanetLooks.g(s.star.colour()), 0.3f),
					b = mix(0.95f, PlanetLooks.b(s.star.colour()), 0.3f);
			// Through star_glow the quad is 1.5 times the face, its soft edge straddling the limb (star_glow's small face).
			if (sprites) PlanetDraw.texturedQuad(buffer, pose, dir.scale(shell), size * 1.5, r * s.discAlpha, g * s.discAlpha, b * s.discAlpha, DISC);
			else PlanetDraw.texturedQuad(buffer, pose, dir.scale(shell), size, r, g, b, s.discAlpha);
		}
		BufferUploader.drawWithShader(buffer.end());
		boolean glow = useGlow(GLOW_CORONA, full);
		if (!glow) {
			RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
			RenderSystem.setShaderTexture(0, coronaTexture());
		}
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		for (Small s : small) {
			Vec3 dir = s.offset.normalize();
			double half = PlanetDraw.SHELL * 0.99 * Math.tan(Math.min(s.angular, 1.45)) * CORONA;
			float[] c = coronaColour(s.star);
			float k = coronaLight(c, 0.62f * s.alpha * coronaGain(screenRadius(s.angular, ppr)), glow);
			// As the sphere's corona (coronaLayers).
			turnedQuad(buffer, pose, dir.scale(PlanetDraw.SHELL * 0.99), half, seconds * 0.010 + s.star.index(), c[0] * k, c[1] * k, c[2] * k, 1);
		}
		BufferUploader.drawWithShader(buffer.end());
		RenderSystem.enableCull();
		RenderSystem.defaultBlendFunc();
	}

	/**
	 * The corona's light by its face's radius on screen (px): up to twice as bright while the face is tiny, so its streamers show as
	 * soon as there is a face (Checkpoint B, round 3's visual review), its own from a face 12 px in radius on. Never past that: brighter
	 * to 48 px, its edge read farther out the smaller the face, and the corona lost its one proportion (the brief's rule, 1.8 faces at
	 * 12 px against 1.45 from 60 on, the fixes' first captures).
	 */
	static float coronaGain(double facePx) {
		return (float) (1 + (1 - smooth(4, 12, facePx)));
	}

	/**
	 * A corona's light {@code k} as its vertices carry it, for colour {@code c}: halved through star_glow ({@code glow}: it doubles it back),
	 * and never past whole in any channel either way. A vertex's colour is bytes, and past 255 a channel wraps round: a small face's corona,
	 * brightened by {@link #coronaGain}, came out a deep violet (its red wrapped to a third, its blue held).
	 */
	private static float coronaLight(float[] c, float k, boolean glow) {
		float carried = glow ? k / 2 : k;
		return Math.min(carried, 0.999f / Math.max(c[0], Math.max(c[1], c[2])));
	}

	// --- The point of light ---

	/**
	 * The point's core: a small flat heart, so its middle pixel carries its brightness (on the glow texture a 3-px point's brightest pixel
	 * held under half of it, and the reds came out dimmer than the backdrop's brightest), at least 3 px across, carrying the face's light
	 * so the crossfade neither dims nor flares, never dimmer than {@code floor}. Into a batch of {@code sprites} (star_glow's {@link #CORE}),
	 * or else one drawn with {@link #pointTexture}.
	 */
	static void pointCore(BufferBuilder buffer, Matrix4f pose, AstralPlanets.Star star, Vec3 offset, double diameter, double ppr, float alpha, float floor,
			float near, boolean sprites) {
		if (alpha <= 0.004f) return;
		double distance = offset.length();
		Vec3 at = offset.scale(PlanetDraw.SHELL / distance);
		double d = Math.min(diameter, FACE_FULL);
		double sizePx = pointPx(d, near);
		float bright = (float) Math.max(floor, Math.min(0.74, 6.67 * d * d / (sizePx * sizePx) * 2.2)) * alpha;
		float r = PlanetLooks.r(star.colour()), g = PlanetLooks.g(star.colour()), b = PlanetLooks.b(star.colour());
		// Its colour toward white at the heart (a star's point reads white-hot, its colour in its halo).
		PlanetDraw.texturedQuad(buffer, pose, at, sizePx / ppr * PlanetDraw.SHELL, mix(r, 1, 0.45f) * bright, mix(g, 1, 0.45f) * bright, mix(b, 1, 0.45f) * bright,
				sprites ? CORE : 1);
	}

	/**
	 * A real star's point across (px): never under 3 (the backdrop's are a pixel or less, AstralSky#backdrop, so size alone tells), up to
	 * 4.5 for the nearer ones ({@code near}, 0 to 1: Checkpoint B round 2's visual review saw a thread of equal beads), and its face's
	 * size times 3 while it's a point.
	 */
	private static double pointPx(double diameter, float near) {
		return Math.max(3.0 + 1.5 * near, 3 * diameter);
	}

	/** A point's core texture, 32 square: flat to a fifth of its radius, falling softly to nothing at its edge (a wider flat heart read
	 * as a square, enlarged: round 2's visual review). */
	static ResourceLocation pointTexture() {
		if (point != null) return point;
		int size = 32;
		NativeImage image = new NativeImage(NativeImage.Format.RGBA, size, size, false);
		for (int y = 0; y < size; y++) {
			for (int x = 0; x < size; x++) {
				double u = (x + 0.5) / size * 2 - 1, v = (y + 0.5) / size * 2 - 1;
				double rr = Math.sqrt(u * u + v * v);
				double k = Math.pow(1 - smooth(0.2, 1.0, rr), 2);
				image.setPixelRGBA(x, y, PlanetPainter.abgr(1, 1, 1, k));
			}
		}
		point = register("astral/star_point", image);
		return point;
	}

	/**
	 * The point's halo in its colour and, where asked, its spikes: into a batch of {@code sprites} (star_glow's {@link #HALO} and {@link
	 * #SPIKE}) or else the glow texture's. {@code alpha}: the point's own share (its core and spikes, fading out as the face comes in);
	 * {@code haloAlpha}: the halo's, which stays through that crossfade and fades as the face grows on to AstralSky#HALO_UNTIL, so the light
	 * round the star hands over to the corona's instead of dropping (round 2's reviews: the halo gone before the corona showed, the star's
	 * own light dipped 22%, a bare dot for a few frames).
	 * <p>
	 * The halo is a far point's own, some 11 to 16 px across, until the face has grown into it; from then on it is the corona's size,
	 * {@link #CORONA} times the face, so the light round the star keeps the corona's proportions from a speck to the limb (Checkpoint B,
	 * round 3's visual review: kept at the point's largest, 63 px, it showed as a flat disc four to five faces wide round a small face).
	 */
	static void point(BufferBuilder buffer, Matrix4f pose, AstralPlanets.Star star, Vec3 offset, double diameter, double ppr, float alpha, float haloAlpha,
			float floor, float spikes, float near, boolean sprites) {
		double distance = offset.length();
		Vec3 at = offset.scale(PlanetDraw.SHELL / distance);
		double d = Math.min(diameter, FACE_FULL);
		double sizePx = pointPx(d, near);
		float level = (float) Math.max(floor, Math.min(0.74, 6.67 * d * d / (sizePx * sizePx) * 2.2));
		float bright = level * alpha, halo = level * haloAlpha;
		float r = PlanetLooks.r(star.colour()), g = PlanetLooks.g(star.colour()), b = PlanetLooks.b(star.colour());
		double haloPx = Math.max(pointPx(Math.min(diameter, POINT_ONLY), near) * 3.5, CORONA * diameter);
		if (halo > 0.004f) {
			PlanetDraw.texturedQuad(buffer, pose, at, haloPx / ppr * PlanetDraw.SHELL, r * halo * 0.26f, g * halo * 0.26f, b * halo * 0.26f, sprites ? HALO : 1);
		}
		if (spikes > 0.01f && bright > 0.004f) {
			// Faint diffraction spikes, four or six by the star, several times its point long, the glow's profile along each (shorter and
			// fainter, they couldn't be seen at a frame's size: round 2's visual review).
			int count = (star.index() & 1) == 0 ? 4 : 6;
			// As long as a far point's own (never growing with a face coming in: an approaching star's spikes grew to a 90 px cross). With
			// no cut at a tenth their soft ends show, so 3.6 times the point each way, not 5 (the same length to the eye as before).
			double spikeSize = pointPx(Math.min(diameter, POINT_ONLY), near) / ppr * PlanetDraw.SHELL;
			double length = spikeSize * (sprites ? 3.6 : 5.0), width = 1.1 / ppr * PlanetDraw.SHELL;
			double turn = (star.index() * 0.618034 % 1.0) * Math.PI;
			Vec3 view = at.normalize();
			Vec3 right = view.cross(new Vec3(0, 1, 0));
			if (right.lengthSqr() < 1e-6) right = view.cross(new Vec3(1, 0, 0));
			right = right.normalize();
			Vec3 up = right.cross(view).normalize();
			float k = bright * 0.65f * spikes;
			float a = sprites ? SPIKE : 1f;
			for (int i = 0; i < count / 2; i++) {
				double angle = turn + i * Math.PI / (count / 2);
				Vec3 along = right.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
				Vec3 across = right.scale(-Math.sin(angle)).add(up.scale(Math.cos(angle))).scale(width / 2);
				Vec3 p0 = at.subtract(along.scale(length)), p1 = at.add(along.scale(length));
				spikeVertex(buffer, pose, p0.subtract(across), 0, r * k, g * k, b * k, a);
				spikeVertex(buffer, pose, p1.subtract(across), 1, r * k, g * k, b * k, a);
				spikeVertex(buffer, pose, p1.add(across), 1, r * k, g * k, b * k, a);
				spikeVertex(buffer, pose, p0.add(across), 0, r * k, g * k, b * k, a);
			}
		}
	}

	private static void spikeVertex(BufferBuilder buffer, Matrix4f pose, Vec3 p, float u, float r, float g, float b, float a) {
		buffer.vertex(pose, (float) p.x, (float) p.y, (float) p.z).uv(u, 0.5f).color(r, g, b, a).endVertex();
	}

	// --- The face, the corona and the prominences ---

	/**
	 * A star near enough to show its face: {@code offset} from the eye to its centre (true blocks), {@code alpha} how much of it shows,
	 * {@code share} how far the face has come in from the point ({@link #faceShare}), {@code seconds} the clock its surface turns by;
	 * {@code full}: its face by the mod's own shader (else the soft disc). The current pose is the eye's rotation only.
	 */
	static void star(Matrix4f pose, AstralPlanets.Star star, double radius, Vec3 offset, double ppr, float alpha, double share, float seconds, boolean full) {
		double distance = offset.length();
		double scale = PlanetDraw.SHELL / distance;
		Vec3 centre = offset.scale(scale);
		Vec3 dir = offset.scale(1 / distance);
		double angular = angular(radius, distance);
		double facePx = screenRadius(angular, ppr);
		float a = (float) (alpha * share);
		if (a <= 0.004f || !onScreen(pose, dir, angular, ppr)) return;
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		if (full && shader != null) {
			face(pose, star, centre, radius * scale, facePx, a, seconds);
		} else {
			disc(pose, star, dir, angular, a);
		}
		// The corona over the face's edge as well as round it: its light softens the limb.
		coronaLayers(pose, star, dir, angular, a * coronaGain(facePx), seconds, full);
		if (distance < radius * PROMINENCE_REACH && facePx > 18) {
			prominences(pose, star, dir, angular, a * (float) smooth(18, 60, facePx), seconds, full);
		}
		RenderSystem.defaultBlendFunc();
	}

	/**
	 * Whether any of a star's face or corona can show in the frame: {@code dir} the way to it (under {@code pose}'s rotation),
	 * {@code angular} its face's half-angle, {@code ppr} pixels to the radian. Wholly out of view, none of it is drawn (its sphere alone
	 * is tens of thousands of points, and the sky's turned away from it in most views).
	 */
	private static boolean onScreen(Matrix4f pose, Vec3 dir, double angular, double ppr) {
		Minecraft mc = Minecraft.getInstance();
		int w = mc.getWindow().getWidth(), h = mc.getWindow().getHeight();
		if (w <= 0 || h <= 0 || ppr <= 0) return true;
		Vector4f v = pose.transform(new Vector4f((float) dir.x, (float) dir.y, (float) dir.z, 0));
		double length = Math.sqrt(v.x * v.x + v.y * v.y + v.z * v.z);
		if (length < 1e-6) return true;
		// The camera looks down -z: how far off the view's middle it lies, against the frame's corners and the corona's reach (and a
		// margin for the view widening as one flies or sprints: ppr is the settings' field of view).
		double off = Math.acos(Mth.clamp(-v.z / length, -1, 1));
		double frame = Math.atan(Math.hypot(w, h) / 2 / ppr);
		double reach = Math.atan(Math.tan(Math.min(angular, 1.45)) * CORONA);
		return off < frame + reach + 0.2;
	}

	/** The corona: two faint layers of its streamers turning opposite ways, out to CORONA times the face, in the star's colour. */
	private static void coronaLayers(Matrix4f pose, AstralPlanets.Star star, Vec3 dir, double angular, float alpha, float seconds, boolean full) {
		double half = PlanetDraw.SHELL * 0.99 * Math.tan(Math.min(angular, 1.45)) * CORONA;
		Vec3 at = dir.scale(PlanetDraw.SHELL * 0.99);
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		RenderSystem.disableCull();
		boolean glow = useGlow(GLOW_CORONA, full);
		if (!glow) {
			RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
			RenderSystem.setShaderTexture(0, coronaTexture());
		}
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		float[] c = coronaColour(star);
		float k = coronaLight(c, 0.62f * alpha, glow);
		// A second layer turning the other way, as light.
		turnedQuad(buffer, pose, at, half, seconds * 0.010 + star.index(), c[0] * k, c[1] * k, c[2] * k, 1);
		turnedQuad(buffer, pose, at, half * 0.93, -seconds * 0.007 + star.index() * 2.3, c[0] * k * 0.45f, c[1] * k * 0.45f, c[2] * k * 0.45f, 1);
		BufferUploader.drawWithShader(buffer.end());
		RenderSystem.enableCull();
	}

	/**
	 * A corona's colour: the star's own, paled toward a warm white (a sun's corona is pearly light). Run toward a saturated gold, its
	 * faint reaches read as a dull brown shell on the black (Checkpoint B, round 1's visual review: "a dull olive-brown band").
	 */
	private static float[] coronaColour(AstralPlanets.Star star) {
		float r = PlanetLooks.r(star.colour()), g = PlanetLooks.g(star.colour()), b = PlanetLooks.b(star.colour());
		return new float[] {mix(1f, r, 0.55f), mix(0.97f, g, 0.55f) * 0.96f, mix(0.9f, b, 0.55f) * 0.88f};
	}

	/** The face by the star_surface shader: a sphere at {@code centre} (shell, sky axes) of {@code radius}, its uniforms set from the star. */
	private static void face(Matrix4f pose, AstralPlanets.Star star, Vec3 centre, double radius, double facePx, float alpha, float seconds) {
		// Its detail is the shader's (per pixel), so the points only keep its outline round: within half a pixel at every size.
		int segments = facePx < 30 ? 24 : facePx < 120 ? 40 : facePx < 300 ? 64 : 112;
		long seed = seedOf(star);
		Vector4f c = pose.transform(new Vector4f((float) centre.x, (float) centre.y, (float) centre.z, 1));
		float r = PlanetLooks.r(star.colour()), g = PlanetLooks.g(star.colour()), b = PlanetLooks.b(star.colour());
		shader.safeGetUniform("StarCentre").set(c.x, c.y, c.z);
		shader.safeGetUniform("StarTime").set(seconds);
		shader.safeGetUniform("StarSeed").set((float) Math.floorMod(seed, 997L));
		shader.safeGetUniform("StarCells").set(CELLS);
		shader.safeGetUniform("StarCellPx").set((float) (facePx / CELLS));
		// White-hot at its heart for most stars, its colour showing at the limb (reddened) and in the corona. A red star (how far its red
		// passes its blue): a hot white-pink heart, a gentler limb and fainter cells (Checkpoint B, round 3's visual review: a pale pink
		// heart, a banded limb, a honeycomb of cells).
		float red = (float) smooth(0.4, 0.68, r - b);
		shader.safeGetUniform("StarHot").set(mix(mix(1f, r, 0.14f), 1f, red), mix(mix(0.97f, g, 0.14f), 0.94f, red), mix(mix(0.9f, b, 0.14f), 0.92f, red));
		shader.safeGetUniform("StarLimb").set(r, g * mix(0.72f, 0.82f, red), b * mix(0.42f, 0.6f, red));
		shader.safeGetUniform("StarGrain").set(1 - 0.55f * red);
		shader.safeGetUniform("StarCurve").set(mix(0.8f, 1.6f, red));
		// Its brightness held under white as it fills the view (round 3: up close at 45 degrees the face clipped to a flat white over some
		// 40% of the frame, its fall from heart to limb lost): from a face 150 px in radius to 0.84 by 450.
		shader.safeGetUniform("StarGain").set(1 - 0.16f * (float) smooth(150, 450, facePx));
		shader.safeGetUniform("StarAlpha").set(alpha);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.enableCull();
		RenderSystem.setShader(() -> shader);
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_NORMAL);
		int rows = segments / 2;
		float[] unit = unitSphere(segments);
		float cx = (float) centre.x, cy = (float) centre.y, cz = (float) centre.z, rr = (float) radius;
		for (int j = 0; j < rows; j++) {
			for (int i = 0; i < segments; i++) {
				// Counter-clockwise from outside, as the planets' spheres (PlanetDraw): up a latitude, along, back down.
				sphereVertex(buffer, pose, cx, cy, cz, rr, unit, (j * (segments + 1) + i) * 3);
				sphereVertex(buffer, pose, cx, cy, cz, rr, unit, ((j + 1) * (segments + 1) + i) * 3);
				sphereVertex(buffer, pose, cx, cy, cz, rr, unit, ((j + 1) * (segments + 1) + i + 1) * 3);
				sphereVertex(buffer, pose, cx, cy, cz, rr, unit, (j * (segments + 1) + i + 1) * 3);
			}
		}
		BufferUploader.drawWithShader(buffer.end());
	}

	private static void sphereVertex(BufferBuilder buffer, Matrix4f pose, float cx, float cy, float cz, float radius, float[] unit, int o) {
		float nx = unit[o], ny = unit[o + 1], nz = unit[o + 2];
		buffer.vertex(pose, cx + nx * radius, cy + ny * radius, cz + nz * radius).color(1f, 1f, 1f, 1f).normal(nx, ny, nz).endVertex();
	}

	/** The face's sphere sizes ({@link #face}'s segment counts), each one's unit points worked out once. */
	private static final int[] SPHERE_SEGMENTS = {24, 40, 64, 112};
	private static final float[][] UNIT_SPHERES = new float[SPHERE_SEGMENTS.length][];

	/**
	 * The unit sphere's points for {@code segments} round and half as many up, (segments + 1) to a row, x y z each: worked out the first
	 * time and kept (a near star's face is 18,000 to 51,000 points, and their sines and cosines each frame cost milliseconds).
	 */
	private static float[] unitSphere(int segments) {
		int slot = 0;
		while (slot < SPHERE_SEGMENTS.length - 1 && SPHERE_SEGMENTS[slot] != segments) slot++;
		float[] unit = UNIT_SPHERES[slot];
		if (unit != null && SPHERE_SEGMENTS[slot] == segments) return unit;
		int rows = segments / 2;
		unit = new float[(rows + 1) * (segments + 1) * 3];
		for (int j = 0; j <= rows; j++) {
			for (int i = 0; i <= segments; i++) {
				double lon = (i / (double) segments * 2 - 1) * Math.PI, lat = (j / (double) rows - 0.5) * Math.PI;
				int o = (j * (segments + 1) + i) * 3;
				unit[o] = (float) (Math.cos(lat) * Math.cos(lon));
				unit[o + 1] = (float) Math.sin(lat);
				unit[o + 2] = (float) (Math.cos(lat) * Math.sin(lon));
			}
		}
		if (SPHERE_SEGMENTS[slot] == segments) UNIT_SPHERES[slot] = unit;
		return unit;
	}

	/** The face as a soft disc (no shader of the mod's own): the star's face texture, its true size. */
	private static void disc(Matrix4f pose, AstralPlanets.Star star, Vec3 dir, double angular, float alpha) {
		double shell = PlanetDraw.SHELL * 0.995;
		double size = 2 * Math.tan(Math.min(angular, 1.45)) * shell;
		float r = PlanetLooks.r(star.colour()), g = PlanetLooks.g(star.colour()), b = PlanetLooks.b(star.colour());
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
		RenderSystem.setShaderTexture(0, discTexture());
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		PlanetDraw.texturedQuad(buffer, pose, dir.scale(shell), size, mix(1f, r, 0.3f), mix(0.985f, g, 0.3f), mix(0.95f, b, 0.3f), alpha);
		BufferUploader.drawWithShader(buffer.end());
	}

	/**
	 * Two to four loops of glowing gas on the limb, each rising and falling over 20 to 60 seconds, then rising elsewhere: soft ribbons in
	 * the star's own space, a little outside its edge as the eye sees it, faded to nothing at both feet. Each point of the arc has one
	 * side to it, shared by the two pieces that meet there (worked out piece by piece, neighbouring pieces left wedge gaps on one side and
	 * doubled light on the other: rows of dark and bright dots, Checkpoint B, round 3's reviews).
	 */
	private static void prominences(Matrix4f pose, AstralPlanets.Star star, Vec3 dir, double angular, float alpha, float seconds, boolean full) {
		if (alpha <= 0.01f) return;
		Vec3 u = dir.cross(new Vec3(0, 1, 0));
		if (u.lengthSqr() < 1e-6) u = dir.cross(new Vec3(1, 0, 0));
		u = u.normalize();
		Vec3 v = u.cross(dir).normalize();
		double limb = PlanetDraw.SHELL * 0.98 * Math.tan(Math.min(angular, 1.45));
		Vec3 centre = dir.scale(PlanetDraw.SHELL * 0.98);
		long seed = seedOf(star);
		int count = 2 + (int) Math.floorMod(seed >>> 11, 3L);
		float r = PlanetLooks.r(star.colour()), g = PlanetLooks.g(star.colour()), b = PlanetLooks.b(star.colour());
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		RenderSystem.disableCull();
		boolean sprites = useSprites(full);
		if (!sprites) {
			RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
			RenderSystem.setShaderTexture(0, bandTexture());
		}
		float shape = sprites ? BAND : 1f;
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		int steps = 24;
		Vec3[] arc = new Vec3[steps + 1], sides = new Vec3[steps + 1];
		float[] glow = new float[steps + 1];
		for (int i = 0; i < count; i++) {
			double period = 20 + unit(seed, i, 0) * 40;
			double t = seconds / period + unit(seed, i, 1);
			long cycle = (long) Math.floor(t);
			double life = Math.sin(Math.PI * (t - cycle));
			if (life < 0.02) continue;
			long which = i * 131L + cycle;
			double theta = unit(seed, which, 2) * Math.PI * 2;
			// Broad, low and soft: a cloud of glowing gas lifted off the limb, never a thin loop (hoops at first, then thin arches read as wire
			// loops: Checkpoint B's close sheets and round 1's visual review).
			double spread = 0.10 + 0.12 * unit(seed, which, 3);
			double height = (0.02 + 0.045 * unit(seed, which, 4)) * Math.pow(life, 0.8);
			double thick = limb * (0.08 + 0.05 * unit(seed, which, 5));
			float k = alpha * 0.42f * (float) Math.pow(life, 0.5);
			for (int s = 0; s <= steps; s++) {
				double q = s / (double) steps;
				double phi = theta + spread * (2 * q - 1);
				double reach = limb * (0.985 + height * Math.sin(Math.PI * q));
				arc[s] = centre.add(u.scale(Math.cos(phi) * reach)).add(v.scale(Math.sin(phi) * reach));
				// Its own glow, hottest at its crown, gone at both feet (cut square there: round 3's reviews).
				glow[s] = (float) ((0.75 + 0.25 * Math.sin(Math.PI * q)) * smooth(0, 0.22, q) * smooth(1, 0.78, q));
			}
			boolean whole = true;
			for (int s = 0; s <= steps && whole; s++) {
				// The side at each point from its two neighbours (the ends from their one), so the pieces meeting there share it.
				Vec3 along = arc[Math.min(steps, s + 1)].subtract(arc[Math.max(0, s - 1)]);
				Vec3 side = along.cross(dir);
				if (side.lengthSqr() < 1e-12) whole = false;
				else sides[s] = side.normalize().scale(thick);
			}
			if (!whole) continue;
			for (int s = 0; s < steps; s++) {
				// A deep orange-red (a prominence's hydrogen light): paler, it read as cream on the cream limb (round 2's visual review).
				float k0 = k * glow[s], k1 = k * glow[s + 1];
				float r0 = mix(r, 1f, 0.5f) * k0, g0 = g * 0.48f * k0, b0 = b * 0.22f * k0;
				float r1 = mix(r, 1f, 0.5f) * k1, g1 = g * 0.48f * k1, b1 = b * 0.22f * k1;
				// The ribbon's width across the band's profile, so only its cross-section is used.
				ribbonVertex(buffer, pose, arc[s].subtract(sides[s]), 0, r0, g0, b0, shape);
				ribbonVertex(buffer, pose, arc[s].add(sides[s]), 1, r0, g0, b0, shape);
				ribbonVertex(buffer, pose, arc[s + 1].add(sides[s + 1]), 1, r1, g1, b1, shape);
				ribbonVertex(buffer, pose, arc[s + 1].subtract(sides[s + 1]), 0, r1, g1, b1, shape);
			}
		}
		BufferUploader.drawWithShader(buffer.end());
		RenderSystem.enableCull();
	}

	private static void ribbonVertex(BufferBuilder buffer, Matrix4f pose, Vec3 p, float u, float r, float g, float b, float a) {
		buffer.vertex(pose, (float) p.x, (float) p.y, (float) p.z).uv(u, 0.5f).color(r, g, b, a).endVertex();
	}

	// --- The glare ---

	/** A star's glare to draw once the bodies are down: where it is (true blocks from the eye), its angle, how much of it shows. */
	record Glare(AstralPlanets.Star star, Vec3 offset, double angular, float alpha) {}

	/** A body that may hide part of a star: where it is from the eye (true blocks), and its radius. */
	record Shade(Vec3 offset, double radius) {}

	/**
	 * Each star's glare, in screen space round where it shows: wider and stronger the larger it shows, faded out as it leaves the screen,
	 * dimmed by the share of its disc the bodies in {@code shades} nearer than it hide (an eclipse).
	 */
	static void glares(Matrix4f pose, List<Glare> glares, List<Shade> shades) {
		if (glares.isEmpty()) return;
		Minecraft mc = Minecraft.getInstance();
		int w = mc.getWindow().getWidth(), h = mc.getWindow().getHeight();
		if (w <= 0 || h <= 0) return;
		double ppr = h / (2 * Math.tan(Math.toRadians(mc.options.fov().get()) / 2));
		Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
		VertexSorting sorting = RenderSystem.getVertexSorting();
		PoseStack view = RenderSystem.getModelViewStack();
		view.pushPose();
		view.setIdentity();
		RenderSystem.applyModelViewMatrix();
		RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0, w, h, 0, -1000, 1000), VertexSorting.ORTHOGRAPHIC_Z);
		try {
			RenderSystem.disableDepthTest();
			RenderSystem.depthMask(false);
			RenderSystem.disableCull();
			RenderSystem.enableBlend();
			RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
			// Glares are drawn only where the mod's shaders are (AstralSky: a star's glare goes with its full face).
			if (!useGlow(GLOW_GLARE, true)) {
				RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
				RenderSystem.setShaderTexture(0, glareTexture());
			}
			BufferBuilder buffer = Tesselator.getInstance().getBuilder();
			buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
			Matrix4f flat = new Matrix4f();
			for (Glare gl : glares) {
				double distance = gl.offset.length();
				Vector4f clip = new Vector4f((float) (gl.offset.x / distance * PlanetDraw.SHELL), (float) (gl.offset.y / distance * PlanetDraw.SHELL),
						(float) (gl.offset.z / distance * PlanetDraw.SHELL), 1);
				pose.transform(clip);
				projection.transform(clip);
				if (clip.w <= 0) continue; // behind the eye
				double sx = (clip.x / clip.w * 0.5 + 0.5) * w, sy = (0.5 - clip.y / clip.w * 0.5) * h;
				double facePx = screenRadius(gl.angular, ppr);
				// Off screen: gone once its face's edge and some way beyond is out of the frame.
				double outside = Math.max(Math.max(-sx, sx - w), Math.max(-sy, sy - h));
				double seen = 1 - smooth(0, facePx + 0.12 * w, outside);
				// Within 3 of its radii the glare floods, to its fullest at 1.6 where the heat burns (AstralRealm#STAR_HEAT): readable,
				// never white (its light is added on a dark sky, and the face it centres on is white already). Round 1's visual review saw
				// no flood beside the star at 1.7 radii: the near share raised from 0.22.
				double near = smooth(3.0, AstralRealm.STAR_HEAT, distance / gl.star.radius());
				float strength = (float) (gl.alpha * seen * (0.04 + 0.16 * smooth(6, 500, facePx) + 0.32 * near));
				if (strength <= 0.003f) continue;
				// The eclipse only for a glare that would show (its test is a few arcsines for every planet nearer than the star).
				strength *= (float) Math.pow(1 - Math.min(1, hidden(gl, shades)), 1.5);
				if (strength <= 0.003f) continue;
				double reach = Mth.clamp(facePx * 5 + 40, 40, 2.6 * Math.max(w, h));
				float r = PlanetLooks.r(gl.star.colour()), g = PlanetLooks.g(gl.star.colour()), b = PlanetLooks.b(gl.star.colour());
				float cr = mix(r, 1, 0.5f) * strength, cg = mix(g, 1, 0.5f) * strength, cb = mix(b, 1, 0.5f) * strength;
				// The glare's bright core (star_glow's weight for it, the vertices' alpha) eases off as the face grows large: a large face is
				// its own core, and the core laid over it clipped it to white (round 3: up close at 45 degrees).
				float core = (float) (1 - 0.7 * smooth(80, 400, facePx));
				buffer.vertex(flat, (float) (sx - reach), (float) (sy + reach), 0).uv(0, 1).color(cr, cg, cb, core).endVertex();
				buffer.vertex(flat, (float) (sx + reach), (float) (sy + reach), 0).uv(1, 1).color(cr, cg, cb, core).endVertex();
				buffer.vertex(flat, (float) (sx + reach), (float) (sy - reach), 0).uv(1, 0).color(cr, cg, cb, core).endVertex();
				buffer.vertex(flat, (float) (sx - reach), (float) (sy - reach), 0).uv(0, 0).color(cr, cg, cb, core).endVertex();
			}
			BufferUploader.drawWithShader(buffer.end());
		} finally {
			view.popPose();
			RenderSystem.applyModelViewMatrix();
			RenderSystem.setProjectionMatrix(projection, sorting);
			RenderSystem.defaultBlendFunc();
			RenderSystem.enableCull();
		}
	}

	/** The share of {@code glare}'s disc the nearer bodies in {@code shades} cover, from the overlap of their discs on the sky. */
	private static double hidden(Glare glare, List<Shade> shades) {
		double ds = glare.offset.length();
		Vec3 sd = glare.offset.scale(1 / ds);
		double a = glare.angular, covered = 0;
		for (Shade s : shades) {
			double dp = s.offset.length();
			if (dp >= ds || dp <= s.radius) continue;
			double bAng = Math.asin(Math.min(1, s.radius / dp));
			double gap = Math.acos(Mth.clamp(s.offset.scale(1 / dp).dot(sd), -1, 1));
			if (gap >= a + bAng) continue;
			covered += overlap(a, bAng, gap) / (Math.PI * a * a);
		}
		return covered;
	}

	/** The area two discs of radii {@code r1} and {@code r2} share, {@code d} apart (flat: the sky near them). */
	static double overlap(double r1, double r2, double d) {
		if (d >= r1 + r2) return 0;
		if (d <= Math.abs(r1 - r2)) return Math.PI * Math.min(r1, r2) * Math.min(r1, r2);
		double a = r1 * r1 * Math.acos(Mth.clamp((d * d + r1 * r1 - r2 * r2) / (2 * d * r1), -1, 1));
		double b = r2 * r2 * Math.acos(Mth.clamp((d * d + r2 * r2 - r1 * r1) / (2 * d * r2), -1, 1));
		double c = 0.5 * Math.sqrt(Math.max(0, (-d + r1 + r2) * (d + r1 - r2) * (d - r1 + r2) * (d + r1 + r2)));
		return a + b - c;
	}

	// --- The heat ---

	/**
	 * The HUD's layer of a star's heat: within 3 of its radii the screen's edges warm, in its colour run toward orange, shimmering slowly;
	 * at 1.6 (where it burns) they glow. Never a flash, never over the middle of the screen.
	 */
	static void heat(GuiGraphics graphics, float tickDelta) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.options.hideGui && !com.example.defyingtheheavens.DevTools.ENABLED || !ModDimensions.isSpace(mc.level.dimension())) return;
		AstralPlanets planets = AstralPlanets.get();
		if (planets == null || mc.gameRenderer.getMainCamera() == null) return;
		Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
		AstralPlanets.Star star = planets.nearestStar(eye);
		double q = star.pos().distanceTo(eye) / star.radius();
		double heat = smooth(3.0, AstralRealm.STAR_HEAT, q);
		if (heat <= 0.005) return;
		int w = graphics.guiWidth(), h = graphics.guiHeight();
		float t = (mc.level.getGameTime() + tickDelta) / 20f;
		float r = mix(PlanetLooks.r(star.colour()), 1f, 0.4f), g = mix(PlanetLooks.g(star.colour()), 0.55f, 0.5f), b = mix(PlanetLooks.b(star.colour()), 0.22f, 0.6f);
		double depth = Math.min(w, h) * (0.16 + 0.14 * heat);
		float edge = (float) (heat * 0.42);
		Matrix4f m = graphics.pose().last().pose();
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		RenderSystem.disableDepthTest();
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
		// Each edge in strips, its depth swaying slowly along it: the shimmer of hot air, a fifth of a second's sway at most.
		int strips = 24;
		for (int side = 0; side < 4; side++) {
			for (int i = 0; i < strips; i++) {
				double f0 = i / (double) strips, f1 = (i + 1) / (double) strips;
				double s0 = depth * (0.85 + 0.15 * Math.sin(t * 0.9 + f0 * 9 + side * 1.7)), s1 = depth * (0.85 + 0.15 * Math.sin(t * 0.9 + f1 * 9 + side * 1.7));
				float a0 = edge, a1 = edge;
				switch (side) {
					case 0 -> edgeQuad(buffer, m, f0 * w, 0, f1 * w, 0, f1 * w, s1, f0 * w, s0, r, g, b, a0, a1); // top
					case 1 -> edgeQuad(buffer, m, f1 * w, h, f0 * w, h, f0 * w, h - s0, f1 * w, h - s1, r, g, b, a1, a0); // bottom
					case 2 -> edgeQuad(buffer, m, 0, f1 * h, 0, f0 * h, s0, f0 * h, s1, f1 * h, r, g, b, a1, a0); // left
					default -> edgeQuad(buffer, m, w, f0 * h, w, f1 * h, w - s1, f1 * h, w - s0, f0 * h, r, g, b, a0, a1); // right
				}
			}
		}
		BufferUploader.drawWithShader(buffer.end());
		RenderSystem.defaultBlendFunc();
		RenderSystem.enableDepthTest();
	}

	/** A strip of an edge: its outer two corners at the glow's strength, its inner two clear. */
	private static void edgeQuad(BufferBuilder buffer, Matrix4f m, double x0, double y0, double x1, double y1, double x2, double y2, double x3, double y3,
			float r, float g, float b, float a0, float a1) {
		buffer.vertex(m, (float) x0, (float) y0, 0).color(r, g, b, a0).endVertex();
		buffer.vertex(m, (float) x1, (float) y1, 0).color(r, g, b, a1).endVertex();
		buffer.vertex(m, (float) x2, (float) y2, 0).color(r, g, b, 0f).endVertex();
		buffer.vertex(m, (float) x3, (float) y3, 0).color(r, g, b, 0f).endVertex();
	}

	// --- Textures ---

	/** The corona's streamers, 256 square: bright at the face's edge, falling away to nothing at CORONA times it, its rays uneven. */
	private static ResourceLocation coronaTexture() {
		if (corona != null) return corona;
		int size = 256;
		NativeImage image = new NativeImage(NativeImage.Format.RGBA, size, size, false);
		RandomSource random = RandomSource.create(0xC0A0L);
		int lobes = 9;
		double[] phase = new double[lobes], freq = new double[lobes], weight = new double[lobes];
		for (int i = 0; i < lobes; i++) {
			phase[i] = random.nextDouble() * Math.PI * 2;
			freq[i] = 6 + random.nextInt(18); // thin streamers, not a few broad lobes
			weight[i] = 0.4 + random.nextDouble() * 0.6;
		}
		for (int y = 0; y < size; y++) {
			for (int x = 0; x < size; x++) {
				double u = (x + 0.5) / size * 2 - 1, v = (y + 0.5) / size * 2 - 1;
				double rr = Math.sqrt(u * u + v * v), theta = Math.atan2(v, u);
				double inFaces = rr * CORONA; // in the face's radii
				double rays = 0, norm = 0;
				for (int i = 0; i < lobes; i++) {
					rays += weight[i] * (0.5 + 0.5 * Math.cos(theta * freq[i] + phase[i]));
					norm += weight[i];
				}
				rays /= norm;
				// Clear over the face but for a sliver at its edge (it softens the limb); outside, a thin bright rim falling fast, under a
				// wide faint skirt of streamers. Never brighter than the face's own limb (a ring brighter than the face read as a porthole:
				// partA's second frames).
				double k;
				double out = inFaces - 1;
				if (out < 0) {
					k = smooth(0.96, 1.0, inFaces) * 0.35;
				} else {
					// A soft rim no brighter than the face's limb (a bright ring read as the body dimmer: the user, "make the body of the sun
					// brighter"), and a faint skirt of thin streamers gone well before the texture's own fade (a broad skirt read as a grey
					// ghost disc, a brown one round a red star: partA's frames).
					// One smooth glow (no plateau, so no shell's edge shows), the rays only stirring it.
					k = (0.30 * Math.exp(-out / 0.10) + 0.13 * Math.exp(-out / 0.42)) * (0.78 + 0.22 * rays);
				}
				k *= 1 - smooth(0.78, 1.0, rr); // clear well inside the square's edge
				image.setPixelRGBA(x, y, PlanetPainter.abgr(1, 1, 1, Mth.clamp(k, 0, 1)));
			}
		}
		corona = register("astral/star_corona", image);
		return corona;
	}

	/** A prominence's cross-section, 64 by 4: a broad soft band across (u), clear at both edges (thin glow profiles read as wire). */
	private static ResourceLocation bandTexture() {
		if (band != null) return band;
		NativeImage image = new NativeImage(NativeImage.Format.RGBA, 64, 4, false);
		for (int x = 0; x < 64; x++) {
			double u = (x + 0.5) / 64 * 2 - 1;
			double k = Math.exp(-u * u / 0.22) * (1 - smooth(0.85, 1.0, Math.abs(u)));
			for (int y = 0; y < 4; y++) image.setPixelRGBA(x, y, PlanetPainter.abgr(1, 1, 1, k));
		}
		band = register("astral/star_band", image);
		return band;
	}

	/** A small face, 128 square: bright to near its edge, a gentle limb darkening, its edge soft over a pixel or so; clear outside. */
	private static ResourceLocation discTexture() {
		if (disc != null) return disc;
		int size = 128;
		NativeImage image = new NativeImage(NativeImage.Format.RGBA, size, size, false);
		for (int y = 0; y < size; y++) {
			for (int x = 0; x < size; x++) {
				double u = (x + 0.5) / size * 2 - 1, v = (y + 0.5) / size * 2 - 1;
				double rr = Math.sqrt(u * u + v * v);
				double mu = Math.sqrt(Math.max(0, 1 - Math.min(1, rr) * Math.min(1, rr)));
				// As the sphere's: a white-hot heart (the user, 2026-11-23: "make the body of the sun brighter") and a clearly warm limb over
				// its outer part (a flat white disc with a clean edge read as a sticker: Checkpoint B, round 1's visual review); its edge soft
				// over its outer 18% (a few pixels across, a hard edge read as a square, enlarged: round 2's).
				double k = 1 - 0.32 * (1 - mu) - 0.12 * (1 - mu) * (1 - mu);
				image.setPixelRGBA(x, y, PlanetPainter.abgr(k, k * (0.84 + 0.16 * mu), k * (0.66 + 0.34 * mu), smooth(1.0, 0.82, rr)));
			}
		}
		disc = register("astral/star_disc", image);
		return disc;
	}

	/** A glare, 256 square: a sharp core in a wide soft fall, clear at its edge. */
	private static ResourceLocation glareTexture() {
		if (glare != null) return glare;
		int size = 256;
		NativeImage image = new NativeImage(NativeImage.Format.RGBA, size, size, false);
		for (int y = 0; y < size; y++) {
			for (int x = 0; x < size; x++) {
				double u = (x + 0.5) / size * 2 - 1, v = (y + 0.5) / size * 2 - 1;
				double rr = Math.sqrt(u * u + v * v);
				double k = Math.pow(1 / (1 + Mth.square(rr / 0.06)), 0.9) * 0.8 + Math.exp(-rr * rr * 7) * 0.2;
				k *= 1 - smooth(0.6, 1.0, rr);
				image.setPixelRGBA(x, y, PlanetPainter.abgr(1, 1, 1, Mth.clamp(k, 0, 1)));
			}
		}
		glare = register("astral/star_glare", image);
		return glare;
	}

	private static ResourceLocation register(String path, NativeImage image) {
		DynamicTexture texture = new DynamicTexture(image);
		texture.setFilter(true, false);
		ResourceLocation id = DefyingTheHeavens.id(path);
		Minecraft.getInstance().getTextureManager().register(id, texture);
		return id;
	}

	// --- Helpers ---

	/** A camera-facing square of half-side {@code half} round {@code at}, turned {@code turn} radians about its middle. */
	private static void turnedQuad(BufferBuilder buffer, Matrix4f pose, Vec3 at, double half, double turn, float r, float g, float b, float a) {
		Vec3 view = at.normalize();
		Vec3 right = view.cross(new Vec3(0, 1, 0));
		if (right.lengthSqr() < 1e-6) right = view.cross(new Vec3(1, 0, 0));
		right = right.normalize();
		Vec3 up = right.cross(view).normalize();
		double c = Math.cos(turn), s = Math.sin(turn);
		Vec3 x = right.scale(c).add(up.scale(s)).scale(half), y = up.scale(c).subtract(right.scale(s)).scale(half);
		Vec3 p0 = at.subtract(x).subtract(y), p1 = at.add(x).subtract(y), p2 = at.add(x).add(y), p3 = at.subtract(x).add(y);
		buffer.vertex(pose, (float) p0.x, (float) p0.y, (float) p0.z).uv(0, 1).color(r, g, b, a).endVertex();
		buffer.vertex(pose, (float) p1.x, (float) p1.y, (float) p1.z).uv(1, 1).color(r, g, b, a).endVertex();
		buffer.vertex(pose, (float) p2.x, (float) p2.y, (float) p2.z).uv(1, 0).color(r, g, b, a).endVertex();
		buffer.vertex(pose, (float) p3.x, (float) p3.y, (float) p3.z).uv(0, 0).color(r, g, b, a).endVertex();
	}

	/** A number for each star, the same on every client of the realm (its place among them and the realm's seed). */
	private static long seedOf(AstralPlanets.Star star) {
		AstralPlanets planets = AstralPlanets.get();
		long h = (planets == null ? 0 : planets.seed()) ^ (star.index() * 0x9E3779B97F4A7C15L);
		h ^= h >>> 31;
		h *= 0xBF58476D1CE4E5B9L;
		return h ^ (h >>> 29);
	}

	/** A number from 0 to 1 for ({@code seed}, {@code a}, {@code b}). */
	private static double unit(long seed, long a, long b) {
		long h = seed ^ (a * 0xC2B2AE3D27D4EB4FL) ^ (b * 0x165667B19E3779F9L);
		h ^= h >>> 33;
		h *= 0xFF51AFD7ED558CCDL;
		h ^= h >>> 33;
		return (h >>> 11) / (double) (1L << 53);
	}

	static float mix(float a, float b, float t) {
		return a + (b - a) * t;
	}

	static double smooth(double from, double to, double x) {
		double t = Mth.clamp((x - from) / (to - from), 0, 1);
		return t * t * (3 - 2 * t);
	}

	private StarDraw() {}
}
