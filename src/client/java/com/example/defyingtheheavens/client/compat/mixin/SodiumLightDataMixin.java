package com.example.defyingtheheavens.client.compat.mixin;

import com.example.defyingtheheavens.client.cinematic.FilmLight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The films' light (step L: cinematic/FilmLight) where Sodium builds the land: Sodium reads each block's light into one word of its own
 * (LightDataAccess#compute, 0.5.13: the block light in its lowest four bits, the sky's in the next four, "a full solid block" in bit 30),
 * not through the game's LevelRenderer#getLightColor or the build's region, so the film's light is laid into that word too: the higher of
 * the block's own and the film's. Its lightmap then reads it as it reads any block light, under a shader pack too. A full solid block
 * keeps its own (Sodium gives it none, and its smooth lighting reads that as the land round it does; as RenderChunkRegionMixin). Named by
 * its class name, Sodium not being on the mod's class path; not required, so a Sodium whose code differs only leaves the land unlit by
 * films (bodies keep theirs).
 */
@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.model.light.data.LightDataAccess", remap = false)
public abstract class SodiumLightDataMixin {
	@Inject(method = "compute(III)I", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
	private void dth$filmLight(int x, int y, int z, CallbackInfoReturnable<Integer> cir) {
		int film = FilmLight.at(x, y, z);
		if (film <= 0) return;
		int word = cir.getReturnValueI();
		if ((word >>> 30 & 1) != 0 || (word & 15) >= film) return;
		if (com.example.defyingtheheavens.DevTools.ENABLED) FilmLight.LAND_LIT.incrementAndGet();
		cir.setReturnValue(word & ~15 | film);
	}
}
