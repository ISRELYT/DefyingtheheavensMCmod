package com.example.defyingtheheavens;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.levelgen.DensityFunction;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * The climate vanilla's generator reads on a new planet's land (the Astral brief's Part C, PlanetNoise): its continentalness, erosion,
 * temperature and vegetation, each the planet's own big shape ({@link PlanetTerrain#climate}: the continents, mountain belts, warmth
 * and damp seen from orbit) with vanilla's own noise of each over it for the local variety, so biome sizes and neighbours are the
 * Overworld's while the coasts and the climate bands are the planet's. Read through {@link Input}, a density function of the new
 * planets' router.
 * <p>
 * The big shape comes from {@link #macro} (a planet's PlanetTerrain); Part F's corpse realms are meant to hand theirs in there too.
 */
public final class PlanetClimate {
	/** The four inputs of vanilla's router a planet makes its own. */
	public enum Field implements StringRepresentable {
		CONTINENTS("continents"), EROSION("erosion"), TEMPERATURE("temperature"), VEGETATION("vegetation");

		public static final Codec<Field> CODEC = StringRepresentable.fromEnum(Field::values);
		private final String name;

		Field(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	/**
	 * How much vanilla's own noise of each adds to the planet's shape: the coasts', mountains' and climates' local wanderings. Warmth and
	 * damp at 0.15 and 0.2 left the biomes in patches a third bigger than the Overworld's (5.7 changes a km over land against 7.6,
	 * Checkpoint C round 2's measure): 0.3 and 0.4.
	 */
	private static final double LOCAL_CONTINENTS = 0.22, LOCAL_EROSION = 0.8, LOCAL_TEMPERATURE = 0.3, LOCAL_VEGETATION = 0.4;
	/**
	 * The planet's land fraction ({@link PlanetTerrain.Climate#land}) to vanilla's "how far inland", a line through these points: its
	 * spread over vanilla's bands matched to the Overworld's land (measured over 32 km: coast 11%, near 22%, mid 37%, far 28%, very far
	 * 1.8%) at a planet's own land percentiles (Zhaokun's: a third under 0.21, seven in ten under 0.5, the top 2% at 1). Very far
	 * (0.8 on) is where vanilla's dripstone caves lie: the top of each continent's heart. (Round 1: a straight 0.6 * land never got there;
	 * the first, 0.95 * land^0.7, put three quarters far inland, high and hilly.)
	 */
	private static final double[] INLAND_AT = {0, 0.21, 0.5, 0.99, 1.0}, INLAND = {-0.15, 0.03, 0.3, 0.79, 0.9};
	/** Vanilla's deep ocean (continentalness -1.05 to -0.455): the floor of the planets' deepest seas, and of the seam's. */
	private static final double DEEP_OCEAN = -0.8, FLOOR = -1.02;
	/**
	 * The east-west wrap: a planet's land is its map, once round its equator from west edge to east, so vanilla's local noise of the
	 * climate is read on a cylinder of that circumference (in the quarter-block units vanilla's 2D climate noises are read in): coasts
	 * and climates run on across the edge where the land wraps.
	 */
	private static final double CYLINDER = AstralPlanets.LAND_RADIUS * 2 / (2 * Math.PI) * 0.25;
	/**
	 * The seam (blocks from the land's east or west edge): vanilla's local shape, its ridges, 3D noise and caves, doesn't wrap, so
	 * the land is deep ocean within {@code SEAM_SEA} of the edge, easing back to the planet's own by {@code SEAM}: both sides meet
	 * under the sea.
	 */
	private static final double SEAM_SEA = 600, SEAM = 2400;

	/**
	 * How each kind of world leans vanilla's climate (the Astral plan: "the kind's lean goes on top"), so its land is its kind's as the
	 * old land was. Vanilla's table makes all of its hot band desert and badlands, its jungles warm, its swamps only its flattest and
	 * wettest inland, and its mushroom fields only past the deep ocean; so:
	 * <ul>
	 *   <li>{@link #NONE}: the temperate worlds (Checkpoint C's spike), the climate as the planet's shape gives it;</li>
	 *   <li>{@link #WARM}: verdant, ocean, jungle and savanna worlds never hot (no desert in their warm lands);</li>
	 *   <li>{@link #TEMPERATE}: blossom worlds temperate at most (their cherry groves and flower forests: {@link #swapAt});</li>
	 *   <li>{@link #COLD}: taiga worlds cold at most (vanilla's cold band: taiga where it's damp, its plains and woods where it's not), and
	 *   a little warmer than their shape, so their snow lies toward the poles (Phase 5's review, round 2: with the snowy band reaching the
	 *   middle latitudes the taiga world read pale sage from orbit);</li>
	 *   <li>{@link #FROZEN}: frozen worlds all in vanilla's frozen band (its cold band is plains and forest as often as taiga);</li>
	 *   <li>{@link #DRY}: desert worlds hot throughout and flatter than vanilla's land (its hot hills are all badlands);</li>
	 *   <li>{@link #HOT}: mesa worlds hot throughout (their deserts badlands: {@link #swapAt});</li>
	 *   <li>{@link #SWAMP}: swamp worlds' land flat and wet (vanilla's swamps, mangroves where it's warm), its mountain belts lower,
	 *   cooler than its shape (more swamp than mangrove), never frozen or hot (vanilla's hot land is desert where it isn't swamp);</li>
	 *   <li>{@link #MUSHROOM}: mushroom worlds' land in the mushroom fields' own range, low islands in a deep sea.</li>
	 * </ul>
	 * The temperature's bounds hold after vanilla's local noise of it, so no patch of desert opens in a jungle. Volcanic, ashen, barren and
	 * crystal worlds are never new (PlanetNoise#isNew). Measured over each kind's new worlds by the capture harness's kindbiomes.
	 */
	public enum Lean {
		NONE(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, 0, 0), WARM(-1, 0.54, 0, 0), TEMPERATE(-1, 0.19, 0, 0), COLD(-1, -0.16, 0.12, 0),
		FROZEN(-1, -0.46, 0, 0), DRY(0.56, 1, 0, 0.35), HOT(0.56, 1, 0, 0), SWAMP(-0.44, 0.54, -0.4, 0),
		MUSHROOM(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, 0, 0);

		/** The temperature's bounds (after vanilla's local noise), and what's added to it first. */
		final double coldest, warmest, shift;
		/** Added to the erosion away from the mountain belts: the land flatter. */
		final double flatter;

		Lean(double coldest, double warmest, double shift, double flatter) {
			this.coldest = coldest;
			this.warmest = warmest;
			this.shift = shift;
			this.flatter = flatter;
		}
	}

	/** The lean of {@code kind}'s new worlds. */
	public static Lean lean(AstralPlanets.Kind kind) {
		return switch (kind) {
			case VERDANT, OCEAN, JUNGLE, SAVANNA -> Lean.WARM;
			case BLOSSOM -> Lean.TEMPERATE;
			case TAIGA -> Lean.COLD;
			case FROZEN -> Lean.FROZEN;
			case DESERT -> Lean.DRY;
			case MESA -> Lean.HOT;
			case SWAMP -> Lean.SWAMP;
			case MUSHROOM -> Lean.MUSHROOM;
			default -> Lean.NONE;
		};
	}

	/**
	 * A swamp world's erosion away from its mountain belts: vanilla's flattest band (0.55 up), where its swamps lie; its belts count for
	 * this much of theirs (the old swamp worlds' hills were low).
	 */
	private static final double SWAMP_EROSION = 0.8, SWAMP_BELTS = 0.6;
	/** A desert world's erosion at most: under vanilla's band from 0.45 (windswept savanna on hot land) and 0.55 (mangroves). */
	private static final double DRY_EROSION = 0.44;
	/** How far vanilla's noise wanders a mushroom world's coasts: little, so its islands are the planet's own from orbit. */
	private static final double MUSHROOM_LOCAL = 0.03;

	// --- The swaps: biomes a kind has where vanilla's table gives another ---

	/**
	 * No swap; a blossom world's woods and meadows cherry groves (in its broad regions: {@link #CHERRY_FROM}), and outside them its dark
	 * forests flower forests (the old blossom worlds were flowers and meadows between their groves); a mesa's deserts badlands.
	 */
	public static final int SWAP_NONE = 0, SWAP_CHERRY = 1, SWAP_BADLANDS = 2, SWAP_FLOWERS = 3;
	/** A blossom world's broad regions (PlanetTerrain#region) over this are cherry groves: some two thirds of its temperate land. */
	private static final double CHERRY_FROM = -0.3;
	/** What a blossom world's cherry regions make cherry groves of: its temperate woods, plains and meadows. */
	private static final java.util.Set<ResourceKey<Biome>> CHERRY_OF = java.util.Set.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW,
			Biomes.FOREST, Biomes.FLOWER_FOREST, Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.DARK_FOREST);

	/** The swap at land (dx, dz) of {@code terrain}'s planet: by its kind, and for a blossom world by its broad regions there. */
	public static int swapAt(PlanetTerrain terrain, double dx, double dz) {
		return switch (terrain.kind()) {
			case BLOSSOM -> terrain.region(dx, dz) > CHERRY_FROM ? SWAP_CHERRY : SWAP_FLOWERS;
			case MESA -> SWAP_BADLANDS;
			default -> SWAP_NONE;
		};
	}

	/** {@code biome} as swap {@code swap} leaves it. */
	public static ResourceKey<Biome> swapped(int swap, ResourceKey<Biome> biome) {
		if (swap == SWAP_CHERRY && CHERRY_OF.contains(biome)) return Biomes.CHERRY_GROVE;
		if (swap == SWAP_FLOWERS && biome == Biomes.DARK_FOREST) return Biomes.FLOWER_FOREST;
		if (swap == SWAP_BADLANDS && biome == Biomes.DESERT) return Biomes.BADLANDS;
		return biome;
	}

	/**
	 * {@code field} at block (x, z) of the planets' lands, {@code local} vanilla's noise of that field. Between the lands (the void: no
	 * chunk there is ever filled) a deep ocean's.
	 */
	public static double value(Field field, int x, int z, DensityFunction.NoiseHolder local) {
		AstralPlanets planets = AstralPlanets.get();
		AstralPlanets.Planet planet = planets == null ? null : planets.planetAt(x, z);
		if (planet == null) return field == Field.CONTINENTS ? DEEP_OCEAN : 0;
		PlanetTerrain.Climate c = macro(planet, x, z);
		double a = (x - planet.landX()) / (AstralPlanets.LAND_RADIUS * 2.0) * Math.PI * 2;
		double n = local.getValue(CYLINDER * Math.sin(a), (z - planet.landZ()) * 0.25, CYLINDER * Math.cos(a));
		double v = shape(field, lean(planet.kind()), c, n);
		if (field == Field.CONTINENTS) {
			double edge = AstralPlanets.LAND_RADIUS - Math.abs(x - planet.landX());
			if (edge < SEAM) v = Mth.lerp(Mth.clamp((edge - SEAM_SEA) / (SEAM - SEAM_SEA), 0, 1), DEEP_OCEAN, v);
		}
		return v;
	}

	/**
	 * {@code field} from the planet's big shape {@code c} and vanilla's local noise {@code n} (0 for the shape alone, as the painter
	 * sees it from orbit), leant by the planet's kind ({@link Lean}). Vanilla's ranges: continentalness under -1.05 the mushroom fields'
	 * (only a mushroom world's), to -0.455 deep ocean, to -0.19 ocean, to -0.11 coast, inland beyond; erosion low for mountains;
	 * temperature and vegetation from -1 to 1.
	 */
	public static double shape(Field field, Lean lean, PlanetTerrain.Climate c, double n) {
		return switch (field) {
			// A mushroom world: its land the mushroom fields' range, from -1.06 at the coast to -1.2 in the heart; its sea vanilla's
			// deep ocean round it, rising from -1.04 at the coast (vanilla's mushroom islands lie so, past the deep ocean).
			case CONTINENTS -> lean == Lean.MUSHROOM
					? (c.land() >= 0 ? -1.06 - 0.14 * Math.sqrt(c.land()) : -1.04 + 0.5 * Math.pow(-c.land(), 0.7)) + MUSHROOM_LOCAL * n
					// Land from the coast (-0.15) to the very far inland of each continent's heart, spread over vanilla's bands as the
					// Overworld's land is (INLAND); sea from the coast down to the deep ocean; the planet's own coastline where its shape
					// crosses -0.15, vanilla's noise wandering it into capes, bays and islands.
					: Math.max(FLOOR, (c.land() >= 0 ? inland(c.land()) : -0.15 - 0.85 * Math.pow(-c.land(), 0.7)) + LOCAL_CONTINENTS * n);
			// The planet's mountain belts wear little (vanilla's peaks and slopes), elsewhere vanilla's own erosion (a swamp world's flat,
			// a desert's flatter).
			case EROSION -> lean == Lean.SWAMP ? Mth.lerp(c.belt() * SWAMP_BELTS, SWAMP_EROSION + 0.15 * n, -0.75 + 0.25 * n)
					// A desert's flatter land held under vanilla's two flattest bands (a hot land's windswept savanna and mangroves).
					: lean == Lean.DRY ? Math.min(DRY_EROSION, Mth.lerp(c.belt(), LOCAL_EROSION * n + lean.flatter, -0.75 + 0.25 * n))
					: Mth.lerp(c.belt(), LOCAL_EROSION * n + lean.flatter, -0.75 + 0.25 * n);
			case TEMPERATURE -> Mth.clamp(Mth.clamp(c.temperature() * 0.8, -1, 1) + LOCAL_TEMPERATURE * n + lean.shift, lean.coldest, lean.warmest);
			case VEGETATION -> Mth.clamp(c.humidity(), -1, 1) + LOCAL_VEGETATION * n;
		};
	}

	/** "How far inland" for land fraction {@code l} (0 to 1): the line through {@link #INLAND_AT} and {@link #INLAND}. */
	static double inland(double l) {
		for (int i = 1; i < INLAND_AT.length; i++) {
			if (l <= INLAND_AT[i]) return Mth.lerp((l - INLAND_AT[i - 1]) / (INLAND_AT[i] - INLAND_AT[i - 1]), INLAND[i - 1], INLAND[i]);
		}
		return INLAND[INLAND.length - 1];
	}

	// --- From orbit (the painter) ---

	/** Vanilla's Overworld table, by biome key (no registry: the client's painter reads it too). */
	private static Climate.ParameterList<ResourceKey<Biome>> table;
	/**
	 * Each zone by the biome it stands for: the planets' zones cover every surface biome of vanilla's Overworld but windswept gravelly
	 * hills, painted as windswept hills (the cave biomes never come at the surface).
	 */
	private static final Map<ResourceKey<Biome>, PlanetTerrain.Zone> ZONES = new HashMap<>();
	/**
	 * The local wanderings a pixel from orbit spans (it covers some hundreds of blocks, over which vanilla's own noise wanders): nine
	 * points of vanilla's noise of erosion, ridges (weirdness, clear of the river valleys' narrow slice), warmth and damp, each of their
	 * three values three times over, crossed so the nine differ (a Latin square).
	 */
	private static final float[][] WANDERINGS = {
			{-0.75f, -0.5f, -0.5f, 0f}, {-0.75f, 0.2f, 0f, 0.5f}, {-0.75f, 0.65f, 0.5f, -0.5f},
			{0f, -0.5f, 0f, -0.5f}, {0f, 0.2f, 0.5f, 0f}, {0f, 0.65f, -0.5f, 0.5f},
			{0.75f, -0.5f, 0.5f, 0.5f}, {0.75f, 0.2f, -0.5f, -0.5f}, {0.75f, 0.65f, 0f, 0f}};
	/**
	 * A swamp world's three ridges (weirdness) for the painter, in place of {@link #WANDERINGS}' -0.5, 0.2 and 0.65: vanilla's swamps and
	 * mangroves lie only in its low and middle slices (|weirdness| under 0.4) and its valleys, and with two of the three ridges in its high
	 * and peak slices a swamp world (63% swamp and mangrove on the ground) was painted as jungle (Phase 5 round 2: its colour from orbit
	 * the jungle's green over the ground's olive). Its mountain belts' jungle and forest still come through, by their erosion.
	 */
	private static final float[] SWAMP_RIDGES = {-0.12f, 0.2f, 0.33f};
	/**
	 * A taiga world's three warmths for the painter, in place of {@link #WANDER_VALUES}' -0.5, 0 and 0.5: its cold band borders the frozen
	 * one across its middle latitudes, where the usual spread (0.15 either way) made a third of a pixel's points snowy and the world pale
	 * sage from orbit (Phase 5 round 3: its ground there about a tenth snowy taiga and grove); half that spread.
	 */
	private static final float[] COLD_WARMTH_WANDERS = {-0.25f, 0f, 0.25f};
	/** Each wandering's index into its field's three values (the order of {@link #WANDER_VALUES}), for temperature, damp and erosion. */
	private static final float[] WANDER_VALUES = {-0.5f, 0f, 0.5f}, EROSION_WANDERS = {-0.75f, 0f, 0.75f};
	/**
	 * The edges of the bands vanilla's Overworld table reads each field by (OverworldBiomeBuilder: every surface biome's range is a band
	 * or a run of bands, depth 0 aside): within one band every value gives the same biome, so the painter's answer is known by which band
	 * each of a pixel's nine points falls in. Continentalness: the mushroom fields', deep ocean, ocean, coast, near, mid and far inland.
	 */
	private static final float[] TEMPERATURE_EDGES = {-0.45f, -0.15f, 0.2f, 0.55f}, DAMP_EDGES = {-0.35f, -0.1f, 0.1f, 0.3f},
			EROSION_EDGES = {-0.78f, -0.375f, -0.2225f, 0.05f, 0.45f, 0.55f}, CONTINENTS_EDGES = {-1.05f, -0.455f, -0.19f, -0.11f, 0.03f, 0.3f};
	/**
	 * What each pixel's bands gave (with its swap), shared by the painter's threads and its paintings (the answer is the same on every
	 * planet): some thousands of keys at most, so a planet's painting asks the table a few hundred times. (Keyed by the climate rounded
	 * before the lean, it held a desert's every warmth apart, thrashed past its bound, and painted four to six times as slowly.)
	 */
	private static final Map<Long, FromOrbit> SEEN = new java.util.concurrent.ConcurrentHashMap<>();

	private static int band(float value, float[] edges) {
		int i = 0;
		while (i < edges.length && value >= edges[i]) i++;
		return i;
	}

	/**
	 * A value well inside band {@code i} of {@code edges} (its middle; an outer band a tenth past its one edge): a kept answer is worked
	 * out there, not at the first pixel's own values, which may lie within a hair of an edge where vanilla's search could go either way.
	 */
	private static float middle(int i, float[] edges) {
		if (i == 0) return edges[0] - 0.1f;
		if (i == edges.length) return edges[edges.length - 1] + 0.1f;
		return (edges[i - 1] + edges[i]) / 2;
	}

	static {
		for (PlanetTerrain.Zone z : PlanetTerrain.Zone.values()) ZONES.putIfAbsent(z.biome, z);
		ZONES.putIfAbsent(net.minecraft.world.level.biome.Biomes.WINDSWEPT_GRAVELLY_HILLS, PlanetTerrain.Zone.WINDSWEPT_HILLS);
	}

	/** What the painter takes from orbit at a point of a new planet's land: the zone most of it would have, and all of it mixed. */
	public record FromOrbit(PlanetTerrain.Zone zone, int colour) {}

	/** The zone most of land (dx, dz) of a new planet would have, from orbit ({@link #fromOrbit}). */
	public static PlanetTerrain.Zone zoneFromOrbit(PlanetTerrain terrain, double dx, double dz) {
		return fromOrbit(terrain, dx, dz).zone();
	}

	/** Vanilla's oceans by warmth (OverworldBiomeBuilder#OCEANS) as zones: the deep ones, then the shallow, coldest first. */
	private static final PlanetTerrain.Zone[][] OCEANS = {
			{PlanetTerrain.Zone.DEEP_FROZEN_OCEAN, PlanetTerrain.Zone.DEEP_COLD_OCEAN, PlanetTerrain.Zone.DEEP_OCEAN, PlanetTerrain.Zone.DEEP_LUKEWARM_OCEAN,
					PlanetTerrain.Zone.WARM_OCEAN},
			{PlanetTerrain.Zone.FROZEN_OCEAN, PlanetTerrain.Zone.COLD_OCEAN, PlanetTerrain.Zone.OCEAN, PlanetTerrain.Zone.LUKEWARM_OCEAN, PlanetTerrain.Zone.WARM_OCEAN}};

	/**
	 * A new planet's sea from orbit (PlanetPainter, where its old land's column is under water, and the seam's strait): the ocean vanilla's
	 * table gives at that warmth as the planet's kind leans it (its middle wandering), deep or not (its oceans read only continentalness's
	 * band and temperature's), so a frozen world's seas are frozen ocean and a mushroom world's its warm deep one. {@code temperature}: the
	 * old column's (at sea the planet's shape's own: no fall with height there). Cheap: no climate worked out (Phase 5 round 2: through
	 * {@link #fromOrbit} the seas made the painting a fifth slower).
	 */
	public static PlanetTerrain.Zone seaFromOrbit(AstralPlanets.Kind kind, double temperature, boolean deep) {
		Lean lean = lean(kind);
		float t = (float) Mth.clamp(Mth.clamp(temperature * 0.8, -1, 1) + lean.shift, lean.coldest, lean.warmest);
		return OCEANS[deep || lean == Lean.MUSHROOM ? 0 : 1][band(t, TEMPERATURE_EDGES)];
	}

	/**
	 * What the painter colours land (dx, dz) of a new planet by (PlanetNoise): its big shape (no local noise of the world's: the client
	 * has none), through vanilla's Overworld table at the surface, over the local wanderings a pixel spans ({@link #WANDERINGS}: vanilla's
	 * erosion, ridges, warmth and damp); the zone most of them give, and their zones' colours mixed, as the land looks from orbit. Leant
	 * and swapped as the planet's kind is ({@link Lean}, {@link #swapAt}), so a blossom world's cherry regions are pink from orbit.
	 * Kept by the bands its nine points fall in ({@link #SEEN}: the brief's §6.4, the painter about as quick).
	 */
	public static FromOrbit fromOrbit(PlanetTerrain terrain, double dx, double dz) {
		PlanetTerrain.Climate c = terrain.climate(dx, dz);
		Lean lean = lean(terrain.kind());
		int swap = swapAt(terrain, dx, dz);
		float k = (float) shape(Field.CONTINENTS, lean, c, 0);
		float[] t = new float[3], h = new float[3], e = new float[3];
		boolean swampRidges = lean == Lean.SWAMP;
		long key = (swap * 2L + (swampRidges ? 1 : 0)) * 8 + band(k, CONTINENTS_EDGES);
		for (int j = 0; j < 3; j++) {
			t[j] = (float) shape(Field.TEMPERATURE, lean, c, lean == Lean.COLD ? COLD_WARMTH_WANDERS[j] : WANDER_VALUES[j]);
			h[j] = (float) shape(Field.VEGETATION, lean, c, WANDER_VALUES[j]);
			e[j] = (float) shape(Field.EROSION, lean, c, EROSION_WANDERS[j]);
			key = ((key * 8 + band(t[j], TEMPERATURE_EDGES)) * 8 + band(h[j], DAMP_EDGES)) * 8 + band(e[j], EROSION_EDGES);
		}
		Map<Long, FromOrbit> seen = SEEN;
		FromOrbit known = seen.get(key);
		if (known != null) return known;
		Climate.ParameterList<ResourceKey<Biome>> list = table;
		if (list == null) {
			list = MultiNoiseBiomeSourceParameterList.knownPresets().get(MultiNoiseBiomeSourceParameterList.Preset.OVERWORLD);
			table = list;
		}
		// Each value moved to its band's middle: the same bands, so the same answer for every pixel of this key.
		k = middle(band(k, CONTINENTS_EDGES), CONTINENTS_EDGES);
		for (int j = 0; j < 3; j++) {
			t[j] = middle(band(t[j], TEMPERATURE_EDGES), TEMPERATURE_EDGES);
			h[j] = middle(band(h[j], DAMP_EDGES), DAMP_EDGES);
			e[j] = middle(band(e[j], EROSION_EDGES), EROSION_EDGES);
		}
		Map<PlanetTerrain.Zone, Integer> votes = new EnumMap<>(PlanetTerrain.Zone.class);
		PlanetTerrain.Zone best = PlanetTerrain.Zone.PLAINS;
		int most = 0, r = 0, g = 0, b = 0, n = 0;
		for (float[] wander : WANDERINGS) {
			int ei = wander[0] < 0 ? 0 : wander[0] > 0 ? 2 : 1, ti = wander[2] < 0 ? 0 : wander[2] > 0 ? 2 : 1, hi = wander[3] < 0 ? 0 : wander[3] > 0 ? 2 : 1;
			float w = swampRidges ? SWAMP_RIDGES[wander[1] < 0 ? 0 : wander[1] < 0.5f ? 1 : 2] : wander[1];
			PlanetTerrain.Zone z = ZONES.getOrDefault(swapped(swap, list.findValue(Climate.target(t[ti], h[hi], k, e[ei], 0, w))), PlanetTerrain.Zone.PLAINS);
			int votesFor = votes.merge(z, 1, Integer::sum);
			if (votesFor > most) {
				most = votesFor;
				best = z;
			}
			r += z.colour >> 16 & 255;
			g += z.colour >> 8 & 255;
			b += z.colour & 255;
			n++;
		}
		FromOrbit made = new FromOrbit(best, (r / n) << 16 | (g / n) << 8 | (b / n));
		// Kept across paintings (the answer is the same on every planet); the bands' keys are few, the bound only a guard.
		if (seen.size() > 200_000) seen.clear();
		seen.put(key, made);
		return made;
	}

	// --- The shape, by quart column ---

	/** The last shape worked out for each quart column, by thread (vanilla reads each field at every 4 blocks, four fields a column). */
	private static final ThreadLocal<long[]> KEYS = ThreadLocal.withInitial(() -> {
		long[] keys = new long[1024];
		java.util.Arrays.fill(keys, Long.MIN_VALUE);
		return keys;
	});
	private static final ThreadLocal<PlanetTerrain.Climate[]> VALUES = ThreadLocal.withInitial(() -> new PlanetTerrain.Climate[1024]);
	/**
	 * The planet each kept shape was worked out for (its seed). The threads outlive a world, and a planet's land lies at the same
	 * place in every world: a second world in the same game read the first one's shape there (Checkpoint C's technical review).
	 */
	private static final ThreadLocal<long[]> SEEDS = ThreadLocal.withInitial(() -> new long[1024]);

	/** The big shape at block (x, z) of {@code planet}'s land, the quart column's middle's. */
	static PlanetTerrain.Climate macro(AstralPlanets.Planet planet, int x, int z) {
		int qx = x >> 2, qz = z >> 2;
		long key = ((long) qx << 32) | (qz & 0xFFFFFFFFL);
		int slot = (qx & 31) | (qz & 31) << 5;
		long[] keys = KEYS.get(), seeds = SEEDS.get();
		PlanetTerrain.Climate[] values = VALUES.get();
		if (keys[slot] == key && seeds[slot] == planet.seed() && values[slot] != null) return values[slot];
		PlanetTerrain.Climate c = PlanetTerrain.of(planet).climate((qx << 2) + 2 - planet.landX(), (qz << 2) + 2 - planet.landZ());
		keys[slot] = key;
		seeds[slot] = planet.seed();
		values[slot] = c;
		return c;
	}

	/**
	 * Whether land {@code dx} from a new planet's middle lies in the seam's strait (sea on the ground: within some 2,000 blocks of the
	 * land's east or west edge, where {@link #value} draws the land down into the deep ocean), for the painter to paint it so.
	 */
	public static boolean inSeam(double dx) {
		return AstralPlanets.LAND_RADIUS - Math.abs(dx) < SEAM_SEA + (SEAM - SEAM_SEA) * 0.8;
	}

	// --- The density function ---

	/** One of a planet's four climate inputs in vanilla's router, with vanilla's noise of it ({@code local}). */
	public record Input(Field field, DensityFunction.NoiseHolder local) implements DensityFunction {
		public static final KeyDispatchDataCodec<Input> CODEC = KeyDispatchDataCodec.of(RecordCodecBuilder.mapCodec(instance -> instance.group(
				Field.CODEC.fieldOf("field").forGetter(Input::field),
				DensityFunction.NoiseHolder.CODEC.fieldOf("local").forGetter(Input::local)).apply(instance, Input::new)));

		@Override
		public double compute(FunctionContext context) {
			return value(field, context.blockX(), context.blockZ(), local);
		}

		@Override
		public void fillArray(double[] out, ContextProvider provider) {
			provider.fillAllDirectly(out, this);
		}

		@Override
		public DensityFunction mapAll(Visitor visitor) {
			// The noise wired to the planet's own (RandomState's visitor), as vanilla's noises are.
			return visitor.apply(new Input(field, visitor.visitNoise(local)));
		}

		@Override
		public double minValue() {
			return -2.5;
		}

		@Override
		public double maxValue() {
			return 2.5;
		}

		@Override
		public KeyDispatchDataCodec<? extends DensityFunction> codec() {
			return CODEC;
		}
	}

	private PlanetClimate() {}
}
