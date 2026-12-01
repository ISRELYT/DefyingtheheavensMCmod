package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.AstralPlanets;
import com.example.defyingtheheavens.CorpseLand;
import com.example.defyingtheheavens.CorpseNoise;
import com.example.defyingtheheavens.CorpseShape;
import com.example.defyingtheheavens.DefyingTheHeavens;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * A corpse realm's flank seen from its land's edge (the brief §7.5: "through it you see the fragment's flank curving away beneath you, and
 * the stars"): the body's round parts near the eye made smooth at the land's own size (tubes and balls: the body's model for space,
 * CorpseDraw, is a few great facets that size), wearing the bone's own weathered face (BoneFace, two texels a block), lit by the corpse's
 * star as it lies in the land's own axes, hazed far off.
 * <p>
 * The land lies on each part's top face out to where the part's side turns down past {@link #EDGE_UP} (CorpseShape#INSET), and its cliffs
 * stand on the bone there: so each part is set with that line at the cliffs' foot, and drawn from it down round its underside and up to it
 * on the far side (its top band, under the land, left out), its flank falling away beneath. Drawn in the sky's pass with a depth of its own,
 * so the land drawn after hides it all but past the edge; shrunk about the eye alike (every direction kept) to lie inside the far plane.
 * <p>
 * Its shape made once and kept ({@link Passes#shape}), made again only when the eye has gone {@link #REMAKE_AFTER} blocks (round 2's
 * technical review: made afresh every frame, tens of thousands of points a frame near a rib cage's edge); its three passes kept on the card
 * and drawn from there, filled again only as what they show changes (round 6's technical review, S18: filled and sent afresh every frame,
 * up to 705,000 vertices a frame, some 3 to 9 ms of every frame over most of a large land): the bone's when its star has turned a little,
 * the air's light or its fog's colour changed, the glow's when the air's light did, the crazing's with its shape alone.
 */
final class CorpseFlank {
	/** Drawn to one within this of the land's edge (blocks, in or out); of a part, its stretch within this of the eye. */
	private static final double FROM = 1200, AROUND = 1600;
	/**
	 * The air's haze over it far off (the fog's colour laid over it, none within HAZE_FROM blocks, HAZE at most by HAZE_FROM + HAZE_SPAN):
	 * how deep it falls away (round 5's visual review: by day the hand's flank read as a flat plain level with the grass). Reckoned from
	 * where it was made (the eye some 32 blocks off at most, over a haze of 2,400).
	 */
	private static final double HAZE_FROM = 120, HAZE_SPAN = 2400;
	private static final float HAZE = 0.5f;
	/** Where the land's edge lies on a part: its side's normal this far up (CorpseShape#INSET 0.4: the edge at 0.6 of its half-width, so 0.8). */
	private static final double EDGE_UP = 0.8;
	/** How far from the eye the nearest of it is drawn (blocks: inside the far plane at the shortest view distance; it's all shrunk alike). */
	private static final double REACH = 96;
	/** Made again once the eye has gone this far (blocks) from where it was made. */
	private static final double REMAKE_AFTER = 32;
	/** Its bone's pass filled again once the fog's colour has changed this much (the haze is half of it at most: a step never seen). */
	private static final float FOG_STEP = 0.02f;
	/**
	 * Its bone's face (BoneFace: grained, fibred ivory, fissures and hairlines; round 2's visual review: the bone block's stripes read as a
	 * sand dune), a tile every TILE blocks (two texels a block), and its cracks' corpse-light laid over it, faint by day and plain by night
	 * (by night the flank was a featureless dark mass).
	 */
	private static final double TILE = 256;
	/**
	 * Its cracks' light by day and by night, and how much of it is gone 1,200 blocks off (round 3's visual review: by night its lines far
	 * outshone the stars at 0.85; its farthest broke into dotted rows).
	 */
	private static final float GLOW_DAY = 0.06f, GLOW_NIGHT = 0.42f, GLOW_FAR = 0.7f;
	/** The crazing (BoneFace#fine): how dark it lays its lines, a tile every TILE / CRAZE_TILES blocks (32: eight texels a block). */
	private static final float CRAZE = 0.45f, CRAZE_TILES = 8;
	private static final float[] BONE = {1.0f, 0.98f, 0.95f}, ROT = {0.45f, 0.41f, 0.37f}, TEAL = {0.32f, 0.86f, 0.78f};

	/**
	 * The flank's shape as last made: for which corpse, from where, on what ground; its reach; each corner's place (from that eye, so a float
	 * holds it), its normal, its stains (how stained, how yellowed) and its texel on the bone's face.
	 */
	private record Shape(int corpse, long seed, Vec3 eye, double groundY, double farthest, float[] at, float[] normal, float[] stain, float[] uv,
			int corners) {}

	/** Its three passes on the card as last filled, and what they were filled for. */
	private static final class Passes {
		final VertexBuffer bone = new VertexBuffer(VertexBuffer.Usage.STATIC), crazing = new VertexBuffer(VertexBuffer.Usage.STATIC),
				glow = new VertexBuffer(VertexBuffer.Usage.STATIC);
		Shape shape;
		/** The bone's: its star's way (in the land's axes; null adrift), the air's light, the fog's colour it's hazed into. */
		Vec3 sun;
		float ambient = -1;
		float[] fog;
		/** The glow's: the air's light. */
		float glowAmbient = -1;

		void close() {
			bone.close();
			crazing.close();
			glow.close();
		}
	}

	private static Passes passes;

	/** Dev (the harness's cost runs, [DTH-NOFLANK]): no flank drawn at all. */
	static volatile boolean devNoFlank;
	/** Dev (the harness's cost runs, [DTH-FLANKTIMES]): each making and filling's time logged. */
	static volatile boolean devTimes;

	/**
	 * Corpse {@code c}'s flank under its land's edge near {@code eye}, the cliffs' foot at {@code groundY}, its star the way {@code sun} lies
	 * in the land's axes (a unit; null adrift), {@code day} how much of the day's light is in the air (0 night to 1: the bright air under the
	 * shield lights its shadowed side a little, a cold sky's light; round 2's takes: by day its underside was black).
	 */
	static void draw(Matrix4f pose, AstralPlanets.Corpse c, Vec3 eye, double groundY, Vec3 sun, float day) {
		if (devNoFlank || Math.abs(CorpseLand.depth(c, eye.x, eye.z)) > FROM) return;
		float ambient = 0.07f + 0.28f * day;
		// The air's haze laid over it far off, in the fog's own colour (the land's far ground fades into it alike).
		float[] fog = RenderSystem.getShaderFogColor();
		if (passes == null) passes = new Passes();
		Passes p = passes;
		Shape s = p.shape;
		boolean reshaped = s == null || s.corpse() != c.index() || s.seed() != c.seed() || s.eye().distanceToSqr(eye) > REMAKE_AFTER * REMAKE_AFTER
				|| Math.abs(s.groundY() - groundY) > 0.5;
		long t0 = devTimes ? System.nanoTime() : 0;
		if (reshaped) {
			s = make(c, eye, groundY);
			p.shape = s;
			if (s.corners() > 0) fillCrazing(p, s);
		}
		if (s.corners() == 0) return;
		long t1 = devTimes ? System.nanoTime() : 0;
		boolean relit = reshaped || turned(p.sun, sun) || Math.abs(p.ambient - ambient) > 0.01f || fogChanged(p.fog, fog);
		if (relit) fillBone(p, s, sun, ambient, fog);
		if (reshaped || Math.abs(p.glowAmbient - ambient) > 0.01f) fillGlow(p, s, day, ambient);
		if (devTimes && (reshaped || relit)) {
			DefyingTheHeavens.LOGGER.info("[DTH-FLANK] {} corners: {} {} ms, filled {} ms", s.corners(), reshaped ? "made" : "kept",
					String.format("%.2f", (t1 - t0) / 1e6), String.format("%.2f", (System.nanoTime() - t1) / 1e6));
		}
		// From where it was made to the eye, all shrunk alike about the eye to lie inside the far plane; the model-view the shader would have
		// been given, the pose over it (the corners were once laid through the pose by hand, then drawn under the model-view as it stood).
		double scale = Math.min(1, REACH / (s.farthest() + s.eye().distanceTo(eye)));
		Matrix4f view = new Matrix4f(RenderSystem.getModelViewMatrix()).mul(pose).scale((float) scale)
				.translate((float) (s.eye().x - eye.x), (float) (s.eye().y - eye.y), (float) (s.eye().z - eye.z));
		Matrix4f projection = RenderSystem.getProjectionMatrix();
		RenderSystem.enableCull();
		RenderSystem.disableBlend();
		// A depth of its own: the mask on first (a depth clear keeps to the mask, and the sky's pass leaves it off: round 1's review, S5).
		RenderSystem.depthMask(true);
		RenderSystem.clear(256, Minecraft.ON_OSX);
		RenderSystem.enableDepthTest();
		RenderSystem.depthFunc(515);
		RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
		RenderSystem.setShaderTexture(0, BoneFace.bone());
		BoneFace.prepare(BoneFace.bone());
		drawPass(p.bone, view, projection);
		// A finer crazing over it (round 4's visual review: close to, the cracks were wide soft bands beside the blocks' sharp pixels, "dried
		// mud more than bone"), darkening by its colour (on its own depth: the same corners); far off its mipmaps lay it as a faint even
		// grey. Not by its alpha nor faded by the corners' distance (round 5's technical review, S15: the corners lie tens to hundreds of
		// blocks apart, so it lay in bands, and vanilla's cut of a faint alpha broke its lines into dashes).
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.ZERO, com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
				com.mojang.blaze3d.platform.GlStateManager.SourceFactor.ZERO, com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE);
		RenderSystem.depthMask(false);
		RenderSystem.setShaderTexture(0, BoneFace.fine());
		BoneFace.prepare(BoneFace.fine());
		drawPass(p.crazing, view, projection);
		// Its cracks' corpse-light over it, its light added (on its own depth: the same corners, so only where it shows).
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.SRC_ALPHA, com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE,
				com.mojang.blaze3d.platform.GlStateManager.SourceFactor.ONE, com.mojang.blaze3d.platform.GlStateManager.DestFactor.ZERO);
		RenderSystem.depthMask(false);
		// Into a shader pack's sky layer (SkyLayer: its alpha the cover over the pack's frame) its light alone, the flank's cover kept.
		boolean layer = SkyLayer.drawing();
		if (layer) RenderSystem.colorMask(true, true, true, false);
		RenderSystem.setShaderTexture(0, BoneFace.glow());
		BoneFace.prepare(BoneFace.glow());
		drawPass(p.glow, view, projection);
		if (layer) RenderSystem.colorMask(true, true, true, true);
		RenderSystem.depthMask(true);
		// Its depth gone again, so the land drawn after lies over it wherever the land is.
		RenderSystem.clear(256, Minecraft.ON_OSX);
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
	}

	/** A pass kept on the card, drawn as vanilla draws what it's just been sent (BufferUploader#drawWithShader), under the shader set. */
	private static void drawPass(VertexBuffer pass, Matrix4f view, Matrix4f projection) {
		ShaderInstance shader = RenderSystem.getShader();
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

	/** The bone's pass: each corner lit by its star as it lies now, hazed far off into the fog's colour. */
	private static void fillBone(Passes p, Shape s, Vec3 sun, float ambient, float[] fog) {
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		float[] at = s.at(), n = s.normal(), stain = s.stain(), uv = s.uv(), rgb = new float[3];
		for (int v = 0; v < s.corners(); v++) {
			float x = at[v * 3], y = at[v * 3 + 1], z = at[v * 3 + 2];
			lit(rgb, n[v * 3], n[v * 3 + 1], n[v * 3 + 2], stain[v * 2], stain[v * 2 + 1], sun, ambient);
			float h = HAZE * (float) Mth.clamp((Math.sqrt(x * x + y * y + z * z) - HAZE_FROM) / HAZE_SPAN, 0, 1);
			buffer.vertex(x, y, z).uv(uv[v * 2], uv[v * 2 + 1])
					.color(Mth.lerp(h, rgb[0], fog[0]), Mth.lerp(h, rgb[1], fog[1]), Mth.lerp(h, rgb[2], fog[2]), 1f).endVertex();
		}
		upload(p.bone, buffer);
		p.sun = sun;
		p.ambient = ambient;
		p.fog = new float[] {fog[0], fog[1], fog[2]};
	}

	/** The crazing's pass: its texels eight to the bone's, at one strength. */
	private static void fillCrazing(Passes p, Shape s) {
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		float[] at = s.at(), uv = s.uv();
		for (int v = 0; v < s.corners(); v++) {
			buffer.vertex(at[v * 3], at[v * 3 + 1], at[v * 3 + 2]).uv(uv[v * 2] * CRAZE_TILES, uv[v * 2 + 1] * CRAZE_TILES).color(CRAZE, CRAZE, CRAZE, 1f)
					.endVertex();
		}
		upload(p.crazing, buffer);
	}

	/** The cracks' glow pass: faint by day, plain by night. */
	private static void fillGlow(Passes p, Shape s, float day, float ambient) {
		float glowing = Mth.lerp(day, GLOW_NIGHT, GLOW_DAY);
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		float[] at = s.at(), uv = s.uv();
		for (int v = 0; v < s.corners(); v++) {
			float x = at[v * 3], y = at[v * 3 + 1], z = at[v * 3 + 2];
			// Fainter the farther (round 3's visual review: far off its lines broke into dotted rows, far brighter than the stars), its
			// strength in its colour, not its alpha (vanilla's shader drops what's under a tenth: round 3's technical review, N14).
			float k = glowing * (float) (1 - GLOW_FAR * Mth.clamp((Math.sqrt(x * x + y * y + z * z) - 200) / 1000, 0, 1));
			buffer.vertex(x, y, z).uv(uv[v * 2], uv[v * 2 + 1]).color(TEAL[0] * k, TEAL[1] * k, TEAL[2] * k, 1f).endVertex();
		}
		upload(p.glow, buffer);
		p.glowAmbient = ambient;
	}

	/**
	 * A corner's colour: stained where it rots and yellowed where it's old, lit by its star by its normal; its shadowed side by the air's
	 * light, by day a cold sky's, and a faint cold teal, so it never goes quite black against the void.
	 */
	private static void lit(float[] out, float nx, float ny, float nz, float stain, float aged, Vec3 sun, float ambient) {
		double facing = sun == null ? -1 : nx * sun.x + ny * sun.y + nz * sun.z;
		float lit = (float) Mth.clamp((facing + 0.12) / 0.5, 0, 1), light = ambient + (1 - ambient) * lit, dark = 1 - lit;
		// The sky's light is cold: the shadowed side a little bluer.
		out[0] = Mth.lerp(stain, BONE[0], ROT[0]) * light * (1 - 0.12f * dark) + TEAL[0] * 0.05f * dark;
		out[1] = Mth.lerp(stain, BONE[1], ROT[1]) * (1 - 0.06f * aged) * light * (1 - 0.05f * dark) + TEAL[1] * 0.05f * dark;
		out[2] = Mth.lerp(stain, BONE[2], ROT[2]) * (1 - 0.2f * aged) * light + TEAL[2] * 0.05f * dark;
	}

	/** Leaving the world: the kept flank goes, its passes off the card. */
	static void clear() {
		Passes p = passes;
		passes = null;
		if (p == null) return;
		if (RenderSystem.isOnRenderThread()) p.close();
		else RenderSystem.recordRenderCall(p::close);
	}

	/** Whether the star's way has turned since (a third of a degree: some second of its day). */
	private static boolean turned(Vec3 was, Vec3 now) {
		if (was == null || now == null) return was != now;
		return was.dot(now) < 0.99998;
	}

	/** Whether the fog's colour has changed since the bone was hazed into it. */
	private static boolean fogChanged(float[] was, float[] now) {
		if (was == null) return true;
		for (int i = 0; i < 3; i++) {
			if (Math.abs(was[i] - now[i]) > FOG_STEP) return true;
		}
		return false;
	}

	/** The land's frame in the world, the eye, the corpse's seed. */
	private record Frame(double lx, double lz, double length, double groundY, Vec3 eye, long seed) {
		double x(double bx) {
			return lx + bx * length;
		}

		double z(double bz) {
			return lz + bz * length;
		}
	}

	/** Corners as they're made: their places (from the eye), normals, stains and texels, growing. */
	private static final class Corners {
		float[] at = new float[3 * 4096];
		float[] normal = new float[3 * 4096];
		float[] stain = new float[2 * 4096];
		float[] uv = new float[2 * 4096];
		int count;

		void add(float[] v) {
			if (count * 3 + 3 > at.length) {
				at = java.util.Arrays.copyOf(at, at.length * 2);
				normal = java.util.Arrays.copyOf(normal, normal.length * 2);
				stain = java.util.Arrays.copyOf(stain, stain.length * 2);
				uv = java.util.Arrays.copyOf(uv, uv.length * 2);
			}
			System.arraycopy(v, 0, at, count * 3, 3);
			System.arraycopy(v, 3, normal, count * 3, 3);
			System.arraycopy(v, 6, stain, count * 2, 2);
			System.arraycopy(v, 8, uv, count * 2, 2);
			count++;
		}

		void quad(float[] a, float[] b, float[] c, float[] d) {
			add(a);
			add(b);
			add(c);
			add(d);
		}
	}

	/** A ball to draw: where and how big; a joint's twin (two capsules' ends at the very same place and size) is drawn once. */
	private record Ball(float cx, float cz, float rx, float ry, float rz) {}

	private static Shape make(AstralPlanets.Corpse c, Vec3 eye, double groundY) {
		CorpseShape.Body body = CorpseShape.of(c);
		Frame f = new Frame(CorpseLand.landX(c.index()), CorpseLand.landZ(c.index()), c.landLength(), groundY, eye, c.seed());
		Corners out = new Corners();
		// Each part near enough (its nearest point within AROUND of the eye), and how far its farthest lies, to shrink it all inside the far
		// plane. A capsule's ends: where two capsules meet at a joint with their two balls the very same (a hand's fingers' joints, a thigh's
		// shaft's middle, a wing's spars' roots, each rib pair's root), drawn once, with the later part's face as before; where they differ a
		// little (a horn's joints, a rib's, a thumb's: round 7's technical review, N53) both are drawn, as before.
		double farthest = 1;
		int index = 0;
		java.util.Map<Ball, double[]> balls = new java.util.LinkedHashMap<>();
		for (CorpseShape.Part p : body.body()) {
			// Each part's face shifted its own way (its tile's repeat never in line with the next part's: round 4's visual review).
			double[] shift = {(index * 0.618034) % 1.0, (index * 0.414214) % 1.0};
			index++;
			double[] reach = reach(p, f);
			if (reach == null || reach[0] > AROUND) continue;
			farthest = Math.max(farthest, reach[1]);
			if (p instanceof CorpseShape.Capsule k) {
				tube(out, f, k, shift);
				balls.remove(new Ball(k.ax(), k.az(), k.ra(), k.ra(), k.ra()));
				balls.put(new Ball(k.ax(), k.az(), k.ra(), k.ra(), k.ra()), shift);
				balls.remove(new Ball(k.bx(), k.bz(), k.rb(), k.rb(), k.rb()));
				balls.put(new Ball(k.bx(), k.bz(), k.rb(), k.rb(), k.rb()), shift);
			} else if (p instanceof CorpseShape.Ellipsoid e) {
				balls.remove(new Ball(e.cx(), e.cz(), e.rx(), e.ry(), e.rz()));
				balls.put(new Ball(e.cx(), e.cz(), e.rx(), e.ry(), e.rz()), shift);
			}
		}
		for (java.util.Map.Entry<Ball, double[]> b : balls.entrySet()) {
			Ball k = b.getKey();
			if (k.ry() < FLAT * Math.min(k.rx(), k.rz())) rim(out, f, k.cx(), k.cz(), k.rx(), k.ry(), k.rz(), b.getValue());
			else ball(out, f, k.cx(), k.cz(), k.rx(), k.ry(), k.rz(), EDGE_UP, b.getValue());
		}
		// A hollow's floor (a rib cage's sunken sea): the land's own, its whole shadow land, so its edge lies at its middle's height.
		for (CorpseShape.Ellipsoid e : CorpseShape.floors(c)) {
			double[] reach = reach(e, f);
			if (reach[0] > AROUND) continue;
			farthest = Math.max(farthest, reach[1]);
			ball(out, f, e.cx(), e.cz(), e.rx(), e.ry(), e.rz(), 0, new double[] {0.5, 0.5});
		}
		return new Shape(c.index(), c.seed(), eye, groundY, farthest, out.at, out.normal, out.stain, out.uv, out.count);
	}

	/** How near part {@code p}'s nearest point lies to the eye across the land (blocks), and its farthest drawn; null for a membrane. */
	private static double[] reach(CorpseShape.Part p, Frame f) {
		if (p instanceof CorpseShape.Capsule k) {
			double ax = f.x(k.ax()), az = f.z(k.az()), bx = f.x(k.bx()), bz = f.z(k.bz());
			double dx = bx - ax, dz = bz - az, len2 = dx * dx + dz * dz;
			double t = len2 < 1 ? 0 : Mth.clamp(((f.eye().x - ax) * dx + (f.eye().z - az) * dz) / len2, 0, 1);
			double r = Math.max(k.ra(), k.rb()) * f.length();
			double nearest = Math.max(0, Math.hypot(ax + dx * t - f.eye().x, az + dz * t - f.eye().z) - r);
			// Its farthest: along it, across it and down its side (its foot 1.8 of its radius under the cliffs' foot), and the eye's height.
			return new double[] {nearest, nearest + AROUND + 4 * r + Math.abs(f.eye().y - f.groundY())};
		}
		if (p instanceof CorpseShape.Ellipsoid e) {
			double r = Math.max(e.rx(), Math.max(e.ry(), e.rz())) * f.length();
			double nearest = Math.max(0, Math.hypot(f.x(e.cx()) - f.eye().x, f.z(e.cz()) - f.eye().z) - r);
			return new double[] {nearest, nearest + 4 * r + Math.abs(f.eye().y - f.groundY())};
		}
		return null;
	}

	/**
	 * Steps round a part of radius {@code r} (blocks): as many as keep it round at its size and its corners near enough together for its
	 * stains' pattern (#corner) to be read, 8 to 96 (2 pi r / 96 apart at most: some 130 blocks round a part of radius 2,000, coarser on the
	 * largest, a hand's palm or a rib cage's floor; round 6's technical review, N44).
	 */
	private static int around(double r) {
		return Mth.clamp((int) Math.ceil(r / 12), 8, 96);
	}

	/** A tube's rings along it: this far apart at most (blocks), at the same places whatever the eye (round 5's technical review, S16). */
	private static final double RING_STEP = 96;

	/**
	 * A capsule's stretch near the eye (within AROUND along it) as a tube of its tapering radius, laid level (the bodies' curl is a few
	 * hundredths of a length), each ring set with its land's edge at the cliffs' foot: from the edge on one side down under it and up to the
	 * edge on the other, its first and last rings on the edge itself. Its rings at fixed places along it (multiples of one step from its
	 * start, whatever the eye: a ring that followed the eye read the stains at new places at every making, so they shifted as one moved).
	 * Its bone's face runs along it and round it, two texels a block.
	 */
	private static void tube(Corners out, Frame f, CorpseShape.Capsule k, double[] shift) {
		double ax = f.x(k.ax()), az = f.z(k.az()), bx = f.x(k.bx()), bz = f.z(k.bz());
		double dx = bx - ax, dz = bz - az, len = Math.hypot(dx, dz);
		if (len < 1) return;
		double wx = dx / len, wz = dz / len;
		double te = Mth.clamp(((f.eye().x - ax) * wx + (f.eye().z - az) * wz) / len, 0, 1), span = AROUND / len;
		double rMax = Math.max(k.ra(), k.rb()) * f.length();
		double step = Mth.clamp(rMax, 24, RING_STEP);
		int first = (int) Math.floor(Math.max(0, te - span) * len / step), last = (int) Math.ceil(Math.min(1, te + span) * len / step);
		if (last <= first) return;
		int round = around(rMax), along = last - first;
		// Round the axis: across (level, square to it) and up.
		double ux = -wz, uz = wx;
		double q0 = Math.PI - Math.asin(EDGE_UP), q1 = 2 * Math.PI + Math.asin(EDGE_UP);
		float[][] grid = new float[(along + 1) * (round + 1)][];
		for (int i = 0; i <= along; i++) {
			double s = Math.min(1, (first + i) * step / len);
			double r = Mth.lerp(s, k.ra(), k.rb()) * f.length();
			double cx = ax + dx * s, cz = az + dz * s, cy = f.groundY() - EDGE_UP * r;
			for (int j = 0; j <= round; j++) {
				double q = Mth.lerp(j / (double) round, q0, q1);
				double nAcross = Math.cos(q), nUp = Math.sin(q);
				grid[i * (round + 1) + j] = corner(f, cx + ux * nAcross * r, cy + nUp * r, cz + uz * nAcross * r, ux * nAcross, nUp, uz * nAcross,
						s * len / TILE + shift[0], q * r / TILE + shift[1]);
			}
		}
		for (int i = 0; i < along; i++) {
			for (int j = 0; j < round; j++) {
				// Wound counter-clockwise from outside: round the axis (from across toward up), then along it.
				out.quad(grid[i * (round + 1) + j], grid[(i + 1) * (round + 1) + j], grid[(i + 1) * (round + 1) + j + 1], grid[i * (round + 1) + j + 1]);
			}
		}
	}

	/**
	 * A ball (a knuckle, a knob, a capsule's end, a hollow's floor) near the eye, set with its land's edge (where it lies {@code edgeUp} of
	 * its height up from its middle: the inset's 0.8, a floor's 0) at the cliffs' foot; from its bottom up to that edge exactly. Its bone's
	 * face round it and up it, two texels a block.
	 */
	private static void ball(Corners out, Frame f, float cx, float cz, float rx, float ry, float rz, double edgeUp, double[] shift) {
		double x0 = f.x(cx), z0 = f.z(cz);
		double big = Math.max(rx, rz) * f.length();
		if (Math.hypot(x0 - f.eye().x, z0 - f.eye().z) - big > AROUND) return;
		double y0 = f.groundY() - edgeUp * ry * f.length();
		int round = around(big), rows = Math.max(4, round / 2);
		double top = Math.asin(edgeUp);
		// Its bone's face up its meridians by the way's true length (a flat knob's meridian runs mostly across, not up: round 3's visual
		// review, its cracks stretched some four times into long streaks by the height alone), round it as round its widest.
		double[] up = new double[rows + 1];
		for (int j = 1; j <= rows; j++) {
			double l0 = Mth.lerp((j - 1) / (double) rows, -Math.PI / 2, top), l1 = Mth.lerp(j / (double) rows, -Math.PI / 2, top), mid = (l0 + l1) / 2;
			up[j] = up[j - 1] + Math.hypot(big * Math.sin(mid), ry * f.length() * Math.cos(mid)) * (l1 - l0);
		}
		float[][] grid = new float[(rows + 1) * (round + 1)][];
		for (int j = 0; j <= rows; j++) {
			double lat = Mth.lerp(j / (double) rows, -Math.PI / 2, top), cl = Math.cos(lat), sl = Math.sin(lat);
			for (int i = 0; i <= round; i++) {
				double lon = Math.PI * 2 * i / round, co = Math.cos(lon), so = Math.sin(lon);
				double px = x0 + rx * cl * co * f.length(), py = y0 + ry * sl * f.length(), pz = z0 + rz * cl * so * f.length();
				double nx = cl * co / rx, ny = sl / ry, nz = cl * so / rz, n = Math.sqrt(nx * nx + ny * ny + nz * nz);
				grid[j * (round + 1) + i] = corner(f, px, py, pz, nx / n, ny / n, nz / n, lon * big / TILE + shift[0], up[j] / TILE + shift[1]);
			}
		}
		for (int j = 0; j < rows; j++) {
			for (int i = 0; i < round; i++) {
				// Up a meridian, then along the parallel: counter-clockwise from outside.
				out.quad(grid[j * (round + 1) + i], grid[(j + 1) * (round + 1) + i], grid[(j + 1) * (round + 1) + i + 1], grid[j * (round + 1) + i + 1]);
			}
		}
	}

	/** A part this flat (its height under this share of its width: a palm) falls away under its edge as a rounded rim (#rim). */
	private static final float FLAT = 0.5f;

	/**
	 * A flat part (a palm) near the eye: its land's edge where a ball's would lie (#ball: at the inset, the cliffs' foot), the bone beyond it
	 * falling away as a rounded rim, a round of the part's half-height, some 37 degrees at the edge as a round part's side is there
	 * ({@link #EDGE_UP}), sheer some 0.4 of that round out, then in under the land to the part's flat underside at its true bottom. Round 6's
	 * visual review: the flat ball's side, some 10 degrees at the edge, ran out for kilometres from a hand's edge, a cracked plain under a
	 * plain sky, no drop to be felt. Only the near flank is so drawn; the body seen from space is the true ellipsoid.
	 */
	private static void rim(Corners out, Frame f, float cx, float cz, float rx, float ry, float rz, double[] shift) {
		double x0 = f.x(cx), z0 = f.z(cz);
		double big = Math.max(rx, rz) * f.length();
		if (Math.hypot(x0 - f.eye().x, z0 - f.eye().z) - big > AROUND) return;
		// The edge: the inset's ring at the cliffs' foot; the rim's round from there, its slope there, and how far it reaches out and down.
		double inset = Math.sqrt(1 - EDGE_UP * EDGE_UP), round = ry * f.length(), from = Math.acos(EDGE_UP);
		double ex = rx * f.length() * inset, ez = rz * f.length() * inset;
		int steps = around(big), rows = Math.max(6, steps / 2), floor = 4;
		// Down the rim by its arc (rows), then in along the underside to its middle (floor rings).
		float[][] grid = new float[(rows + floor + 1) * (steps + 1)][];
		for (int i = 0; i <= steps; i++) {
			double lon = Math.PI * 2 * i / steps, co = Math.cos(lon), so = Math.sin(lon);
			// The edge's point, and its outward way across the land (the edge ellipse's normal).
			double px = x0 + ex * co, pz = z0 + ez * so, nx = co / Math.max(1e-6, ex), nz = so / Math.max(1e-6, ez), nh = Math.hypot(nx, nz);
			nx /= nh;
			nz /= nh;
			double u = lon * big * inset / TILE + shift[0];
			for (int j = 0; j <= rows; j++) {
				double psi = Mth.lerp(j / (double) rows, from, Math.PI), out1 = round * (Math.sin(psi) - Math.sin(from));
				double y = f.groundY() + round * (Math.cos(psi) - Math.cos(from));
				grid[j * (steps + 1) + i] = corner(f, px + nx * out1, y, pz + nz * out1, nx * Math.sin(psi), Math.cos(psi), nz * Math.sin(psi), u,
						round * (psi - from) / TILE + shift[1]);
			}
			// Its underside: from the rim's foot (some 0.6 of the round in from the edge) in to its middle, flat, facing down.
			double footX = px - nx * round * Math.sin(from), footZ = pz - nz * round * Math.sin(from), y = f.groundY() - round * (1 + Math.cos(from));
			double arc = round * (Math.PI - from);
			for (int j = 1; j <= floor; j++) {
				double k = j / (double) floor;
				double qx = Mth.lerp(k, footX, x0), qz = Mth.lerp(k, footZ, z0);
				grid[(rows + j) * (steps + 1) + i] = corner(f, qx, y, qz, 0, -1, 0, u, (arc + k * Math.hypot(footX - x0, footZ - z0)) / TILE + shift[1]);
			}
		}
		for (int j = 0; j < rows + floor; j++) {
			for (int i = 0; i < steps; i++) {
				// Down the rim then in under it, along the edge: counter-clockwise from outside, as the balls' (#ball).
				out.quad(grid[j * (steps + 1) + i], grid[j * (steps + 1) + i + 1], grid[(j + 1) * (steps + 1) + i + 1], grid[(j + 1) * (steps + 1) + i]);
			}
		}
	}

	/**
	 * A corner of it: where it is (from the eye it's made from), its normal (to light it by: #lit), how stained and how yellowed it is, and
	 * its texel on the bone's face.
	 */
	private static float[] corner(Frame f, double px, double py, double pz, double nx, double ny, double nz, double u, double v) {
		// Its stains by where it lies (none in the bone's face, so none repeating), a pattern some 260 blocks across, read at its corners (a
		// tube's rings at most 96 apart, round a part as #around has it), at the same places whatever the eye (round 5's technical review,
		// S16; at 55 blocks a corner alone darkened, a dent in rows).
		double stained = CorpseNoise.noise2(f.seed() ^ 0xF1AL, px / 260.0, pz / 260.0 + py / 190.0) * 0.7
				+ CorpseNoise.noise2(f.seed() ^ 0xF1BL, px / 520.0 + py / 300.0, pz / 520.0) * 0.3;
		// Clean stretches and stained ones (round 5's takes: an even stain all over, an eggshell's evenness), and old bone yellowing in
		// places, slowly.
		float stain = (float) Mth.clamp((stained - 0.5) * 3.2, 0, 0.75);
		float aged = (float) (Mth.clamp((CorpseNoise.noise2(f.seed() ^ 0xA6EL, px / 340.0 + py / 200.0, pz / 340.0) - 0.42) * 2.2, 0, 1) * 0.6);
		Vec3 eye = f.eye();
		return new float[] {(float) (px - eye.x), (float) (py - eye.y), (float) (pz - eye.z), (float) nx, (float) ny, (float) nz, stain, aged,
				(float) u, (float) v};
	}

	private CorpseFlank() {}
}
