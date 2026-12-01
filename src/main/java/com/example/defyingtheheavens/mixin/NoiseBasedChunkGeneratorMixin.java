package com.example.defyingtheheavens.mixin;

import com.example.defyingtheheavens.ImmortalCapital;
import com.example.defyingtheheavens.SectBeard;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The Immortal Realm's capital is laid by a feature, not a structure (ImmortalCapital: too wide for one), so vanilla's Beardifier, which
 * shapes the land round a structure's pieces as it is generated, knows nothing of its buildings: this hands it their boxes too, and the land
 * is drawn up under each and cut away over it as round a village's houses (the user's ask, 2026-10-25: the cities "dont need to be on
 * perfectly flat ground", as Minecraft's and Terralith's structures don't). The sects' and the cities' buildings, which vanilla does know,
 * have their land drawn up a block more, to their paving (SectBeard); on the new planets' land (PlanetNoise's generator, Part D) and the
 * Overworld's (2026-11-28) banked up under them too (SectBeard#bank, SectBeard#banked).
 */
@Mixin(NoiseBasedChunkGenerator.class)
public abstract class NoiseBasedChunkGeneratorMixin {
	@WrapOperation(method = "createNoiseChunk", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/levelgen/Beardifier;forStructuresInChunk(Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/ChunkPos;)Lnet/minecraft/world/level/levelgen/Beardifier;"))
	private Beardifier dth$capitalBeard(StructureManager structures, ChunkPos pos, Operation<Beardifier> original,
			@Local(argsOnly = true) ChunkAccess chunk, @Local(argsOnly = true) RandomState random) {
		Beardifier vanilla = SectBeard.raised(structures, pos, original.call(structures, pos), SectBeard.banked(this));
		return ImmortalCapital.beard((NoiseBasedChunkGenerator) (Object) this, chunk, random, vanilla);
	}
}
