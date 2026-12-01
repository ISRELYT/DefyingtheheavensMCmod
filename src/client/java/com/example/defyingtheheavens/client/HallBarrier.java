package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.ModDimensions;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/**
 * The barrier over a Master's Hall (MasterHall#guards: the land round it the powers, the rot and strangers' hands may not touch), as the land
 * one stands on has it (KeeperPowers' keeper_sky packet): a dome of faint pale-gold light over the hall, brighter toward its rim as a
 * bubble is (its near half alone from outside, as ClientLawDomains' spheres), slow bands of light rising up it, and a ring where it meets
 * the ground; half as bright while the hall is unkept. Part G's G2f: Checkpoint G's reviews found the barrier had no look of its own.
 * See-through (SpellRender#clear), so it shows by day.
 */
public final class HallBarrier {
	/** The dome's reach (it covers the guarded square's corners: MasterHall#GUARD 16 each way) and how far off it's drawn. */
	private static final float RADIUS = 23;
	private static final double DRAW_RANGE = 192;
	private static final int RINGS = 12, SEGMENTS = 48;
	/** Its alpha at its middle, at its rim and from within; the rising bands' share. */
	private static final float MIDDLE = 0.04f, RIM = 0.26f, INSIDE = 0.03f, BANDS = 0.5f;
	private static final float[] GOLD = {1.0f, 0.88f, 0.55f};

	/** The hall over the land one stands on (null: none), and whether it's kept. */
	private static BlockPos hall;
	private static boolean kept;

	static void set(BlockPos at, boolean isKept) {
		hall = at;
		kept = isKept;
	}

	/** WorldRenderEvents.AFTER_ENTITIES. */
	static void render(WorldRenderContext context) {
		Minecraft mc = Minecraft.getInstance();
		BlockPos at = hall;
		if (at == null || mc.level == null || !ModDimensions.isCorpseRealm(mc.level.dimension())) return;
		Vec3 cam = context.camera().getPosition();
		Vec3 centre = new Vec3(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
		if (centre.distanceTo(cam) > DRAW_RANGE + RADIUS) return;
		float time = mc.level.getGameTime() + context.tickDelta();
		float shown = kept ? 1 : 0.5f;
		PoseStack pose = context.matrixStack();
		MultiBufferSource buffers = SpellBuffers.begin(context.consumers() == null ? mc.renderBuffers().bufferSource() : context.consumers());
		try {
			pose.pushPose();
			pose.translate(centre.x - cam.x, centre.y - cam.y, centre.z - cam.z);
			Vec3 eye = cam.subtract(centre);
			// (Below the terrace but within its reach counts as inside too: the dome is seen from beneath. Round 3's technical review: with
			// the height test, one on the slope there saw nothing, every face culled.)
			boolean inside = eye.lengthSqr() < (double) RADIUS * RADIUS;
			dome(buffers.getBuffer(SpellRender.clear(SpellRender.GLOW)), pose.last(), eye, inside, shown, time);
			SpellRender.disc(buffers.getBuffer(SpellRender.clear(SpellRender.RING)), pose.last(), RADIUS, 0.15f, 0, GOLD, 0.35f * shown, SpellRender.FULL_BRIGHT);
			pose.popPose();
		} finally {
			SpellBuffers.end();
		}
	}

	/** The upper half of a sphere of {@link #RADIUS} about the pose's origin, {@code eye} the camera from it. */
	private static void dome(VertexConsumer vc, PoseStack.Pose pose, Vec3 eye, boolean inside, float shown, float time) {
		for (int i = 0; i < RINGS; i++) {
			double p0 = Math.PI / 2 * i / RINGS, p1 = Math.PI / 2 * (i + 1) / RINGS;
			for (int j = 0; j < SEGMENTS; j++) {
				double t0 = Math.PI * 2 * j / SEGMENTS, t1 = Math.PI * 2 * (j + 1) / SEGMENTS;
				if (!inside) {
					double pm = (p0 + p1) / 2, tm = (t0 + t1) / 2;
					double nx = Math.sin(pm) * Math.cos(tm), ny = Math.cos(pm), nz = Math.sin(pm) * Math.sin(tm);
					if ((eye.x - nx * RADIUS) * nx + (eye.y - ny * RADIUS) * ny + (eye.z - nz * RADIUS) * nz <= 0) continue;
				}
				corner(vc, pose, p0, t0, eye, inside, shown, time);
				corner(vc, pose, p1, t0, eye, inside, shown, time);
				corner(vc, pose, p1, t1, eye, inside, shown, time);
				corner(vc, pose, p0, t1, eye, inside, shown, time);
			}
		}
	}

	/** One corner: lit by how edge-on it's seen, and by the bands of light rising slowly from the ground to the crown. */
	private static void corner(VertexConsumer vc, PoseStack.Pose pose, double polar, double azimuth, Vec3 eye, boolean inside, float shown, float time) {
		float nx = (float) (Math.sin(polar) * Math.cos(azimuth)), ny = (float) Math.cos(polar), nz = (float) (Math.sin(polar) * Math.sin(azimuth));
		float x = nx * RADIUS, y = ny * RADIUS, z = nz * RADIUS;
		float alpha;
		if (inside) {
			alpha = INSIDE;
		} else {
			double dx = eye.x - x, dy = eye.y - y, dz = eye.z - z;
			double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
			float rim = 1 - (float) Math.min(1, Math.abs(dx * nx + dy * ny + dz * nz) / Math.max(1.0e-4, distance));
			alpha = MIDDLE + (RIM - MIDDLE) * rim * rim;
		}
		float band = 0.5f + 0.5f * (float) Math.sin(polar * 9 + time * 0.05);
		alpha *= 1 - BANDS + BANDS * band * band;
		SpellRender.vertex(vc, pose, x, y, z, GOLD[0], GOLD[1], GOLD[2], alpha * shown, 0.5f, 0.5f, SpellRender.FULL_BRIGHT, nx, ny, nz);
	}

	private HallBarrier() {}
}
