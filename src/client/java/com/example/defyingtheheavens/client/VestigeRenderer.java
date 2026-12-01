package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.DefyingTheHeavens;
import com.example.defyingtheheavens.VoidVestige;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * A Vestige of the Void, drawn after the user's dragonfish: a long black eel's body that follows the very path its head has swum
 * (VoidVestige#trail), swaying as it goes and tapering to a finned tail; a blunt skull over a great lower jaw that juts out past
 * it, both lined with long glassy fangs, the jaw gaping and snapping shut when it bites; a huge pale glowing eye on each side; a
 * barbel hanging from its chin with a glowing lure; rows of violet lights along its belly; its black skin flecked with faint
 * stars, and a violet sheen round its edges where the light of the void catches it. Everything is built here, at its size.
 * <p>
 * Each kind of surface is drawn in its own pass (the render-buffer rule: a buffer is used through, then let go): the skin, then
 * the fangs and eyes' whites, then the skin's glints, then everything that glows.
 */
public class VestigeRenderer extends EntityRenderer<VoidVestige> {
	/** Body rings, sides to a ring. */
	private static final int RINGS = 40, SIDES = 16;
	/** The body's girth behind the head, and the head's size, in the creature's scale (VoidVestige#scale): a slim eel, a great head. */
	private static final double GIRTH = 0.6, HEAD = 0.9;
	private static ResourceLocation skin, glints, white;

	public VestigeRenderer(EntityRendererProvider.Context context) {
		super(context);
		shadowRadius = 0;
	}

	@Override
	public ResourceLocation getTextureLocation(VoidVestige entity) {
		return textures();
	}

	/** The skin (near-black, faint scales), its glints (black but for scattered specks of starlight), and plain white. */
	private static ResourceLocation textures() {
		if (skin == null) {
			RandomSource r = RandomSource.create(0x7E571CEL);
			NativeImage base = new NativeImage(NativeImage.Format.RGBA, 128, 128, false);
			NativeImage specks = new NativeImage(NativeImage.Format.RGBA, 128, 128, false);
			for (int y = 0; y < 128; y++) {
				for (int x = 0; x < 128; x++) {
					double scale = 0.5 + 0.5 * Math.sin(x * 0.7 + (y % 8 < 4 ? 0 : 2.2)) * Math.sin(y * 0.78);
					int k = (int) (6 + 6 * scale);
					base.setPixelRGBA(x, y, 0xFF000000 | (k + 6) << 16 | k << 8 | k);
					float roll = r.nextFloat();
					int speck = roll < 0.012f ? 0xFFFFE8E0 : roll < 0.03f ? 0xFFFF90B0 : roll < 0.04f ? 0xFFFFB070 : 0xFF000000;
					specks.setPixelRGBA(x, y, speck);
				}
			}
			NativeImage plain = new NativeImage(NativeImage.Format.RGBA, 4, 4, false);
			plain.fillRect(0, 0, 4, 4, 0xFFFFFFFF);
			skin = register("vestige_skin", base);
			glints = register("vestige_glints", specks);
			white = register("vestige_white", plain);
		}
		return skin;
	}

	private static ResourceLocation register(String name, NativeImage image) {
		ResourceLocation id = DefyingTheHeavens.id("astral/" + name);
		Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(image));
		return id;
	}

	@Override
	public boolean shouldRender(VoidVestige entity, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
		return entity.shouldRenderAtSqrDistance(entity.distanceToSqr(x, y, z)) && frustum.isVisible(entity.getBoundingBoxForCulling());
	}

	@Override
	public void render(VoidVestige entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
		textures();
		double s = entity.scale();
		double length = entity.length();
		double r0 = GIRTH * s; // the body's girth behind the head
		double hr = HEAD * s; // the head's size: skull, jaw, fangs, eyes, lure
		Vec3 origin = new Vec3(Mth.lerp(partialTick, entity.xo, entity.getX()), Mth.lerp(partialTick, entity.yo, entity.getY()),
				Mth.lerp(partialTick, entity.zo, entity.getZ()));
		Vec3 head = origin.add(0, entity.getBbHeight() / 2, 0);
		float time = entity.tickCount + partialTick;
		float fade = entity.deathTime > 0 ? Math.max(0, 1 - (entity.deathTime + partialTick) / 20f) : 1;
		if (fade <= 0) return;
		int overlay = OverlayTexture.pack(OverlayTexture.u(0), OverlayTexture.v(entity.hurtTime > 0 || entity.deathTime > 0));
		Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();

		// The spine: from the head back along the path it swam, evenly spaced, swaying side to side as an eel swims.
		Vec3 facing = Vec3.directionFromRotation(Mth.lerp(partialTick, entity.xRotO, entity.getXRot()), Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot()));
		Vec3[] spine = spine(entity, head, facing, length);
		Vec3[] tangent = new Vec3[RINGS + 1], side = new Vec3[RINGS + 1], up = new Vec3[RINGS + 1];
		frames(spine, facing, tangent, side, up);
		for (int i = 1; i <= RINGS; i++) {
			double t = i / (double) RINGS;
			double sway = Math.sin(time * 0.22 - t * 9) * r0 * 0.9 * t;
			spine[i] = spine[i].add(side[i].scale(sway));
		}
		frames(spine, facing, tangent, side, up);
		double[] radius = new double[RINGS + 1];
		for (int i = 0; i <= RINGS; i++) radius[i] = girth(i / (double) RINGS) * r0;
		lastSpine = spine;
		lastSide = side;
		lastUp = up;
		lastRadius = radius;
		lastR0 = r0;

		Vec3 f = tangent[0], u = up[0], rt = side[0];
		double jawOpen = jaw(entity.biteAnimation + partialTick, time);

		poseStack.pushPose();
		Matrix4f pose = poseStack.last().pose();
		Matrix3f normals = poseStack.last().normal();
		// A corpse realm's risen Vestige (CorpseUnrest, at 100): its fore-body its fragment's own bone (#fragment), the void's starry tail
		// trailing from it.
		com.example.defyingtheheavens.AstralPlanets.Corpse fragment = null;
		if (entity.kind() == VoidVestige.RISEN) {
			com.example.defyingtheheavens.AstralPlanets planets = com.example.defyingtheheavens.AstralPlanets.get();
			fragment = planets == null ? null : planets.corpse(entity.corpse());
		}
		if (fragment != null) {
			fragment(entity, fragment, poseStack, buffers, origin, head, f, u, rt, length * FRAGMENT, time, fade, packedLight, overlay, eye);
			// Its tail from under its fragment's wrist (round 2b's takes: begun past it, the tail hung apart from the hand), shaped as the limb
			// it was (#limb), its fin only at its tail's end (round 3's visual review: a plain straight tube, fins along its top).
			int from = Math.min(RINGS - 2, (int) Math.ceil(FRAGMENT * 0.45 * RINGS));
			for (int i = from; i <= RINGS; i++) radius[i] = limb((i - from) / (double) (RINGS - from)) * r0;
			// Faded where the eye is in it or nearly so (#nearEye), so it never fills one's view.
			float[] near = nearEye(spine, radius, eye);
			List<double[]> fins = fins(spine, side, up, radius);
			fins.removeIf(fin -> fin[0] < RINGS - 4);
			VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(skin));
			tube(vc, pose, normals, origin, spine, side, up, radius, 1.0, 0.05f, 0.05f, 0.07f, fade, packedLight, overlay, eye, false, from, near);
			finSheets(vc, pose, normals, origin, fins, 0.07f, 0.05f, 0.12f, 0.75f * fade, packedLight, overlay);
			vc = buffers.getBuffer(SpellRender.glow(glints));
			tube(vc, pose, normals, origin, spine, side, up, radius, 1.002, 0.8f, 0.75f, 1f, 0.55f * fade, LightTexture.FULL_BRIGHT, overlay, eye, false, from, near);
			vc = buffers.getBuffer(SpellRender.glow(white));
			tube(vc, pose, normals, origin, spine, side, up, radius, 1.05, 0.55f, 0.2f, 1f, 0.45f * fade, LightTexture.FULL_BRIGHT, overlay, eye, true, from, near);
			limbEdges(vc, pose, normals, origin, spine, tangent, radius, from, eye, fade, overlay, near);
			finEdges(vc, pose, normals, origin, fins, fade, overlay, eye);
			// (A buffer of its own after: never one held across another's.)
			joints(buffers.getBuffer(SpellRender.glow(PlanetTextures.glow())), pose, normals, origin, spine, radius, from, time, eye, fade, overlay, near);
			poseStack.popPose();
			super.render(entity, yaw, partialTick, poseStack, buffers, packedLight);
			return;
		}
		List<Vec3[]> skull = skull(head, f, u, rt, hr);
		List<Vec3[]> jawLoft = jawLoft(head, f, u, rt, hr, jawOpen);
		List<double[]> fins = fins(spine, side, up, radius);

		// 1. The skin: body, skull, jaw, fins.
		VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(skin));
		tube(vc, pose, normals, origin, spine, side, up, radius, 1.0, 0.05f, 0.05f, 0.07f, fade, packedLight, overlay, eye, false);
		loft(vc, pose, normals, origin, skull, 0.06f, 0.06f, 0.08f, fade, packedLight, overlay, eye, false);
		loft(vc, pose, normals, origin, jawLoft, 0.05f, 0.05f, 0.07f, fade, packedLight, overlay, eye, false);
		finSheets(vc, pose, normals, origin, fins, 0.07f, 0.05f, 0.12f, 0.75f * fade, packedLight, overlay);

		// 2. Its fangs and the whites of its eyes.
		vc = buffers.getBuffer(RenderType.entityCutoutNoCull(white));
		teeth(vc, pose, normals, origin, head, f, u, rt, hr, jawOpen, packedLight, overlay, fade);
		eyes(vc, pose, normals, origin, head, f, u, rt, hr, 0.8f, 0.85f, 0.9f, 1.0, LightTexture.FULL_BRIGHT, overlay, fade);

		// 3. Starlight caught in its skin.
		vc = buffers.getBuffer(SpellRender.glow(glints));
		tube(vc, pose, normals, origin, spine, side, up, radius, 1.002, 0.8f, 0.75f, 1f, 0.55f * fade, LightTexture.FULL_BRIGHT, overlay, eye, false);
		loft(vc, pose, normals, origin, skull, 0.8f, 0.75f, 1f, 0.55f * fade, LightTexture.FULL_BRIGHT, overlay, eye, false);

		// 4. All that glows: the violet sheen at its edges, its eyes, the lights along its belly, its lure, its fins' edges.
		vc = buffers.getBuffer(SpellRender.glow(white));
		tube(vc, pose, normals, origin, spine, side, up, radius, 1.05, 0.55f, 0.2f, 1f, 0.9f * fade, LightTexture.FULL_BRIGHT, overlay, eye, true);
		loft(vc, pose, normals, origin, skullAt(skull, 1.05, head), 0.55f, 0.2f, 1f, 0.9f * fade, LightTexture.FULL_BRIGHT, overlay, eye, true);
		eyes(vc, pose, normals, origin, head, f, u, rt, hr, 0.75f, 0.95f, 1f, 0.72, LightTexture.FULL_BRIGHT, overlay, fade);
		photophores(vc, pose, normals, origin, spine, side, up, radius, time, eye, fade, overlay);
		lure(vc, pose, normals, origin, head, f, u, rt, hr, jawOpen, time, eye, fade, overlay);
		finEdges(vc, pose, normals, origin, fins, fade, overlay, eye);
		poseStack.popPose();
		super.render(entity, yaw, partialTick, poseStack, buffers, packedLight);
	}

	// --- A risen Vestige's fragment ---

	/** A risen Vestige's fore-body, its fragment, as a share of its length. */
	private static final double FRAGMENT = 0.5;
	/** Steps round a part of the fragment. */
	private static final int AROUND = 12;

	/** The fragment's frame: its middle, its length's way forward, its land's face up, its right; {@code size} its length. */
	private record Frag(Vec3 centre, Vec3 x, Vec3 y, Vec3 z, double size) {
		Vec3 at(double bx, double by, double bz) {
			return centre.add(x.scale(bx * size)).add(y.scale(by * size)).add(z.scale(bz * size));
		}
	}

	/**
	 * A risen Vestige's fore-body: its corpse's fragment (CorpseShape, the body its realm's land lies on: a hand, a rib cage's hull, a horn),
	 * in bone, {@code size} long, its length forward and its land's face up, writhing slowly; old ivory faintly lit by its own corpse-light,
	 * its edges caught in the void's violet, cold teal seeping from its joints. Round 1's review of Part F: the eel's head, black on the black
	 * of the night, read on a hand's realm as an eel's.
	 */
	private static void fragment(VoidVestige entity, com.example.defyingtheheavens.AstralPlanets.Corpse c, PoseStack poseStack, MultiBufferSource buffers,
			Vec3 origin, Vec3 head, Vec3 f, Vec3 u, Vec3 rt, double size, float time, float fade, int packedLight, int overlay, Vec3 eye) {
		double roll = 0.12 * Math.sin(time * 0.03), pitch = 0.08 * Math.sin(time * 0.021);
		Vec3 up0 = u.scale(Math.cos(roll)).add(rt.scale(Math.sin(roll))), fz = rt.scale(Math.cos(roll)).subtract(u.scale(Math.sin(roll)));
		Vec3 fx = f.scale(Math.cos(pitch)).add(up0.scale(Math.sin(pitch))), fy = up0.scale(Math.cos(pitch)).subtract(f.scale(Math.sin(pitch)));
		Frag fr = new Frag(head.subtract(fx.scale(0.2 * size)), fx, fy, fz, size);
		Matrix4f pose = poseStack.last().pose();
		Matrix3f normals = poseStack.last().normal();
		com.example.defyingtheheavens.CorpseShape.Body body = com.example.defyingtheheavens.CorpseShape.of(c);
		List<com.example.defyingtheheavens.CorpseShape.Ellipsoid> floors = com.example.defyingtheheavens.CorpseShape.floors(c);
		// Its bone in bone's own colours by day and night: lit by the day's light as the sky gives it, never under some half of it, never by
		// a lamp's warm light (round 3's visual review: lit by a floor of block light by night, its ivory turned a flesh pink).
		Minecraft mc = Minecraft.getInstance();
		float daylight = mc.level == null ? 1 : Mth.clamp((mc.level.getSkyDarken(mc.getFrameTime()) - 0.2f) / 0.8f, 0, 1);
		float bone = 0.52f + 0.48f * daylight;
		// Wearing the realm's own weathered bone (BoneFace#bone: cracked, fibred; round 6's visual review: smooth and clean, an inflated
		// glove), its mipmaps made before it's laid on (its render type keeps them, the flank's filter).
		BoneFace.prepare(BoneFace.bone());
		VertexConsumer vc = buffers.getBuffer(SpellRender.bone(BoneFace.bone()));
		parts(vc, pose, normals, origin, fr, body, floors, 1.0, 0.9f * bone, 0.88f * bone, 0.84f * bone * (1.08f - 0.08f * daylight), fade,
				LightTexture.FULL_BRIGHT, overlay, eye, false);
		vc = buffers.getBuffer(SpellRender.glow(white));
		// Its edges in its own cold teal corpse-light (round 2's review: the void's violet over ivory read as a flesh-pink hand).
		parts(vc, pose, normals, origin, fr, body, floors, 1.035, 0.32f, 0.86f, 0.78f, 0.75f * fade, LightTexture.FULL_BRIGHT, overlay, eye, true);
		// Its corpse-light seeping from its joints, pulsing slowly: soft lights (round 3's takes: flat squares, glints), in a buffer of their own.
		vc = buffers.getBuffer(SpellRender.glow(PlanetTextures.glow()));
		int n = 0;
		for (com.example.defyingtheheavens.CorpseShape.Part p : body.body()) {
			if (!(p instanceof com.example.defyingtheheavens.CorpseShape.Capsule k) || n++ % 3 != 0) continue;
			float pulse = 0.6f + 0.4f * Mth.sin(time * 0.08f + n * 1.7f);
			Vec3 at = fr.at(k.bx(), k.by(), k.bz()).add(fy.scale(k.rb() * size * 0.9));
			softLight(vc, pose, normals, origin, at, eye, Math.max(0.8, k.rb() * size * 3.2), 0.32f * pulse, 0.86f * pulse, 0.78f * pulse, 0.8f * fade, overlay);
		}
	}

	/** The fragment's bones' shafts at this share of their thickness, its joints whole: knobbly (round 6's visual review: a puffy glove). */
	private static final double SHAFT = 0.68;
	/** A flat part of it (a palm: its height under half its width) at this share of its height. */
	private static final double FLAT_PART = 0.6;
	/** Its bone's face a tile every this share of its length. */
	private static final double BONE_TILE = 0.22;

	/**
	 * Each of the fragment's parts as a smooth piece (its membranes as sheets, not for the rim), {@code inflate}d: its shafts thinned
	 * ({@link #SHAFT}), its joints whole, a flat part thinned ({@link #FLAT_PART}); its bone's face tiling by its own size.
	 */
	private static void parts(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, Frag fr, com.example.defyingtheheavens.CorpseShape.Body body,
			List<com.example.defyingtheheavens.CorpseShape.Ellipsoid> floors, double inflate, float r, float g, float b, float a, int light, int overlay, Vec3 eye,
			boolean rim) {
		double s = fr.size() * inflate, tile = fr.size() * BONE_TILE;
		for (com.example.defyingtheheavens.CorpseShape.Part p : body.body()) {
			if (p instanceof com.example.defyingtheheavens.CorpseShape.Capsule k) {
				capsule(vc, pose, normals, origin, fr.at(k.ax(), k.ay(), k.az()), fr.at(k.bx(), k.by(), k.bz()), k.ra() * s * SHAFT, k.rb() * s * SHAFT, r, g, b, a, light,
						overlay, eye, rim, tile);
			} else if (p instanceof com.example.defyingtheheavens.CorpseShape.Ellipsoid e) {
				double high = e.ry() < 0.5f * Math.min(e.rx(), e.rz()) ? FLAT_PART : 1;
				ellipsoid(vc, pose, normals, origin, fr.at(e.cx(), e.cy(), e.cz()), fr, e.rx() * s, e.ry() * s * high, e.rz() * s, r, g, b, a, light, overlay, eye,
						rim, tile);
			} else if (p instanceof com.example.defyingtheheavens.CorpseShape.Membrane m && !rim) {
				Vec3 root = fr.at(m.rx(), m.ry(), m.rz());
				float[] one = m.one(), two = m.two();
				Vec3 t1 = fr.at(one[0], one[1], one[2]), j1 = fr.at(one[3], one[4], one[5]), t2 = fr.at(two[0], two[1], two[2]), j2 = fr.at(two[3], two[4], two[5]);
				sheet(vc, pose, normals, origin, fr, tile, root, j1, j2, j2, r * 0.8f, g * 0.78f, b * 0.74f, a, light, overlay);
				sheet(vc, pose, normals, origin, fr, tile, j1, t1, t2, j2, r * 0.8f, g * 0.78f, b * 0.74f, a, light, overlay);
			}
		}
		for (com.example.defyingtheheavens.CorpseShape.Ellipsoid e : floors) {
			ellipsoid(vc, pose, normals, origin, fr.at(e.cx(), e.cy(), e.cz()), fr, e.rx() * s, e.ry() * s, e.rz() * s, r * 0.7f, g * 0.7f, b * 0.7f, a, light, overlay, eye, rim,
					tile);
		}
	}

	/**
	 * A tapered capsule from {@code pa} (radius {@code ra}) to {@code pb} ({@code rb}), its ends rounded; its face's texels along it and round
	 * it by its own size, a tile every {@code tile}.
	 */
	private static void capsule(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, Vec3 pa, Vec3 pb, double ra, double rb, float r, float g,
			float b, float a, int light, int overlay, Vec3 eye, boolean rim, double tile) {
		Vec3 d = pb.subtract(pa);
		double len = d.length();
		Vec3 w = len < 1e-6 ? new Vec3(1, 0, 0) : d.scale(1 / len);
		Vec3 u0 = Math.abs(w.y) < 0.9 ? w.cross(new Vec3(0, 1, 0)).normalize() : w.cross(new Vec3(1, 0, 0)).normalize(), v0 = w.cross(u0);
		// Its rings: round its back end, along it, round its front end ({middle, radius, the normal's share along it}).
		List<double[]> rings = new ArrayList<>();
		for (int k = 0; k <= 3; k++) {
			double phi = -Math.PI / 2 + k * Math.PI / 6;
			rings.add(new double[] {0, ra * Math.sin(phi), ra * Math.cos(phi), Math.sin(phi)});
		}
		for (int k = 0; k <= 3; k++) {
			double phi = k * Math.PI / 6;
			rings.add(new double[] {1, rb * Math.sin(phi), rb * Math.cos(phi), Math.sin(phi)});
		}
		// Its face's texels: round it by its girth, along it by the way's length (each ring's place along it from its back end).
		double girth = Math.PI * 2 * Math.max(ra, rb) / tile;
		for (int i = 0; i + 1 < rings.size(); i++) {
			double[] r0 = rings.get(i), r1 = rings.get(i + 1);
			Vec3 c0 = (r0[0] == 0 ? pa : pb).add(w.scale(r0[1])), c1 = (r1[0] == 0 ? pa : pb).add(w.scale(r1[1]));
			float v0t = (float) (((r0[0] == 0 ? 0 : len) + r0[1]) / tile), v1t = (float) (((r1[0] == 0 ? 0 : len) + r1[1]) / tile);
			for (int k = 0; k < AROUND; k++) {
				double a0 = k * Math.PI * 2 / AROUND, a1 = (k + 1) * Math.PI * 2 / AROUND;
				Vec3 n0 = u0.scale(Math.cos(a0)).add(v0.scale(Math.sin(a0))), n1 = u0.scale(Math.cos(a1)).add(v0.scale(Math.sin(a1)));
				double s0 = Math.sqrt(Math.max(0, 1 - r0[3] * r0[3])), s1 = Math.sqrt(Math.max(0, 1 - r1[3] * r1[3]));
				float u0t = (float) (girth * k / AROUND), u1t = (float) (girth * (k + 1) / AROUND);
				vertex(vc, pose, normals, origin, c0.add(n0.scale(r0[2])), n0.scale(s0).add(w.scale(r0[3])), u0t, v0t, r, g, b, a, light, overlay, eye, rim);
				vertex(vc, pose, normals, origin, c0.add(n1.scale(r0[2])), n1.scale(s0).add(w.scale(r0[3])), u1t, v0t, r, g, b, a, light, overlay, eye, rim);
				vertex(vc, pose, normals, origin, c1.add(n1.scale(r1[2])), n1.scale(s1).add(w.scale(r1[3])), u1t, v1t, r, g, b, a, light, overlay, eye, rim);
				vertex(vc, pose, normals, origin, c1.add(n0.scale(r1[2])), n0.scale(s1).add(w.scale(r1[3])), u0t, v1t, r, g, b, a, light, overlay, eye, rim);
			}
		}
	}

	/** An ellipsoid at {@code c}, its half-widths along the fragment's frame; its face's texels by its size, a tile every {@code tile}. */
	private static void ellipsoid(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, Vec3 c, Frag fr, double rx, double ry, double rz, float r,
			float g, float b, float a, int light, int overlay, Vec3 eye, boolean rim, double tile) {
		int rows = AROUND / 2;
		double round = Math.PI * 2 * Math.max(rx, rz) / tile, up = Math.PI * Math.max(ry, 0.5 * Math.max(rx, rz)) / tile;
		for (int j = 0; j < rows; j++) {
			for (int i = 0; i < AROUND; i++) {
				double[][] corners = {{j, i}, {j + 1, i}, {j + 1, i + 1}, {j, i + 1}};
				for (double[] q : corners) {
					double lat = Math.PI * (q[0] / rows - 0.5), lon = Math.PI * 2 * q[1] / AROUND, cl = Math.cos(lat), sl = Math.sin(lat);
					Vec3 at = c.add(fr.x().scale(rx * cl * Math.cos(lon))).add(fr.y().scale(ry * sl)).add(fr.z().scale(rz * cl * Math.sin(lon)));
					Vec3 n = fr.x().scale(cl * Math.cos(lon) / Math.max(1e-6, rx)).add(fr.y().scale(sl / Math.max(1e-6, ry)))
							.add(fr.z().scale(cl * Math.sin(lon) / Math.max(1e-6, rz))).normalize();
					vertex(vc, pose, normals, origin, at, n, (float) (round * q[1] / AROUND), (float) (up * q[0] / rows), r, g, b, a, light, overlay, eye, rim);
				}
			}
		}
	}

	/** A two-sided sheet (a wing's membrane) through four points. */
	/**
	 * A two-sided sheet (a wing's membrane) through four points, its bone's face laid on by where each lies across the fragment's frame, a
	 * tile every {@code tile} (round 7's technical review, S21: every corner at one texel, on a crack, the membranes a flat dark tan).
	 */
	private static void sheet(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, Frag fr, double tile, Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3,
			float r, float g, float b, float a, int light, int overlay) {
		Vec3 n = p1.subtract(p0).cross(p2.subtract(p0));
		n = n.lengthSqr() < 1e-9 ? new Vec3(0, 1, 0) : n.normalize();
		for (int side = 0; side < 2; side++) {
			Vec3 nn = side == 0 ? n : n.scale(-1);
			Vec3[] q = side == 0 ? new Vec3[] {p0, p1, p2, p3} : new Vec3[] {p3, p2, p1, p0};
			for (Vec3 p : q) {
				Vec3 rel = p.subtract(fr.centre());
				float u = (float) (rel.dot(fr.x()) / tile), v = (float) (rel.dot(fr.z()) / tile);
				Vec3 at = p.subtract(origin);
				vc.vertex(pose, (float) at.x, (float) at.y, (float) at.z).color(r, g, b, a).uv(u, v).overlayCoords(overlay).uv2(light)
						.normal(normals, (float) nn.x, (float) nn.y, (float) nn.z).endVertex();
			}
		}
	}

	// --- Its shape ---

	/** Its girth along it (0 the head, 1 the tail), as a share of the girth behind the head. */
	private static double girth(double t) {
		if (t < 0.08) return 0.9 + t * 1.25;
		return Math.max(0.06, 1.0 - 0.94 * Math.pow((t - 0.08) / 0.92, 1.35));
	}

	/**
	 * A risen Vestige's tail behind its fragment, shaped as the limb it was (round 3's visual review of Part F: "an enormous straight black
	 * tube"): narrow at the wrist where it leaves the bone, a forearm's swell, knobs at the elbow and the shoulder with the limb narrower
	 * between them, then thinning into the void's starry tail. {@code a}: 0 at the fragment to 1 at the tail's tip; a share of the girth.
	 */
	private static double limb(double a) {
		double base = a < LIMB_ENDS ? 0.78 - 0.2 * a / LIMB_ENDS : Mth.lerp(smooth((a - LIMB_ENDS) / (1 - LIMB_ENDS)), 0.58, 0.05);
		return base * (1 - 0.38 * bump(a, WRIST, 0.05) + 0.12 * bump(a, 0.18, 0.1) + 0.24 * bump(a, ELBOW, 0.055) + 0.2 * bump(a, SHOULDER, 0.06));
	}

	/** Along a risen Vestige's limb (#limb): its wrist, elbow and shoulder, and where the limb gives way to the void's tail. */
	private static final double WRIST = 0.04, ELBOW = 0.36, SHOULDER = 0.66, LIMB_ENDS = 0.76;

	private static double bump(double a, double at, double width) {
		double d = (a - at) / width;
		return Math.exp(-d * d);
	}

	private static double smooth(double t) {
		t = Mth.clamp(t, 0, 1);
		return t * t * (3 - 2 * t);
	}

	/**
	 * A risen Vestige's limb's outline in the void's violet, as its lesser kin's edges (round 3's visual review: by night the black limb was
	 * lost against the stars but for two dashed violet lines; round 6's: in the corpse-light's teal over the violet sheen its rim read cyan,
	 * where the lesser Vestiges' are violet; its bone keeps the teal, its own light): along both its edges as the eye sees them (each ring's
	 * two points square to the eye's line and the limb's), a band laid outward from the skin, brightest at it and fading out, thinning away
	 * down the void's tail.
	 */
	private static void limbEdges(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, Vec3[] spine, Vec3[] tangent, double[] radius, int from,
			Vec3 eye, float fade, int overlay, float[] near) {
		for (int sideSign = -1; sideSign <= 1; sideSign += 2) {
			Vec3 lastIn = null, lastOut = null;
			float lastA = 0;
			for (int i = from; i <= RINGS; i++) {
				Vec3 across = spine[i].subtract(eye).cross(tangent[i]);
				if (across.lengthSqr() < 1e-9) continue;
				across = across.normalize().scale(sideSign);
				double r = radius[i], width = Math.max(0.15, r * 0.3);
				Vec3 in = spine[i].add(across.scale(r)), out = spine[i].add(across.scale(r + width));
				float a = (float) (fade * 0.8 * near[i] * (1 - smooth(((i - from) / (double) (RINGS - from) - 0.8) / 0.2)));
				if (lastIn != null) {
					Vec3 n = eye.subtract(spine[i]).normalize();
					plain(vc, pose, normals, origin, lastIn, n, 0.6f * lastA, 0.3f * lastA, 1f * lastA, lastA, LightTexture.FULL_BRIGHT, overlay);
					plain(vc, pose, normals, origin, in, n, 0.6f * a, 0.3f * a, 1f * a, a, LightTexture.FULL_BRIGHT, overlay);
					plain(vc, pose, normals, origin, out, n, 0, 0, 0, 0, LightTexture.FULL_BRIGHT, overlay);
					plain(vc, pose, normals, origin, lastOut, n, 0, 0, 0, 0, LightTexture.FULL_BRIGHT, overlay);
				}
				lastIn = in;
				lastOut = out;
				lastA = a;
			}
		}
	}

	/**
	 * Its corpse-light at a risen Vestige's limb's wrist, elbow and shoulder (#limb), pulsing slowly, as at its fragment's joints; faded as
	 * the limb is where the eye is in it or nearly so ({@code near}: #nearEye; round 6's technical review, N48: with the eye in one, its
	 * light filled the view teal).
	 */
	private static void joints(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, Vec3[] spine, double[] radius, int from, float time,
			Vec3 eye, float fade, int overlay, float[] near) {
		double[] at = {WRIST, ELBOW, SHOULDER};
		for (int k = 0; k < at.length; k++) {
			int i = Mth.clamp((int) Math.round(from + at[k] * (RINGS - from)), from, RINGS);
			if (near[i] <= 0) continue;
			float pulse = 0.55f + 0.35f * Mth.sin(time * 0.07f + k * 2.1f);
			softLight(vc, pose, normals, origin, spine[i], eye, radius[i] * 3.2, 0.32f * pulse, 0.86f * pulse, 0.78f * pulse, 0.7f * fade * near[i], overlay);
		}
	}

	/** A soft round light facing the eye: a glow texture's whole face (#billboard's is a flat square). */
	private static void softLight(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, Vec3 at, Vec3 eye, double size,
			float r, float g, float b, float a, int overlay) {
		Vec3 view = at.subtract(eye).normalize();
		Vec3 right = view.cross(new Vec3(0, 1, 0));
		if (right.lengthSqr() < 1e-6) right = view.cross(new Vec3(1, 0, 0));
		right = right.normalize().scale(size / 2);
		Vec3 upv = right.cross(view).normalize().scale(size / 2), n = view.scale(-1);
		Vec3[] corners = {at.subtract(right).subtract(upv), at.add(right).subtract(upv), at.add(right).add(upv), at.subtract(right).add(upv)};
		float[][] uv = {{0, 1}, {1, 1}, {1, 0}, {0, 0}};
		for (int k = 0; k < 4; k++) {
			Vec3 p = corners[k].subtract(origin);
			vc.vertex(pose, (float) p.x, (float) p.y, (float) p.z).color(r, g, b, a).uv(uv[k][0], uv[k][1]).overlayCoords(overlay).uv2(LightTexture.FULL_BRIGHT)
					.normal(normals, (float) n.x, (float) n.y, (float) n.z).endVertex();
		}
	}

	/** How wide its jaw gapes (radians): wide open, snapping shut as it bites and opening again; a slow working of the jaw otherwise. */
	private static double jaw(double sinceBite, double time) {
		double rest = 0.55 + 0.08 * Math.sin(time * 0.05);
		if (sinceBite < 3) return rest * (1 - sinceBite / 3);
		if (sinceBite < 14) return rest * ((sinceBite - 3) / 11.0);
		return rest;
	}

	/** {@link #RINGS} + 1 points evenly along {@code length}, from {@code head} back along its trail (straight back past its end). */
	private static Vec3[] spine(VoidVestige entity, Vec3 head, Vec3 facing, double length) {
		List<Vec3> path = new ArrayList<>();
		path.add(head);
		for (Vec3 p : entity.trail) if (p.distanceToSqr(path.get(path.size() - 1)) > 1e-4) path.add(p);
		Vec3[] out = new Vec3[RINGS + 1];
		double step = length / RINGS;
		int segment = 0;
		double into = 0;
		Vec3 back = facing.scale(-1);
		for (int i = 0; i <= RINGS; i++) {
			double want = i * step;
			// Walk the path to the point {@code want} along it.
			while (segment < path.size() - 1) {
				double seg = path.get(segment).distanceTo(path.get(segment + 1));
				if (into + seg >= want) break;
				into += seg;
				segment++;
			}
			if (segment < path.size() - 1) {
				Vec3 a = path.get(segment), b = path.get(segment + 1);
				double seg = a.distanceTo(b);
				out[i] = seg < 1e-6 ? a : a.add(b.subtract(a).scale((want - into) / seg));
			} else {
				Vec3 end = path.get(path.size() - 1);
				Vec3 way = path.size() > 1 ? end.subtract(path.get(path.size() - 2)).normalize() : back;
				if (way.lengthSqr() < 1e-6) way = back;
				out[i] = end.add(way.scale(want - into));
			}
		}
		return out;
	}

	/** Each ring's frame: its tangent (toward the head), side and up, carried down the body without twisting. */
	private static void frames(Vec3[] spine, Vec3 facing, Vec3[] tangent, Vec3[] side, Vec3[] up) {
		for (int i = 0; i <= RINGS; i++) {
			Vec3 t = i == 0 ? facing : spine[i - 1].subtract(spine[i]);
			if (t.lengthSqr() < 1e-8) t = i == 0 ? facing : tangent[i - 1];
			tangent[i] = t.normalize();
		}
		Vec3 ref = Math.abs(tangent[0].y) < 0.95 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0);
		Vec3 s = tangent[0].cross(ref).normalize();
		for (int i = 0; i <= RINGS; i++) {
			// Parallel transport: the last side, made square to this tangent.
			s = s.subtract(tangent[i].scale(s.dot(tangent[i])));
			if (s.lengthSqr() < 1e-8) s = tangent[i].cross(ref);
			s = s.normalize();
			side[i] = s;
			up[i] = s.cross(tangent[i]).normalize();
		}
	}

	/** The skull: rings from behind the eyes to the blunt snout, each [centre, side axis, up axis] (half-width and half-height built in). */
	private static List<Vec3[]> skull(Vec3 head, Vec3 f, Vec3 u, Vec3 r, double r0) {
		double[][] rings = {
				// along, up, half-width, half-height
				{-0.2, 0.05, 0.95, 0.98}, {0.4, 0.12, 0.92, 1.0}, {1.0, 0.16, 0.8, 0.9}, {1.6, 0.14, 0.62, 0.72}, {2.1, 0.08, 0.42, 0.5},
				{2.45, 0.0, 0.22, 0.28}, {2.6, -0.04, 0.05, 0.06}};
		List<Vec3[]> out = new ArrayList<>();
		for (double[] ring : rings) {
			Vec3 c = head.add(f.scale(ring[0] * r0)).add(u.scale(ring[1] * r0));
			out.add(new Vec3[] {c, r.scale(ring[2] * r0), u.scale(ring[3] * r0)});
		}
		return out;
	}

	/** The same rings grown by {@code by} about the head's axis (the sheen's shell). */
	private static List<Vec3[]> skullAt(List<Vec3[]> skull, double by, Vec3 head) {
		List<Vec3[]> out = new ArrayList<>();
		for (Vec3[] ring : skull) out.add(new Vec3[] {ring[0], ring[1].scale(by), ring[2].scale(by)});
		return out;
	}

	/** The lower jaw: hinged under the back of the skull, opened by {@code open}, jutting well past the snout; a thin, deep wedge. */
	private static List<Vec3[]> jawLoft(Vec3 head, Vec3 f, Vec3 u, Vec3 r, double r0, double open) {
		Vec3 hinge = head.add(f.scale(0.1 * r0)).add(u.scale(-0.55 * r0));
		Vec3 jf = f.scale(Math.cos(open)).add(u.scale(-Math.sin(open)));
		Vec3 ju = u.scale(Math.cos(open)).add(f.scale(Math.sin(open)));
		double[][] rings = {{0, 0.82, 0.42}, {0.8, 0.78, 0.38}, {1.6, 0.66, 0.32}, {2.4, 0.5, 0.26}, {3.0, 0.32, 0.2}, {3.3, 0.12, 0.12}, {3.4, 0.03, 0.03}};
		List<Vec3[]> out = new ArrayList<>();
		for (double[] ring : rings) {
			Vec3 c = hinge.add(jf.scale(ring[0] * r0)).add(ju.scale(-0.1 * r0 * ring[0] / 3.4));
			out.add(new Vec3[] {c, r.scale(ring[1] * r0), ju.scale(ring[2] * r0)});
		}
		return out;
	}

	/** Fins: [ring index, out along side (+1/-1) or up (0), length] for pectorals behind the head, and the dorsal and belly fins near the tail. */
	private static List<double[]> fins(Vec3[] spine, Vec3[] side, Vec3[] up, double[] radius) {
		List<double[]> out = new ArrayList<>();
		out.add(new double[] {3, 1, 2.2});
		out.add(new double[] {3, -1, 2.2});
		out.add(new double[] {31, 2, 1.8});
		out.add(new double[] {32, -2, 1.6});
		out.add(new double[] {RINGS - 1, 3, 2.4});
		return out;
	}

	// --- Drawing ---

	/** The body's tube: rings of {@code radius} (times {@code inflate}) round the spine; with {@code rim}, coloured only where seen edge-on. */
	private static void tube(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, Vec3[] spine, Vec3[] side, Vec3[] up, double[] radius,
			double inflate, float r, float g, float b, float a, int light, int overlay, Vec3 eye, boolean rim) {
		tube(vc, pose, normals, origin, spine, side, up, radius, inflate, r, g, b, a, light, overlay, eye, rim, 0);
	}

	/** As above, from ring {@code from} back (a risen Vestige's fore-body is its fragment's bone: #fragment). */
	private static void tube(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, Vec3[] spine, Vec3[] side, Vec3[] up, double[] radius,
			double inflate, float r, float g, float b, float a, int light, int overlay, Vec3 eye, boolean rim, int from) {
		tube(vc, pose, normals, origin, spine, side, up, radius, inflate, r, g, b, a, light, overlay, eye, rim, from, null);
	}

	/** As above, each ring's alpha times {@code ringFade}'s (null: whole). */
	private static void tube(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, Vec3[] spine, Vec3[] side, Vec3[] up, double[] radius,
			double inflate, float r, float g, float b, float alpha, int light, int overlay, Vec3 eye, boolean rim, int from, float[] ringFade) {
		for (int i = from; i < RINGS; i++) {
			float a = ringFade == null ? alpha : alpha * ringFade[i], aNext = ringFade == null ? alpha : alpha * ringFade[i + 1];
			if (a <= 0.004f && aNext <= 0.004f) continue;
			for (int k = 0; k < SIDES; k++) {
				double a0 = k / (double) SIDES * Math.PI * 2, a1 = (k + 1) / (double) SIDES * Math.PI * 2;
				Vec3 n00 = side[i].scale(Math.cos(a0)).add(up[i].scale(Math.sin(a0)));
				Vec3 n01 = side[i].scale(Math.cos(a1)).add(up[i].scale(Math.sin(a1)));
				Vec3 n10 = side[i + 1].scale(Math.cos(a0)).add(up[i + 1].scale(Math.sin(a0)));
				Vec3 n11 = side[i + 1].scale(Math.cos(a1)).add(up[i + 1].scale(Math.sin(a1)));
				// The skin's pattern several times round and along: fine scales, small glints.
				float u0 = k * 3f / SIDES, u1 = (k + 1) * 3f / SIDES, v0 = i / 1.5f, v1 = (i + 1) / 1.5f;
				// Round first, then down the body: counter-clockwise seen from outside, so it faces out.
				vertex(vc, pose, normals, origin, spine[i].add(n00.scale(radius[i] * inflate)), n00, u0, v0, r, g, b, a, light, overlay, eye, rim);
				vertex(vc, pose, normals, origin, spine[i].add(n01.scale(radius[i] * inflate)), n01, u1, v0, r, g, b, a, light, overlay, eye, rim);
				vertex(vc, pose, normals, origin, spine[i + 1].add(n11.scale(radius[i + 1] * inflate)), n11, u1, v1, r, g, b, aNext, light, overlay, eye, rim);
				vertex(vc, pose, normals, origin, spine[i + 1].add(n10.scale(radius[i + 1] * inflate)), n10, u0, v1, r, g, b, aNext, light, overlay, eye, rim);
			}
		}
	}

	/**
	 * Each ring of a body's tube by how near the eye is to it: none where the eye is inside it or nearly so, whole from some three of its
	 * radii off (round 5's visual review: the risen Vestige's limb, passing through the eye, filled the view black).
	 */
	private static float[] nearEye(Vec3[] spine, double[] radius, Vec3 eye) {
		float[] out = new float[RINGS + 1];
		for (int i = 0; i <= RINGS; i++) out[i] = (float) smooth((spine[i].distanceTo(eye) / Math.max(1e-3, radius[i]) - 1.2) / 2.0);
		return out;
	}

	/** A shape lofted through elliptical rings ([centre, side half-axis, up half-axis]), its ends closed by the rings narrowing. */
	private static void loft(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, List<Vec3[]> rings, float r, float g, float b, float a,
			int light, int overlay, Vec3 eye, boolean rim) {
		for (int i = 0; i < rings.size() - 1; i++) {
			Vec3[] p = rings.get(i), q = rings.get(i + 1);
			for (int k = 0; k < SIDES; k++) {
				double a0 = k / (double) SIDES * Math.PI * 2, a1 = (k + 1) / (double) SIDES * Math.PI * 2;
				Vec3 p0 = p[0].add(p[1].scale(Math.cos(a0))).add(p[2].scale(Math.sin(a0)));
				Vec3 p1 = p[0].add(p[1].scale(Math.cos(a1))).add(p[2].scale(Math.sin(a1)));
				Vec3 q0 = q[0].add(q[1].scale(Math.cos(a0))).add(q[2].scale(Math.sin(a0)));
				Vec3 q1 = q[0].add(q[1].scale(Math.cos(a1))).add(q[2].scale(Math.sin(a1)));
				Vec3 n0 = p[1].normalize().scale(Math.cos(a0)).add(p[2].normalize().scale(Math.sin(a0)));
				Vec3 n1 = p[1].normalize().scale(Math.cos(a1)).add(p[2].normalize().scale(Math.sin(a1)));
				float u0 = k / (float) SIDES, u1 = (k + 1) / (float) SIDES, v0 = i / 4f, v1 = (i + 1) / 4f;
				// Forward first, then round: counter-clockwise seen from outside, so it faces out.
				vertex(vc, pose, normals, origin, p0, n0, u0, v0, r, g, b, a, light, overlay, eye, rim);
				vertex(vc, pose, normals, origin, q0, n0, u0, v1, r, g, b, a, light, overlay, eye, rim);
				vertex(vc, pose, normals, origin, q1, n1, u1, v1, r, g, b, a, light, overlay, eye, rim);
				vertex(vc, pose, normals, origin, p1, n1, u1, v0, r, g, b, a, light, overlay, eye, rim);
			}
		}
	}

	/**
	 * One vertex, its position given in the world and drawn relative to the entity. {@code rim}: only as bright as it is seen
	 * edge-on (its normal across the line of sight), the void's light catching its outline.
	 */
	private static void vertex(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, Vec3 at, Vec3 normal, float u, float v,
			float r, float g, float b, float a, int light, int overlay, Vec3 eye, boolean rim) {
		float k = 1;
		if (rim) {
			Vec3 view = at.subtract(eye).normalize();
			double edge = 1 - Math.abs(view.dot(normal));
			k = (float) (edge * edge * edge);
		}
		Vec3 p = at.subtract(origin);
		vc.vertex(pose, (float) p.x, (float) p.y, (float) p.z).color(r * k, g * k, b * k, a * (rim ? k : 1)).uv(u, v).overlayCoords(overlay).uv2(light)
				.normal(normals, (float) normal.x, (float) normal.y, (float) normal.z).endVertex();
	}

	/** Long glassy fangs: up from the lower jaw's edges (longest at the front), down from the skull's. */
	private static void teeth(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, Vec3 head, Vec3 f, Vec3 u, Vec3 r, double r0, double open,
			int light, int overlay, float fade) {
		Vec3 hinge = head.add(f.scale(0.1 * r0)).add(u.scale(-0.55 * r0));
		Vec3 jf = f.scale(Math.cos(open)).add(u.scale(-Math.sin(open)));
		Vec3 ju = u.scale(Math.cos(open)).add(f.scale(Math.sin(open)));
		for (int sideSign = -1; sideSign <= 1; sideSign += 2) {
			// The lower jaw's fangs: few, long and needle-thin, the front ones longest, leaning forward.
			for (int i = 0; i < 7; i++) {
				double along = 0.6 + i * 0.4;
				double width = 0.78 - along * 0.17;
				Vec3 base = hinge.add(jf.scale(along * r0)).add(r.scale(sideSign * width * 0.85 * r0)).add(ju.scale(0.3 * r0));
				double length = (0.55 + 0.95 * (i / 6.0)) * r0;
				Vec3 tip = base.add(ju.scale(length)).add(jf.scale(0.35 * length)).add(r.scale(-sideSign * 0.1 * length));
				fang(vc, pose, normals, origin, base, tip, jf, r, 0.04 * r0, light, overlay, fade);
			}
			for (int i = 0; i < 4; i++) {
				double along = 0.9 + i * 0.4;
				Vec3 base = head.add(f.scale(along * r0)).add(r.scale(sideSign * (0.7 - along * 0.18) * r0)).add(u.scale(-0.45 * r0));
				double length = (0.55 + 0.4 * (i / 3.0)) * r0;
				Vec3 tip = base.add(u.scale(-length)).add(f.scale(0.22 * length));
				fang(vc, pose, normals, origin, base, tip, f, r, 0.035 * r0, light, overlay, fade);
			}
		}
	}

	/** A fang: a thin four-sided spike from {@code base} to {@code tip}. */
	private static void fang(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, Vec3 base, Vec3 tip, Vec3 a, Vec3 b, double width,
			int light, int overlay, float fade) {
		Vec3[] corners = {base.add(a.scale(width)), base.add(b.scale(width)), base.add(a.scale(-width)), base.add(b.scale(-width))};
		for (int i = 0; i < 4; i++) {
			Vec3 c0 = corners[i], c1 = corners[(i + 1) % 4];
			Vec3 n = c1.subtract(c0).cross(tip.subtract(c0)).normalize();
			plain(vc, pose, normals, origin, c0, n, 0.86f, 0.88f, 0.92f, fade, light, overlay);
			plain(vc, pose, normals, origin, c1, n, 0.86f, 0.88f, 0.92f, fade, light, overlay);
			plain(vc, pose, normals, origin, tip, n, 0.95f, 0.95f, 1f, fade, light, overlay);
			plain(vc, pose, normals, origin, tip, n, 0.95f, 0.95f, 1f, fade, light, overlay);
		}
	}

	/** Its eyes: a disc on each side of the skull ({@code size}: of the full eye; the glow draws a smaller, brighter heart). */
	private static void eyes(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, Vec3 head, Vec3 f, Vec3 u, Vec3 r, double r0,
			float cr, float cg, float cb, double size, int light, int overlay, float fade) {
		for (int sideSign = -1; sideSign <= 1; sideSign += 2) {
			Vec3 out = r.scale(sideSign);
			Vec3 centre = head.add(f.scale(1.25 * r0)).add(u.scale(0.25 * r0)).add(out.scale(0.8 * r0));
			double radius = 0.42 * r0 * size;
			int n = 16;
			for (int i = 0; i < n; i++) {
				double a0 = i / (double) n * Math.PI * 2, a1 = (i + 1) / (double) n * Math.PI * 2;
				Vec3 p0 = centre.add(f.scale(Math.cos(a0) * radius)).add(u.scale(Math.sin(a0) * radius));
				Vec3 p1 = centre.add(f.scale(Math.cos(a1) * radius)).add(u.scale(Math.sin(a1) * radius));
				plain(vc, pose, normals, origin, centre.add(out.scale(0.08 * r0)), out, cr, cg, cb, fade, light, overlay);
				plain(vc, pose, normals, origin, p0, out, cr * 0.85f, cg * 0.85f, cb * 0.9f, fade, light, overlay);
				plain(vc, pose, normals, origin, p1, out, cr * 0.85f, cg * 0.85f, cb * 0.9f, fade, light, overlay);
				plain(vc, pose, normals, origin, centre.add(out.scale(0.08 * r0)), out, cr, cg, cb, fade, light, overlay);
			}
		}
	}

	/** Lights along its belly, two rows, pulsing slowly down its length. */
	private static void photophores(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, Vec3[] spine, Vec3[] side, Vec3[] up, double[] radius,
			float time, Vec3 eye, float fade, int overlay) {
		for (int i = 2; i < RINGS - 6; i++) {
			float pulse = 0.55f + 0.45f * Mth.sin(time * 0.15f - i * 0.5f);
			for (int sideSign = -1; sideSign <= 1; sideSign += 2) {
				Vec3 normal = up[i].scale(-0.85).add(side[i].scale(sideSign * 0.5)).normalize();
				Vec3 at = spine[i].add(normal.scale(radius[i] * 1.02));
				double size = Math.max(0.12, radius[i] * 0.16);
				billboard(vc, pose, normals, origin, at, eye, size, 0.55f * pulse, 0.5f * pulse, 1f * pulse, fade, overlay);
			}
		}
	}

	/** The barbel under its chin, swaying, and the glowing lure at its end. */
	private static void lure(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, Vec3 head, Vec3 f, Vec3 u, Vec3 r, double r0, double open,
			float time, Vec3 eye, float fade, int overlay) {
		Vec3 hinge = head.add(f.scale(0.1 * r0)).add(u.scale(-0.55 * r0));
		Vec3 jf = f.scale(Math.cos(open)).add(u.scale(-Math.sin(open)));
		Vec3 start = hinge.add(jf.scale(2.6 * r0)).add(u.scale(-0.35 * r0));
		Vec3 last = start;
		int n = 10;
		for (int i = 1; i <= n; i++) {
			double t = i / (double) n;
			Vec3 at = start.add(u.scale(-3.2 * r0 * t)).add(f.scale(-1.2 * r0 * t * t)).add(r.scale(Math.sin(time * 0.1 + t * 3) * 0.4 * r0 * t));
			segment(vc, pose, normals, origin, last, at, eye, 0.035 * r0, 0.45f, 0.3f, 0.65f, fade, overlay);
			last = at;
		}
		float pulse = 0.75f + 0.25f * Mth.sin(time * 0.2f);
		billboard(vc, pose, normals, origin, last, eye, 0.45 * r0, 0.85f * pulse, 0.75f * pulse, 1f * pulse, fade, overlay);
		billboard(vc, pose, normals, origin, last, eye, 1.4 * r0, 0.3f * pulse, 0.15f * pulse, 0.5f * pulse, fade, overlay);
	}

	/** Its fins as sheets: each a fan from its root along the body out to its tip. */
	private static void finSheets(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, List<double[]> fins, float r, float g, float b, float a,
			int light, int overlay) {
		for (double[] fin : fins) {
			Vec3[] q = finShape(fin);
			if (q == null) continue;
			Vec3 n = q[1].subtract(q[0]).cross(q[2].subtract(q[0])).normalize();
			for (int pass = 0; pass < 2; pass++) {
				Vec3 nn = pass == 0 ? n : n.scale(-1);
				plain(vc, pose, normals, origin, q[0], nn, r, g, b, a, light, overlay);
				plain(vc, pose, normals, origin, q[1], nn, r, g, b, a, light, overlay);
				plain(vc, pose, normals, origin, q[2], nn, r * 1.5f, g * 1.5f, b * 1.5f, a, light, overlay);
				plain(vc, pose, normals, origin, q[3], nn, r, g, b, a, light, overlay);
			}
		}
	}

	/** Their glowing edges. */
	private static void finEdges(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, List<double[]> fins, float fade, int overlay, Vec3 eye) {
		for (double[] fin : fins) {
			Vec3[] q = finShape(fin);
			if (q == null) continue;
			double w = Math.max(0.05, q[0].distanceTo(q[2]) * 0.025);
			segment(vc, pose, normals, origin, q[1], q[2], eye, w, 0.6f, 0.25f, 1f, fade, overlay);
			segment(vc, pose, normals, origin, q[2], q[3], eye, w, 0.6f, 0.25f, 1f, fade, overlay);
		}
	}

	/** A fin's four corners (root front, root back, tip, trailing tip), worked out from the last drawn spine (null if out of range). */
	private static Vec3[] finShape(double[] fin) {
		Vec3[] spine = lastSpine, side = lastSide, up = lastUp;
		double[] radius = lastRadius;
		if (spine == null) return null;
		int i = (int) fin[0];
		if (i < 1 || i >= RINGS) return null;
		Vec3 out = switch ((int) fin[1]) {
			case 1 -> side[i].add(up[i].scale(-0.3)).normalize();
			case -1 -> side[i].scale(-1).add(up[i].scale(-0.3)).normalize();
			case 2 -> up[i];
			case -2 -> up[i].scale(-1);
			default -> up[i].scale(0.6);
		};
		double size = fin[2] * lastR0 * (fin[1] == 3 ? 0.9 : 0.7);
		Vec3 front = spine[Math.max(0, i - 1)].add(out.scale(radius[i] * 0.8));
		Vec3 back = spine[Math.min(RINGS, i + 2)].add(out.scale(radius[Math.min(RINGS, i + 2)] * 0.8));
		Vec3 along = back.subtract(front).normalize();
		Vec3 tip = front.add(out.scale(size)).add(along.scale(size * 0.6));
		Vec3 trailing = back.add(out.scale(size * 0.55)).add(along.scale(size * 0.4));
		return new Vec3[] {front, back, trailing.add(tip).scale(0.5).add(out.scale(size * 0.2)), trailing};
	}

	/** The spine last drawn (render is on the one render thread), for the fins worked out from it. */
	private static Vec3[] lastSpine, lastSide, lastUp;
	private static double[] lastRadius;
	private static double lastR0;

	/** A thin glowing strip from {@code a} to {@code b}, turned to face the eye. */
	private static void segment(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, Vec3 a, Vec3 b, Vec3 eye, double width,
			float r, float g, float bl, float fade, int overlay) {
		Vec3 along = b.subtract(a);
		Vec3 across = along.cross(a.subtract(eye)).normalize().scale(width);
		if (!Double.isFinite(across.x)) return;
		Vec3 n = a.subtract(eye).normalize().scale(-1);
		plain(vc, pose, normals, origin, a.add(across), n, r, g, bl, fade, LightTexture.FULL_BRIGHT, overlay);
		plain(vc, pose, normals, origin, b.add(across), n, r, g, bl, fade, LightTexture.FULL_BRIGHT, overlay);
		plain(vc, pose, normals, origin, b.subtract(across), n, r, g, bl, fade, LightTexture.FULL_BRIGHT, overlay);
		plain(vc, pose, normals, origin, a.subtract(across), n, r, g, bl, fade, LightTexture.FULL_BRIGHT, overlay);
	}

	/** A small square facing the eye (a light). */
	private static void billboard(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, Vec3 at, Vec3 eye, double size,
			float r, float g, float b, float fade, int overlay) {
		Vec3 view = at.subtract(eye).normalize();
		Vec3 right = view.cross(new Vec3(0, 1, 0));
		if (right.lengthSqr() < 1e-6) right = view.cross(new Vec3(1, 0, 0));
		right = right.normalize().scale(size / 2);
		Vec3 upv = right.cross(view).normalize().scale(size / 2);
		Vec3 n = view.scale(-1);
		plain(vc, pose, normals, origin, at.subtract(right).subtract(upv), n, r, g, b, fade, LightTexture.FULL_BRIGHT, overlay);
		plain(vc, pose, normals, origin, at.add(right).subtract(upv), n, r, g, b, fade, LightTexture.FULL_BRIGHT, overlay);
		plain(vc, pose, normals, origin, at.add(right).add(upv), n, r, g, b, fade, LightTexture.FULL_BRIGHT, overlay);
		plain(vc, pose, normals, origin, at.subtract(right).add(upv), n, r, g, b, fade, LightTexture.FULL_BRIGHT, overlay);
	}

	private static void plain(VertexConsumer vc, Matrix4f pose, Matrix3f normals, Vec3 origin, Vec3 at, Vec3 n, float r, float g, float b, float a,
			int light, int overlay) {
		Vec3 p = at.subtract(origin);
		vc.vertex(pose, (float) p.x, (float) p.y, (float) p.z).color(r, g, b, a).uv(0.5f, 0.5f).overlayCoords(overlay).uv2(light)
				.normal(normals, (float) n.x, (float) n.y, (float) n.z).endVertex();
	}
}
