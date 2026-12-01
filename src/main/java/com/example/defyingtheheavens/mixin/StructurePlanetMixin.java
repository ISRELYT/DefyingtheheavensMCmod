package com.example.defyingtheheavens.mixin;

import com.example.defyingtheheavens.PlanetLife;
import com.example.defyingtheheavens.PlanetSurfaceGenerator;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/**
 * Where a structure may stand on the planets' lands (PlanetLife#mayStand, the Astral brief's Part D): on a habitable world, well inside its
 * land's edge, clear of the land made before, a crystal world's only the mod's own. Asked here, where every question of whether a structure
 * starts in a chunk comes (worldgen's own, /locate's and treasure maps', SectSites'), so each passes over a chunk where none may start and
 * looks on, as it does where the biome won't have one.
 */
@Mixin(Structure.class)
public abstract class StructurePlanetMixin {
	@Inject(method = "findValidGenerationPoint", at = @At("HEAD"), cancellable = true)
	private void dth$planetsOnly(Structure.GenerationContext context, CallbackInfoReturnable<Optional<Structure.GenerationStub>> cir) {
		if (context.chunkGenerator() instanceof PlanetSurfaceGenerator && !PlanetLife.mayStand((Structure) (Object) this, context.chunkPos())) {
			cir.setReturnValue(Optional.empty());
		}
		// A corpse realm's land (Part F): on a corpse with a sun, well in from its edge (CorpseLand#mayStand).
		if (context.chunkGenerator() instanceof com.example.defyingtheheavens.CorpseLandGenerator && !com.example.defyingtheheavens.CorpseLand.mayStand(context.chunkPos())) {
			cir.setReturnValue(Optional.empty());
		}
	}
}
