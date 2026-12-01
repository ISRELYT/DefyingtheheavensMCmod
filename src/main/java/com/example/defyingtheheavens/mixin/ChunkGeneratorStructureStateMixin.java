package com.example.defyingtheheavens.mixin;

import com.example.defyingtheheavens.PlanetBiomeSource;
import com.example.defyingtheheavens.PlanetLife;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The planets' own sects and dens (ModStructures#SECTS_PLANETS, #DEMON_CLANS_PLANETS: the Astral brief's Part D) stand on the Overworld's own
 * biomes, so every world with those biomes would take them too: a world's structure sets are all those whose biomes it has. Kept to the
 * planets' lands here (PlanetBiomeSource's worlds), where PlanetSurfaceGenerator#createState chooses the rest.
 */
@Mixin(ChunkGeneratorStructureState.class)
public abstract class ChunkGeneratorStructureStateMixin {
	@Inject(method = "hasBiomesForStructureSet", at = @At("HEAD"), cancellable = true)
	private static void dth$planetsOwn(StructureSet set, BiomeSource biomes, CallbackInfoReturnable<Boolean> cir) {
		// The corpse realms' lands take them too (Part F: CorpseBiomeSource's world; CorpseLand#mayStand keeps them to those with a sun).
		if (!(biomes instanceof PlanetBiomeSource || biomes instanceof com.example.defyingtheheavens.CorpseBiomeSource) && PlanetLife.planetsOnly(set)) {
			cir.setReturnValue(false);
		}
	}
}
