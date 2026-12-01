package com.example.defyingtheheavens;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Life on the habitable planets, as in the Overworld (the Astral brief's Part D).
 * <ul>
 *   <li><b>Structures.</b> A planet's land holds what the Overworld's does, on the biomes that would have it ({@link #onPlanets}, given by
 *   PlanetSurfaceGenerator#createState): every structure set but the strongholds (the way to the End stays the Overworld's) and the ruined
 *   portals (no Nether portals in the Astral Realm), the Overworld's own sects and clans and the other worlds' own, with the planets' own
 *   sects and dens in their place (ModStructures#SECTS_PLANETS, #DEMON_CLANS_PLANETS: kept out of every other world by
 *   ChunkGeneratorStructureStateMixin). Only on the worlds people would live on (Settlements#habitable: not the barren, ashen or volcanic, a
 *   moon by its kind), and a crystal world only the mod's own (the user's answer: sects, clans and settlements, no vanilla structures,
 *   {@link #modOnly}).</li>
 *   <li><b>Where one may start</b> ({@link #startable}): on a planet's land, {@link #EDGE} blocks inside its edge all round (a structure's
 *   pieces reach {@link #REACH} chunks from its start: none over the void, none across the land's east-west seam), and with no chunk of land
 *   made before this was built within {@link #REACH} chunks of it. Land already made never takes a piece, so a village or a sect started by
 *   it would stand cut in two at its edge; so a settlement built before, on land made before, has every structure give way to it. Which chunks
 *   those are is read once, at the first start with this, from the planets' lands' region files (each one's table names the chunks it holds)
 *   and kept in the world's {@code data/defying-the-heavens_planet_life.dat}; a world made afterwards keeps none. While it can't be read
 *   or kept, no structure starts on a planet.</li>
 *   <li><b>Strength, by the planet's qi</b> (the user's answer, 2026-11-23): at ×1 or less a planet's sects are the Overworld's; each
 *   {@link #QI_STEP} above it lifts their members' realms a stage ({@link #lift}), up to {@link #MAX_LIFT} at ×3, the planets' most; but
 *   never past the lower realms' own (the user, 2026-11-28: "Planet sects should have lower realm cap. So no 4 axis, they never reach middle
 *   realm sect level"): a master at most Nascent Soul Grand Perfection, new disciples at most Core Formation Early, the wanderers at most
 *   Heavenly Being Grand Perfection; they climb no higher there, and a sect's member who becomes a Heavenly Being leaves it
 *   ({@link #lowerRealm}). Their libraries, clothing and exchanges are the lower realms'.</li>
 *   <li><b>Which planet</b>: every planet's land is in the one dimension, so a sect of the planets is known by the planet under its core
 *   ({@link #planetOf}), and "of" it in its name as the Sect List and its people give it ({@link #named}); its errands keep to it.</li>
 * </ul>
 */
public final class PlanetLife {
	/** How far inside its land's edge (blocks) a structure must start, all round. */
	public static final int EDGE = 256;
	/** How far (chunks, each way) a structure's pieces may reach from its start: vanilla keeps a start's references that far. */
	static final int REACH = 8;
	/** A planet's qi lifts its sects a stage for each this much above ×1 ... */
	static final double QI_STEP = 0.25;
	/** ... up to this many stages (×3, AstralPlanets#MAX_QI). */
	public static final int MAX_LIFT = 8;
	static final String FILE = "defying-the-heavens_planet_life.dat";

	/** Vanilla's structure sets never made on a planet. */
	private static final Set<ResourceLocation> NEVER = Set.of(new ResourceLocation("strongholds"), new ResourceLocation("ruined_portals"));
	/** The planets' own structure sets (the only ones of the mod's on a planet). */
	public static final Set<ResourceKey<StructureSet>> OWN = Set.of(ModStructures.SECTS_PLANETS, ModStructures.DEMON_CLANS_PLANETS);

	/** Chunks of the planets' lands made before Part D (ChunkPos#asLong), and the planets they're on: no structure starts near them. */
	private static volatile LongSet made = LongSets.EMPTY_SET;
	private static volatile Set<Integer> madeOn = Set.of();
	/** The list couldn't be read or kept this start: no structure starts on any planet till one can. */
	private static volatile boolean unknown;

	/**
	 * Each planet's biomes as its land has them (by index, worked out once a server: {@link #biomesOf}). A structure none of whose biomes are
	 * among them can't stand there, which a search for one (/locate, an explorer's map) learns at once instead of trying every site of the
	 * world in turn (Part D's technical review, round 1: a sect asked for on a desert world sampled the ground of 40,401 sites, minutes on
	 * the server thread).
	 */
	private static final Map<Integer, Set<Holder<Biome>>> BIOMES = new ConcurrentHashMap<>();
	/** The points a planet's biomes are taken at: rows from pole to pole, columns round it. */
	private static final int BIOME_ROWS = 64, BIOME_COLUMNS = 128;
	/**
	 * The depths (vanilla's climate parameter) a new planet's land is asked at: the surface, its caves (lush and dripstone, 0.2 to 0.9) and
	 * the deep dark (1.1).
	 */
	private static final float[] DEPTHS = {0f, 0.55f, 1.1f};

	static void register() {
		// After the catalog (AstralRealm#register makes it first), before any land is.
		ServerLifecycleEvents.SERVER_STARTING.register(server -> load(server.getWorldPath(LevelResource.ROOT), AstralPlanets.get()));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			made = LongSets.EMPTY_SET;
			madeOn = Set.of();
			unknown = false;
			BIOMES.clear();
		});
	}

	// --- Which structures ---

	/**
	 * Whether structure set {@code set} is made on the planets: all of vanilla's but {@link #NEVER}; of the mod's only the planets' own
	 * ({@link #OWN}); another mod's as it would be in the Overworld (by its biomes).
	 */
	public static boolean onPlanets(Holder<StructureSet> set) {
		ResourceKey<StructureSet> key = set.unwrapKey().orElse(null);
		if (key == null) return false;
		ResourceLocation id = key.location();
		if (id.getNamespace().equals("minecraft")) return !NEVER.contains(id);
		if (id.getNamespace().equals(DefyingTheHeavens.MOD_ID)) return OWN.contains(key);
		return true;
	}

	/** Whether {@code set} is one of the planets' own, kept out of every other world (ChunkGeneratorStructureStateMixin). */
	public static boolean planetsOnly(StructureSet set) {
		for (StructureSet.StructureSelectionEntry entry : set.structures()) {
			if (entry.structure().is(ModStructures.SECT_PLANET) || entry.structure().is(ModStructures.DEMON_CLAN_PLANET)) return true;
		}
		return false;
	}

	/** Whether {@code planet}'s land takes only the mod's own structures (a crystal world: the user's answer). */
	public static boolean modOnly(AstralPlanets.Planet planet) {
		return planet != null && planet.kind() == AstralPlanets.Kind.CRYSTAL;
	}

	/** Whether people would live on {@code planet} (Settlements#habitable: not a barren, ashen or volcanic world; a moon by its kind). */
	public static boolean habitable(AstralPlanets.Planet planet) {
		return planet != null && !planet.isOverworld() && Settlements.habitable(planet.kind());
	}

	// --- Where ---

	/**
	 * Whether no structure may start anywhere on the planets this start: the land made before could be neither read nor kept
	 * ({@code unknown}). A search for one then answers none at once (PlanetSurfaceGenerator#findNearestMapStructure; Part D's technical
	 * review, round 2: it ran every site, some two minutes).
	 */
	static boolean shut() {
		return unknown;
	}

	/**
	 * Whether a structure may start in chunk ({@code cx}, {@code cz}) of the planets' lands of catalog {@code planets}: a habitable planet's,
	 * {@link #EDGE} inside its land all round, with no chunk made before Part D ({@code before}, on the planets {@code beforeOn}) within
	 * {@link #REACH} chunks.
	 */
	static boolean startable(AstralPlanets planets, int cx, int cz, LongSet before, Set<Integer> beforeOn) {
		AstralPlanets.Planet planet = planets.planetAt((cx << 4) + 8, (cz << 4) + 8);
		if (!habitable(planet) || !inland(planet, cx, cz)) return false;
		if (!beforeOn.contains(planet.index())) return true;
		for (int dx = -REACH; dx <= REACH; dx++) {
			for (int dz = -REACH; dz <= REACH; dz++) {
				if (before.contains(ChunkPos.asLong(cx + dx, cz + dz))) return false;
			}
		}
		return true;
	}

	/**
	 * Whether {@code structure} may start in {@code chunk} of the planets' lands (StructurePlanetMixin, every question of a start there):
	 * {@link #startable}, and on a crystal world only the mod's own sects and dens ({@link #modOnly}).
	 */
	public static boolean mayStand(net.minecraft.world.level.levelgen.structure.Structure structure, ChunkPos chunk) {
		AstralPlanets planets = AstralPlanets.get();
		return planets != null && !unknown && mayStand(planets, structure, chunk, made, madeOn);
	}

	/**
	 * {@link #mayStand} against the catalog {@code planets} and the chunks made before {@code before} (a game test's own): and the planet
	 * has some biome of the structure's ({@link #biomesOf}).
	 */
	static boolean mayStand(AstralPlanets planets, net.minecraft.world.level.levelgen.structure.Structure structure, ChunkPos chunk, LongSet before,
			Set<Integer> beforeOn) {
		if (!startable(planets, chunk.x, chunk.z, before, beforeOn)) return false;
		return canHold(planets.planetAt(chunk.getMiddleBlockX(), chunk.getMiddleBlockZ()), structure);
	}

	/**
	 * Whether {@code planet} can hold {@code structure} at all: a world people live on, a crystal world only the mod's own, and some biome of
	 * the structure's among its land's ({@link #biomesOf}). PlanetSurfaceGenerator#findNearestMapStructure searches for no other.
	 */
	public static boolean canHold(AstralPlanets.Planet planet, net.minecraft.world.level.levelgen.structure.Structure structure) {
		if (!habitable(planet) || modOnly(planet) && !(structure instanceof SectStructure)) return false;
		for (Holder<Biome> biome : biomesOf(planet)) if (structure.biomes().contains(biome)) return true;
		return false;
	}

	/**
	 * The biomes {@code planet}'s land has, taken once a server at {@link #BIOME_ROWS} by {@link #BIOME_COLUMNS} points over its land: a new
	 * planet's from its climate there at each of {@link #DEPTHS} (vanilla's table, swapped as its kind has it: PlanetNoise), an old one's
	 * its zones' (PlanetTerrain: one biome to a column). A biome rarer than one point in some eight thousand may be missed, and then nothing
	 * stands in it there; never one that isn't there. Some tens of milliseconds, the first time a planet is asked (worldgen threads too).
	 */
	public static Set<Holder<Biome>> biomesOf(AstralPlanets.Planet planet) {
		if (planet == null) return Set.of();
		return BIOMES.computeIfAbsent(planet.index(), index -> sampleBiomes(planet));
	}

	private static Set<Holder<Biome>> sampleBiomes(AstralPlanets.Planet planet) {
		Set<Holder<Biome>> found = new java.util.HashSet<>();
		boolean fresh = PlanetNoise.isNew(planet);
		Climate.Sampler sampler = fresh ? PlanetNoise.state(planet).sampler() : null;
		PlanetTerrain terrain = fresh ? null : PlanetTerrain.of(planet);
		for (int row = 0; row < BIOME_ROWS; row++) {
			int lz = (int) ((row + 0.5) / BIOME_ROWS * 2 * AstralPlanets.LAND_POLE) - AstralPlanets.LAND_POLE;
			for (int column = 0; column < BIOME_COLUMNS; column++) {
				int lx = (int) ((column + 0.5) / BIOME_COLUMNS * 2 * AstralPlanets.LAND_RADIUS) - AstralPlanets.LAND_RADIUS;
				int x = planet.landX() + lx, z = planet.landZ() + lz;
				if (!fresh) {
					found.add(PlanetNoise.biomeHolder(terrain.column(lx, lz, false).zone().biome));
					continue;
				}
				Climate.TargetPoint t = sampler.sample(QuartPos.fromBlock(x), QuartPos.fromBlock(PlanetTerrain.SEA_LEVEL), QuartPos.fromBlock(z));
				for (float depth : DEPTHS) {
					Holder<Biome> biome = PlanetNoise.biomes().findValue(new Climate.TargetPoint(t.temperature(), t.humidity(), t.continentalness(),
							t.erosion(), Climate.quantizeCoord(depth), t.weirdness()));
					found.add(PlanetNoise.swapped(planet, biome, x, z));
				}
			}
		}
		return Set.copyOf(found);
	}

	/** Whether all of chunk ({@code cx}, {@code cz}) lies {@link #EDGE} or more inside {@code planet}'s land. */
	static boolean inland(AstralPlanets.Planet planet, int cx, int cz) {
		int x0 = (cx << 4) - planet.landX(), z0 = (cz << 4) - planet.landZ();
		return x0 >= -AstralPlanets.LAND_RADIUS + EDGE && x0 + 16 <= AstralPlanets.LAND_RADIUS - EDGE
				&& z0 >= -AstralPlanets.LAND_POLE + EDGE && z0 + 16 <= AstralPlanets.LAND_POLE - EDGE;
	}

	// --- Strength ---

	/**
	 * How many stages {@code planet}'s sects and wanderers are lifted: one for each {@link #QI_STEP} of its qi above ×1, at most
	 * {@link #MAX_LIFT}; none off the planets.
	 */
	public static int lift(AstralPlanets.Planet planet) {
		if (planet == null || planet.isOverworld()) return 0;
		return Mth.clamp((int) Math.floor((planet.qi() - 1.0) / QI_STEP + 1e-6), 0, MAX_LIFT);
	}

	/** {@link #lift} where {@code pos} is in {@code dimension}: the planet's under it, or none. */
	public static int lift(ResourceKey<Level> dimension, BlockPos pos) {
		return lift(planetAt(dimension, pos));
	}

	/** {@link #lift} of {@code sect}'s planet (none for a sect of any other world). */
	public static int lift(Sect sect) {
		return sect == null ? 0 : lift(sect.dimension, sect.core);
	}

	/** {@code rank} lifted {@code lift} stages, but never past {@code cap} by the lift (a rank above it already is kept); a mortal stays one. */
	public static int lifted(int rank, int lift, int cap) {
		if (rank < 0 || lift <= 0 || rank >= cap) return rank;
		return Math.min(cap, rank + lift);
	}

	/**
	 * Whether the people of {@code dimension} are held as the lower realms' are: the planets' lands. Their sects are lower realms' sects
	 * (the user, 2026-11-28: "Planet sects should have lower realm cap. So no 4 axis, they never reach middle realm sect level"): a
	 * cultivator there climbs no higher than Heavenly Being Grand Perfection, and a sect's member who becomes a Heavenly Being leaves it
	 * (CultivatorNpc), as in the Overworld. Players there are as they were.
	 */
	public static boolean lowerRealm(ResourceKey<Level> dimension) {
		return dimension == ModDimensions.ASTRAL_SURFACES;
	}

	/**
	 * The highest rank a planet's sect's master is lifted to: the lower realms' masters' highest (SectManager#foundingRanks), Nascent Soul
	 * Grand Perfection, since a sect's member who becomes a Heavenly Being leaves it ({@link #lowerRealm}).
	 */
	public static int masterCap() {
		return PlayerCultivation.rank(Realm.NASCENT_SOUL, Stage.GRAND_PERFECTION);
	}

	/** The highest a planet's wanderer is lifted to: the lower realms' cap, Heavenly Being Grand Perfection ({@link #lowerRealm}). */
	public static int wanderCap() {
		return PlayerCultivation.rank(PlayerCultivation.LOWER_REALM_CAP_REALM, PlayerCultivation.LOWER_REALM_CAP_STAGE);
	}

	/** The highest a planet's sect's floor, its new disciples' rank, is lifted to: Core Formation Early (SectManager#floorRank). */
	public static int floorCap() {
		return PlayerCultivation.rank(Realm.CORE_FORMATION, Stage.EARLY);
	}

	/**
	 * A new sect's founding ranks ({@code ranks}, its master first: SectManager#foundingRanks's lower realms') lifted {@code lift} stages:
	 * the master to at most {@link #masterCap}, the rest each kept below it.
	 */
	public static int[] liftedRanks(int[] ranks, int lift) {
		if (lift <= 0 || ranks.length == 0) return ranks;
		int[] out = ranks.clone();
		out[0] = lifted(ranks[0], lift, masterCap());
		for (int i = 1; i < out.length; i++) out[i] = Math.min(out[0] - 1, lifted(ranks[i], lift, masterCap()));
		return out;
	}

	// --- Which planet ---

	/** The planet under {@code pos} in {@code dimension} (the planets' lands only), or null. */
	public static AstralPlanets.Planet planetAt(ResourceKey<Level> dimension, BlockPos pos) {
		if (dimension != ModDimensions.ASTRAL_SURFACES || pos == null) return null;
		AstralPlanets planets = AstralPlanets.get();
		return planets == null ? null : planets.planetAt(pos.getX() + 0.5, pos.getZ() + 0.5);
	}

	/** The planet {@code sect} stands on, or null for a sect of any other world. */
	public static AstralPlanets.Planet planetOf(Sect sect) {
		return sect == null ? null : planetAt(sect.dimension, sect.core);
	}

	/** {@code sect}'s name as its world knows it: on a planet "... of" the planet, on a corpse realm "... of" the realm (the Sect List, talk). */
	public static String named(Sect sect) {
		AstralPlanets.Planet planet = planetOf(sect);
		if (planet == null && sect != null && ModDimensions.isCorpseRealm(sect.dimension)) {
			AstralPlanets.Corpse c = CorpseLand.at(sect.core.getX(), sect.core.getZ());
			if (c != null) return sect.name + " of " + c.name();
		}
		return planet == null ? sect.name : sect.name + " of " + planet.name();
	}

	/**
	 * Whether {@code a} in {@code da} and {@code b} in {@code db} are in the same world, as a sect's errands, letters and searches keep to it:
	 * the same dimension, and on the planets the same planet, on the corpse realms the same corpse (Part F: their walls hold everyone in).
	 */
	public static boolean sameWorld(ResourceKey<Level> da, BlockPos a, ResourceKey<Level> db, BlockPos b) {
		if (da != db) return false;
		if (ModDimensions.isCorpseRealm(da)) {
			AstralPlanets.Corpse ca = CorpseLand.at(a.getX(), a.getZ());
			return ca != null && ca == CorpseLand.at(b.getX(), b.getZ());
		}
		if (da != ModDimensions.ASTRAL_SURFACES) return true;
		AstralPlanets.Planet pa = planetAt(da, a), pb = planetAt(db, b);
		return pa != null && pa.equals(pb);
	}

	// --- The land made before ---

	/** The chunks of land made before Part D, as kept in the world at {@code root}, or read from its region files and kept ({@link #find}). */
	static void load(Path root, AstralPlanets planets) {
		Found found = find(root, planets);
		made = found.made();
		madeOn = found.on();
		unknown = found.unknown();
		BIOMES.clear();
	}

	/** What a start finds of the land made before: its chunks and their planets, or {@code unknown} (neither read nor kept). */
	record Found(LongSet made, Set<Integer> on, boolean unknown) {}

	/**
	 * The chunks of land made before Part D in the world at {@code root}: as kept in its {@code data/} ({@link #FILE}), else read from its
	 * region files ({@link #scan}) and kept there; never worked out again once kept. Neither read nor kept: {@code unknown}, and nothing
	 * starts on a planet that start, so no land made then is later taken for land made before (the next start reads the files again).
	 * Without a catalog, none.
	 */
	static Found find(Path root, AstralPlanets planets) {
		if (planets == null) return new Found(LongSets.EMPTY_SET, Set.of(), false);
		Path file = root.resolve("data").resolve(FILE);
		LongSet kept = read(file);
		if (kept == null) {
			Scan scan = scan(root.resolve(PlanetGenerations.REGIONS), planets);
			if (scan == null || !write(file, scan.chunks())) {
				DefyingTheHeavens.LOGGER.error("The planets' lands made before their structures couldn't be {}: no structure starts on a planet until "
						+ "a start can", scan == null ? "read" : "kept");
				return new Found(LongSets.EMPTY_SET, Set.of(), true);
			}
			kept = scan.chunks();
			if (!kept.isEmpty()) DefyingTheHeavens.LOGGER.info("{} chunks of the planets' lands made before their structures: none starts within {} chunks of them",
					kept.size(), REACH);
		}
		Set<Integer> on = new TreeSet<>();
		for (long chunk : kept) {
			AstralPlanets.Planet p = planets.planetAt((ChunkPos.getX(chunk) << 4) + 8, (ChunkPos.getZ(chunk) << 4) + 8);
			if (p != null) on.add(p.index());
		}
		return new Found(LongSets.unmodifiable(kept), Set.copyOf(on), false);
	}

	/** The chunks kept in {@code file}, or null if it's missing or doesn't read whole. */
	private static LongSet read(Path file) {
		if (!Files.isRegularFile(file)) return null;
		try {
			CompoundTag tag = NbtIo.readCompressed(file.toFile());
			if (!tag.contains("Made", Tag.TAG_LONG_ARRAY)) throw new IOException("no list of chunks in it");
			return new LongOpenHashSet(tag.getLongArray("Made"));
		} catch (Exception e) {
			DefyingTheHeavens.LOGGER.error("The planets' lands made before their structures, {}, could not be read", file, e);
			return null;
		}
	}

	/** {@code chunks} kept in {@code file}, written beside it and moved into place. @return whether it was */
	private static boolean write(Path file, LongSet chunks) {
		CompoundTag tag = new CompoundTag();
		tag.putInt("Version", 1);
		tag.putLongArray("Made", chunks.toLongArray());
		try {
			Files.createDirectories(file.getParent());
			Path beside = file.resolveSibling(file.getFileName() + ".tmp");
			NbtIo.writeCompressed(tag, beside.toFile());
			try {
				Files.move(beside, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(beside, file, StandardCopyOption.REPLACE_EXISTING);
			}
			return true;
		} catch (IOException e) {
			DefyingTheHeavens.LOGGER.error("The planets' lands made before their structures, {}, could not be written", file, e);
			return false;
		}
	}

	/** What a scan found: the chunks of planet land on disk. */
	record Scan(LongSet chunks) {}

	/**
	 * The chunks of planet land in the region files of {@code regions} (PlanetGenerations#scan reads the same tables): every chunk a file's
	 * table names, on a planet's land; a file that can't be read whole counts all 1,024 of its chunks (on land) as made. Null if the folder
	 * can't be listed. No folder: none.
	 */
	static Scan scan(Path regions, AstralPlanets planets) {
		LongSet found = new LongOpenHashSet();
		if (Files.notExists(regions)) return new Scan(found);
		try (DirectoryStream<Path> files = Files.newDirectoryStream(regions, "r.*.*.mca")) {
			for (Path f : files) {
				String[] parts = f.getFileName().toString().split("\\.");
				if (parts.length != 4) continue;
				int rx, rz;
				try {
					rx = Integer.parseInt(parts[1]);
					rz = Integer.parseInt(parts[2]);
				} catch (NumberFormatException e) {
					continue;
				}
				byte[] table = new byte[4096];
				int read = 0;
				boolean readable = true;
				try (InputStream in = Files.newInputStream(f)) {
					while (read < table.length) {
						int n = in.read(table, read, table.length - read);
						if (n < 0) break;
						read += n;
					}
				} catch (IOException e) {
					readable = false;
					DefyingTheHeavens.LOGGER.error("Reading the planets' region file {}", f, e);
				}
				if (readable && read != 0 && read < table.length) readable = false;
				for (int i = 0; i < 1024; i++) {
					if (readable) {
						int at = i * 4;
						if (at + 3 >= read || (table[at] | table[at + 1] | table[at + 2] | table[at + 3]) == 0) continue;
					}
					int cx = rx * 32 + i % 32, cz = rz * 32 + i / 32;
					if (planets.planetAt((cx << 4) + 8, (cz << 4) + 8) != null) found.add(ChunkPos.asLong(cx, cz));
				}
			}
		} catch (IOException | RuntimeException e) {
			DefyingTheHeavens.LOGGER.error("Listing the planets' region files in {}", regions, e);
			return null;
		}
		return new Scan(found);
	}

	private PlanetLife() {}
}
