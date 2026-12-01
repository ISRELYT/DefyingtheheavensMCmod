package com.example.defyingtheheavens;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.QuartPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * A corpse realm's land (the Astral brief's Part F, §7.6: "reuse Part C's vanilla-based generator with the corpse's own macro fields"):
 * vanilla's Overworld generator, its router rebuilt as the planets' (PlanetNoise#build) on the corpse's land's fields (CorpseLand#value:
 * its continentalness, erosion, warmth, damp and its weirdness, its rivers down the body's channels), each corpse's noise its own (seeded
 * by the corpse), vanilla's Overworld biomes by that climate, then the corpse's own swapped in (ModBiomes#CORPSE_ROT where its rot
 * breaks through, CORPSE_HOLLOW over its essence hollows: CorpseLand#rot, #hollowAt). Built when first asked on a server, from its
 * registries; never written to disk (CorpseLandGenerator hands a corpse's chunks to it).
 */
public final class CorpseNoise {
	/** The corpses' noise kept at once. */
	private static final int STATES_KEPT = 8;
	private static final LevelHeightAccessor HEIGHTS = LevelHeightAccessor.create(PlanetTerrain.MIN_Y, PlanetTerrain.HEIGHT);
	/** Vanilla's cave biomes (never swapped: under the rot is the corpse's rock as anywhere). */
	private static final Set<ResourceKey<Biome>> CAVES = Set.of(Biomes.LUSH_CAVES, Biomes.DRIPSTONE_CAVES, Biomes.DEEP_DARK);
	/** Water's biomes, left as they are under the rot (a river runs on through the barrens). */
	private static final Set<ResourceKey<Biome>> WATERS = Set.of(Biomes.RIVER, Biomes.FROZEN_RIVER, Biomes.OCEAN, Biomes.DEEP_OCEAN,
			Biomes.COLD_OCEAN, Biomes.DEEP_COLD_OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.WARM_OCEAN, Biomes.FROZEN_OCEAN,
			Biomes.DEEP_FROZEN_OCEAN, Biomes.BEACH, Biomes.SNOWY_BEACH, Biomes.STONY_SHORE);

	private static MinecraftServer server;
	private static NoiseGeneratorSettings settings;
	private static volatile NoiseBasedChunkGenerator generator;
	private static Holder<Biome> rot, hollow;
	private static final Map<Integer, RandomState> STATES = new LinkedHashMap<>(16, 0.75f, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Integer, RandomState> eldest) {
			return size() > STATES_KEPT;
		}
	};

	static void register() {
		ServerLifecycleEvents.SERVER_STARTING.register(s -> {
			clear();
			server = s;
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(s -> {
			clear();
			server = null;
		});
	}

	/** Everything built for a server let go. The two locks one after the other, never one inside the other. */
	private static void clear() {
		synchronized (CorpseNoise.class) {
			settings = null;
			generator = null;
			rot = hollow = null;
		}
		synchronized (STATES) {
			STATES.clear();
		}
	}

	/** Corpse {@code c}'s noise: vanilla's own, wired to its seed. */
	public static RandomState state(AstralPlanets.Corpse c) {
		synchronized (STATES) {
			RandomState state = STATES.get(c.index());
			if (state == null) {
				RegistryAccess access = server.registryAccess();
				state = RandomState.create(settings(access), access.lookupOrThrow(Registries.NOISE), c.seed());
				STATES.put(c.index(), state);
			}
			return state;
		}
	}

	/** Vanilla's generator for the corpses' lands. */
	public static synchronized NoiseBasedChunkGenerator generator() {
		if (generator == null) {
			HolderGetter<Biome> lookup = server.registryAccess().lookupOrThrow(Registries.BIOME);
			rot = lookup.getOrThrow(ModBiomes.CORPSE_ROT);
			hollow = lookup.getOrThrow(ModBiomes.CORPSE_HOLLOW);
			generator = new NoiseBasedChunkGenerator(new Swapped(PlanetNoise.biomes(), rot, hollow), Holder.direct(settings(server.registryAccess())));
		}
		return generator;
	}

	private static synchronized NoiseGeneratorSettings settings(RegistryAccess access) {
		if (settings == null) {
			HolderGetter<NormalNoise.NoiseParameters> noises = access.lookupOrThrow(Registries.NOISE);
			settings = PlanetNoise.build(access, input(CorpseLand.Field.CONTINENTS, noises.getOrThrow(Noises.CONTINENTALNESS)),
					input(CorpseLand.Field.EROSION, noises.getOrThrow(Noises.EROSION)), input(CorpseLand.Field.TEMPERATURE, noises.getOrThrow(Noises.TEMPERATURE)),
					input(CorpseLand.Field.VEGETATION, noises.getOrThrow(Noises.VEGETATION)), input(CorpseLand.Field.RIDGES, noises.getOrThrow(Noises.RIDGE)));
		}
		return settings;
	}

	/** A corpse land's field, read once per column of a chunk (as vanilla's climate is flat-cached). */
	private static DensityFunction input(CorpseLand.Field field, Holder<NormalNoise.NoiseParameters> noise) {
		return DensityFunctions.flatCache(new CorpseLand.Input(field, new DensityFunction.NoiseHolder(noise)));
	}

	/** The biome at quart (qx, qy, qz) of corpse {@code c}'s land, from its whole climate there (for the odd question, not a chunk's). */
	public static Holder<Biome> biome(AstralPlanets.Corpse c, int qx, int qy, int qz) {
		generator(); // the swaps' biomes known
		return swapped(c, PlanetNoise.biomes().findValue(state(c).sampler().sample(qx, qy, qz)), QuartPos.toBlock(qx) + 2, QuartPos.toBlock(qz) + 2);
	}

	/** {@code biome} at block (x, z) of {@code c}'s land as its rot and its hollows have it. */
	static Holder<Biome> swapped(AstralPlanets.Corpse c, Holder<Biome> biome, int x, int z) {
		if (c == null || rot == null) return biome;
		ResourceKey<Biome> key = biome.unwrapKey().orElse(null);
		if (key == null || CAVES.contains(key)) return biome;
		if (CorpseLand.hollowAt(c, x, z, 1.15) != null) return hollow;
		if (!WATERS.contains(key) && CorpseLand.rot(c, x, z) > CorpseLand.ROT_FROM) return rot;
		return biome;
	}

	/** The first free block over corpse {@code c}'s land at (x, z), by its noise (no chunk made): over its water with {@code overWater}. */
	public static int surface(AstralPlanets.Corpse c, int x, int z, boolean overWater) {
		return generator().getBaseHeight(x, z, overWater ? Heightmap.Types.WORLD_SURFACE_WG : Heightmap.Types.OCEAN_FLOOR_WG, HEIGHTS, state(c));
	}

	/**
	 * The corpses' biomes for vanilla's generator: vanilla's Overworld list by the climate, then the corpse's rot and hollows. Never written
	 * to disk (the generator it serves isn't a level's), so its codec is never used.
	 */
	private static final class Swapped extends BiomeSource {
		private static final Codec<Swapped> CODEC = Codec.unit(() -> {
			throw new IllegalStateException("The corpses' biome source is never read from disk");
		});
		private final Climate.ParameterList<Holder<Biome>> list;
		private final Holder<Biome> rot, hollow;

		Swapped(Climate.ParameterList<Holder<Biome>> list, Holder<Biome> rot, Holder<Biome> hollow) {
			this.list = list;
			this.rot = rot;
			this.hollow = hollow;
		}

		@Override
		protected Codec<? extends BiomeSource> codec() {
			return CODEC;
		}

		@Override
		protected Stream<Holder<Biome>> collectPossibleBiomes() {
			return Stream.concat(list.values().stream().map(Pair::getSecond), Stream.of(rot, hollow)).distinct();
		}

		@Override
		public Holder<Biome> getNoiseBiome(int qx, int qy, int qz, Climate.Sampler sampler) {
			int x = QuartPos.toBlock(qx) + 2, z = QuartPos.toBlock(qz) + 2;
			return swapped(CorpseLand.at(x, z), list.findValue(sampler.sample(qx, qy, qz)), x, z);
		}
	}

	// --- Small noises of the corpse's own (its rot, its strata, its veins) ---

	/** Smooth value noise in 0..1 over (x, z), {@code seed}'s own. */
	public static double noise2(long seed, double x, double z) {
		int ix = (int) Math.floor(x), iz = (int) Math.floor(z);
		double fx = x - ix, fz = z - iz;
		double ux = fx * fx * (3 - 2 * fx), uz = fz * fz * (3 - 2 * fz);
		double a = hash(seed, ix, 0, iz), b = hash(seed, ix + 1, 0, iz), c = hash(seed, ix, 0, iz + 1), d = hash(seed, ix + 1, 0, iz + 1);
		return (a + (b - a) * ux) + ((c + (d - c) * ux) - (a + (b - a) * ux)) * uz;
	}

	/** Smooth value noise in 0..1 over (x, y, z), {@code seed}'s own. */
	public static double noise3(long seed, double x, double y, double z) {
		int ix = (int) Math.floor(x), iy = (int) Math.floor(y), iz = (int) Math.floor(z);
		double fx = x - ix, fy = y - iy, fz = z - iz;
		double ux = fx * fx * (3 - 2 * fx), uy = fy * fy * (3 - 2 * fy), uz = fz * fz * (3 - 2 * fz);
		double x00 = lerp(ux, hash(seed, ix, iy, iz), hash(seed, ix + 1, iy, iz));
		double x10 = lerp(ux, hash(seed, ix, iy + 1, iz), hash(seed, ix + 1, iy + 1, iz));
		double x01 = lerp(ux, hash(seed, ix, iy, iz + 1), hash(seed, ix + 1, iy, iz + 1));
		double x11 = lerp(ux, hash(seed, ix, iy + 1, iz + 1), hash(seed, ix + 1, iy + 1, iz + 1));
		return lerp(uz, lerp(uy, x00, x10), lerp(uy, x01, x11));
	}

	/** A hash of (x, y, z) and {@code seed} in 0..1. */
	public static double hash(long seed, int x, int y, int z) {
		long h = seed ^ x * 0x9E3779B97F4A7C15L ^ y * 0xC2B2AE3D27D4EB4FL ^ z * 0x165667B19E3779F9L;
		h ^= h >>> 31;
		h *= 0xBF58476D1CE4E5B9L;
		h ^= h >>> 29;
		return (h >>> 11) * 0x1.0p-53;
	}

	private static double lerp(double t, double a, double b) {
		return a + (b - a) * t;
	}

	/** The hollows' floors (their bowls' lowest), found once each by the land's noise: by corpse and hollow. */
	private static final Map<Long, Integer> FLOORS = java.util.Collections.synchronizedMap(new java.util.HashMap<>());

	/** The floor of corpse {@code c}'s hollow {@code h}: some 16 blocks under the land at its middle, never under the sea's level. */
	public static int floor(AstralPlanets.Corpse c, CorpseLand.Hollow h) {
		long key = c.seed() * 31 + h.x() * 0x9E3779B1L + h.z();
		return FLOORS.computeIfAbsent(key, k -> Math.max(PlanetTerrain.SEA_LEVEL + 2, surface(c, h.x(), h.z(), false) - 16));
	}

	/** Every hollow of {@code c}'s land (for the generator's look over a chunk). */
	public static List<CorpseLand.Hollow> hollows(AstralPlanets.Corpse c) {
		return CorpseLand.hollows(c);
	}

	private CorpseNoise() {}
}
