package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.DefyingTheHeavens;
import com.example.defyingtheheavens.TribulationCloud;
import com.example.defyingtheheavens.client.compat.ShaderPacks;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.shaders.BlendMode;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

/**
 * A tribulation's storm and bolts under a shader pack, drawn as they are without one. Iris draws the storm's render type through the
 * pack's glowing-eyes program (Complementary: gbuffers_spidereyes), which it blends ADDED onto whatever lies behind, so the dark cells
 * came out as pale, see-through boxes against a bright sky. A bolt the pack doesn't know for lightning it drew as a faint pane among
 * the entities, before its own clouds and its water: whatever lay behind the bolt was cut away (water seen through to its bed, a
 * window in the clouds), and it cast a long shadow on the ground.
 * So while a pack is on, the storm's and the bolts' renderers only note what they would draw ({@link #takes}; nothing in the pack's
 * shadow pass, so neither casts a shadow, as without a pack), and at the end of the world's drawing (WorldRenderEvents.END) they are
 * drawn here with the game's own shaders, into a target of their own holding the world's depth (so hills, trees, water before them and
 * the hand still hide them), and laid over the pack's finished frame ({@link #composite}, GameRendererMixin: after SkyLayer, before
 * Qi Sense's grey): the same cells, shading and flashes, the same blue bolts, as without a pack. Under the storm, first, the open sky
 * near it is pulled toward the overcast grey the sky has without a pack ({@link #OVERCAST}): the pack paints its sky from the sky's
 * colour, which the storm already greys (TribulationAtmosphere), but its own sunlit clouds and the sun's glare stayed bright.
 * The pack's own fog, bloom and grading don't reach what is drawn here. Without a pack none of this runs.
 */
public final class TribulationLayer {
	/** How far, at its strongest, the open sky near a storm is pulled to the overcast grey (the pack's clouds and sun stay as soft shapes). */
	static final float OVERCAST = 0.7f;
	/** More storms or bolts than this in one frame aren't drawn (no frame holds so many). */
	private static final int MOST = 64;

	private record Storm(TribulationCloud cloud, float partialTick, Matrix4f pose, Matrix3f normal) {}

	private record Bolt(LightningBolt bolt, Matrix4f pose, Matrix3f normal) {}

	private static final List<Storm> STORMS = new ArrayList<>();
	private static final List<Bolt> BOLTS = new ArrayList<>();
	/**
	 * The bolts as vanilla draws lightning (its shader, its light added, its depth written, its culling), into this layer only, with the
	 * light leaving the layer's alpha alone: the alpha is what the storm and the overcast cover of the frame.
	 */
	private static final RenderType BOLT_LAYER = boltLayer();
	/** An opaque blend: applied, it always sets vanilla's cache of the last blend (see {@link #primeBlendMode}). */
	private static final BlendMode OPAQUE = new BlendMode();

	private static ShaderInstance shader;
	private static TextureTarget layer;
	private static BufferBuilder builder;
	/** This frame's layer was drawn and still has to be laid over it. */
	private static boolean pending;
	private static boolean warned;

	public static void register() {
		CoreShaderRegistrationCallback.EVENT.register(context ->
				context.register(DefyingTheHeavens.id("tribulation_layer"), DefaultVertexFormat.POSITION_TEX, s -> shader = s));
	}

	private static RenderType boltLayer() {
		RenderType lightning = RenderType.lightning();
		return new RenderType("defying_the_heavens_tribulation_bolt_layer", lightning.format(), lightning.mode(), lightning.bufferSize(),
				false, true,
				() -> {
					RenderSystem.setShader(GameRenderer::getRendertypeLightningShader);
					RenderSystem.enableBlend();
					RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
							GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
					RenderSystem.enableDepthTest();
					RenderSystem.depthFunc(GL11.GL_LEQUAL);
					RenderSystem.depthMask(true);
					RenderSystem.enableCull();
				},
				() -> {
					RenderSystem.defaultBlendFunc();
					RenderSystem.disableBlend();
				}) {};
	}

	/**
	 * TribulationCloudRenderer: under a shader pack the storm is drawn here instead (true: its renderer draws nothing). Noted where the
	 * world draws it, its place and turn kept; in the pack's shadow pass nothing is noted, so it casts no shadow.
	 */
	static boolean takes(TribulationCloud cloud, float partialTick, PoseStack poses) {
		if (!ShaderPacks.inUse()) return false;
		if (!ShaderPacks.renderingShadows() && STORMS.size() < MOST) {
			STORMS.add(new Storm(cloud, partialTick, new Matrix4f(poses.last().pose()), new Matrix3f(poses.last().normal())));
		}
		return true;
	}

	/** TribulationLightningRenderer: the same for a bolt. */
	static boolean takes(LightningBolt bolt, PoseStack poses) {
		if (!ShaderPacks.inUse()) return false;
		if (!ShaderPacks.renderingShadows() && BOLTS.size() < MOST) {
			BOLTS.add(new Bolt(bolt, new Matrix4f(poses.last().pose()), new Matrix3f(poses.last().normal())));
		}
		return true;
	}

	/** WorldRenderEvents.START: a new frame, nothing noted yet. */
	public static void onWorldStart(WorldRenderContext context) {
		STORMS.clear();
		BOLTS.clear();
		pending = false;
	}

	/** WorldRenderEvents.END: under a shader pack, this frame's overcast, storms and bolts drawn into the layer, the world's depth kept in it. */
	public static void onWorldEnd(WorldRenderContext context) {
		pending = false;
		try {
			draw(context);
		} finally {
			STORMS.clear();
			BOLTS.clear();
		}
	}

	private static void draw(WorldRenderContext context) {
		ClientLevel level = context.world();
		if (level == null || !ShaderPacks.inUse()) return;
		float partialTick = context.tickDelta();
		float overcast = overcast(level, partialTick);
		if (STORMS.isEmpty() && BOLTS.isEmpty() && overcast <= 0) return;
		RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
		if (main.width <= 0 || main.height <= 0) return; // minimised
		Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
		VertexSorting sorting = RenderSystem.getVertexSorting();
		float fogStart = RenderSystem.getShaderFogStart();
		float fogEnd = RenderSystem.getShaderFogEnd();
		FogShape fogShape = RenderSystem.getShaderFogShape();
		PoseStack view = RenderSystem.getModelViewStack();
		view.pushPose();
		view.setIdentity();
		RenderSystem.applyModelViewMatrix();
		try {
			layer = sized(layer, main);
			layer.clear(Minecraft.ON_OSX);
			layer.copyDepthFrom(main);
			layer.bindWrite(true);
			primeBlendMode();
			RenderSystem.setShaderColor(1, 1, 1, 1);
			RenderSystem.enableDepthTest();
			RenderSystem.depthFunc(GL11.GL_LEQUAL);
			if (overcast > 0) drawOvercast(level, context.camera(), partialTick, overcast);
			if (!STORMS.isEmpty() || !BOLTS.isEmpty()) {
				// As the world draws its entities: its projection, their poses holding the camera's turn, nothing in the view, its fog
				// and its two lights (the storm's undersides in shade: rendertype_entity_translucent_emissive lights by them).
				RenderSystem.setProjectionMatrix(context.projectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
				terrainFog(level, context.camera());
				Matrix4f turn = context.matrixStack().last().pose();
				if (level.effects().constantAmbientLight()) Lighting.setupNetherLevel(turn);
				else Lighting.setupLevel(turn);
				MultiBufferSource.BufferSource source = MultiBufferSource.immediate(builder());
				PoseStack poses = new PoseStack();
				for (Storm storm : STORMS) {
					place(poses, storm.pose(), storm.normal());
					TribulationCloudRenderer.draw(storm.cloud(), storm.partialTick(), poses, source.getBuffer(TribulationCloudRenderer.CLOUD_LAYER));
				}
				source.endBatch();
				// The bolts after the storms, their light added: a bolt never cuts the storm behind it (in the world's own order it might).
				for (Bolt bolt : BOLTS) {
					place(poses, bolt.pose(), bolt.normal());
					TribulationLightningRenderer.draw(bolt.bolt(), poses, source.getBuffer(BOLT_LAYER));
				}
				source.endBatch();
			}
			pending = true;
		} catch (RuntimeException e) {
			pending = false;
			if (builder != null && builder.building()) builder.discard();
			if (!warned) {
				warned = true;
				DefyingTheHeavens.LOGGER.error("The tribulation layer failed: under the shader pack a tribulation's storm and bolts aren't drawn", e);
			}
		} finally {
			view.popPose();
			RenderSystem.applyModelViewMatrix();
			RenderSystem.setProjectionMatrix(projection, sorting);
			RenderSystem.setShaderFogStart(fogStart);
			RenderSystem.setShaderFogEnd(fogEnd);
			RenderSystem.setShaderFogShape(fogShape);
			RenderSystem.defaultBlendFunc();
			RenderSystem.disableBlend();
			RenderSystem.enableCull();
			RenderSystem.enableDepthTest();
			RenderSystem.depthFunc(GL11.GL_LEQUAL);
			RenderSystem.depthMask(true);
			RenderSystem.setShaderColor(1, 1, 1, 1);
			main.bindWrite(false);
		}
	}

	/**
	 * How far toward the overcast grey the open sky is pulled now, by how near a storm is (TribulationAtmosphere): only where the sky is
	 * the pack's own, painted from the sky's colour (the Overworld's, the Upper Realm's). Where the mod draws the sky itself (SkyLayer),
	 * or the sky is the End's or none, it is left as without a pack.
	 */
	private static float overcast(ClientLevel level, float partialTick) {
		if (level.effects().skyType() != DimensionSpecialEffects.SkyType.NORMAL || SkyLayer.ownsTheSky(level.dimension())) return 0;
		return TribulationAtmosphere.strength(partialTick) * OVERCAST;
	}

	/**
	 * The open sky (where the world's depth is the far plane: nothing of the world before it; the pack's own clouds, sun and stars are
	 * drawn there) pulled {@code strength} of the way to the grey the sky has without a pack: the sky's colour, greyed by the storm
	 * (ClientLevelSkyMixin), lit by a strike's flash as the sky is.
	 */
	private static void drawOvercast(ClientLevel level, Camera camera, float partialTick, float strength) {
		Vec3 sky = level.getSkyColor(camera.getPosition(), partialTick);
		float grey = Mth.clamp((float) (sky.x * 0.3 + sky.y * 0.59 + sky.z * 0.11), 0, 1);
		RenderSystem.setProjectionMatrix(new Matrix4f(), VertexSorting.ORTHOGRAPHIC_Z);
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
				GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
		RenderSystem.depthMask(false);
		RenderSystem.disableCull();
		BufferBuilder quad = builder();
		quad.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
		// Just short of the far plane: it passes the depth test only where the world's depth is the far plane itself.
		float z = 0.99999f;
		quad.vertex(-1, -1, z).color(grey, grey, grey, strength).endVertex();
		quad.vertex(1, -1, z).color(grey, grey, grey, strength).endVertex();
		quad.vertex(1, 1, z).color(grey, grey, grey, strength).endVertex();
		quad.vertex(-1, 1, z).color(grey, grey, grey, strength).endVertex();
		BufferUploader.drawWithShader(quad.end());
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableBlend();
		RenderSystem.depthMask(true);
		RenderSystem.enableCull();
	}

	/**
	 * The fog the world gives what stands in it (FogRenderer#setupFog's FOG_TERRAIN: the open air's, or a foggy realm's thick fog), set
	 * for the game's own shaders here (they fade the storm and the bolts into it far off) and put back after.
	 */
	private static void terrainFog(ClientLevel level, Camera camera) {
		Minecraft mc = Minecraft.getInstance();
		float far = Math.max(mc.gameRenderer.getRenderDistance(), 32.0f);
		Vec3 at = camera.getPosition();
		if (level.effects().isFoggyAt(Mth.floor(at.x), Mth.floor(at.y)) || mc.gui.getBossOverlay().shouldCreateWorldFog()) {
			RenderSystem.setShaderFogStart(far * 0.05f);
			RenderSystem.setShaderFogEnd(Math.min(far, 192.0f) * 0.5f);
			RenderSystem.setShaderFogShape(FogShape.SPHERE);
		} else {
			RenderSystem.setShaderFogStart(far - Mth.clamp(far / 10.0f, 4.0f, 64.0f));
			RenderSystem.setShaderFogEnd(far);
			RenderSystem.setShaderFogShape(FogShape.CYLINDER);
		}
	}

	/** GameRendererMixin, the pack's frame finished: the layer laid over it. */
	public static void composite() {
		if (!pending || shader == null || layer == null) return;
		pending = false;
		RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
		if (layer.width != main.width || layer.height != main.height) return;
		main.bindWrite(true);
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.disableCull();
		primeBlendMode();
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.enableBlend();
		// The layer's colour is already weighed by what it covers (drawn over a clear target; the bolts' light added), so it goes on as it is.
		RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
		RenderSystem.setShader(() -> shader);
		RenderSystem.setShaderTexture(0, layer.getColorTextureId());
		BufferBuilder quad = builder();
		quad.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
		quad.vertex(-1, -1, 0).uv(0, 0).endVertex();
		quad.vertex(1, -1, 0).uv(1, 0).endVertex();
		quad.vertex(1, 1, 0).uv(1, 1).endVertex();
		quad.vertex(-1, 1, 0).uv(0, 1).endVertex();
		BufferUploader.drawWithShader(quad.end());
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableBlend();
		RenderSystem.enableCull();
		RenderSystem.depthMask(true);
		RenderSystem.enableDepthTest();
	}

	/**
	 * The game's shaders set their own blend from their files whenever it differs from the last one set that way (BlendMode#apply), which
	 * would undo the functions set here (the storm's cover in the layer's alpha, the bolts' added light, the layer laid on as it is). The
	 * cache's last mode is made the game's own translucent one, by way of an opaque one (which always takes): the shaders used here carry
	 * that mode, so they leave the functions set here alone. (The effects' layer does the same: Fx#primeBlendMode.)
	 */
	private static void primeBlendMode() {
		OPAQUE.apply();
		ShaderInstance vanilla = GameRenderer.getPositionColorShader();
		if (vanilla == null) return;
		vanilla.apply();
		vanilla.clear();
	}

	private static void place(PoseStack poses, Matrix4f pose, Matrix3f normal) {
		poses.last().pose().set(pose);
		poses.last().normal().set(normal);
	}

	private static BufferBuilder builder() {
		if (builder == null) builder = new BufferBuilder(1 << 16);
		return builder;
	}

	/** {@code target}, made or fitted to the frame's size, cleared to nothing. */
	private static TextureTarget sized(TextureTarget target, RenderTarget main) {
		if (target == null) {
			target = new TextureTarget(main.width, main.height, true, Minecraft.ON_OSX);
			target.setClearColor(0, 0, 0, 0);
		} else if (target.width != main.width || target.height != main.height) {
			target.resize(main.width, main.height, Minecraft.ON_OSX);
		}
		return target;
	}

	private TribulationLayer() {}
}
