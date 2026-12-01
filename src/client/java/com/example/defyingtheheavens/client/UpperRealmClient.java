package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.ModBlockEntities;
import com.example.defyingtheheavens.ModBlocks;
import com.example.defyingtheheavens.ModDimensions;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Client setup for the Upper Realm and the Spatial Gap: custom sky renderers, dimension effects (fog colour, clouds),
 * fog distances (applied by client/mixin/FogRendererMixin), the Spatial Rift renderer and the blossom leaves' cutout layer.
 */
public final class UpperRealmClient {
	/** Fog start/end as fractions of the render distance: dense, but the nearer islands stay visible. */
	private static final float[] UPPER_REALM_FOG = {0.25f, 0.95f};
	/** Deep enough that SpatialGapAmbience's far motes glow out of the dark instead of vanishing into it. */
	private static final float[] SPATIAL_GAP_FOG = {0.1f, 1.0f};
	/** Hardly any: the island is all there is, and the sky is the point. */
	private static final float[] INNER_REALM_FOG = {0.95f, 1.0f};
	/** Close, dark teal fog over the Netherworld: the land fades out within half the render distance. */
	private static final float[] NETHERWORLD_FOG = {0.02f, 0.5f};
	/** The Soul River: the dark closes in, so the river's own light is what's seen. */
	private static final float[] SOUL_RIVER_FOG = {0.05f, 0.85f};

	public static void register() {
		DimensionRenderingRegistry.registerDimensionEffects(ModDimensions.UPPER_REALM_EFFECTS, new UpperRealmEffects());
		DimensionRenderingRegistry.registerDimensionEffects(ModDimensions.SPATIAL_GAP_EFFECTS, new SpatialGapEffects());
		DimensionRenderingRegistry.registerSkyRenderer(ModDimensions.UPPER_REALM, new UpperRealmSkyRenderer());
		DimensionRenderingRegistry.registerSkyRenderer(ModDimensions.SPATIAL_GAP, new SpatialGapSkyRenderer());
		DimensionRenderingRegistry.registerCloudRenderer(ModDimensions.SPATIAL_GAP, context -> {}); // nothing but void
		DimensionRenderingRegistry.registerDimensionEffects(ModDimensions.INNER_REALM_EFFECTS, new InnerRealmEffects());
		DimensionRenderingRegistry.registerSkyRenderer(ModDimensions.INNER_REALM, new InnerRealmSkyRenderer());
		DimensionRenderingRegistry.registerCloudRenderer(ModDimensions.INNER_REALM, context -> {});

		BlockEntityRenderers.register(ModBlockEntities.SPATIAL_RIFT, context -> new SpatialRiftRenderer());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.WHITE_BLOSSOM_LEAVES, RenderType.cutoutMipped());
		GreatVoidClient.register(); // the realm above the Jade Firmament, and the breach to it
		ImmortalRealmClient.register(); // the realm above the Great Void, and the Gate's passage to it
		GatePortalRenderer.register(); // the light in both Gates' openings, drawn whole (its blocks draw nothing)
		SmallWorldClient.register(); // the immortals' own small worlds, their doors and gates
	}

	/** Fog start/end fractions for a dimension, or null to keep vanilla fog. */
	public static float[] fogFor(ResourceKey<Level> dimension) {
		if (ModDimensions.isUpperRealm(dimension)) return UPPER_REALM_FOG;
		if (ModDimensions.isSpatialGap(dimension)) return GapLayers.fog(SPATIAL_GAP_FOG); // closer in its stormy layers
		if (ModDimensions.isInnerRealm(dimension)) return INNER_REALM_FOG;
		if (ModDimensions.isNetherworld(dimension)) return NETHERWORLD_FOG;
		if (ModDimensions.isSoulRiver(dimension)) return SOUL_RIVER_FOG;
		if (ModDimensions.isAstral(dimension)) return AstralClient.fogFor(dimension);
		if (ModDimensions.isImmortalRealm(dimension) || ModDimensions.isImmortalPassage(dimension)) return ImmortalRealmClient.fogFor(dimension);
		if (ModDimensions.isSmallWorld(dimension)) return SmallWorldClient.FOG;
		if (ModDimensions.isSecretRealm(dimension)) return SecretRealmClient.fog();
		if (ModDimensions.isCorpseRealm(dimension)) return CorpseSky.fog();
		return GreatVoidClient.fogFor(dimension);
	}

	/** Clouds drifting in the gap between the middle (Y 256) and high (Y 390) island tiers; fog tinted toward warm gold. */
	private static final class UpperRealmEffects extends DimensionSpecialEffects {
		UpperRealmEffects() {
			super(336.0f, true, SkyType.NORMAL, false, false);
		}

		@Override
		public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
			double light = brightness * 0.94 + 0.06;
			Vec3 lit = fogColor.multiply(light, light, brightness * 0.91 + 0.09);
			return lit.lerp(new Vec3(1.0, 0.88, 0.6).scale(light), 0.12);
		}

		@Override
		public boolean isFoggyAt(int x, int y) {
			return false; // fog density is set by FogRendererMixin instead of the nether-thick "foggy" mode
		}
	}

	/** No clouds, no ground, near-black fog (tinted by the layer for one flying the gap freely: GapLayers). */
	private static final class SpatialGapEffects extends DimensionSpecialEffects {
		private static final Vec3 TRIAL_FOG = new Vec3(0.01, 0.005, 0.03);

		SpatialGapEffects() {
			super(Float.NaN, false, SkyType.NONE, false, false);
		}

		@Override
		public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
			return GapLayers.fogColour(TRIAL_FOG);
		}

		@Override
		public boolean isFoggyAt(int x, int y) {
			return false;
		}
	}

	/** No clouds and no ground; the sky (InnerRealmSkyRenderer) is everything. */
	private static final class InnerRealmEffects extends DimensionSpecialEffects {
		InnerRealmEffects() {
			super(Float.NaN, false, SkyType.NONE, false, false);
		}

		@Override
		public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
			return new Vec3(0.02, 0.02, 0.05);
		}

		@Override
		public boolean isFoggyAt(int x, int y) {
			return false;
		}
	}

	private UpperRealmClient() {}
}
