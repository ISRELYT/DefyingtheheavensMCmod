package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.AstralPlanets;
import com.example.defyingtheheavens.CorpseShape;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A Decaying Corpse Realm seen from afar (the Astral brief's Part F, §7.4): a fragment of a fallen True Immortal's body built from a few
 * smooth parts by its kind (capsules, knuckles, knobs, spars, a membrane), weathered bone from grey-white to old ivory, stained dark where
 * it rots, lit by its star (a lit side, a soft terminator, a dark side), turning about its length once a day as its land's day goes by
 * (AstralPlanets#corpseFace); a dim, cold teal corpse-light seeping from its cracks (the ghost path's colours: decay belongs to the dead),
 * so it never quite vanishes on its dark side and never outshines a real star; and its shield, a faint glassy dome, invisible face on, a
 * thin cold sheen at its rim. Its land on its upper face comes with its land (Part F's third stage).
 */
final class CorpseDraw {
	private CorpseDraw() {}

	/**
	 * A body in its own frame, made once (kept by the corpse's seed): triangles (every three vertices one, wound counter-clockwise from
	 * outside), x along its length from -0.5 to 0.5, y its land's up, z across; each vertex's normal, how stained it is (0 clean bone to 1
	 * rotted) and how near a crack (0 to 1); and the places its corpse-light seeps from (x, y, z, size).
	 */
	/** A body's triangles: their corners' places, normals, stains and cracks, its seeps, and which corners are bare bone (no land laid on). */
	private record Mesh(float[] pos, float[] normal, float[] stain, float[] crack, float[] seeps, boolean[] bare) {}

	private static final Map<Long, Mesh> MESHES = new HashMap<>();

	/** How far under its place a rib cage's floor is drawn in space (its lengths): its top at the keel's middle, under the ribs' roots. */
	private static final float FLOOR_SINK = 0.095f;

	/** Its coarse face (BoneFace#coarse) a tile some 0.7 of its length (as the fine face's, laid over its length's own measure). */
	private static final float COARSE_TILES = 1.4f;
	/** How strong its bold fissures' light is beside its fine cracks' (the seep's share: strong on its dark side, faint in the light). */
	private static final float COARSE_GLOW = 0.6f;

	/** Old ivory in the light, ash-grey where it rots; the corpse-light's cold teal (the Style Bible's ghost colours, never neon). */
	private static final float[] BONE = {0.86f, 0.82f, 0.72f}, ROT = {0.34f, 0.31f, 0.27f}, TEAL = {0.32f, 0.86f, 0.78f}, SHEEN = {0.62f, 0.86f, 0.96f};

	/**
	 * {@code corpse}, drawn at {@code offset} from the eye (as a planet is: AstralSky#universe), {@code length} long as drawn, its star the
	 * way {@code sun} from it (a unit; null adrift: no star), {@code alpha} of it shown (its fade in by size, the far systems' share).
	 */
	static void draw(Matrix4f pose, AstralPlanets.Corpse corpse, Vec3 offset, double length, Vec3 sun, double worldDay, float alpha) {
		Mesh mesh = MESHES.computeIfAbsent(corpse.seed(), s -> build(corpse));
		// Brought in to the sky's shell and shrunk alike, as a planet is (PlanetDraw#SHELL): at its true distance it lay past the far plane.
		double scale = Math.min(1, PlanetDraw.SHELL / offset.length());
		offset = offset.scale(scale);
		length *= scale;
		Vec3 x = corpse.axis(), y = AstralPlanets.corpseFace(corpse, worldDay), z = x.cross(y);
		// Its passes kept on the card (#Passes), lit by its star the way it lies in the body's own frame now: filled again as that turns.
		Vec3 local = sun == null ? null : new Vec3(sun.dot(x), sun.dot(y), sun.dot(z));
		Passes p = PASSES.computeIfAbsent(corpse.seed(), s -> new Passes());
		if (!p.filled) fillStill(p, mesh);
		if (!p.filled || turned(p.sun, local)) fillLit(p, corpse, mesh, local);
		p.filled = true;
		// Where it lies, how it's turned and its size, over the model-view the shader would have been given and the pose (the corners were
		// once laid through these by hand every frame).
		Matrix4f view = new Matrix4f(RenderSystem.getModelViewMatrix()).mul(pose).translate((float) offset.x, (float) offset.y, (float) offset.z)
				.mul(new Matrix4f((float) x.x, (float) x.y, (float) x.z, 0, (float) y.x, (float) y.y, (float) y.z, 0, (float) z.x, (float) z.y, (float) z.z, 0, 0, 0, 0, 1))
				.scale((float) length);
		Matrix4f projection = RenderSystem.getProjectionMatrix();
		RenderSystem.enableCull();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		// Its own depth while it's drawn (its parts lie over each other), cleared before and after so nothing else in the sky goes by it: the
		// mask on before the clear (a depth clear keeps to it; the sky's pass leaves it off: round 1's technical review, S5).
		RenderSystem.depthMask(true);
		RenderSystem.clear(256, Minecraft.ON_OSX);
		RenderSystem.enableDepthTest();
		RenderSystem.depthFunc(515);
		try {
			// Its bone's face (BoneFace: grain, fibres, fissures and hairlines; round 2's visual review: clean smooth bone from space), some
			// five tiles along its length; its stains its mesh's own. Its fade (alpha) in the shader's colour, not its corners'.
			RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
			RenderSystem.setShaderTexture(0, BoneFace.bone());
			BoneFace.prepare(BoneFace.bone());
			RenderSystem.setShaderColor(1, 1, 1, alpha);
			drawPass(p.bone, view, projection);
			// Its face as it reads from here (BoneFace#coarse: bold fissures, great stains of rot), some 1.4 tiles along its length, darkening
			// the bone by its colour (round 6's visual review: from space the bone clean; the fine face's cracks are too small to be seen
			// here): what's there times (1 - alpha + alpha x its colour), so a body faded in by its size darkens only as much as it shows.
			RenderSystem.depthMask(false);
			RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ZERO,
					GlStateManager.DestFactor.ONE);
			RenderSystem.setShaderTexture(0, BoneFace.coarse());
			BoneFace.prepare(BoneFace.coarse());
			RenderSystem.setShaderColor(alpha, alpha, alpha, alpha);
			drawPass(p.coarse, view, projection);
			// Its cracks' corpse-light, strong on its dark side, faint in the light (its light added; on its own depth: the same triangles);
			// its strength in its colour, not its alpha (vanilla's shader drops what's under a tenth: round 3's technical review, N14).
			RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE,
					GlStateManager.DestFactor.ZERO);
			RenderSystem.setShaderTexture(0, BoneFace.glow());
			BoneFace.prepare(BoneFace.glow());
			RenderSystem.setShaderColor(alpha, alpha, alpha, 1);
			drawPass(p.glow, view, projection);
			// And its bold fissures' light, seeping from them (BoneFace#coarseGlow; round 6's visual review: the corpse-light an even tint and
			// an edge, not a mist from cracks): its strength in the texture's colour and the seep's.
			RenderSystem.setShaderTexture(0, BoneFace.coarseGlow());
			BoneFace.prepare(BoneFace.coarseGlow());
			drawPass(p.coarseGlow, view, projection);
			RenderSystem.depthMask(true);
			RenderSystem.defaultBlendFunc();
			// Its land painted on its top face (the brief §7.4), over the bone where it lies, the bone itself past it.
			if (!p.landEmpty) {
				RenderSystem.depthMask(false);
				RenderSystem.setShaderTexture(0, PAINTINGS.computeIfAbsent(corpse.seed(), s -> paint(corpse)));
				RenderSystem.setShaderColor(1, 1, 1, alpha);
				drawPass(p.land, view, projection);
				RenderSystem.depthMask(true);
			}
		} finally {
			RenderSystem.setShaderColor(1, 1, 1, 1);
		}
		RenderSystem.clear(256, Minecraft.ON_OSX);
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		seeps(pose, mesh, offset, length, x, y, z, alpha);
		people(pose, corpse, offset, length, x, y, z, sun, alpha);
		shield(pose, corpse, offset, length, x, y, z, sun, worldDay, alpha);
		RenderSystem.defaultBlendFunc();
	}

	// --- Its passes on the card ---

	/**
	 * A body's passes kept on the card, by its seed (round 7's technical review, S19: four passes and its land laid through the pose by
	 * hand and sent afresh every frame, some 4.8 ms of every frame with a rib cage in view): its corners in its own frame, drawn where it
	 * lies by the model-view; the coarse face filled once, its bone, glows and land again only as its star turns in its frame.
	 */
	private static final class Passes {
		final VertexBuffer bone = new VertexBuffer(VertexBuffer.Usage.STATIC), coarse = new VertexBuffer(VertexBuffer.Usage.STATIC),
				glow = new VertexBuffer(VertexBuffer.Usage.STATIC), coarseGlow = new VertexBuffer(VertexBuffer.Usage.STATIC),
				land = new VertexBuffer(VertexBuffer.Usage.STATIC);
		/** Its star's way in its own frame as last filled (null adrift); whether filled at all; whether it has no land to lay on. */
		Vec3 sun;
		boolean filled, landEmpty;

		void close() {
			bone.close();
			coarse.close();
			glow.close();
			coarseGlow.close();
			land.close();
		}
	}

	private static final Map<Long, Passes> PASSES = new HashMap<>();

	/** Whether its star's way in its frame has turned since it was lit (some degree: a corpse turns once a day). */
	private static boolean turned(Vec3 was, Vec3 now) {
		if (was == null || now == null) return was != now;
		return was.dot(now) < 0.9998;
	}

	/** A pass kept on the card, drawn as vanilla draws what it's just been sent (BufferUploader#drawWithShader), under the shader set. */
	private static void drawPass(VertexBuffer pass, Matrix4f view, Matrix4f projection) {
		net.minecraft.client.renderer.ShaderInstance shader = RenderSystem.getShader();
		if (shader == null) return;
		pass.bind();
		pass.drawWithShader(view, projection, shader);
		VertexBuffer.unbind();
	}

	private static void upload(VertexBuffer pass, BufferBuilder buffer) {
		pass.bind();
		pass.upload(buffer.end());
		VertexBuffer.unbind();
	}

	/** Its coarse face's pass: the same whatever the light (white; its fade the shader's colour). */
	private static void fillStill(Passes p, Mesh mesh) {
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX_COLOR);
		for (int i = 0; i < mesh.pos.length / 3; i++) {
			float px = mesh.pos[i * 3], py = mesh.pos[i * 3 + 1], pz = mesh.pos[i * 3 + 2];
			buffer.vertex(px, py, pz).uv((px + pz * 0.4f) * COARSE_TILES, (py + pz) * COARSE_TILES).color(1f, 1f, 1f, 1f).endVertex();
		}
		upload(p.coarse, buffer);
	}

	/**
	 * Its passes by its star's light ({@code sun}: its way in the body's own frame; null adrift): its bone stained and lit, its cracks' and
	 * fissures' corpse-light strong on its dark side, and its land on its top face lit as the bone is (#landTriangle).
	 */
	private static void fillLit(Passes p, AstralPlanets.Corpse corpse, Mesh mesh, Vec3 sun) {
		int n = mesh.pos.length / 3;
		float[] lit = new float[n];
		for (int i = 0; i < n; i++) {
			// Lit by its star (a soft terminator: the light eased in over the edge), a little of the starlight round it on the dark side.
			double facing = sun == null ? -1 : mesh.normal[i * 3] * sun.x + mesh.normal[i * 3 + 1] * sun.y + mesh.normal[i * 3 + 2] * sun.z;
			lit[i] = (float) Mth.clamp((facing + 0.12) / 0.5, 0, 1);
		}
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX_COLOR);
		for (int i = 0; i < n; i++) {
			float px = mesh.pos[i * 3], py = mesh.pos[i * 3 + 1], pz = mesh.pos[i * 3 + 2];
			float light = 0.05f + 0.95f * lit[i], stain = mesh.stain[i], crack = mesh.crack[i];
			// A crack is a dark line in the light (Part F's first takes: the lit side read as smooth ivory) and its cold teal in the dark; the
			// dark side a faint cold teal all over, so it never quite vanishes (round 2's near takes by midnight: a black shape).
			float shade = light * (1 - 0.5f * crack), glow = 0.07f * (1 - lit[i]);
			float r = Mth.lerp(stain, BONE[0], ROT[0]) * shade + TEAL[0] * (crack * 0.22f + glow);
			float g = Mth.lerp(stain, BONE[1], ROT[1]) * shade + TEAL[1] * (crack * 0.22f + glow);
			float b = Mth.lerp(stain, BONE[2], ROT[2]) * shade + TEAL[2] * (crack * 0.22f + glow);
			buffer.vertex(px, py, pz).uv((px + pz * 0.4f) * 5, (py + pz) * 5).color(Math.min(1, r), Math.min(1, g), Math.min(1, b), 1f).endVertex();
		}
		upload(p.bone, buffer);
		buffer.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX_COLOR);
		for (int i = 0; i < n; i++) {
			float px = mesh.pos[i * 3], py = mesh.pos[i * 3 + 1], pz = mesh.pos[i * 3 + 2], seep = 0.08f + 0.72f * (1 - lit[i]);
			buffer.vertex(px, py, pz).uv((px + pz * 0.4f) * 5, (py + pz) * 5).color(TEAL[0] * seep, TEAL[1] * seep, TEAL[2] * seep, 1f).endVertex();
		}
		upload(p.glow, buffer);
		buffer.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX_COLOR);
		for (int i = 0; i < n; i++) {
			float px = mesh.pos[i * 3], py = mesh.pos[i * 3 + 1], pz = mesh.pos[i * 3 + 2], k = (0.08f + 0.72f * (1 - lit[i])) * COARSE_GLOW;
			buffer.vertex(px, py, pz).uv((px + pz * 0.4f) * COARSE_TILES, (py + pz) * COARSE_TILES).color(TEAL[0] * k, TEAL[1] * k, TEAL[2] * k, 1f).endVertex();
		}
		upload(p.coarseGlow, buffer);
		// Its land: the top-facing triangles (their normals within some 70 degrees of its land's up) with its painted land laid on them from
		// straight above (the frame's x and z its painting's u and v), lit as the bone is; transparent past the land, where the bone shows.
		buffer.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX_COLOR);
		List<CorpseShape.Ellipsoid> floors = CorpseShape.floors(corpse);
		int laid = 0;
		for (int t = 0; t + 2 < n; t += 3) {
			if (!landTriangle(mesh, floors, t)) continue;
			for (int k = 0; k < 3; k++) {
				int i = t + k;
				float px = mesh.pos[i * 3], py = mesh.pos[i * 3 + 1], pz = mesh.pos[i * 3 + 2], light = 0.05f + 0.95f * lit[i];
				buffer.vertex(px, py, pz).uv(px + 0.5f, pz + 0.5f).color(light, light, light, 1f).endVertex();
			}
			laid++;
		}
		p.landEmpty = laid == 0;
		if (p.landEmpty) buffer.end().release();
		else upload(p.land, buffer);
		p.sun = sun;
	}

	/**
	 * Whether triangle {@code t} takes its land: facing up, and not bare bone (a rib cage's keel and ribs, #build) over its floor, its sea's
	 * oval, where the floor shows the land beneath them; past the oval they take it (round 7's technical review, S22: the keel's ends,
	 * where its gate stands, and the ribs' land past the shore went unpainted).
	 */
	private static boolean landTriangle(Mesh mesh, List<CorpseShape.Ellipsoid> floors, int t) {
		if (mesh.normal[t * 3 + 1] < 0.35f || mesh.normal[(t + 1) * 3 + 1] < 0.35f || mesh.normal[(t + 2) * 3 + 1] < 0.35f) return false;
		if (!mesh.bare[t]) return true;
		float cx = (mesh.pos[t * 3] + mesh.pos[(t + 1) * 3] + mesh.pos[(t + 2) * 3]) / 3, cz = (mesh.pos[t * 3 + 2] + mesh.pos[(t + 1) * 3 + 2] + mesh.pos[(t + 2) * 3 + 2]) / 3;
		return !overFloor(floors, cx, cz);
	}

	/** Whether (x, z) of a body's frame lies over one of its floors' ovals (CorpseShape#floors). */
	private static boolean overFloor(List<CorpseShape.Ellipsoid> floors, double x, double z) {
		for (CorpseShape.Ellipsoid e : floors) {
			double u = (x - e.cx()) / e.rx(), v = (z - e.cz()) / e.rz();
			if (u * u + v * v < 1) return true;
		}
		return false;
	}

	// --- Its people's lights by night ---

	/** Where its people's lights lie on its body, by its seed: {x, its top's y, z, how bright} in its frame, four floats each. */
	private static final Map<Long, float[]> LIGHTS = new HashMap<>();
	/** Their warm colour (lamps and hearths, against the bone's cold teal). */
	private static final float[] HEARTH = {1.0f, 0.7f, 0.36f};

	/**
	 * Its people's lights by night (the brief §7.4; round 3's visual review: barely shown, one speck on a finger): on its land's night side,
	 * while its land faces the eye, a warm point of light at each of a few places its land could hold its people (#lightsOf). Not each of its
	 * villages and sects (the client doesn't know where they stand): lights of its people, not a map of them. None on one adrift (none live there).
	 */
	private static void people(Matrix4f pose, AstralPlanets.Corpse corpse, Vec3 offset, double length, Vec3 x, Vec3 y, Vec3 z, Vec3 sun, float alpha) {
		if (sun == null || corpse.adrift()) return;
		// By night on its land (the land's up turned from its star), seen from its land's side.
		float night = (float) Mth.clamp((-y.dot(sun) + 0.05) / 0.3, 0, 1);
		float facing = (float) Mth.clamp((y.dot(offset.normalize().scale(-1)) - 0.05) / 0.25, 0, 1);
		if (night * facing * alpha <= 0.01f) return;
		float[] lights = lightsOf(corpse);
		if (lights.length == 0) return;
		// Each place a town's lights, not a star's single point (round 4's takes: one faint point each read as an orange star behind it): a
		// soft glow round it, its bright heart, and three lesser lights about it; their light whole in their colour.
		double ppr = AstralSky.pixelsPerRadian(), far = offset.length();
		double core = Math.max(length * 0.008, far * 3.4 / ppr), halo = Math.max(length * 0.03, far * 12 / ppr);
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
		RenderSystem.setShaderTexture(0, PlanetTextures.glow());
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		for (int i = 0; i + 3 < lights.length; i += 4) {
			float k = lights[i + 3] * night * facing * alpha, heart = Math.min(1, k * 1.4f);
			Vec3 at = onTop(offset, length, x, y, z, lights[i], lights[i + 1], lights[i + 2]);
			PlanetDraw.texturedQuad(buffer, pose, at, halo, HEARTH[0] * k * 0.4f, HEARTH[1] * k * 0.4f, HEARTH[2] * k * 0.4f, 1f);
			PlanetDraw.texturedQuad(buffer, pose, at, core, HEARTH[0] * heart, HEARTH[1] * heart, HEARTH[2] * heart, 1f);
			for (int s = 0; s < 3; s++) {
				double a = i * 1.7 + s * 2.1, d = 0.005 + 0.0035 * s;
				Vec3 near = onTop(offset, length, x, y, z, lights[i] + (float) (Math.cos(a) * d), lights[i + 1], lights[i + 2] + (float) (Math.sin(a) * d));
				PlanetDraw.texturedQuad(buffer, pose, near, core * 0.7, HEARTH[0] * k * 0.8f, HEARTH[1] * k * 0.8f, HEARTH[2] * k * 0.8f, 1f);
			}
		}
		BufferUploader.drawWithShader(buffer.end());
	}

	/** The point (bx, top, bz) of a body's frame (its lengths) just over its top, drawn {@code length} long at {@code offset}. */
	private static Vec3 onTop(Vec3 offset, double length, Vec3 x, Vec3 y, Vec3 z, float bx, float top, float bz) {
		return offset.add(x.scale(bx * length)).add(y.scale((top + 0.004) * length)).add(z.scale(bz * length));
	}

	/** {@code c}'s people's lights (#people), found once: a place for every 2,600 blocks of its length (3 to 14), each 0.08 of it apart. */
	private static float[] lightsOf(AstralPlanets.Corpse c) {
		return LIGHTS.computeIfAbsent(c.seed(), s -> {
			RandomSource r = RandomSource.create(c.seed() ^ 0x1A7E5L);
			int want = Mth.clamp(c.landLength() / 2600, 3, 14);
			int lx = com.example.defyingtheheavens.CorpseLand.landX(c.index()), lz = com.example.defyingtheheavens.CorpseLand.landZ(c.index());
			List<float[]> out = new ArrayList<>();
			for (int tries = 0; tries < 500 && out.size() < want; tries++) {
				double bx = r.nextDouble() - 0.5, bz = r.nextDouble() - 0.5;
				int wx = Mth.floor(lx + bx * c.landLength()), wz = Mth.floor(lz + bz * c.landLength());
				// Where a village or a sect could stand (CorpseLand#mayStand), on dry land, out of the rot's barrens.
				if (com.example.defyingtheheavens.CorpseLand.depth(c, wx, wz) < com.example.defyingtheheavens.CorpseLand.STRUCTURE_IN) continue;
				if (com.example.defyingtheheavens.CorpseLand.shape(c, wx, wz).continents() < -0.11
						|| com.example.defyingtheheavens.CorpseLand.rot(c, wx, wz) > com.example.defyingtheheavens.CorpseLand.ROT_FROM - 0.05) continue;
				// Never over a floor's oval (a rib cage's sea), where its ribs are bare bone from here (round 7's technical review, S22: town
				// lights on bare ribs high over the dark sea): on the land painted past its shore.
				if (overFloor(CorpseShape.floors(c), bx, bz)) continue;
				boolean apart = true;
				for (float[] q : out) if (Math.hypot(q[0] - bx, q[2] - bz) < 0.08) apart = false;
				if (!apart) continue;
				double top = topOf(c, bx, bz);
				if (Double.isNaN(top)) continue;
				out.add(new float[] {(float) bx, (float) top, (float) bz, 0.55f + 0.45f * r.nextFloat()});
			}
			float[] flat = new float[out.size() * 4];
			for (int i = 0; i < out.size(); i++) System.arraycopy(out.get(i), 0, flat, i * 4, 4);
			return flat;
		});
	}

	/** The height of the top of {@code c}'s body over (bx, bz) of its frame (its lengths), or NaN where none lies. */
	private static double topOf(AstralPlanets.Corpse c, double bx, double bz) {
		double top = Double.NaN;
		for (CorpseShape.Part p : CorpseShape.of(c).body()) {
			double h = Double.NaN;
			if (p instanceof CorpseShape.Capsule k) {
				double dx = k.bx() - k.ax(), dz = k.bz() - k.az(), len2 = dx * dx + dz * dz;
				double t = len2 < 1e-12 ? 0 : Mth.clamp(((bx - k.ax()) * dx + (bz - k.az()) * dz) / len2, 0, 1);
				double px = k.ax() + dx * t - bx, pz = k.az() + dz * t - bz, rr = Mth.lerp(t, k.ra(), k.rb()), d2 = px * px + pz * pz;
				if (d2 < rr * rr) h = Mth.lerp(t, k.ay(), k.by()) + Math.sqrt(rr * rr - d2);
			} else if (p instanceof CorpseShape.Ellipsoid e) {
				double ux = (bx - e.cx()) / e.rx(), uz = (bz - e.cz()) / e.rz(), q = 1 - ux * ux - uz * uz;
				if (q > 0) h = e.cy() + e.ry() * Math.sqrt(q);
			} else if (p instanceof CorpseShape.Membrane m && CorpseShape.depth(m, bx, bz) > 0) {
				h = m.ry();
			}
			if (!Double.isNaN(h) && (Double.isNaN(top) || h > top)) top = h;
		}
		return top;
	}

	// --- Its land on its top face ---

	/** Each corpse's land seen from above (CorpseLand's big shape, as the planets' painters see theirs from orbit), by its seed. */
	private static final Map<Long, net.minecraft.resources.ResourceLocation> PAINTINGS = new HashMap<>();
	/** The painting's size (texels a side over the body's frame, -0.5 to 0.5 each way: some 50 ms to paint, once a corpse). */
	private static final int PAINT = 128;

	/** Leaving the world: every painted land goes, and every body's passes off the card. */
	static void clear() {
		var textures = Minecraft.getInstance().getTextureManager();
		for (net.minecraft.resources.ResourceLocation id : PAINTINGS.values()) textures.release(id);
		PAINTINGS.clear();
		MESHES.clear();
		LIGHTS.clear();
		List<Passes> kept = new ArrayList<>(PASSES.values());
		PASSES.clear();
		if (RenderSystem.isOnRenderThread()) kept.forEach(Passes::close);
		else RenderSystem.recordRenderCall(() -> kept.forEach(Passes::close));
		CorpseFlank.clear();
	}

	/** {@code corpse}'s land from above, painted once (the Seat's screen's map, G2b: the same painting its body wears in space), its size. */
	static net.minecraft.resources.ResourceLocation landPainting(AstralPlanets.Corpse corpse) {
		return PAINTINGS.computeIfAbsent(corpse.seed(), s -> paint(corpse));
	}

	static int paintingSize() {
		return PAINT;
	}

	/**
	 * {@code corpse}'s land from above, as a texture over its frame: its seas and ring lake and rivers water, its rot barrens ash, its essence
	 * hollows teal, its highlands bare stone, the rest green by its warmth and damp; nothing (clear) past its land's edge.
	 */
	private static net.minecraft.resources.ResourceLocation paint(AstralPlanets.Corpse c) {
		com.mojang.blaze3d.platform.NativeImage image = new com.mojang.blaze3d.platform.NativeImage(com.mojang.blaze3d.platform.NativeImage.Format.RGBA, PAINT, PAINT, false);
		double length = c.landLength();
		int lx = com.example.defyingtheheavens.CorpseLand.landX(c.index()), lz = com.example.defyingtheheavens.CorpseLand.landZ(c.index());
		for (int j = 0; j < PAINT; j++) {
			for (int i = 0; i < PAINT; i++) {
				int bx = Mth.floor(lx + ((i + 0.5) / PAINT - 0.5) * length), bz = Mth.floor(lz + ((j + 0.5) / PAINT - 0.5) * length);
				image.setPixelRGBA(i, j, landColour(c, bx, bz));
			}
		}
		net.minecraft.client.renderer.texture.DynamicTexture texture = new net.minecraft.client.renderer.texture.DynamicTexture(image);
		texture.setFilter(true, false);
		net.minecraft.resources.ResourceLocation id = com.example.defyingtheheavens.DefyingTheHeavens.id("corpse_land/" + c.index());
		Minecraft.getInstance().getTextureManager().register(id, texture);
		return id;
	}

	/** The colour of {@code c}'s land at (x, z) of its realm from above, as NativeImage keeps it (ABGR). */
	private static int landColour(AstralPlanets.Corpse c, int x, int z) {
		com.example.defyingtheheavens.CorpseLand.Shape s = com.example.defyingtheheavens.CorpseLand.shape(c, x, z);
		if (s.depth() < 0) return 0;
		double n = com.example.defyingtheheavens.CorpseNoise.noise2(c.seed() ^ 0x9A1L, x / 300.0, z / 300.0) - 0.5;
		double rot = com.example.defyingtheheavens.CorpseLand.rot(c, x, z), rotFrom = com.example.defyingtheheavens.CorpseLand.ROT_FROM;
		int rgb;
		// A rib cage's sunken sea lies in the cage's own shadow, dark (round 6's visual review: its clear blue, the loudest colour on the
		// sheet, cut by the ribs into panes, read as a tortoise's plated shell).
		boolean caged = c.kind() == AstralPlanets.CorpseKind.RIBS;
		if (s.continents() < -0.19) rgb = caged ? 0x10262B : 0x34586C;
		else if (s.continents() < -0.11 || !Double.isNaN(s.river()) && s.river() > 0.7) rgb = caged ? 0x1B343A : 0x4A7480;
		else if (com.example.defyingtheheavens.CorpseLand.hollowAt(c, x, z, 1.0) != null) rgb = 0x4E8E7A;
		else if (rot > rotFrom) rgb = 0x8A8478;
		else {
			// Its green muted toward the bone's palette (round 1's review: a saturated lawn green, the loudest thing on the body): greener the
			// damper, more olive the warmer and drier, as its biomes lean...
			float wet = c.wet(), warm = c.warm();
			double r = Mth.lerp(warm * (1 - wet), 0x56, 0x80), g = Mth.lerp(wet, 0x74, 0x6E), b = Mth.lerp(wet, 0x50, 0x4A);
			// ...its forests darker in patches...
			double forest = Mth.clamp((com.example.defyingtheheavens.CorpseNoise.noise2(c.seed() ^ 0x7A1L, x / 900.0, z / 900.0) - 0.5) * 4, 0, 1);
			r -= 16 * forest;
			g -= 10 * forest;
			b -= 12 * forest;
			// ...its highlands greying as they rise (gently: hard-edged grey read as coins stuck on the thigh's knobs)...
			double high = Mth.clamp((-s.erosion() - 0.3) / 0.35, 0, 1);
			r = Mth.lerp(high, r, 0x84);
			g = Mth.lerp(high, g, 0x86);
			b = Mth.lerp(high, b, 0x78);
			// ...and the rot staining it ash-brown as it nears its barrens.
			double stain = Mth.clamp((rot - (rotFrom - 0.16)) / 0.16, 0, 1) * 0.85;
			r = Mth.lerp(stain, r, 0x76);
			g = Mth.lerp(stain, g, 0x6C);
			b = Mth.lerp(stain, b, 0x60);
			rgb = (int) r << 16 | (int) g << 8 | (int) b;
		}
		int shade = (int) Math.round(n * 24);
		int r = Mth.clamp((rgb >> 16 & 255) + shade, 0, 255), g = Mth.clamp((rgb >> 8 & 255) + shade, 0, 255), b = Mth.clamp((rgb & 255) + shade, 0, 255);
		return 0xFF << 24 | b << 16 | g << 8 | r;
	}

	/**
	 * Under a shader pack by the full night, its body into the sky layer's alpha first (as a planet's disc: PlanetDraw#cover), so the pack's
	 * frame behind it, its stars, is laid back without them there (SkyLayer, sky_layer_cover).
	 */
	static void cover(Matrix4f pose, AstralPlanets.Corpse corpse, Vec3 offset, double length, double worldDay, float alpha) {
		net.minecraft.client.renderer.ShaderInstance solid = PlanetDraw.solidShader();
		if (solid == null) return;
		SkyLayer.noteCover();
		Mesh mesh = MESHES.computeIfAbsent(corpse.seed(), s -> build(corpse));
		double scale = Math.min(1, PlanetDraw.SHELL / offset.length());
		offset = offset.scale(scale);
		length *= scale;
		Vec3 x = corpse.axis(), y = AstralPlanets.corpseFace(corpse, worldDay), z = x.cross(y);
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.enableCull();
		RenderSystem.enableBlend();
		// planet_solid.json's blend set here too (vanilla skips a shader's blend that was the last one applied).
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
				GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
		RenderSystem.colorMask(false, false, false, true);
		try {
			RenderSystem.setShader(() -> solid);
			BufferBuilder buffer = Tesselator.getInstance().getBuilder();
			buffer.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
			for (int i = 0; i < mesh.pos.length / 3; i++) {
				float px = mesh.pos[i * 3], py = mesh.pos[i * 3 + 1], pz = mesh.pos[i * 3 + 2];
				double sx = offset.x + (x.x * px + y.x * py + z.x * pz) * length;
				double sy = offset.y + (x.y * px + y.y * py + z.y * pz) * length;
				double sz = offset.z + (x.z * px + y.z * py + z.z * pz) * length;
				buffer.vertex(pose, (float) sx, (float) sy, (float) sz).color(0, 0, 0, alpha).endVertex();
			}
			BufferUploader.drawWithShader(buffer.end());
		} finally {
			RenderSystem.colorMask(true, true, true, false); // the layer's own mask: its colours, not its alpha
			RenderSystem.defaultBlendFunc();
		}
	}

	/** The widest a seep of corpse-light is drawn (its body's lengths). */
	private static final float SEEP_MOST = 0.08f;

	/** Its corpse-light: soft cold teal light seeping from its cracks, added to what's behind (faint, by day and night alike). */
	private static void seeps(Matrix4f pose, Mesh mesh, Vec3 offset, double length, Vec3 x, Vec3 y, Vec3 z, float alpha) {
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		RenderSystem.disableCull();
		RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
		RenderSystem.setShaderTexture(0, PlanetTextures.glow());
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		for (int i = 0; i + 3 < mesh.seeps.length; i += 4) {
			// No larger than a knuckle's (round 3's visual review: a rib cage's floor, its seep as wide as the floor, laid a flat round teal
			// blob over one end of it by night).
			float px = mesh.seeps[i], py = mesh.seeps[i + 1], pz = mesh.seeps[i + 2], size = Math.min(mesh.seeps[i + 3], SEEP_MOST);
			Vec3 at = offset.add(x.scale(px * length)).add(y.scale(py * length)).add(z.scale(pz * length));
			// Soft and faint: the cracks' own glow carries the corpse-light now (round 2's visual review: these read as round dots).
			PlanetDraw.texturedQuad(buffer, pose, at, size * length * 1.4, TEAL[0] * 0.5f, TEAL[1] * 0.5f, TEAL[2] * 0.5f, 0.25f * alpha);
		}
		BufferUploader.drawWithShader(buffer.end());
		RenderSystem.enableCull();
	}

	/**
	 * Its shield (Corpse#shield, #shieldAcross, #shieldStraight: a capsule round its length, as wide as its body spreads): glass, invisible
	 * face on, a thin cold sheen at its rim alone (light added only where it's within some 17 degrees of edge on to the eye), fullest over
	 * its land and half as bright round under it. Round 1's review: a whole ball of the length's size round a thin body read as a specimen
	 * in a glass bubble. Round 3's: its sheen, the edge-on share to the fourth, laid a grey veil over all it held (the nebula washed out
	 * behind it, the horn's a dark ball, a planet); drawn over its land alone, seen from under a wing at its dusk it showed no rim at all.
	 * Round 7's visual review and the user ("fix the shield looking like an outline"): one even hairline round the whole fragment read as
	 * a drawn outline, not glass. So its sheen now builds softly from some third of the way in toward its rim (#RIM_FROM), as light on
	 * glass does, its face's middle still clear; drifts brighter and fainter along it, slowly, light on rippled glass; and where it
	 * mirrors its star to the eye, a soft glint ({@code sun}: the way to its star; null adrift, no glint).
	 */
	private static void shield(Matrix4f pose, AstralPlanets.Corpse corpse, Vec3 offset, double length, Vec3 x, Vec3 y, Vec3 z, Vec3 sun, double worldDay,
			float alpha) {
		double r = corpse.shieldAcross() / corpse.length() * length, h = corpse.shieldStraight() / corpse.length() * length;
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		RenderSystem.enableCull();
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
		// Fine enough round that its rim, a few degrees wide, runs on smooth wherever the eye is; all the way round.
		int cap = 16, straight = 16, round = 72, along = cap * 2 + straight;
		Vec3 eye = offset.scale(-1);
		// Its outline along its length (one rounded end, the straight stretch, the other end): {along, out, the normal's share along}.
		double[][] profile = new double[along + 1][];
		for (int i = 0; i <= along; i++) {
			if (i <= cap) {
				double t = -Math.PI / 2 + Math.PI / 2 * i / cap;
				profile[i] = new double[] {-h + r * Math.sin(t), r * Math.cos(t), Math.sin(t)};
			} else if (i < cap + straight) {
				profile[i] = new double[] {-h + 2 * h * (i - cap) / straight, r, 0};
			} else {
				double t = Math.PI / 2 * (i - cap - straight) / cap;
				profile[i] = new double[] {h + r * Math.sin(t), r * Math.cos(t), Math.sin(t)};
			}
		}
		// Its points: along its outline, all the way round (phi from one side through its land's up, the other side and under it back).
		Vec3[][] at = new Vec3[along + 1][round + 1], normal = new Vec3[along + 1][round + 1];
		float[][] sheen = new float[along + 1][round + 1];
		for (int i = 0; i <= along; i++) {
			double[] p = profile[i];
			double out = Math.sqrt(Math.max(0, 1 - p[2] * p[2]));
			for (int j = 0; j <= round; j++) {
				double phi = Math.PI * 2 * j / round;
				Vec3 around = z.scale(Math.cos(phi)).add(y.scale(Math.sin(phi)));
				at[i][j] = x.scale(p[0]).add(around.scale(p[1]));
				normal[i][j] = x.scale(p[2]).add(around.scale(out)).normalize();
				Vec3 toEye = eye.subtract(at[i][j]).normalize();
				float edge = (float) (1 - Math.abs(normal[i][j].dot(toEye)));
				// Soft from a third of the way in, fullest at the rim (squared: the face's middle near clear).
				float rim = (float) Mth.clamp((edge - RIM_FROM) / (1 - RIM_FROM), 0, 1);
				rim = rim * rim * (3 - 2 * rim);
				rim *= rim;
				float foot = (float) Mth.clamp(Math.sin(phi) / 0.3, 0, 1);
				// Light on rippled glass: slow broad swells along it and round it, drifting with the day.
				double t = worldDay * 0.0021;
				float ripple = (float) (0.7 + 0.3 * Math.sin(p[0] / Math.max(1e-6, length) * 17 + phi * 3 + t)
						* Math.sin(p[0] / Math.max(1e-6, length) * 7 - phi * 2 - t * 0.6));
				// Its star mirrored to the eye: a soft glint where the shield's normal lies halfway between them.
				float glint = 0;
				if (sun != null) {
					Vec3 half = toEye.add(sun).normalize();
					double k = Math.max(0, normal[i][j].dot(half));
					glint = (float) Math.pow(k, 60) * 0.5f;
				}
				sheen[i][j] = (rim * 0.2f * ripple + glint) * alpha * (0.45f + 0.55f * foot * foot * (3 - 2 * foot));
			}
		}
		for (int i = 0; i < along; i++) {
			for (int j = 0; j < round; j++) {
				int[][] corners = {{i, j}, {i + 1, j}, {i + 1, j + 1}, {i, j + 1}};
				// Wound counter-clockwise seen from outside (its outer face toward the eye, culled from within).
				// (By its diagonals: at its ends a quad's two corners meet.)
				Vec3 p0 = at[i][j], p1 = at[i + 1][j], p2 = at[i + 1][j + 1], p3 = at[i][j + 1];
				boolean outward = p2.subtract(p0).cross(p3.subtract(p1)).dot(normal[i][j].add(normal[i + 1][j + 1])) > 0;
				for (int k = 0; k < 4; k++) {
					int[] c = corners[outward ? k : 3 - k];
					Vec3 p = offset.add(at[c[0]][c[1]]);
					buffer.vertex(pose, (float) p.x, (float) p.y, (float) p.z).color(SHEEN[0], SHEEN[1], SHEEN[2], sheen[c[0]][c[1]]).endVertex();
				}
			}
		}
		BufferUploader.drawWithShader(buffer.end());
	}

	/**
	 * Where the shield's sheen begins: one less the share of it facing the eye (0.35: from some 50 degrees off face on; at 0.7, within some
	 * 17 degrees of edge on, it was a hairline: round 7's visual review).
	 */
	private static final double RIM_FROM = 0.35;

	/** A corpse too small to show its shape: a speck of bone light (into the sky's glow batch: AstralSky#universe). */
	static void dot(BufferBuilder buffer, Matrix4f pose, Vec3 offset, double pixels, double ppr, float alpha) {
		// On the sky's shell, as a planet's dot (PlanetDraw#dot).
		double size = Math.max(1.4, pixels) * 2.2 / ppr * PlanetDraw.SHELL;
		PlanetDraw.texturedQuad(buffer, pose, offset.normalize().scale(PlanetDraw.SHELL), size, BONE[0] * 0.7f, BONE[1] * 0.7f, BONE[2] * 0.7f, alpha);
	}

	// --- The body, by kind ---

	/** The body of {@code corpse}, made from its kind's parts and its own seed. */
	private static Mesh build(AstralPlanets.Corpse corpse) {
		// Its kind's parts (CorpseShape: the same its land is made from), in their order (the cracks' random draws follow it).
		Builder b = new Builder(RandomSource.create(corpse.seed() ^ 0xB0E5L), corpse.decay());
		// A rib cage's keel and ribs bare bone, no land laid on them (round 7's takes: painted as the land, the ribs went into a green plate
		// with the sea, segmented, only their bare ends showing, as a centipede's legs): each a pale arc from the keel over its dark sea.
		boolean ribs = corpse.kind() == AstralPlanets.CorpseKind.RIBS;
		for (CorpseShape.Part p : CorpseShape.of(corpse).body()) {
			b.bare = ribs;
			if (p instanceof CorpseShape.Capsule c) b.capsule(c.ax(), c.ay(), c.az(), c.bx(), c.by(), c.bz(), c.ra(), c.rb());
			else if (p instanceof CorpseShape.Ellipsoid e) b.ellipsoid(e.cx(), e.cy(), e.cz(), e.rx(), e.ry(), e.rz());
			else if (p instanceof CorpseShape.Membrane m) b.membrane(m.rx(), m.ry(), m.rz(), m.one(), m.two());
		}
		// A hollow's floor (a rib cage's sunken sea: its land paints it), after the body (its cracks' draws after the body's); drawn here
		// sunk under the keel, so the ribs arch over it whole (round 7b's takes: over the keel, it hid the ribs' inner halves, their outer
		// ends showing at its shore as hooks). Only here: the land is its own height, and the flank lays the floor at the cliffs' foot.
		b.bare = false;
		for (CorpseShape.Ellipsoid e : CorpseShape.floors(corpse)) b.ellipsoid(e.cx(), e.cy() - (ribs ? FLOOR_SINK : 0), e.cz(), e.rx(), e.ry(), e.rz());
		return b.mesh();
	}

	/** Makes a body's triangles from smooth parts, staining them as they go. */
	private static final class Builder {
		private final List<float[]> verts = new ArrayList<>();
		private final List<float[]> seeps = new ArrayList<>();
		private final RandomSource random;
		private final float decay;
		private final long noiseSeed;
		/** What's made now is bare bone: no land laid on it (#landOnTop). */
		boolean bare;

		Builder(RandomSource random, float decay) {
			this.random = random;
			this.decay = decay;
			this.noiseSeed = random.nextLong();
		}

		/** A tapered capsule from (ax, ay, az), radius {@code ra}, to (bx, by, bz), radius {@code rb}, its ends rounded. */
		void capsule(float ax, float ay, float az, float bx, float by, float bz, float ra, float rb) {
			Vec3 a = new Vec3(ax, ay, az), c = new Vec3(bx, by, bz);
			Vec3 d = c.subtract(a);
			double len = d.length();
			if (len < 1e-6) {
				sphere(ax, ay, az, Math.max(ra, rb));
				return;
			}
			Vec3 w = d.scale(1 / len);
			Vec3 u = Math.abs(w.y) < 0.9 ? w.cross(new Vec3(0, 1, 0)).normalize() : w.cross(new Vec3(1, 0, 0)).normalize();
			Vec3 v = w.cross(u);
			// As few points as keep it round at the sizes it's seen (a rib cage is some fifty of these).
			int seg = Math.max(ra, rb) > 0.05f ? 14 : 10, rings = len > Math.max(ra, rb) * 3 ? 3 : 2;
			// The tube.
			for (int k = 0; k < rings; k++) {
				double t0 = k / (double) rings, t1 = (k + 1) / (double) rings;
				double r0 = Mth.lerp(t0, ra, rb), r1 = Mth.lerp(t1, ra, rb);
				Vec3 p0 = a.add(d.scale(t0)), p1 = a.add(d.scale(t1));
				for (int i = 0; i < seg; i++) {
					double a0 = i * Math.PI * 2 / seg, a1 = (i + 1) * Math.PI * 2 / seg;
					Vec3 n00 = u.scale(Math.cos(a0)).add(v.scale(Math.sin(a0))), n01 = u.scale(Math.cos(a1)).add(v.scale(Math.sin(a1)));
					quad(p0.add(n00.scale(r0)), n00, p0.add(n01.scale(r0)), n01, p1.add(n01.scale(r1)), n01, p1.add(n00.scale(r1)), n00);
				}
			}
			cap(a, w.scale(-1), u, v, ra);
			cap(c, w, u, v, rb);
			// A crack or two along it, where its corpse-light seeps.
			int cracks = random.nextFloat() < 0.6f ? 1 : 0;
			for (int k = 0; k < cracks; k++) {
				double t = random.nextDouble(), ang = random.nextDouble() * Math.PI * 2;
				Vec3 n = u.scale(Math.cos(ang)).add(v.scale(Math.sin(ang)));
				Vec3 at = a.add(d.scale(t)).add(n.scale(Mth.lerp(t, ra, rb) * 1.02));
				seeps.add(new float[] {(float) at.x, (float) at.y, (float) at.z, (float) (Mth.lerp(t, ra, rb) * (1.2 + random.nextDouble()))});
			}
		}

		/** A rounded end: half a sphere of radius {@code r} at {@code at}, facing {@code out}. */
		private void cap(Vec3 at, Vec3 out, Vec3 u, Vec3 v, double r) {
			int seg = r > 0.05 ? 14 : 10, rows = 3;
			for (int j = 0; j < rows; j++) {
				double l0 = j / (double) rows * Math.PI / 2, l1 = (j + 1) / (double) rows * Math.PI / 2;
				for (int i = 0; i < seg; i++) {
					double a0 = i * Math.PI * 2 / seg, a1 = (i + 1) * Math.PI * 2 / seg;
					Vec3 n00 = dir(out, u, v, l0, a0), n01 = dir(out, u, v, l0, a1), n11 = dir(out, u, v, l1, a1), n10 = dir(out, u, v, l1, a0);
					// Wound from outside whichever end it is (the far end's ring runs the other way round).
					if (out.dot(u.cross(v)) > 0) quad(at.add(n00.scale(r)), n00, at.add(n01.scale(r)), n01, at.add(n11.scale(r)), n11, at.add(n10.scale(r)), n10);
					else quad(at.add(n00.scale(r)), n00, at.add(n10.scale(r)), n10, at.add(n11.scale(r)), n11, at.add(n01.scale(r)), n01);
				}
			}
		}

		private static Vec3 dir(Vec3 out, Vec3 u, Vec3 v, double lat, double ang) {
			return u.scale(Math.cos(ang) * Math.cos(lat)).add(v.scale(Math.sin(ang) * Math.cos(lat))).add(out.scale(Math.sin(lat)));
		}

		/** A ball of radius {@code r} (a knuckle, a knob). */
		void sphere(float cx, float cy, float cz, float r) {
			ellipsoid(cx, cy, cz, r, r, r);
		}

		/** An ellipsoid with half-widths (rx, ry, rz) (a palm). */
		void ellipsoid(float cx, float cy, float cz, float rx, float ry, float rz) {
			int seg = 16, rows = 10;
			for (int j = 0; j < rows; j++) {
				double l0 = Math.PI * (j / (double) rows - 0.5), l1 = Math.PI * ((j + 1) / (double) rows - 0.5);
				for (int i = 0; i < seg; i++) {
					double a0 = i * Math.PI * 2 / seg, a1 = (i + 1) * Math.PI * 2 / seg;
					Vec3[] p = new Vec3[4], n = new Vec3[4];
					double[][] corners = {{l0, a0}, {l1, a0}, {l1, a1}, {l0, a1}};
					for (int k = 0; k < 4; k++) {
						double cl = Math.cos(corners[k][0]), sl = Math.sin(corners[k][0]), co = Math.cos(corners[k][1]), so = Math.sin(corners[k][1]);
						p[k] = new Vec3(cx + rx * cl * co, cy + ry * sl, cz + rz * cl * so);
						n[k] = new Vec3(cl * co / rx, sl / ry, cl * so / rz).normalize();
					}
					// Up a meridian, then along: counter-clockwise from outside.
					quad(p[0], n[0], p[1], n[1], p[2], n[2], p[3], n[3]);
				}
			}
			if (random.nextFloat() < 0.5f) {
				double ang = random.nextDouble() * Math.PI * 2;
				seeps.add(new float[] {cx + rx * (float) Math.cos(ang), cy + ry * 0.3f, cz + rz * (float) Math.sin(ang), Math.max(rx, rz) * 1.4f});
			}
		}

		/** A membrane: a thin sheet between the root and two spars' joints and tips, both sides. */
		void membrane(float rx, float ry, float rz, float[] one, float[] two) {
			Vec3 root = new Vec3(rx, ry - 0.005, rz);
			Vec3 m1 = new Vec3(one[3], one[4] - 0.005, one[5]), t1 = new Vec3(one[0], one[1] - 0.005, one[2]);
			Vec3 m2 = new Vec3(two[3], two[4] - 0.005, two[5]), t2 = new Vec3(two[0], two[1] - 0.005, two[2]);
			Vec3 up = new Vec3(0, 1, 0), down = new Vec3(0, -1, 0);
			tri(root, up, m2, up, m1, up);
			tri(m1, up, m2, up, t2, up);
			tri(m1, up, t2, up, t1, up);
			tri(root, down, m1, down, m2, down);
			tri(m1, down, t2, down, m2, down);
			tri(m1, down, t1, down, t2, down);
			seeps.add(new float[] {(float) (m1.x + m2.x) / 2, 0, (float) (m1.z + m2.z) / 2, 0.08f});
		}

		private void quad(Vec3 a, Vec3 na, Vec3 b, Vec3 nb, Vec3 c, Vec3 nc, Vec3 d, Vec3 nd) {
			tri(a, na, b, nb, c, nc);
			tri(a, na, c, nc, d, nd);
		}

		private void tri(Vec3 a, Vec3 na, Vec3 b, Vec3 nb, Vec3 c, Vec3 nc) {
			add(a, na);
			add(b, nb);
			add(c, nc);
		}

		private void add(Vec3 p, Vec3 n) {
			// Stained where it rots (a slow pattern over the body, more of it the more decayed), and a faint crack-light now and then.
			double s = noise(p.x * 9, p.y * 9, p.z * 9) * 0.65 + noise(p.x * 23, p.y * 23, p.z * 23) * 0.35;
			float stain = (float) Mth.clamp((s - (1 - decay * 0.85)) * 3.2, 0, 0.85);
			double k = noise(p.x * 31 + 7, p.y * 31, p.z * 31 - 3);
			float crack = (float) Mth.clamp(1 - Math.abs(k - 0.5) * 14, 0, 1);
			verts.add(new float[] {(float) p.x, (float) p.y, (float) p.z, (float) n.x, (float) n.y, (float) n.z, stain, crack, bare ? 1 : 0});
		}

		/** Smooth value noise in 0..1 (a lattice of hashed corners, eased between). */
		private double noise(double x, double y, double z) {
			int ix = Mth.floor(x), iy = Mth.floor(y), iz = Mth.floor(z);
			double fx = x - ix, fy = y - iy, fz = z - iz;
			double ux = fx * fx * (3 - 2 * fx), uy = fy * fy * (3 - 2 * fy), uz = fz * fz * (3 - 2 * fz);
			double c000 = hash(ix, iy, iz), c100 = hash(ix + 1, iy, iz), c010 = hash(ix, iy + 1, iz), c110 = hash(ix + 1, iy + 1, iz);
			double c001 = hash(ix, iy, iz + 1), c101 = hash(ix + 1, iy, iz + 1), c011 = hash(ix, iy + 1, iz + 1), c111 = hash(ix + 1, iy + 1, iz + 1);
			double x00 = Mth.lerp(ux, c000, c100), x10 = Mth.lerp(ux, c010, c110), x01 = Mth.lerp(ux, c001, c101), x11 = Mth.lerp(ux, c011, c111);
			return Mth.lerp(uz, Mth.lerp(uy, x00, x10), Mth.lerp(uy, x01, x11));
		}

		private double hash(int x, int y, int z) {
			long h = noiseSeed ^ x * 0x9E3779B97F4A7C15L ^ y * 0xC2B2AE3D27D4EB4FL ^ z * 0x165667B19E3779F9L;
			h ^= h >>> 31;
			h *= 0xBF58476D1CE4E5B9L;
			h ^= h >>> 29;
			return (h >>> 11) * 0x1.0p-53;
		}

		Mesh mesh() {
			int n = verts.size();
			float[] pos = new float[n * 3], normal = new float[n * 3], stain = new float[n], crack = new float[n];
			boolean[] bare = new boolean[n];
			for (int i = 0; i < n; i++) {
				float[] v = verts.get(i);
				pos[i * 3] = v[0];
				pos[i * 3 + 1] = v[1];
				pos[i * 3 + 2] = v[2];
				normal[i * 3] = v[3];
				normal[i * 3 + 1] = v[4];
				normal[i * 3 + 2] = v[5];
				stain[i] = v[6];
				crack[i] = v[7];
				bare[i] = v[8] > 0;
			}
			float[] s = new float[seeps.size() * 4];
			for (int i = 0; i < seeps.size(); i++) System.arraycopy(seeps.get(i), 0, s, i * 4, 4);
			return new Mesh(pos, normal, stain, crack, s, bare);
		}
	}
}
