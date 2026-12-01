package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.AstralPlanets;
import com.example.defyingtheheavens.CorpseLand;
import com.example.defyingtheheavens.CorpseRealms;
import com.example.defyingtheheavens.ModDimensions;
import com.example.defyingtheheavens.PlanetDay;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * A corpse realm's gate open (CorpseRealms#gateOpen: three minutes from each dawn), as light: a sheet of cold light filling its ring and a
 * glow rising from it up to the lid, coming on as it opens and going as it closes. Round 3's visual review of Part F: open, the ring held
 * only a thin spray of sparks, "the plainest thing in the set". Its light added onto the world, tested against its depth.
 */
final class CorpseGate {
	private CorpseGate() {}

	/** Drawn to one within this of the gate (blocks, across the land). */
	private static final double REACH = 512;
	/** How long it takes to come on and to go (ticks). */
	private static final float EASE = 60;
	/** Its light: cold, near white. */
	private static final float[] LIGHT = {0.72f, 0.94f, 1.0f};

	static void register() {
		WorldRenderEvents.AFTER_TRANSLUCENT.register(CorpseGate::render);
	}

	private static void render(WorldRenderContext context) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || context.camera() == null || !ModDimensions.isCorpseRealm(mc.level.dimension())) return;
		Vec3 eye = context.camera().getPosition();
		AstralPlanets.Corpse c = CorpseLand.at(eye.x, eye.z);
		if (c == null || !CorpseLand.hasLand(c.index())) return;
		long dayTime = mc.level.getLevelData().getDayTime();
		if (!CorpseRealms.gateOpen(dayTime)) return;
		int[] gate = CorpseLand.gate(c);
		double gx = gate[0] + 0.5, gy = gate[1] + 0.5, gz = gate[2] + 0.5;
		if ((gx - eye.x) * (gx - eye.x) + (gz - eye.z) * (gz - eye.z) > REACH * REACH) return;
		float t = Math.floorMod(dayTime, PlanetDay.DAY) + context.tickDelta();
		float on = Mth.clamp(t / EASE, 0, 1) * Mth.clamp((CorpseRealms.GATE_OPEN - t) / EASE, 0, 1);
		if (on <= 0.01f) return;
		float time = mc.level.getGameTime() + context.tickDelta();
		Matrix4f pose = context.matrixStack().last().pose();
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ZERO,
				GlStateManager.DestFactor.ONE);
		RenderSystem.enableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.disableCull();
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
		double cx = gx - eye.x, cy = gy - eye.y, cz = gz - eye.z;
		float pulse = 0.85f + 0.15f * Mth.sin(time * 0.06f);
		// The sheet in the ring: brightest at its middle, soft to the ring's inside, slow swirls of brighter light turning in it.
		double r = CorpseLand.GATE_RADIUS - 1.2;
		int around = 48, rings = 6;
		for (int k = 0; k < rings; k++) {
			double r0 = r * k / rings, r1 = r * (k + 1) / rings;
			for (int i = 0; i < around; i++) {
				double a0 = Math.PI * 2 * i / around, a1 = Math.PI * 2 * (i + 1) / around;
				float s00 = sheet(k / (float) rings, a0, time), s01 = sheet(k / (float) rings, a1, time);
				float s10 = sheet((k + 1) / (float) rings, a0, time), s11 = sheet((k + 1) / (float) rings, a1, time);
				float lit = 0.62f * on * pulse;
				vertex(buffer, pose, cx + Math.cos(a0) * r0, cy, cz + Math.sin(a0) * r0, s00 * lit);
				vertex(buffer, pose, cx + Math.cos(a0) * r1, cy, cz + Math.sin(a0) * r1, s10 * lit);
				vertex(buffer, pose, cx + Math.cos(a1) * r1, cy, cz + Math.sin(a1) * r1, s11 * lit);
				vertex(buffer, pose, cx + Math.cos(a0) * r0, cy, cz + Math.sin(a0) * r0, s00 * lit);
				vertex(buffer, pose, cx + Math.cos(a1) * r1, cy, cz + Math.sin(a1) * r1, s11 * lit);
				vertex(buffer, pose, cx + Math.cos(a1) * r0, cy, cz + Math.sin(a1) * r0, s01 * lit);
			}
		}
		// The glow rising from it to the lid: a column of light fading as it rises and toward its edge as seen (two shells, the inner brighter).
		double top = CorpseLand.LID_Y - gy;
		for (int shell = 0; shell < 2; shell++) {
			double cr = r * (shell == 0 ? 0.55 : 0.9);
			float strength = (shell == 0 ? 0.34f : 0.16f) * on * pulse;
			int steps = 6;
			for (int s = 0; s < steps; s++) {
				double y0 = top * s / steps, y1 = top * (s + 1) / steps;
				float f0 = rise(s / (float) steps) * strength, f1 = rise((s + 1) / (float) steps) * strength;
				for (int i = 0; i < around; i++) {
					double a0 = Math.PI * 2 * i / around, a1 = Math.PI * 2 * (i + 1) / around;
					double x0 = cx + Math.cos(a0) * cr, z0 = cz + Math.sin(a0) * cr, x1 = cx + Math.cos(a1) * cr, z1 = cz + Math.sin(a1) * cr;
					// Faint where it faces the eye, fuller where it's seen edge on (a column of light, not a tube's face).
					float e0 = edge(x0, cy + y0, z0, Math.cos(a0), Math.sin(a0)), e1 = edge(x1, cy + y0, z1, Math.cos(a1), Math.sin(a1));
					vertex(buffer, pose, x0, cy + y0, z0, f0 * e0);
					vertex(buffer, pose, x1, cy + y0, z1, f0 * e1);
					vertex(buffer, pose, x1, cy + y1, z1, f1 * e1);
					vertex(buffer, pose, x0, cy + y0, z0, f0 * e0);
					vertex(buffer, pose, x1, cy + y1, z1, f1 * e1);
					vertex(buffer, pose, x0, cy + y1, z0, f1 * e0);
				}
			}
		}
		BufferUploader.drawWithShader(buffer.end());
		RenderSystem.depthMask(true);
		RenderSystem.enableCull();
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableBlend();
	}

	/** The sheet's light at {@code share} of the way out from its middle, at angle {@code a}: soft to its edge, two arms of brighter light turning. */
	private static float sheet(float share, double a, float time) {
		float soft = 1 - share * share;
		float swirl = 0.75f + 0.25f * Mth.sin((float) (a * 2 + share * 5 - time * 0.04));
		return Math.max(0, soft * swirl);
	}

	/** The column's light at {@code share} of the way up: full at the ring, gone at the lid. */
	private static float rise(float share) {
		float k = 1 - share;
		return k * k;
	}

	/** How edge on to the eye the column's side is at (x, y, z) (from the eye), its way out (nx, nz): 0.25 facing, 1 edge on. */
	private static float edge(double x, double y, double z, double nx, double nz) {
		double d = Math.sqrt(x * x + y * y + z * z);
		double facing = d < 1e-4 ? 1 : Math.abs(nx * x + nz * z) / d;
		return (float) (0.25 + 0.75 * (1 - facing));
	}

	private static void vertex(BufferBuilder buffer, Matrix4f pose, double x, double y, double z, float alpha) {
		buffer.vertex(pose, (float) x, (float) y, (float) z).color(LIGHT[0], LIGHT[1], LIGHT[2], Mth.clamp(alpha, 0, 1)).endVertex();
	}
}
