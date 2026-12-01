package com.example.defyingtheheavens;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Stream;

/**
 * The corpse realms' biomes (ModDimensions#CORPSE_REALMS, Part F): on a corpse's land, vanilla's Overworld biomes by its climate and its
 * own rot barrens and essence hollows (CorpseNoise, which makes its chunks' biomes itself); past every land, the void's. Registered as
 * "defying-the-heavens:corpses"; dimension corpse_realms.json names it.
 */
public class CorpseBiomeSource extends BiomeSource {
	public static final Codec<CorpseBiomeSource> CODEC = RecordCodecBuilder.create(instance -> instance
			.group(RegistryOps.retrieveGetter(Registries.BIOME))
			.apply(instance, instance.stable(CorpseBiomeSource::new)));

	private final Holder<Biome> space;
	private final Set<Holder<Biome>> all = new LinkedHashSet<>();

	public CorpseBiomeSource(HolderGetter<Biome> lookup) {
		space = lookup.getOrThrow(ModBiomes.ASTRAL_VOID);
		for (Pair<Climate.ParameterPoint, ResourceKey<Biome>> entry : MultiNoiseBiomeSourceParameterList.knownPresets()
				.get(MultiNoiseBiomeSourceParameterList.Preset.OVERWORLD).values()) {
			all.add(lookup.getOrThrow(entry.getSecond()));
		}
		all.add(lookup.getOrThrow(ModBiomes.CORPSE_ROT));
		all.add(lookup.getOrThrow(ModBiomes.CORPSE_HOLLOW));
		all.add(space);
	}

	@Override
	protected Codec<? extends BiomeSource> codec() {
		return CODEC;
	}

	@Override
	protected Stream<Holder<Biome>> collectPossibleBiomes() {
		return all.stream();
	}

	/** By quart: the corpse's own (CorpseNoise#biome) on its land and a little past it; the void's beyond. */
	@Override
	public Holder<Biome> getNoiseBiome(int qx, int qy, int qz, Climate.Sampler sampler) {
		int x = QuartPos.toBlock(qx) + 2, z = QuartPos.toBlock(qz) + 2;
		AstralPlanets.Corpse c = CorpseLand.at(x, z);
		if (c == null || !CorpseLand.hasLand(c.index()) || CorpseLand.depth(c, x, z) < -8) return space;
		return CorpseNoise.biome(c, qx, qy, qz);
	}
}
