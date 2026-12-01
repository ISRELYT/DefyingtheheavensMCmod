package com.example.defyingtheheavens.client.mixin;

import com.example.defyingtheheavens.DevTools;
import com.example.defyingtheheavens.client.cinematic.FilmLight;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.LightLayer;
import org.spongepowered.asm.mixin.Mixin;

/**
 * The films' light (step L: cinematic/FilmLight) where the game builds the land with its own renderer. Every light the builder reads goes
 * through here: the game's smooth and flat lighting, water's, and Fabric's renderer (Indigo), which draws whole blocks itself and reads
 * the light through its own copy of LevelRenderer#getLightColor, never the game's (so the land is only lit from here). Near a film's
 * lights the block light is the higher of the world's and the film's. A solid block keeps its own (none): smooth lighting takes a solid
 * corner's nothing as "the middle's", which a film's light there would undo, dimming the sky's light at every step and wall. (Sodium builds
 * the land its own way: compat/mixin/SodiumLightDataMixin.)
 */
@Mixin(RenderChunkRegion.class)
public abstract class RenderChunkRegionMixin implements BlockAndTintGetter {
	@Override
	public int getBrightness(LightLayer layer, BlockPos pos) {
		int own = this.getLightEngine().getLayerListener(layer).getLightValue(pos);
		if (layer != LightLayer.BLOCK || own >= 15) return own;
		int film = FilmLight.at(pos.getX(), pos.getY(), pos.getZ());
		if (film <= own || this.getBlockState(pos).isSolidRender(this, pos)) return own;
		if (DevTools.ENABLED) FilmLight.LAND_LIT.incrementAndGet();
		return film;
	}
}
