package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.DefyingTheHeavens;
import com.example.defyingtheheavens.ModDimensions;
import com.example.defyingtheheavens.client.compat.ShaderPacks;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;

/**
 * A realm's own sky under a shader pack. A pack draws the sky with programs of its own, which keep nothing the realm's sky
 * renderer drew: space lost its nebulae, stars, suns and planets, the Netherworld its ghost fires.
 * So in the realms whose sky is wholly the mod's ({@link #ownsTheSky}), the sky renderer is run again at the end of the
 * world's drawing (WorldRenderEvents.END), into a target of its own, and the world's depth is kept beside it (vanilla clears
 * it before the hand); once the pack has finished its frame, before Qi Sense greys it and the senses' layer goes on
 * (GameRendererMixin), that sky is laid over the frame wherever the kept depth is the far plane: open sky, nothing of the
 * world before it (shader {@code sky_layer}). The land stays the pack's, lit its way; without a pack none of this runs.
 * On a planet's land the sky stays the pack's and only the planet's bodies go into the layer, added to it ({@link #addsBodies}); by the
 * full night a planet covers the pack's frame behind it there, the sky where it stands without the stars behind it ({@link #composite}).
 */
public final class SkyLayer {
	private static ShaderInstance shader;
	/** The layer added to the pack's frame rather than laid over it (shader {@code sky_layer_add}): a planet's bodies on the pack's sky. */
	private static ShaderInstance additive;
	/** The same where a planet covers the sky by the full night (shader {@code sky_layer_cover}: the frame without its points of light). */
	private static ShaderInstance covering;
	private static TextureTarget sky;
	private static TextureTarget depth;
	/** The pack's finished frame, copied for {@link #covering} (only on a night when a planet covers the sky). */
	private static TextureTarget frame;
	/** This frame's sky was drawn and still has to be laid over it. */
	private static boolean pending;
	/** This frame's layer is a planet's bodies only, to be added to the pack's own sky. */
	private static boolean adding;
	/** This frame's layer has a planet covering the sky (PlanetDraw#cover). */
	private static boolean covered;
	/** Dev (the harness's cost runs, [DTH-NOLAYER]): a planet's bodies drawn in the pack's own sky pass as before DNF, with no layer. */
	static volatile boolean devNoLayer;
	/** The sky is being drawn into the layer now (vanilla's own shaders, the pack done): what only draws right there may (StarDraw). */
	private static boolean drawing;

	/** Whether the sky is being drawn into the layer now, over the pack's finished frame. */
	static boolean drawing() {
		return drawing;
	}

	public static void register() {
		CoreShaderRegistrationCallback.EVENT.register(context -> {
			context.register(DefyingTheHeavens.id("sky_layer"), DefaultVertexFormat.POSITION_TEX, s -> shader = s);
			context.register(DefyingTheHeavens.id("sky_layer_add"), DefaultVertexFormat.POSITION_TEX, s -> additive = s);
			context.register(DefyingTheHeavens.id("sky_layer_cover"), DefaultVertexFormat.POSITION_TEX, s -> covering = s);
		});
	}

	/** A planet's disc went into the layer's alpha this frame (PlanetDraw#cover): the frame is laid on with {@link #covering}. */
	static void noteCover() {
		covered = true;
	}

	/**
	 * A planet's land (DNF, 2026-11-28: the user's "Fix the dark discs with shader pack"): the pack draws its sky and its sun its own way,
	 * keeps the mod's stars and nebulae well in its sky pass, and turned the mod's sun and planets in it to dark discs. The planets and moons
	 * are drawn into the layer alone (AstralClient#surfaceBodies), without the mod's sun (the pack's is the sun), and added to the pack's
	 * finished sky where it's open (a planet's unlit side adds nothing, as a moon's by day). By the full night a planet's disc covers what
	 * the pack drew behind it (the mod's stars), the sky where it stands kept, its haze and clouds too (sky_layer_cover). The pack's clouds
	 * aren't in the depth the layer goes by: a planet's lit side shows faintly over one.
	 */
	static boolean addsBodies(ResourceKey<Level> dimension) {
		// A corpse realm's too (Part F, round 2's visual review: under the pack its flank wasn't drawn at all): its flank laid on opaque (its
		// alpha 1: the layer goes on over the pack's open sky, the pack's frame kept by one less its alpha), its veils' light added
		// (CorpseSky#packBodies).
		return ModDimensions.isPlanetSurface(dimension) || ModDimensions.isCorpseRealm(dimension);
	}

	/** Whether a planet's bodies can go into the layer this frame (its shaders loaded; not the dev switch): else its sky pass draws them. */
	static boolean canAddBodies() {
		return ready() && additive != null;
	}

	/**
	 * Whether the layer can draw this frame (its shader loaded; not the dev switch): an airless world's whole sky laid over the pack's
	 * (DNF round 2's visual review: its sky under the pack had no sun, the mod's black over the pack's and the mod's own not drawn).
	 */
	static boolean ready() {
		return shader != null && !devNoLayer;
	}

	/**
	 * The realms whose sky is drawn the mod's way under a pack: space, the Netherworld, the Soul River, the Inner Realm; and the Spatial Gap
	 * again (taken off on 2026-10-18 at the user's word, its void "really bland" beside the pack's haze; put back on 2026-12-01 at theirs:
	 * "the shaders on makes the spatial gap look really bad", the pack's blue-grey night over it; the pack told it is the End now,
	 * ShaderPacks#dimensionFor, so its shards are lit as the End's are, without the Overworld's haze).
	 */
	static boolean ownsTheSky(ResourceKey<Level> dimension) {
		return dimension == ModDimensions.ASTRAL_VOID || ModDimensions.isNetherworld(dimension) || ModDimensions.isSoulRiver(dimension)
				|| ModDimensions.isSpatialGap(dimension)
				|| ModDimensions.isInnerRealm(dimension) || ModDimensions.isGreatVoid(dimension) || ModDimensions.isVoidBreach(dimension)
				|| ModDimensions.isImmortalRealm(dimension) || ModDimensions.isImmortalPassage(dimension) || ModDimensions.isSmallWorld(dimension);
	}

	/** WorldRenderEvents.END: under a shader pack, in such a realm, the frame's sky drawn whole and the world's depth kept. */
	public static void onWorldEnd(WorldRenderContext context) {
		pending = false;
		covered = false;
		ClientLevel level = context.world();
		if (shader == null || level == null || !ShaderPacks.inUse()) return;
		// An airless world's sky is space's: all of it, laid over the pack's (its sun, clouds and haze there were a sky with air).
		boolean whole = ownsTheSky(level.dimension()) || ModDimensions.isPlanetSurface(level.dimension()) && ready() && AstralClient.airlessHere();
		boolean bodies = !whole && addsBodies(level.dimension()) && canAddBodies();
		if (!whole && !bodies) return;
		DimensionRenderingRegistry.SkyRenderer renderer = whole ? DimensionRenderingRegistry.getSkyRenderer(level.dimension()) : null;
		if (whole && renderer == null) return;
		RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
		if (main.width <= 0 || main.height <= 0) return; // minimised
		sky = sized(sky, main);
		depth = sized(depth, main);
		depth.copyDepthFrom(main);
		// The planets' layer clear to nothing at all (its alpha too: where a planet covers the sky by night, the pack's frame there is laid
		// without its points of light, sky_layer_cover); a whole sky, opaque.
		sky.setClearColor(0, 0, 0, bodies ? 0 : 1);
		sky.clear(Minecraft.ON_OSX);
		sky.bindWrite(true);
		// As the sky is drawn in its own place: the world's projection, the camera's turn in the pose and nothing in the view.
		Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
		VertexSorting sorting = RenderSystem.getVertexSorting();
		RenderSystem.setProjectionMatrix(context.projectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
		PoseStack view = RenderSystem.getModelViewStack();
		view.pushPose();
		view.setIdentity();
		RenderSystem.applyModelViewMatrix();
		try {
			drawing = true;
			if (whole) {
				renderer.render(context);
			} else if (ModDimensions.isCorpseRealm(level.dimension())) {
				CorpseSky.packBodies(context);
			} else {
				// The planets' colours alone: their alpha only where their discs cover the sky by the full night (PlanetDraw#cover).
				RenderSystem.colorMask(true, true, true, false);
				AstralClient.surfaceBodies(context);
			}
			pending = true;
			adding = bodies;
		} catch (RuntimeException e) {
			DefyingTheHeavens.LOGGER.error("The sky layer failed", e);
		} finally {
			RenderSystem.colorMask(true, true, true, true);
			drawing = false;
			view.popPose();
			RenderSystem.applyModelViewMatrix();
			RenderSystem.setProjectionMatrix(projection, sorting);
			RenderSystem.defaultBlendFunc();
			RenderSystem.disableBlend();
			RenderSystem.enableCull();
			RenderSystem.enableDepthTest();
			RenderSystem.depthMask(true);
			RenderSystem.setShaderColor(1, 1, 1, 1);
			main.bindWrite(false);
		}
	}

	/**
	 * GameRendererMixin, the pack's frame finished: this frame's sky over its open sky. A planet's bodies are added to it; where a planet
	 * covers the sky by the full night, the frame copied first and laid back without its points of light there (sky_layer_cover), the
	 * layer's colours added (DNF round 4's reviews: laid over in black a planet's night side hid the pack's haze and clouds before it).
	 */
	public static void composite() {
		boolean cover = adding && covered && covering != null;
		ShaderInstance use = cover ? covering : adding ? additive : shader;
		if (!pending || use == null || sky == null || depth == null) return;
		pending = false;
		RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
		if (sky.width != main.width || sky.height != main.height) return;
		if (cover) {
			// The frame's colour alone (no depth: round 5's technical review).
			if (frame == null) frame = new TextureTarget(main.width, main.height, false, Minecraft.ON_OSX);
			else if (frame.width != main.width || frame.height != main.height) frame.resize(main.width, main.height, Minecraft.ON_OSX);
			GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
			GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, frame.frameBufferId);
			GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, frame.width, frame.height, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
		}
		main.bindWrite(true);
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.disableCull();
		// The layer's own blend set here too (its JSON's): vanilla skips a shader's blend that was the last one applied. The covering one
		// writes the frame whole either way (its output's alpha is 1; its JSON keeps the standard blend so vanilla's remembered mode isn't
		// left opaque: DNF round 5's technical review).
		if (cover) {
			RenderSystem.disableBlend();
		} else {
			RenderSystem.enableBlend();
			if (adding) RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
			else RenderSystem.defaultBlendFunc();
		}
		RenderSystem.setShader(() -> use);
		RenderSystem.setShaderTexture(0, sky.getColorTextureId());
		RenderSystem.setShaderTexture(1, depth.getDepthTextureId());
		int slot2 = RenderSystem.getShaderTexture(2); // the light map's slot: put back after
		if (cover) {
			RenderSystem.setShaderTexture(2, frame.getColorTextureId());
			use.safeGetUniform("Texel").set(1f / main.width, 1f / main.height);
		}
		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
		buffer.vertex(-1, -1, 0).uv(0, 0).endVertex();
		buffer.vertex(1, -1, 0).uv(1, 0).endVertex();
		buffer.vertex(1, 1, 0).uv(1, 1).endVertex();
		buffer.vertex(-1, 1, 0).uv(0, 1).endVertex();
		BufferUploader.drawWithShader(buffer.end());
		RenderSystem.setShaderTexture(2, slot2);
		RenderSystem.defaultBlendFunc(); // the adding layer's blend put back (DNF round 1's technical review)
		RenderSystem.disableBlend();
		RenderSystem.enableCull();
		RenderSystem.depthMask(true);
		RenderSystem.enableDepthTest();
	}

	/** {@code target}, made or resized to the frame's size. */
	private static TextureTarget sized(TextureTarget target, RenderTarget main) {
		if (target == null) {
			target = new TextureTarget(main.width, main.height, true, Minecraft.ON_OSX);
			target.setClearColor(0, 0, 0, 1);
		} else if (target.width != main.width || target.height != main.height) {
			target.resize(main.width, main.height, Minecraft.ON_OSX);
		}
		return target;
	}

	private SkyLayer() {}
}
