package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.TribulationCloud;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Realm-scaled storm banks whose individual clusters gather and swell at staggered times. Under a shader pack the storm is drawn
 * over the pack's finished frame instead ({@link TribulationLayer}): the pack drew it added onto the sky, pale and see-through.
 */
public class TribulationCloudRenderer extends EntityRenderer<TribulationCloud> {
	private static final ResourceLocation TEXTURE = new ResourceLocation("defying-the-heavens", "textures/entity/tribulation_cloud.png");
	static final RenderType CLOUD_LAYER = createCloudLayer();

	private static RenderType createCloudLayer() {
		RenderType emissive = RenderType.entityTranslucentEmissive(TEXTURE);
		// Vanilla's emissive layer only writes colour. Clouds render later, so they would
		// paint over this nearer storm unless its geometry also writes to the depth buffer.
		// Keep the same shader/blending for our hand-shaded clouds and lightning flashes.
		return new RenderType("defying_the_heavens_tribulation_cloud", emissive.format(), emissive.mode(),
				emissive.bufferSize(), emissive.affectsCrumbling(), true,
				() -> {
					emissive.setupRenderState();
					RenderSystem.depthMask(true);
				}, emissive::clearRenderState) {};
	}

	public TribulationCloudRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public void render(TribulationCloud cloud, float yaw, float partialTick, PoseStack poses, MultiBufferSource buffers, int light) {
		// In the film's rolling look, in the effects' layer (the user, 2026-11-22); this blocky storm is only its stand-in if that fails.
		if (TribulationStorm.takes(cloud, partialTick)) return;
		if (TribulationLayer.takes(cloud, partialTick, poses)) return; // a shader pack is on: drawn over its frame
		draw(cloud, partialTick, poses, buffers.getBuffer(CLOUD_LAYER));
	}

	/** The storm's cells into {@code vertices} (CLOUD_LAYER's): as the world is drawn, or later over a shader pack's frame (TribulationLayer). */
	static void draw(TribulationCloud cloud, float partialTick, PoseStack poses, VertexConsumer vertices) {
		// Shared world time keeps shape animation consistent for observers joining later.
		double time = cloud.level().getGameTime() + (double) partialTick;
		float age = (float) (time % 1000000);
		float formation = cloud.formationAge(partialTick);
		int tier = cloud.stormTier();
		float flash = cloud.flashStrength();
		boolean ghost = cloud.isGhost(); // the Netherworld's tribulation's storm: dark teal, whatever the sky
		// A lifespan tribulation's storm grows as its power does (TribulationCloud#growth): thicker, and darker, as well as wider.
		float grown = cloud.growth() - 1.0f;
		double darker = Math.max(0.35, 1.0 - grown * 0.18);
		Vec3 color = (ghost ? GHOST_STORM.scale(1.0 - tier * 0.08)
				: ((ClientLevel) cloud.level()).getCloudColor(partialTick).scale(0.78 - tier * 0.09)).scale(darker);
		poses.pushPose();
		poses.scale(cloud.stormScale() * 2.0f, (1.5f + tier * 0.18f) * (1.0f + grown * 0.5f), cloud.stormScale() * 2.0f);
		poses.mulPose(Axis.YP.rotationDegrees(Mth.sin(age * 0.0015f) * 8.0f));

		// A rounded, irregular silhouette about 17 blocks across. Individual lobes rise and sink slightly.
		for (int x = -2; x <= 2; x++) {
			for (int z = -2; z <= 2; z++) {
				if (x * x + z * z > 5) continue;
				int shape = Math.floorMod(x * 31 + z * 17, 7);
				float growth = growth(formation, (Math.abs(x) + Math.abs(z)) * 3 + shape * 2, 22 + shape * 2);
				if (growth <= 0) continue;
				float bob = Mth.sin(age * 0.028f + shape) * 0.28f;
				float cx = x * 2.6f + Mth.sin(age * 0.018f + shape) * 0.45f;
				float cz = z * 2.6f + Mth.cos(age * 0.021f + shape) * 0.45f;
				float halfWidth = 1.6f + shape * 0.07f + Mth.sin(age * 0.009f + shape) * 0.22f;
				float bottom = 0.4f + bob + (shape % 3) * 0.13f;
				float top = bottom + 1.3f + shape * 0.18f;
				poses.pushPose();
				poses.translate(cx, bottom, cz);
				poses.scale(growth, growth, growth);
				poses.translate(-cx, -bottom, -cz);
				box(vertices, poses.last(), color, cx - halfWidth, bottom, cz - halfWidth,
						cx + halfWidth, top, cz + halfWidth, 1.0f, flash, ghost);
				if (x * x + z * z <= 2) {
					box(vertices, poses.last(), color, cx - 1.25f, top - 0.2f, cz - 1.25f,
							cx + 1.25f, top + 1.2f, cz + 1.25f, 1.0f, flash, ghost);
				}
				poses.popPose();
			}
		}
		// Uneven detached clusters: offset overlapping slabs like the reference, not a uniform ring.
		int clusters = 8 + tier * 4;
		for (int i = 0; i < clusters; i++) {
			float angle = i * 2.399963f + Mth.sin(i * 2.3f) * 0.18f;
			float radius = 9.0f + (i % 4) * 1.4f;
			float cx = Mth.cos(angle) * radius + Mth.sin(age * 0.006f + i) * 1.4f;
			float cz = Mth.sin(angle) * radius + Mth.cos(age * 0.007f + i) * 1.3f;
			float bottom = 1.0f + (i % 3) * 0.7f + Mth.sin(age * 0.009f + i) * 0.5f;
			float width = 1.3f + (i % 3) * 0.45f;
			for (int lobe = 0; lobe < 2 + i % 3; lobe++) {
				float growth = growth(formation, 9 + (i * 13 % 27) + lobe * 3, 20 + (i * 7 % 14));
				if (growth <= 0) continue;
				float phase = i * 1.7f + lobe * 2.1f;
				float morph = 1.0f + Mth.sin(age * 0.008f + phase) * 0.2f;
				float dx = (lobe - 1) * width * 0.75f + Mth.sin(age * 0.005f + phase) * 0.35f;
				float dz = ((lobe % 2) - 0.5f) * width * 0.9f;
				float halfX = width * morph * (0.75f + (i % 2) * 0.25f);
				float halfZ = width * (1.8f - morph) * (0.7f + (lobe % 2) * 0.3f);
				float y = bottom + lobe * 0.13f;
				poses.pushPose();
				poses.translate(cx + dx, y, cz + dz);
				poses.scale(growth, growth, growth);
				poses.translate(-cx - dx, -y, -cz - dz);
				box(vertices, poses.last(), color, cx + dx - halfX, y, cz + dz - halfZ,
						cx + dx + halfX, y + 0.8f + morph * 0.3f, cz + dz + halfZ,
						1.0f, flash, ghost);
				poses.popPose();
			}
		}
		poses.popPose();
	}

	private static float growth(float age, float delay, float duration) {
		float progress = Mth.clamp((age - delay) / duration, 0, 1);
		return progress * progress * (3 - 2 * progress);
	}

	/** The Netherworld's tribulation's storm: a dark teal, the yin's colour, lit cyan by its bolts. */
	private static final Vec3 GHOST_STORM = new Vec3(0.11, 0.25, 0.24);

	private static void box(VertexConsumer v, PoseStack.Pose pose, Vec3 color, float x0, float y0, float z0,
			float x1, float y1, float z1, float shade, float flash, boolean ghost) {
		face(v, pose, color, shade * 0.7f, flash, ghost, 0, -1, 0, x0,y0,z0, x1,y0,z0, x1,y0,z1, x0,y0,z1);
		face(v, pose, color, shade, flash, ghost, 0, 1, 0, x0,y1,z1, x1,y1,z1, x1,y1,z0, x0,y1,z0);
		face(v, pose, color, shade * 0.8f, flash, ghost, 0, 0, -1, x1,y0,z0, x0,y0,z0, x0,y1,z0, x1,y1,z0);
		face(v, pose, color, shade * 0.8f, flash, ghost, 0, 0, 1, x0,y0,z1, x1,y0,z1, x1,y1,z1, x0,y1,z1);
		face(v, pose, color, shade * 0.9f, flash, ghost, -1, 0, 0, x0,y0,z0, x0,y0,z1, x0,y1,z1, x0,y1,z0);
		face(v, pose, color, shade * 0.9f, flash, ghost, 1, 0, 0, x1,y0,z1, x1,y0,z0, x1,y1,z0, x1,y1,z1);
	}

	private static void face(VertexConsumer v, PoseStack.Pose pose, Vec3 color, float shade, float flash, boolean ghost, float nx, float ny, float nz,
			float x0,float y0,float z0, float x1,float y1,float z1, float x2,float y2,float z2, float x3,float y3,float z3) {
		// A strike lights the cloud from within: the heavens' a pale blue, the Netherworld's a cyan.
		float red = Math.min(1, (float) color.x * shade + flash * (ghost ? 0.08f : 0.16f));
		float green = Math.min(1, (float) color.y * shade + flash * (ghost ? 0.30f : 0.20f));
		float blue = Math.min(1, (float) color.z * shade + flash * (ghost ? 0.26f : 0.28f));
		vertex(v, pose, x0,y0,z0, 0,0, nx,ny,nz, red,green,blue);
		vertex(v, pose, x1,y1,z1, 1,0, nx,ny,nz, red,green,blue);
		vertex(v, pose, x2,y2,z2, 1,1, nx,ny,nz, red,green,blue);
		vertex(v, pose, x3,y3,z3, 0,1, nx,ny,nz, red,green,blue);
	}

	private static void vertex(VertexConsumer v, PoseStack.Pose pose, float x, float y, float z, float u, float uv,
			float nx, float ny, float nz, float r, float g, float b) {
		v.vertex(pose.pose(), x, y, z).color(r, g, b, 0.88f).uv(u, uv)
				.overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
				.normal(pose.normal(), nx, ny, nz).endVertex();
	}

	@Override
	public ResourceLocation getTextureLocation(TribulationCloud cloud) {
		return TEXTURE;
	}
}
