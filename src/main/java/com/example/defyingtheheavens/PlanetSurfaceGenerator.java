package com.example.defyingtheheavens;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Stream;

/**
 * The planets' lands (ModDimensions#ASTRAL_SURFACES): each planet's square of the grid (AstralPlanets) laid out block by block
 * from its {@link PlanetTerrain}, the void between them left empty. Bedrock at the floor, stone (deepslate below 0) up to the
 * zone's ground, bare rock where the land is steep, then water or lava to the sea's level; a crystal world's spires, a few
 * amethyst clusters, an ashen world's dead bushes, magma in volcanic ground. The biomes (PlanetBiomeSource) bring the trees,
 * flowers, ores and the rest. Registered as "defying-the-heavens:planet_surface" (DefyingTheHeavens).
 * <p>
 * A new planet's chunks ({@link PlanetNoise#isNew}: a kind the Overworld has, its land not begun before Phase 5) are made by vanilla's
 * own Overworld generator instead, every step of them (biomes, noise, surface, carvers, features), fed by the planet's shape.
 * <p>
 * The structures (the Astral brief's Part D, PlanetLife): the Overworld's, on the biomes that would have them, but the strongholds and ruined
 * portals, with the planets' own sects and dens ({@link #createState}); each only where PlanetLife#mayStand lets one start. Round their
 * pieces the land is shaped as vanilla's generator shapes its own: on a new planet by vanilla's generator itself, on the old land
 * ({@link #shape}) by the same Beardifier weighed against the old land's ground, only where a piece stands near.
 */
public class PlanetSurfaceGenerator extends ChunkGenerator {
	public static final Codec<PlanetSurfaceGenerator> CODEC = RecordCodecBuilder.create(instance -> instance
			.group(BiomeSource.CODEC.fieldOf("biome_source").forGetter(generator -> generator.biomeSource))
			.apply(instance, instance.stable(PlanetSurfaceGenerator::new)));

	/** A drop this steep to a neighbouring column (blocks) bares the rock. */
	private static final int CLIFF = 4;

	public PlanetSurfaceGenerator(BiomeSource biomeSource) {
		super(biomeSource);
	}

	@Override
	protected Codec<? extends ChunkGenerator> codec() {
		return CODEC;
	}

	/**
	 * The structures the planets' lands take (PlanetLife#onPlanets: what the Overworld's does but the strongholds, the ruined portals and the
	 * mod's other worlds' own, with the planets' own sects and dens), each, as in any world, only if its biomes are among the planets'. Where
	 * each may start is PlanetLife#mayStand's (StructurePlanetMixin): never in the void, on a barren, ashen or volcanic world, at a land's edge
	 * or by land made before; a crystal world's only the mod's own.
	 */
	@Override
	public ChunkGeneratorStructureState createState(HolderLookup<StructureSet> lookup, RandomState randomState, long seed) {
		Stream<Holder<StructureSet>> sets = lookup.listElements().filter(PlanetLife::onPlanets).map(set -> set);
		return ChunkGeneratorStructureState.createForFlat(randomState, seed, biomeSource, sets);
	}

	/**
	 * /locate, an explorer's map and the rest (vanilla's search outward from {@code pos}, ring by ring of each placement's regions): only for
	 * the structures the planet searched from can hold (PlanetLife#canHold: a world people live on, a crystal world the mod's own, some
	 * biome of the structure's among its land's); with none, none found at once. Vanilla's search reads each site's chunk from the disk
	 * before it asks whether the structure may start there, some milliseconds a site, so over /locate's 40,401 sites for a structure a world
	 * can't hold it took minutes (Part D's technical review, round 1; measured 114 s on a mushroom world with the start's own test alone).
	 * Nothing at all where no structure may start this start (PlanetLife#shut).
	 */
	@Override
	public com.mojang.datafixers.util.Pair<BlockPos, Holder<net.minecraft.world.level.levelgen.structure.Structure>> findNearestMapStructure(
			net.minecraft.server.level.ServerLevel level, net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> structures,
			BlockPos pos, int radius, boolean skipKnown) {
		if (PlanetLife.shut()) return null;
		AstralPlanets.Planet planet = planetOf(pos.getX(), pos.getZ());
		List<Holder<net.minecraft.world.level.levelgen.structure.Structure>> held = new java.util.ArrayList<>();
		for (Holder<net.minecraft.world.level.levelgen.structure.Structure> structure : structures) {
			if (PlanetLife.canHold(planet, structure.value())) held.add(structure);
		}
		if (held.isEmpty()) return null;
		return super.findNearestMapStructure(level, held.size() == structures.size() ? structures : net.minecraft.core.HolderSet.direct(held), pos, radius, skipKnown);
	}

	private static AstralPlanets.Planet planetOf(int x, int z) {
		AstralPlanets planets = AstralPlanets.get();
		return planets == null ? null : planets.planetAt(x, z);
	}

	/** The planet whose land holds {@code chunk} (all of it: the lands' edges fall on chunk borders), or null in the void. */
	private static AstralPlanets.Planet planetOf(ChunkAccess chunk) {
		return planetOf(chunk.getPos().getMinBlockX(), chunk.getPos().getMinBlockZ());
	}

	// A new planet's chunks (PlanetNoise, the Astral brief's Part C) go to vanilla's generator, each step with the planet's own noise.

	@Override
	public CompletableFuture<ChunkAccess> createBiomes(Executor executor, RandomState randomState, Blender blender, StructureManager structures, ChunkAccess chunk) {
		AstralPlanets.Planet planet = planetOf(chunk);
		if (PlanetNoise.isNew(planet)) return PlanetNoise.generator().createBiomes(executor, PlanetNoise.state(planet), blender, structures, chunk);
		return super.createBiomes(executor, randomState, blender, structures, chunk);
	}

	@Override
	public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structures) {
		if (PlanetNoise.isNew(planetOf(chunk))) PlanetNoise.generator().applyBiomeDecoration(level, chunk, structures);
		else super.applyBiomeDecoration(level, chunk, structures);
	}

	@Override
	public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState randomState, StructureManager structures, ChunkAccess chunk) {
		ChunkPos pos = chunk.getPos();
		int x0 = pos.getMinBlockX(), z0 = pos.getMinBlockZ();
		AstralPlanets.Planet planet = planetOf(x0, z0);
		if (planet == null) return CompletableFuture.completedFuture(chunk); // the void between the planets
		if (PlanetNoise.isNew(planet)) return PlanetNoise.generator().fillFromNoise(executor, blender, PlanetNoise.state(planet), structures, chunk);
		PlanetTerrain terrain = PlanetTerrain.of(planet);
		int lx = planet.landX(), lz = planet.landZ();

		// The chunk's columns and a ring round them, for how steep each one is.
		PlanetTerrain.Column[] columns = new PlanetTerrain.Column[18 * 18];
		for (int dz = -1; dz <= 16; dz++) {
			for (int dx = -1; dx <= 16; dx++) {
				columns[(dz + 1) * 18 + dx + 1] = terrain.column(x0 + dx - lx, z0 + dz - lz, false);
			}
		}

		Heightmap oceanFloor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
		Heightmap surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
		BlockState[] column = new BlockState[PlanetTerrain.HEIGHT];
		// A structure's pieces near (Part D): the land drawn up under them and cut away over them, as vanilla's generator shapes its own.
		Beardifier beard = beardFor(structures, pos);
		// A sect's or a den's grounds near: no crystal spire stands in them (inGrounds).
		List<net.minecraft.world.level.levelgen.structure.BoundingBox> grounds = groundsNear(structures, pos);
		LevelChunkSection[] sections = chunk.getSections();
		for (LevelChunkSection section : sections) section.acquire();
		try {
			for (int dz = 0; dz < 16; dz++) {
				for (int dx = 0; dx < 16; dx++) {
					int x = x0 + dx, z = z0 + dz;
					PlanetTerrain.Column c = inGrounds(terrain, columns[(dz + 1) * 18 + dx + 1], grounds, x, z, lx, lz);
					int steep = 0;
					for (int[] n : NEIGHBOURS) steep = Math.max(steep, c.ground() - columns[(dz + 1 + n[1]) * 18 + dx + 1 + n[0]].ground());
					int top = stack(terrain, c, steep, x, z, column);
					int floor = c.underFluid() ? c.ground() : Math.max(c.ground(), Math.min(top, c.ground() + c.spire()));
					if (beard != null) {
						int shaped = shape(beard, terrain, c, x, z, column);
						if (shaped != NOT_SHAPED) {
							floor = shaped;
							top = highest(column);
						}
					}
					for (int y = PlanetTerrain.MIN_Y; y <= top; y++) {
						BlockState state = column[y - PlanetTerrain.MIN_Y];
						if (state == null || state.isAir()) continue;
						LevelChunkSection section = sections[chunk.getSectionIndex(y)];
						section.setBlockState(dx, y & 15, dz, state, false);
					}
					oceanFloor.update(dx, floor, dz, Blocks.STONE.defaultBlockState());
					surface.update(dx, top, dz, Blocks.STONE.defaultBlockState());
				}
			}
		} finally {
			for (LevelChunkSection section : sections) section.release();
		}
		return CompletableFuture.completedFuture(chunk);
	}

	private static final int[][] NEIGHBOURS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

	/**
	 * Fills {@code out} (by height from the floor) with the column's blocks. @return the highest block set
	 */
	static int stack(PlanetTerrain terrain, PlanetTerrain.Column c, int steep, int x, int z, BlockState[] out) {
		Arrays.fill(out, null);
		PlanetTerrain.Ground ground = c.zone().ground;
		boolean wet = c.underFluid();
		boolean cliff = steep >= CLIFF && !wet && ground != PlanetTerrain.Ground.SHORE;
		int g = c.ground();
		int fillerDepth = 3 + (int) (terrain.columnChance(x, z, 0xF1L) * 3);
		BlockState stone = Blocks.STONE.defaultBlockState(), deepslate = Blocks.DEEPSLATE.defaultBlockState();
		for (int y = PlanetTerrain.MIN_Y; y <= g; y++) {
			BlockState state;
			if (y == PlanetTerrain.MIN_Y || y < PlanetTerrain.MIN_Y + 5 && terrain.columnChance(x * 7 + y, z, 0xBEDL) < (PlanetTerrain.MIN_Y + 5 - y) / 5.0) {
				state = Blocks.BEDROCK.defaultBlockState();
			} else if (y < g - fillerDepth) {
				state = y < 0 || y < 8 && terrain.columnChance(x, z * 5 + y, 0xDEEL) < (8 - y) / 8.0 ? deepslate : stone;
			} else if (y < g) {
				state = cliff ? ground.cliff.defaultBlockState() : badlandsBand(terrain, ground, y, ground.filler);
			} else {
				state = topBlock(terrain, c, ground, wet, cliff, x, z, y);
			}
			out[y - PlanetTerrain.MIN_Y] = state;
		}
		int top = g;
		// Water or lava over it, up to the sea (or a crater's rim).
		if (wet) {
			BlockState fluid = c.fluid() == PlanetTerrain.Fluid.LAVA ? Blocks.LAVA.defaultBlockState() : Blocks.WATER.defaultBlockState();
			for (int y = g + 1; y <= c.fluidTop() && y <= PlanetTerrain.TOP_Y; y++) out[y - PlanetTerrain.MIN_Y] = fluid;
			top = Math.min(PlanetTerrain.TOP_Y, c.fluidTop());
		} else if (c.spire() > 0 && c.spireKind() != null) {
			// A crystal spire, its tip aglow.
			int tip = Math.min(PlanetTerrain.TOP_Y, g + c.spire());
			for (int y = g + 1; y <= tip; y++) {
				out[y - PlanetTerrain.MIN_Y] = y == tip && c.spire() > 6 ? Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState() : c.spireKind().body.defaultBlockState();
			}
			top = tip;
		} else if (g + 1 <= PlanetTerrain.TOP_Y) {
			BlockState decoration = decoration(terrain, c, ground, cliff, x, z);
			if (decoration != null) {
				out[g + 1 - PlanetTerrain.MIN_Y] = decoration;
				top = g + 1;
			}
		}
		return top;
	}

	// --- The land shaped round a structure (Part D) ---

	/**
	 * How fast the old land's ground falls away in density, per block above its top, weighed against the Beardifier's pull: about vanilla's
	 * own near the surface on gentle land, where its final density falls by 4 x 3/384 a block times the land's factor (about 5), times 0.64
	 * and halved by its squeeze, some 0.05 a block, the Beardifier added to it after (NoiseChunk). So a piece draws its land up and cuts it
	 * away as far as vanilla's does round a village's (some six blocks under one piece; Part D's technical review, round 1: at 0.1 the
	 * pull was half vanilla's).
	 */
	private static final double FALL = 0.05;
	/** How far above and below a column's ground the shaping is looked at (past the Beardifier's reach of 12 and any pull it gives). */
	private static final int SHAPED = 24;
	/** {@link #shape}'s answer where it changed nothing. */
	static final int NOT_SHAPED = Integer.MIN_VALUE;

	/**
	 * Vanilla's Beardifier for chunk {@code pos} (with the sects' paving a block higher and the land banked up under their buildings, as on
	 * the new planets' land: SectBeard), or null if no piece of a structure that shapes its land (any terrain adaptation) stands within its
	 * reach or a bank's: then the old land is made exactly as before.
	 */
	private static Beardifier beardFor(StructureManager structures, ChunkPos pos) {
		for (StructureStart start : structures.startsForStructure(pos, structure -> structure.terrainAdaptation() != TerrainAdjustment.NONE)) {
			for (StructurePiece piece : start.getPieces()) {
				if (piece.isCloseToChunk(pos, Math.max(Beardifier.BEARD_KERNEL_RADIUS, SectBeard.BANK_DEPTH))) {
					return SectBeard.raised(structures, pos, Beardifier.forStructuresInChunk(structures, pos), true);
				}
			}
		}
		return null;
	}

	/**
	 * How far from a sect's or a den's grounds a column of a spire touching them can stand: twice the widest spire's radius (7.5), so a
	 * chunk this near the grounds unmakes such a spire's columns too ({@link #groundsNear}).
	 */
	static final int SPIRE_REACH = 16;

	/**
	 * The grounds of the sects and dens within {@link #SPIRE_REACH} of chunk {@code pos} (their TERRACE pieces' boxes, the whole of their
	 * grounds: buildings, ways, gates and lawns), or null where none is. No crystal spire stands in them or touches them ({@link #inGrounds}).
	 * Asked of this chunk's and its eight neighbours' structures: a start is known only to the chunks within 12 of its pieces, and a spire
	 * touching the grounds reaches 15 out (round 3's technical review: in a chunk that knew none, the rest of such a spire stood, cut flat
	 * along the chunk line).
	 */
	static List<net.minecraft.world.level.levelgen.structure.BoundingBox> groundsNear(StructureManager structures, ChunkPos pos) {
		List<net.minecraft.world.level.levelgen.structure.BoundingBox> grounds = null;
		for (int cx = pos.x - 1; cx <= pos.x + 1; cx++) {
			for (int cz = pos.z - 1; cz <= pos.z + 1; cz++) {
				for (StructureStart start : structures.startsForStructure(new ChunkPos(cx, cz), structure -> structure instanceof SectStructure)) {
					for (StructurePiece piece : start.getPieces()) {
						if (!(piece instanceof SectPiece sect) || sect.kind() != SectPiece.Kind.TERRACE) continue;
						var box = piece.getBoundingBox();
						if (!reaches(box, pos) || grounds != null && grounds.contains(box)) continue;
						if (grounds == null) grounds = new java.util.ArrayList<>();
						grounds.add(box);
					}
				}
			}
		}
		return grounds;
	}

	/** Whether {@code grounds} lie within {@link #SPIRE_REACH} of chunk {@code pos}. */
	static boolean reaches(net.minecraft.world.level.levelgen.structure.BoundingBox grounds, ChunkPos pos) {
		return grounds.intersects(pos.getMinBlockX() - SPIRE_REACH, pos.getMinBlockZ() - SPIRE_REACH, pos.getMaxBlockX() + SPIRE_REACH,
				pos.getMaxBlockZ() + SPIRE_REACH);
	}

	/**
	 * Column {@code c} of {@code terrain} at (x, z) (its land's middle at lx, lz) as the old land makes it with {@code grounds} near:
	 * without its crystal spire where that spire's foot touches a sect's or a den's grounds, so no spire stands in them and none is cut at
	 * their edge (Part D's technical review, round 2: where a hall's lot or a way met a spire on ground the shaping left as it was, the spire
	 * stood on through the roof, or the way was paved up its cone).
	 */
	static PlanetTerrain.Column inGrounds(PlanetTerrain terrain, PlanetTerrain.Column c, List<net.minecraft.world.level.levelgen.structure.BoundingBox> grounds,
			int x, int z, int lx, int lz) {
		if (grounds == null || c.spire() <= 0) return c;
		double[] spire = terrain.spireAt(x - lx, z - lz);
		if (spire == null) return c;
		double sx = spire[0] + lx, sz = spire[1] + lz, r = spire[2];
		for (var box : grounds) {
			double nx = Math.max(box.minX(), Math.min(box.maxX() + 1, sx)), nz = Math.max(box.minZ(), Math.min(box.maxZ() + 1, sz));
			if ((sx - nx) * (sx - nx) + (sz - nz) * (sz - nz) < r * r) {
				return new PlanetTerrain.Column(c.ground(), c.fluidTop(), c.fluid(), c.zone(), c.temperature(), c.mountain(), 0, c.spireKind());
			}
		}
		return c;
	}

	/**
	 * Column {@code out} of the old land at (x, z) shaped by {@code beard}, as vanilla's land is round a structure's pieces: solid where its
	 * ground's own density, (ground + 0.5 - y) x {@link #FALL}, and the beard's sum above nothing; the ground drawn up is its zone's filler
	 * (stone deeper than the filler goes), its new top its zone's top, the ground cut away air (its sea where it stood under one). Looked at
	 * up to the top of whatever stood on the column (a crystal spire, up to 64 over its ground), so nothing of one is left hanging over the
	 * shaped land (Part D's technical review, round 1: cleared only 24 up, a spire's top hung in the air).
	 * @return the column's new solid top, or {@link #NOT_SHAPED} if the beard changed nothing
	 */
	static int shape(Beardifier beard, PlanetTerrain terrain, PlanetTerrain.Column c, int x, int z, BlockState[] out) {
		int g = c.ground();
		int lo = Math.max(PlanetTerrain.MIN_Y + 5, g - SHAPED), hi = Math.min(PlanetTerrain.TOP_Y, g + Math.max(SHAPED, c.spire() + 1));
		boolean[] solid = new boolean[hi - lo + 1];
		boolean changed = false;
		int top = NOT_SHAPED;
		for (int y = lo; y <= hi; y++) {
			double density = (g + 0.5 - y) * FALL + beard.compute(new DensityFunction.SinglePointContext(x, y, z));
			solid[y - lo] = density > 0;
			if (solid[y - lo]) top = y;
			if (solid[y - lo] != (y <= g)) changed = true;
		}
		if (!changed || top == NOT_SHAPED) return NOT_SHAPED;
		PlanetTerrain.Ground ground = c.zone().ground;
		boolean wet = c.underFluid() && top < c.fluidTop();
		BlockState fluid = c.fluid() == PlanetTerrain.Fluid.LAVA ? Blocks.LAVA.defaultBlockState() : Blocks.WATER.defaultBlockState();
		int fillerDepth = 3 + (int) (terrain.columnChance(x, z, 0xF1L) * 3);
		for (int y = lo; y <= hi; y++) {
			int i = y - PlanetTerrain.MIN_Y;
			boolean was = y <= g;
			if (solid[y - lo] && y == top) {
				out[i] = topBlock(terrain, c, ground, wet, false, x, z, y);
			} else if (solid[y - lo] && (!was || y >= top - fillerDepth)) {
				// Drawn up, or the ground's skin under a new top: the zone's filler, stone below it.
				out[i] = top - y <= fillerDepth ? badlandsBand(terrain, ground, y, ground.filler) : Blocks.STONE.defaultBlockState();
			} else if (!solid[y - lo] && (was || y > top)) {
				// Cut away (and whatever stood on the ground over it, a plant or a spire): its sea where it lay under one, else air.
				out[i] = c.underFluid() && y <= c.fluidTop() ? fluid : null;
			}
		}
		return top;
	}

	/** The highest block set in column {@code out} (its bedrock at the least). */
	private static int highest(BlockState[] out) {
		for (int i = out.length - 1; i >= 0; i--) {
			if (out[i] != null && !out[i].isAir()) return i + PlanetTerrain.MIN_Y;
		}
		return PlanetTerrain.MIN_Y;
	}

	/** The column's top block: its zone's ground, bare rock on a cliff, its floor under water; magma and patches in the wild lands. */
	private static BlockState topBlock(PlanetTerrain terrain, PlanetTerrain.Column c, PlanetTerrain.Ground ground, boolean wet, boolean cliff,
			int x, int z, int y) {
		if (wet) {
			if (c.fluid() == PlanetTerrain.Fluid.LAVA) return (terrain.columnChance(x, z, 0x3A6L) < 0.3 ? Blocks.MAGMA_BLOCK : Blocks.BASALT).defaultBlockState();
			boolean deep = y < PlanetTerrain.SEA_LEVEL - 18;
			if (c.zone().isWater() && deep && ground == PlanetTerrain.Ground.SEABED && c.temperature() < 0.75) return Blocks.GRAVEL.defaultBlockState();
			return ground.floor.defaultBlockState();
		}
		if (cliff) return ground.cliff.defaultBlockState();
		double chance = terrain.columnChance(x, z, 0x70FL);
		return switch (ground) {
			case BADLANDS -> y > PlanetTerrain.SEA_LEVEL + 12 ? badlandsBand(terrain, ground, y, Blocks.TERRACOTTA) : Blocks.RED_SAND.defaultBlockState();
			case BASALT -> (chance < 0.05 ? Blocks.MAGMA_BLOCK : chance < 0.35 ? Blocks.BLACKSTONE : Blocks.BASALT).defaultBlockState();
			case SCORIA -> (chance < 0.12 ? Blocks.MAGMA_BLOCK : Blocks.BLACKSTONE).defaultBlockState();
			case ASH -> (chance < 0.12 ? Blocks.COARSE_DIRT : chance < 0.3 ? Blocks.GRAVEL : Blocks.TUFF).defaultBlockState();
			case REGOLITH -> (chance < 0.2 ? Blocks.GRAVEL : chance < 0.35 ? Blocks.TUFF : Blocks.ANDESITE).defaultBlockState();
			case CRYSTAL -> (chance < 0.08 ? Blocks.AMETHYST_BLOCK : chance < 0.18 ? Blocks.SMOOTH_BASALT : Blocks.CALCITE).defaultBlockState();
			default -> ground.top.defaultBlockState();
		};
	}

	/** Badlands rock in coloured bands by height, as the Overworld's mesas (the bands' order is the planet's own). */
	private static BlockState badlandsBand(PlanetTerrain terrain, PlanetTerrain.Ground ground, int y, net.minecraft.world.level.block.Block otherwise) {
		if (ground != PlanetTerrain.Ground.BADLANDS) return otherwise.defaultBlockState();
		double band = terrain.columnChance(y, 0, 0xBA4DL);
		return (band < 0.18 ? Blocks.ORANGE_TERRACOTTA : band < 0.3 ? Blocks.YELLOW_TERRACOTTA : band < 0.4 ? Blocks.RED_TERRACOTTA
				: band < 0.48 ? Blocks.WHITE_TERRACOTTA : band < 0.55 ? Blocks.BROWN_TERRACOTTA : band < 0.6 ? Blocks.LIGHT_GRAY_TERRACOTTA
				: Blocks.TERRACOTTA).defaultBlockState();
	}

	/** Something small standing on the ground in the lands the biomes leave bare, or null. */
	private static BlockState decoration(PlanetTerrain terrain, PlanetTerrain.Column c, PlanetTerrain.Ground ground, boolean cliff, int x, int z) {
		if (cliff) return null;
		double chance = terrain.columnChance(x, z, 0xDEC0L);
		return switch (ground) {
			case CRYSTAL -> chance < 0.03 ? Blocks.AMETHYST_CLUSTER.defaultBlockState().setValue(AmethystClusterBlock.FACING, net.minecraft.core.Direction.UP)
					: chance < 0.05 ? Blocks.LARGE_AMETHYST_BUD.defaultBlockState().setValue(AmethystClusterBlock.FACING, net.minecraft.core.Direction.UP) : null;
			// Dead bushes take root only in the coarse dirt of the ash plains.
			case ASH -> chance < 0.04 && terrain.columnChance(x, z, 0x70FL) < 0.12 ? Blocks.DEAD_BUSH.defaultBlockState() : null;
			default -> null;
		};
	}

	@Override
	public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor heights, RandomState randomState) {
		AstralPlanets.Planet planet = planetOf(x, z);
		if (planet == null) return heights.getMinBuildHeight();
		if (PlanetNoise.isNew(planet)) return PlanetNoise.generator().getBaseHeight(x, z, type, heights, PlanetNoise.state(planet));
		PlanetTerrain.Column c = PlanetTerrain.of(planet).column(x - planet.landX(), z - planet.landZ(), false);
		int solid = c.ground() + Math.max(0, c.spire());
		boolean fluidCounts = type.isOpaque().test(Blocks.WATER.defaultBlockState());
		return (fluidCounts ? Math.max(solid, c.fluidTop()) : solid) + 1;
	}

	@Override
	public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor heights, RandomState randomState) {
		BlockState[] states = new BlockState[PlanetTerrain.HEIGHT];
		AstralPlanets.Planet planet = planetOf(x, z);
		if (PlanetNoise.isNew(planet)) return PlanetNoise.generator().getBaseColumn(x, z, heights, PlanetNoise.state(planet));
		if (planet != null) {
			PlanetTerrain terrain = PlanetTerrain.of(planet);
			stack(terrain, terrain.column(x - planet.landX(), z - planet.landZ(), false), 0, x, z, states);
		}
		for (int i = 0; i < states.length; i++) if (states[i] == null) states[i] = Blocks.AIR.defaultBlockState();
		return new NoiseColumn(PlanetTerrain.MIN_Y, states);
	}

	@Override
	public void addDebugScreenInfo(List<String> info, RandomState randomState, BlockPos pos) {
		AstralPlanets.Planet planet = planetOf(pos.getX(), pos.getZ());
		if (planet == null) return;
		if (PlanetNoise.isNew(planet)) {
			info.add("Planet: " + planet.name() + " (" + planet.kind().getId() + ", qi x" + planet.qi() + "), its land made by vanilla's generator");
			PlanetNoise.generator().addDebugScreenInfo(info, PlanetNoise.state(planet), pos);
			return;
		}
		PlanetTerrain.Column c = PlanetTerrain.of(planet).column(pos.getX() - planet.landX(), pos.getZ() - planet.landZ(), false);
		info.add("Planet: " + planet.name() + " (" + planet.kind().getId() + ", qi x" + planet.qi() + ") zone " + c.zone().name().toLowerCase()
				+ String.format(" warmth %.2f", c.temperature()));
	}

	/** The beasts of the land's biomes, as the Overworld's chunks are first stocked with them. */
	@Override
	public void spawnOriginalMobs(WorldGenRegion region) {
		ChunkPos pos = region.getCenter();
		if (planetOf(pos.getMinBlockX(), pos.getMinBlockZ()) == null) return;
		Holder<Biome> biome = region.getBiome(pos.getWorldPosition().atY(region.getMaxBuildHeight() - 1));
		WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(RandomSupport.generateUniqueSeed()));
		random.setDecorationSeed(region.getSeed(), pos.getMinBlockX(), pos.getMinBlockZ());
		NaturalSpawner.spawnMobsForChunkGeneration(region, biome, pos, random);
	}

	@Override
	public void buildSurface(WorldGenRegion region, StructureManager structures, RandomState randomState, ChunkAccess chunk) {
		AstralPlanets.Planet planet = planetOf(chunk);
		if (PlanetNoise.isNew(planet)) PlanetNoise.generator().buildSurface(region, structures, PlanetNoise.state(planet), chunk);
	}

	@Override
	public void applyCarvers(WorldGenRegion region, long seed, RandomState randomState, BiomeManager biomes, StructureManager structures,
			ChunkAccess chunk, GenerationStep.Carving step) {
		AstralPlanets.Planet planet = planetOf(chunk);
		if (PlanetNoise.isNew(planet)) PlanetNoise.generator().applyCarvers(region, seed, PlanetNoise.state(planet), biomes, structures, chunk, step);
	}

	@Override
	public int getGenDepth() {
		return PlanetTerrain.HEIGHT;
	}

	@Override
	public int getSeaLevel() {
		return PlanetTerrain.SEA_LEVEL;
	}

	@Override
	public int getMinY() {
		return PlanetTerrain.MIN_Y;
	}
}
