package com.example.defyingtheheavens;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.QuartPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.TerrainProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * The new planets' land (the Astral brief's Part C): vanilla's own Overworld generator, its router rebuilt with four of its inputs
 * (continentalness, erosion, temperature, vegetation) the planet's own ({@link PlanetClimate}), so a planet's land is the Overworld's
 * kind of land shaped as the planet is from orbit: vanilla's terrain splines, caves, aquifers, ore veins, surface and carvers, and its
 * biomes chosen from vanilla's Overworld list by that climate. Each planet's noise is its own (seeded by the planet), so two forest
 * planets differ.
 * <p>
 * Built when first asked on a server, from that server's own registries: the Overworld's noise settings (its surface rule, ore veins,
 * aquifers' noises), vanilla's named density functions (the caves, the ridges, the 3D noise) and its noises, so a datapack's changes
 * to those reach the planets too; the terrain splines and the final density's build are vanilla's, written out here. Never written to
 * disk: PlanetSurfaceGenerator hands a new planet's chunks to it.
 * <p>
 * Which planets are new (Phase 5): every planet of a kind the Overworld has (all but the volcanic, ashen, barren and crystal worlds,
 * which keep the old land for good), each leant to its kind (PlanetClimate#lean, #swapAt), unless its land was begun before
 * (PlanetGenerations: old planets stay old).
 */
public final class PlanetNoise {
	/** The kinds whose land is never vanilla's: nothing of the Overworld's is like them. */
	private static final Set<AstralPlanets.Kind> NEVER = EnumSet.of(AstralPlanets.Kind.VOLCANIC, AstralPlanets.Kind.ASHEN,
			AstralPlanets.Kind.BARREN, AstralPlanets.Kind.CRYSTAL);
	/** The planets' noise kept at once (each some hundreds of kilobytes; players' planets at a time, with room). */
	private static final int STATES_KEPT = 16;
	/** Dev only (the capture harness's painter timing): the painter paints a new planet the old way while this is set. */
	public static volatile boolean devPaintOld;
	/** The planets' lands' heights (the generator's own question of a column: getBaseHeight, getBaseColumn). */
	private static final LevelHeightAccessor HEIGHTS = LevelHeightAccessor.create(PlanetTerrain.MIN_Y, PlanetTerrain.HEIGHT);

	private static MinecraftServer server;
	private static NoiseGeneratorSettings settings;
	private static volatile NoiseBasedChunkGenerator generator;
	private static Climate.ParameterList<Holder<Biome>> biomes;
	private static HolderGetter<Biome> biomeLookup;
	/** Each new planet's noise by its index, the last few asked for. */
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
		PlanetGenerations.register(); // which planets stay old, read as the server starts (after the catalog)
	}

	/** Everything built for a server let go (its start and stop). The two locks one after the other, never one inside the other. */
	private static void clear() {
		synchronized (PlanetNoise.class) {
			settings = null;
			generator = null;
			biomes = null;
			biomeLookup = null;
		}
		synchronized (STATES) {
			STATES.clear();
		}
	}

	/**
	 * Whether {@code planet}'s land is made by vanilla's generator: a planet (not the Overworld, not a moon: the brief's §4.2 keeps the
	 * moons' land) of a kind the Overworld has, its land not begun before Phase 5 (PlanetGenerations). Asked alike on the server and by
	 * the client's painter.
	 */
	public static boolean isNew(AstralPlanets.Planet planet) {
		return isNew(planet, PlanetGenerations.old());
	}

	/** {@link #isNew} against the old planets {@code old} (a game test's own list, the live one left alone). */
	static boolean isNew(AstralPlanets.Planet planet, Set<Integer> old) {
		return planet != null && planet.index() >= 0 && planet.parent() < 0 && !NEVER.contains(planet.kind()) && !old.contains(planet.index());
	}

	/** Whether {@code kind}'s worlds can be new (all but the volcanic, ashen, barren and crystal). */
	public static boolean vanillaKind(AstralPlanets.Kind kind) {
		return !NEVER.contains(kind);
	}

	/** {@code planet}'s noise: vanilla's own, wired to the planet's seed. */
	public static RandomState state(AstralPlanets.Planet planet) {
		synchronized (STATES) {
			RandomState state = STATES.get(planet.index());
			if (state == null) {
				RegistryAccess access = server.registryAccess();
				state = RandomState.create(settings(access), access.lookupOrThrow(Registries.NOISE), planet.seed());
				STATES.put(planet.index(), state);
			}
			return state;
		}
	}

	/** Vanilla's generator for the new planets' land, its biomes vanilla's Overworld list by the planet's climate, swapped by its kind. */
	public static synchronized NoiseBasedChunkGenerator generator() {
		if (generator == null) {
			generator = new NoiseBasedChunkGenerator(new Swapped(biomes()), Holder.direct(settings(server.registryAccess())));
		}
		return generator;
	}

	/** Whether {@code generator} is the new planets' (the land under a sect's or den's buildings banked there: SectBeard#bank, Part D). */
	public static boolean isPlanets(Object generator) {
		return generator != null && generator == PlanetNoise.generator;
	}

	/** Vanilla's Overworld biome list (by climate). */
	public static synchronized Climate.ParameterList<Holder<Biome>> biomes() {
		if (biomes == null) {
			biomes = new MultiNoiseBiomeSourceParameterList(MultiNoiseBiomeSourceParameterList.Preset.OVERWORLD, biomeLookup()).parameters();
		}
		return biomes;
	}

	private static synchronized HolderGetter<Biome> biomeLookup() {
		if (biomeLookup == null) biomeLookup = server.registryAccess().lookupOrThrow(Registries.BIOME);
		return biomeLookup;
	}

	/** The server's biome of {@code key} (PlanetLife#biomesOf: an old planet's zones' biomes). */
	static Holder<Biome> biomeHolder(ResourceKey<Biome> key) {
		return biomeLookup().getOrThrow(key);
	}

	/** The biome at quart (qx, qy, qz) of a new planet, from the whole climate there (slow: for the odd question, not a chunk's). */
	public static Holder<Biome> biome(AstralPlanets.Planet planet, int qx, int qy, int qz) {
		return swapped(planet, biomes().findValue(state(planet).sampler().sample(qx, qy, qz)), QuartPos.toBlock(qx) + 2, QuartPos.toBlock(qz) + 2);
	}

	/** {@code biome} at block (x, z) of {@code planet}'s land as its kind has it (PlanetClimate#swapAt: a blossom world's cherry groves). */
	static Holder<Biome> swapped(AstralPlanets.Planet planet, Holder<Biome> biome, int x, int z) {
		if (planet == null) return biome;
		int swap = PlanetClimate.swapAt(PlanetTerrain.of(planet), x - planet.landX(), z - planet.landZ());
		if (swap == PlanetClimate.SWAP_NONE) return biome;
		ResourceKey<Biome> key = biome.unwrapKey().orElse(null);
		if (key == null) return biome;
		ResourceKey<Biome> to = PlanetClimate.swapped(swap, key);
		return to == key ? biome : biomeLookup().getOrThrow(to);
	}

	/**
	 * The new planets' biomes for vanilla's generator: vanilla's Overworld list by the climate, then swapped as each planet's kind has
	 * it. Never written to disk (the generator it serves isn't a level's), so its codec is never used.
	 */
	private static final class Swapped extends BiomeSource {
		private static final Codec<Swapped> CODEC = Codec.unit(() -> {
			throw new IllegalStateException("The new planets' biome source is never read from disk");
		});
		private final Climate.ParameterList<Holder<Biome>> list;

		Swapped(Climate.ParameterList<Holder<Biome>> list) {
			this.list = list;
		}

		@Override
		protected Codec<? extends BiomeSource> codec() {
			return CODEC;
		}

		@Override
		protected Stream<Holder<Biome>> collectPossibleBiomes() {
			return list.values().stream().map(Pair::getSecond).distinct();
		}

		@Override
		public Holder<Biome> getNoiseBiome(int qx, int qy, int qz, Climate.Sampler sampler) {
			Holder<Biome> biome = list.findValue(sampler.sample(qx, qy, qz));
			AstralPlanets planets = AstralPlanets.get();
			int x = QuartPos.toBlock(qx) + 2, z = QuartPos.toBlock(qz) + 2;
			return swapped(planets == null ? null : planets.planetAt(x, z), biome, x, z);
		}
	}

	/**
	 * The first free block over a new planet's land at block (x, z), by vanilla's own noise (no chunk made): over its water too with
	 * {@code overWater}, else over the ground under it.
	 */
	public static int surface(AstralPlanets.Planet planet, int x, int z, boolean overWater) {
		return generator().getBaseHeight(x, z, overWater ? Heightmap.Types.WORLD_SURFACE_WG : Heightmap.Types.OCEAN_FLOOR_WG, HEIGHTS, state(planet));
	}

	/** Whether a new planet's ground at block (x, z) is dry (nothing standing on it but air: no sea, river or lake), by its noise. */
	public static boolean dry(AstralPlanets.Planet planet, int x, int z) {
		NoiseColumn column = generator().getBaseColumn(x, z, HEIGHTS, state(planet));
		for (int y = PlanetTerrain.MIN_Y + PlanetTerrain.HEIGHT - 1; y >= PlanetTerrain.MIN_Y; y--) {
			BlockState state = column.getBlock(y);
			if (!state.isAir()) return state.getFluidState().isEmpty();
		}
		return false;
	}

	// --- The router ---

	private static synchronized NoiseGeneratorSettings settings(RegistryAccess access) {
		if (settings == null) settings = build(access);
		return settings;
	}

	/**
	 * The Overworld's noise settings with its router rebuilt: the four climate inputs the planet's, and from them, as vanilla builds
	 * its own (NoiseRouterData#registerTerrainNoises and #overworld), the terrain's offset, factor and jaggedness splines, its depth,
	 * its sloped cheese, the first density and the final one with vanilla's own caves. Everything else is the Overworld's.
	 */
	private static NoiseGeneratorSettings build(RegistryAccess access) {
		HolderGetter<NormalNoise.NoiseParameters> noises = access.lookupOrThrow(Registries.NOISE);
		return build(access, input(PlanetClimate.Field.CONTINENTS, noises.getOrThrow(Noises.CONTINENTALNESS)),
				input(PlanetClimate.Field.EROSION, noises.getOrThrow(Noises.EROSION)), input(PlanetClimate.Field.TEMPERATURE, noises.getOrThrow(Noises.TEMPERATURE)),
				input(PlanetClimate.Field.VEGETATION, noises.getOrThrow(Noises.VEGETATION)), null);
	}

	/**
	 * The Overworld's noise settings with its router rebuilt on these climate inputs (as {@link #build(RegistryAccess)}), and its ridges
	 * (vanilla's weirdness: its rivers' valleys and its peaks) {@code ridgesInput}, or vanilla's own where that's null. Package-private: a
	 * corpse realm's land is made so too (CorpseNoise), its rivers where its body's channels run.
	 */
	static NoiseGeneratorSettings build(RegistryAccess access, DensityFunction continents, DensityFunction erosion, DensityFunction temperature,
			DensityFunction vegetation, DensityFunction ridgesInput) {
		HolderGetter<DensityFunction> functions = access.lookupOrThrow(Registries.DENSITY_FUNCTION);
		HolderGetter<NormalNoise.NoiseParameters> noises = access.lookupOrThrow(Registries.NOISE);
		NoiseGeneratorSettings overworld = access.registryOrThrow(Registries.NOISE_SETTINGS).getOrThrow(NoiseGeneratorSettings.OVERWORLD);
		NoiseRouter vanilla = overworld.noiseRouter();

		DensityFunctions.Spline.Coordinate c = new DensityFunctions.Spline.Coordinate(Holder.direct(continents));
		DensityFunctions.Spline.Coordinate e = new DensityFunctions.Spline.Coordinate(Holder.direct(erosion));
		DensityFunctions.Spline.Coordinate ridges = ridgesInput == null ? new DensityFunctions.Spline.Coordinate(functions.getOrThrow(NoiseRouterData.RIDGES))
				: new DensityFunctions.Spline.Coordinate(Holder.direct(ridgesInput));
		DensityFunctions.Spline.Coordinate folded = ridgesInput == null ? new DensityFunctions.Spline.Coordinate(functions.getOrThrow(NoiseRouterData.RIDGES_FOLDED))
				: new DensityFunctions.Spline.Coordinate(Holder.direct(peaksAndValleys(ridgesInput)));

		DensityFunction offset = splineWithBlending(DensityFunctions.add(DensityFunctions.constant(NoiseRouterData.GLOBAL_OFFSET),
				DensityFunctions.spline(TerrainProvider.overworldOffset(c, e, folded, false))), DensityFunctions.blendOffset());
		DensityFunction factor = splineWithBlending(DensityFunctions.spline(TerrainProvider.overworldFactor(c, e, ridges, folded, false)),
				DensityFunctions.constant(10.0));
		DensityFunction depth = DensityFunctions.add(DensityFunctions.yClampedGradient(-64, 320, 1.5, -1.5), offset);
		DensityFunction jaggedness = splineWithBlending(DensityFunctions.spline(TerrainProvider.overworldJaggedness(c, e, ridges, folded, false)),
				DensityFunctions.zero());
		DensityFunction jaggedNoise = DensityFunctions.noise(noises.getOrThrow(Noises.JAGGED), 1500.0, 0.0);
		DensityFunction slopedCheese = DensityFunctions.add(
				noiseGradientDensity(factor, DensityFunctions.add(depth, DensityFunctions.mul(jaggedness, jaggedNoise.halfNegative()))),
				function(functions, "overworld/base_3d_noise"));

		DensityFunction entrances = function(functions, "overworld/caves/entrances");
		DensityFunction surfaceOrCaves = DensityFunctions.rangeChoice(slopedCheese, -1000000.0, 1.5625,
				DensityFunctions.min(slopedCheese, DensityFunctions.mul(DensityFunctions.constant(5.0), entrances)),
				underground(functions, noises, slopedCheese));
		DensityFunction finalDensity = DensityFunctions.min(postProcess(slideOverworld(surfaceOrCaves)), function(functions, "overworld/caves/noodle"));
		DensityFunction initial = slideOverworld(DensityFunctions.add(noiseGradientDensity(DensityFunctions.cache2d(factor), depth),
				DensityFunctions.constant(-0.703125)).clamp(-64.0, 64.0));

		NoiseRouter router = new NoiseRouter(vanilla.barrierNoise(), vanilla.fluidLevelFloodednessNoise(), vanilla.fluidLevelSpreadNoise(),
				vanilla.lavaNoise(), temperature, vegetation, continents, erosion, depth, ridgesInput == null ? vanilla.ridges() : ridgesInput, initial,
				finalDensity, vanilla.veinToggle(), vanilla.veinRidged(), vanilla.veinGap());
		return new NoiseGeneratorSettings(overworld.noiseSettings(), overworld.defaultBlock(), overworld.defaultFluid(), router,
				overworld.surfaceRule(), overworld.spawnTarget(), overworld.seaLevel(), overworld.disableMobGeneration(),
				overworld.aquifersEnabled(), overworld.oreVeinsEnabled(), overworld.useLegacyRandomSource());
	}

	/** A planet's climate input, read once per column of a chunk (vanilla's continentalness and the rest are flat-cached so). */
	private static DensityFunction input(PlanetClimate.Field field, Holder<NormalNoise.NoiseParameters> noise) {
		return DensityFunctions.flatCache(new PlanetClimate.Input(field, new DensityFunction.NoiseHolder(noise)));
	}

	/** One of vanilla's named density functions (its caves' and its 3D noise), as registered. */
	private static DensityFunction function(HolderGetter<DensityFunction> functions, String path) {
		return functions.getOrThrow(ResourceKey.create(Registries.DENSITY_FUNCTION, new ResourceLocation(path))).value();
	}

	// Vanilla's own (NoiseRouterData's, private there), as they are.

	/** Vanilla's peaks and valleys from its weirdness (NoiseRouterData#peaksAndValleys): -1 in a valley, 1 on a peak. */
	private static DensityFunction peaksAndValleys(DensityFunction weirdness) {
		return DensityFunctions.mul(DensityFunctions.add(DensityFunctions.add(weirdness.abs(), DensityFunctions.constant(-0.6666666666666666)).abs(),
				DensityFunctions.constant(-0.3333333333333333)), DensityFunctions.constant(-3.0));
	}

	private static DensityFunction splineWithBlending(DensityFunction spline, DensityFunction blended) {
		return DensityFunctions.flatCache(DensityFunctions.cache2d(DensityFunctions.lerp(DensityFunctions.blendAlpha(), blended, spline)));
	}

	private static DensityFunction noiseGradientDensity(DensityFunction factor, DensityFunction depth) {
		return DensityFunctions.mul(DensityFunctions.constant(4.0), DensityFunctions.mul(depth, factor).quarterNegative());
	}

	private static DensityFunction postProcess(DensityFunction density) {
		return DensityFunctions.mul(DensityFunctions.interpolated(DensityFunctions.blendDensity(density)), DensityFunctions.constant(0.64)).squeeze();
	}

	private static DensityFunction slideOverworld(DensityFunction density) {
		DensityFunction top = DensityFunctions.yClampedGradient(-64 + 384 - 80, -64 + 384 - 64, 1.0, 0.0);
		DensityFunction topped = DensityFunctions.lerp(top, -0.078125, density);
		DensityFunction bottom = DensityFunctions.yClampedGradient(-64, -64 + 24, 0.0, 1.0);
		return DensityFunctions.lerp(bottom, 0.1171875, topped);
	}

	private static DensityFunction underground(HolderGetter<DensityFunction> functions, HolderGetter<NormalNoise.NoiseParameters> noises,
			DensityFunction slopedCheese) {
		DensityFunction spaghetti2d = function(functions, "overworld/caves/spaghetti_2d");
		DensityFunction roughness = function(functions, "overworld/caves/spaghetti_roughness_function");
		DensityFunction layer = DensityFunctions.noise(noises.getOrThrow(Noises.CAVE_LAYER), 8.0);
		DensityFunction layers = DensityFunctions.mul(DensityFunctions.constant(4.0), layer.square());
		DensityFunction cheeseNoise = DensityFunctions.noise(noises.getOrThrow(Noises.CAVE_CHEESE), 0.6666666666666666);
		DensityFunction cheese = DensityFunctions.add(
				DensityFunctions.add(DensityFunctions.constant(0.27), cheeseNoise).clamp(-1.0, 1.0),
				DensityFunctions.add(DensityFunctions.constant(1.5), DensityFunctions.mul(DensityFunctions.constant(-0.64), slopedCheese)).clamp(0.0, 0.5));
		DensityFunction caves = DensityFunctions.min(DensityFunctions.min(DensityFunctions.add(layers, cheese), function(functions, "overworld/caves/entrances")),
				DensityFunctions.add(spaghetti2d, roughness));
		DensityFunction pillars = function(functions, "overworld/caves/pillars");
		return DensityFunctions.max(caves, DensityFunctions.rangeChoice(pillars, -1000000.0, 0.03, DensityFunctions.constant(-1000000.0), pillars));
	}

	private PlanetNoise() {}
}
