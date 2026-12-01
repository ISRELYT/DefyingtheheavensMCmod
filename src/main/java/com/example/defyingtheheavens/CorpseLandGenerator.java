package com.example.defyingtheheavens;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.StructureSet;

import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Stream;

/**
 * The corpse realms' lands (ModDimensions#CORPSE_REALMS, the Astral brief's Part F, §7.5 and §7.6): a corpse's chunks go to vanilla's
 * generator with the corpse's own fields and noise (CorpseNoise), then the body is laid into them:
 * <ul>
 *   <li>past the land's edge, nothing: the void, the shield's wall a few blocks out (CorpseRealms); within {@link CorpseLand#SOLID_EDGE} of
 *   it the cliffs are rock to the bottom (no cave, no water runs out of them), so the bone shows through their strata;</li>
 *   <li>under the ordinary stone the body ({@link #stratum}): bands of bone and calcite with a darker one, deeper the decayed core (soul soil
 *   and packed mud) stood through with bone marrow's columns; dark red qi veins running like blood vessels through the rock (nether wart's
 *   flesh, in threads, so a cave wall or a cliff shows them);</li>
 *   <li>the rot barrens' ground ash-grey (gravel, tuff, coarse dirt; their bone outcrops and dead trees the biome's own);</li>
 *   <li>each essence hollow a bowl some 16 blocks deep, glowing veins running down into it (shroomlight in nether wart), and under its
 *   floor its sealed essence vault: a small room of old bone and stone, its chest's prize spirit stones, old herbs and a manual
 *   (loot table chests/essence_vault);</li>
 *   <li>the gate: a ring of old bone and cold light high over one end of the land, under the lid (CorpseLand#gate).</li>
 * </ul>
 * No structure starts here yet (the corpse realms' people come later in Part F).
 */
public class CorpseLandGenerator extends ChunkGenerator {
	public static final Codec<CorpseLandGenerator> CODEC = RecordCodecBuilder.create(instance -> instance
			.group(BiomeSource.CODEC.fieldOf("biome_source").forGetter(generator -> generator.biomeSource))
			.apply(instance, instance.stable(CorpseLandGenerator::new)));
	/** The essence vaults' chests. */
	public static final ResourceLocation VAULT_LOOT = DefyingTheHeavens.id("chests/essence_vault");

	public CorpseLandGenerator(BiomeSource biomeSource) {
		super(biomeSource);
	}

	@Override
	protected Codec<? extends ChunkGenerator> codec() {
		return CODEC;
	}

	/**
	 * The planets' structures (PlanetLife#onPlanets, the Astral brief's Part D): villages, temples and ruins, the planets' own sects and dens.
	 * Each starts only where CorpseLand#mayStand lets it (StructurePlanetMixin): on a corpse with a sun, well in from its edge (the brief §7.7:
	 * Part D puts them on the corpse realms that have a sun, at the Overworld's strength).
	 */
	@Override
	public ChunkGeneratorStructureState createState(HolderLookup<StructureSet> lookup, RandomState randomState, long seed) {
		Stream<Holder<StructureSet>> sets = lookup.listElements().filter(PlanetLife::onPlanets).map(set -> set);
		return ChunkGeneratorStructureState.createForFlat(randomState, seed, biomeSource, sets);
	}

	/** The sea's structures a corpse's shallow seas never hold (its seas no deeper than a lake: CorpseLand). */
	private static final java.util.Set<net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.structure.Structure>> NEVER = java.util.Set.of(
			net.minecraft.world.level.levelgen.structure.BuiltinStructures.OCEAN_MONUMENT, net.minecraft.world.level.levelgen.structure.BuiltinStructures.OCEAN_RUIN_COLD,
			net.minecraft.world.level.levelgen.structure.BuiltinStructures.OCEAN_RUIN_WARM, net.minecraft.world.level.levelgen.structure.BuiltinStructures.SHIPWRECK,
			net.minecraft.world.level.levelgen.structure.BuiltinStructures.SHIPWRECK_BEACHED, net.minecraft.world.level.levelgen.structure.BuiltinStructures.BURIED_TREASURE);
	/** A search looks no farther than this (its placement's regions: some 6,500 blocks for a village's). */
	private static final int SEARCH_REACH = 12;

	/**
	 * /locate, an explorer's map, a treasure map, a dolphin: only from a corpse with a sun's land (none at all from the void or one adrift,
	 * where nothing stands), only for what its land could hold (no sea's structure), no farther than {@link #SEARCH_REACH} regions. Vanilla's
	 * search reads each site from the disk before it asks whether the structure may start there: over its whole radius of void that took
	 * minutes on the planets (Part D's measure, 114 s; round 1's technical review of Part F).
	 */
	@Override
	public com.mojang.datafixers.util.Pair<BlockPos, Holder<net.minecraft.world.level.levelgen.structure.Structure>> findNearestMapStructure(
			net.minecraft.server.level.ServerLevel level, net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> structures,
			BlockPos pos, int radius, boolean skipKnown) {
		AstralPlanets.Corpse c = CorpseLand.at(pos.getX(), pos.getZ());
		if (c == null || c.adrift() || !CorpseLand.hasLand(c.index())) return null;
		List<Holder<net.minecraft.world.level.levelgen.structure.Structure>> held = new java.util.ArrayList<>();
		for (Holder<net.minecraft.world.level.levelgen.structure.Structure> structure : structures) {
			if (structure.unwrapKey().map(key -> !NEVER.contains(key)).orElse(true)) held.add(structure);
		}
		if (held.isEmpty()) return null;
		return super.findNearestMapStructure(level, held.size() == structures.size() ? structures : net.minecraft.core.HolderSet.direct(held), pos,
				Math.min(radius, SEARCH_REACH), skipKnown);
	}

	/**
	 * The corpse whose land {@code pos} holds any of, or a bay's floor of bone (CorpseLand#bayFloor), or null where it's all void: its body's
	 * depth before the bays (CorpseLand#rawDepth, never less than the bitten depth, and changing a block a block at most) looked at on a grid
	 * three by three over the chunk, so a column within 5.3 of a look outside by 6 is outside. Round 3's technical review of Part F: by the
	 * bitten depth (it falls by up to 40 within a block at the body's edge) a chunk wholly in a bay's outer part was left void, its floor
	 * never laid, a square hole in it seen from the cliffs.
	 */
	static AstralPlanets.Corpse landOf(ChunkPos pos) {
		int x0 = pos.getMinBlockX(), z0 = pos.getMinBlockZ();
		AstralPlanets.Corpse c = CorpseLand.at(x0 + 8, z0 + 8);
		if (c == null || !CorpseLand.hasLand(c.index())) return null;
		for (int i = 0; i <= 2; i++) {
			for (int k = 0; k <= 2; k++) {
				if (CorpseLand.rawDepth(c, x0 + i * 7.5, z0 + k * 7.5) > -6) return c;
			}
		}
		return null;
	}

	@Override
	public CompletableFuture<ChunkAccess> createBiomes(Executor executor, RandomState randomState, Blender blender, StructureManager structures, ChunkAccess chunk) {
		AstralPlanets.Corpse c = landOf(chunk.getPos());
		if (c != null) return CorpseNoise.generator().createBiomes(executor, CorpseNoise.state(c), blender, structures, chunk);
		return super.createBiomes(executor, randomState, blender, structures, chunk);
	}

	@Override
	public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState randomState, StructureManager structures, ChunkAccess chunk) {
		AstralPlanets.Corpse c = landOf(chunk.getPos());
		if (c == null) return CompletableFuture.completedFuture(chunk); // the void
		return CorpseNoise.generator().fillFromNoise(executor, blender, CorpseNoise.state(c), structures, chunk).thenApply(filled -> {
			cutAtTheEdge(c, filled);
			return filled;
		});
	}

	@Override
	public void buildSurface(WorldGenRegion region, StructureManager structures, RandomState randomState, ChunkAccess chunk) {
		AstralPlanets.Corpse c = landOf(chunk.getPos());
		if (c == null) return;
		CorpseNoise.generator().buildSurface(region, structures, CorpseNoise.state(c), chunk);
		ashAndHollows(c, chunk);
	}

	@Override
	public void applyCarvers(WorldGenRegion region, long seed, RandomState randomState, BiomeManager biomes, StructureManager structures, ChunkAccess chunk,
			GenerationStep.Carving step) {
		AstralPlanets.Corpse c = landOf(chunk.getPos());
		if (c != null) CorpseNoise.generator().applyCarvers(region, seed, CorpseNoise.state(c), biomes, structures, chunk, step);
	}

	@Override
	public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structures) {
		AstralPlanets.Corpse c = landOf(chunk.getPos());
		if (c == null) return;
		CorpseNoise.generator().applyBiomeDecoration(level, chunk, structures);
		theBody(c, chunk);
		vaults(c, level, chunk);
		gateRing(c, chunk);
		clearTheVoid(c, level, chunk.getPos());
	}

	/**
	 * After a chunk's features, the void past the land's edge cleared again in every chunk they could reach (the chunk and its eight
	 * neighbours): a tree's leaves out over it, the vines vanilla hangs on any face of rock (the cliffs' from outside), a spring's water. The
	 * edge was cut before the features (cutAtTheEdge); round 1's captures showed the cliffs hung with them.
	 */
	private static void clearTheVoid(AstralPlanets.Corpse c, WorldGenLevel level, ChunkPos center) {
		// None of the nine has a column past the edge (a bay's reach in at most EDGE_BITE less its fade: some 26 of the body's depth) when its
		// middle's body's depth (CorpseLand#rawDepth, a block's change a block) is more than that and 34 (the middle to the farthest corner).
		if (CorpseLand.rawDepth(c, center.getMiddleBlockX(), center.getMiddleBlockZ()) > 64) return;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		BlockState air = Blocks.AIR.defaultBlockState();
		for (int cz = center.z - 1; cz <= center.z + 1; cz++) {
			for (int cx = center.x - 1; cx <= center.x + 1; cx++) {
				ChunkPos at = new ChunkPos(cx, cz);
				// A chunk's columns lie within 12 of its middle; another corpse's square is void this near (its land some thousands in).
				if (CorpseLand.at(at.getMiddleBlockX(), at.getMiddleBlockZ()) != c
						|| CorpseLand.rawDepth(c, at.getMiddleBlockX(), at.getMiddleBlockZ()) > 40) continue;
				ChunkAccess chunk = level.getChunk(cx, cz);
				LevelChunkSection[] sections = chunk.getSections();
				for (int dz = 0; dz < 16; dz++) {
					for (int dx = 0; dx < 16; dx++) {
						int x = at.getMinBlockX() + dx, z = at.getMinBlockZ() + dz;
						if (CorpseLand.depth(c, x, z) >= 0) continue;
						// A bay's floor of bone kept (cutAtTheEdge).
						int floorTop = chunk.getMinBuildHeight() + CorpseLand.bayFloor(CorpseLand.rawDepth(c, x, z));
						for (int i = sections.length - 1; i >= 0; i--) {
							LevelChunkSection section = sections[i];
							if (section.hasOnlyAir()) continue;
							int y0 = net.minecraft.core.SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
							for (int y = 15; y >= 0; y--) {
								if (y0 + y < floorTop) continue;
								BlockState s = section.getBlockState(dx, y, dz);
								if (s.isAir()) continue;
								pos.set(x, y0 + y, z);
								if (s.hasBlockEntity()) chunk.removeBlockEntity(pos);
								chunk.setBlockState(pos, air, false);
							}
						}
					}
				}
			}
		}
	}

	@Override
	public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor heights, RandomState randomState) {
		AstralPlanets.Corpse c = CorpseLand.at(x, z);
		if (c == null || !CorpseLand.hasLand(c.index()) || CorpseLand.depth(c, x, z) < 0) return heights.getMinBuildHeight();
		return CorpseNoise.generator().getBaseHeight(x, z, type, heights, CorpseNoise.state(c));
	}

	@Override
	public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor heights, RandomState randomState) {
		AstralPlanets.Corpse c = CorpseLand.at(x, z);
		if (c == null || !CorpseLand.hasLand(c.index()) || CorpseLand.depth(c, x, z) < 0) {
			BlockState[] air = new BlockState[heights.getHeight()];
			java.util.Arrays.fill(air, Blocks.AIR.defaultBlockState());
			return new NoiseColumn(heights.getMinBuildHeight(), air);
		}
		return CorpseNoise.generator().getBaseColumn(x, z, heights, CorpseNoise.state(c));
	}

	@Override
	public void addDebugScreenInfo(List<String> info, RandomState randomState, BlockPos pos) {
		AstralPlanets.Corpse c = CorpseLand.at(pos.getX(), pos.getZ());
		if (c == null) return;
		info.add(String.format(java.util.Locale.ROOT, "Corpse realm: %s (%s, %s), %.0f blocks in from the edge", c.name(), c.kind().getId(), c.law(),
				CorpseLand.depth(c, pos.getX(), pos.getZ())));
	}

	/** The beasts of the land's biomes, as the Overworld's chunks are first stocked with them. */
	@Override
	public void spawnOriginalMobs(WorldGenRegion region) {
		ChunkPos pos = region.getCenter();
		if (landOf(pos) == null) return;
		Holder<Biome> biome = region.getBiome(pos.getWorldPosition().atY(region.getMaxBuildHeight() - 1));
		WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(RandomSupport.generateUniqueSeed()));
		random.setDecorationSeed(region.getSeed(), pos.getMinBlockX(), pos.getMinBlockZ());
		NaturalSpawner.spawnMobsForChunkGeneration(region, biome, pos, random);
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

	// --- The edge ---

	/**
	 * Past the land's edge, nothing, but in a bay bitten into the cliffs (CorpseLand#bite) a floor of bare bone (the body's top, its land
	 * bitten away: CorpseLand#bayFloor); within {@link CorpseLand#SOLID_EDGE} of the edge, rock to the bottom under its ground (no cave, no
	 * water).
	 */
	private static void cutAtTheEdge(AstralPlanets.Corpse c, ChunkAccess chunk) {
		int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
		double[] depth = new double[256], raw = new double[256];
		boolean edge = false;
		for (int dz = 0; dz < 16; dz++) {
			for (int dx = 0; dx < 16; dx++) {
				raw[dz * 16 + dx] = CorpseLand.rawDepth(c, x0 + dx, z0 + dz);
				depth[dz * 16 + dx] = CorpseLand.depth(c, x0 + dx, z0 + dz);
				if (depth[dz * 16 + dx] < CorpseLand.SOLID_EDGE) edge = true;
			}
		}
		if (!edge) return;
		int min = chunk.getMinBuildHeight(), max = chunk.getMaxBuildHeight();
		BlockState air = Blocks.AIR.defaultBlockState(), bone = Blocks.BONE_BLOCK.defaultBlockState();
		LevelChunkSection[] sections = chunk.getSections();
		for (LevelChunkSection section : sections) section.acquire();
		try {
			for (int dz = 0; dz < 16; dz++) {
				for (int dx = 0; dx < 16; dx++) {
					double d = depth[dz * 16 + dx];
					if (d >= CorpseLand.SOLID_EDGE) continue;
					if (d < 0) {
						int floorTop = min + CorpseLand.bayFloor(raw[dz * 16 + dx]);
						for (int y = min; y < max; y++) {
							LevelChunkSection section = sections[chunk.getSectionIndex(y)];
							BlockState want = y < floorTop ? bone : air;
							if (section.getBlockState(dx, y & 15, dz) != want) section.setBlockState(dx, y & 15, dz, want, false);
						}
						continue;
					}
					// The ground's top: the highest solid block.
					int top = min;
					for (int y = max - 1; y > min; y--) {
						BlockState s = sections[chunk.getSectionIndex(y)].getBlockState(dx, y & 15, dz);
						if (!s.isAir() && s.getFluidState().isEmpty()) {
							top = y;
							break;
						}
					}
					// Rock to the bottom under it; and any water over it here a rim of stone (a swamp's water poured down the cliffs: f5).
					for (int y = min + 1; y < max; y++) {
						LevelChunkSection section = sections[chunk.getSectionIndex(y)];
						BlockState s = section.getBlockState(dx, y & 15, dz);
						boolean wet = !s.getFluidState().isEmpty();
						if (y < top && (s.isAir() || wet) || y > top && wet) {
							section.setBlockState(dx, y & 15, dz, y < 0 ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.STONE.defaultBlockState(), false);
						}
					}
				}
			}
		} finally {
			for (LevelChunkSection section : sections) section.release();
		}
		Heightmap.primeHeightmaps(chunk, EnumSet.of(Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG));
	}

	// --- The rot's ash and the hollows' bowls (after the surface, before the carvers and the features) ---

	private static void ashAndHollows(AstralPlanets.Corpse c, ChunkAccess chunk) {
		int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
		CorpseLand.Hollow near = null;
		for (CorpseLand.Hollow h : CorpseLand.hollows(c)) {
			// (Its rim wanders out to 1.22 of its radius: #hollowReach.)
			if (Math.abs(h.x() - (x0 + 8)) < h.radius() * 1.22 + 12 && Math.abs(h.z() - (z0 + 8)) < h.radius() * 1.22 + 12) near = h;
		}
		int floor = near == null ? 0 : CorpseNoise.floor(c, near);
		// Each hollow its own (round 2's visual review: the same machined bowl in every realm): its veins' count and twist, its depth.
		long hs = near == null ? 0 : c.seed() ^ near.x() * 0x9E3779B97F4A7C15L ^ near.z() * 0xC2B2AE3D27D4EB4FL;
		int spokes = near == null ? 0 : 4 + (int) (CorpseNoise.hash(hs, 1, 2, 3) * 5);
		double deep = near == null ? 0 : 12 + CorpseNoise.hash(hs, 4, 5, 6) * 10, twist = near == null ? 0 : (CorpseNoise.hash(hs, 7, 8, 9) - 0.5) * 2.2;
		boolean changed = false;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int dz = 0; dz < 16; dz++) {
			for (int dx = 0; dx < 16; dx++) {
				int x = x0 + dx, z = z0 + dz;
				if (CorpseLand.depth(c, x, z) < 0) continue;
				int top = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, dx, dz);
				// A hollow's bowl: its ground lowered to the bowl, the walls its cut lays bare running with glowing veins.
				if (near != null) {
					double ddx = x - near.x(), ddz = z - near.z(), angle = Math.atan2(ddz, ddx);
					// Its rim wandering in and out round it (no compass's circle), its terraces broken, its rim eased into the land about it
					// rather than cut into it or walled above it.
					double rim = near.radius() * (1 + 0.16 * (CorpseNoise.noise2(hs ^ 0xA1L, Math.cos(angle) * 1.6 + 7, Math.sin(angle) * 1.6 + 7) - 0.5) * 2
							+ 0.06 * (CorpseNoise.noise2(hs ^ 0xA2L, Math.cos(angle) * 5 + 3, Math.sin(angle) * 5 + 3) - 0.5) * 2);
					double r = Math.sqrt(ddx * ddx + ddz * ddz) / rim;
					if (r < 1) {
						double shaped = floor + deep * r * r + 3 * (CorpseNoise.noise2(hs ^ 0xA3L, x / 9.0, z / 9.0) - 0.5);
						double blend = Mth.clamp((r - 0.72) / 0.28, 0, 1);
						blend = blend * blend * (3 - 2 * blend);
						int bowl = (int) Math.round(Mth.lerp(blend, shaped, top));
						if (top > bowl) {
							for (int y = bowl + 1; y <= top; y++) chunk.setBlockState(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), false);
						} else if (top < bowl) {
							// On low ground (a swamp, a lakeside: its floor kept over the sea's level) the bowl is built up to its floor instead,
							// its water put out (round 1's captures: a hand's hollow in a swamp was a plain pool, no bowl, no veins).
							for (int y = top + 1; y < bowl; y++) chunk.setBlockState(pos.set(x, y, z), Blocks.DIRT.defaultBlockState(), false);
						}
						for (int y = bowl + 1; y <= bowl + 6; y++) {
							if (!chunk.getBlockState(pos.set(x, y, z)).getFluidState().isEmpty()) chunk.setBlockState(pos, Blocks.AIR.defaultBlockState(), false);
						}
						// Its veins winding out from its middle (each a twist and a wander of its own), thin, mostly old dark flesh and mud, a
						// little of the red and a rare glint (round 2's review: eight straight red spokes, the loudest colour in the set); its middle
						// where the essence pools a dark cold teal, its edge ragged.
						double wind = twist * r + 0.35 * (CorpseNoise.noise2(hs ^ 0xA4L, r * 3, angle) - 0.5);
						double spoke = Math.abs(Mth.positiveModulo((angle + wind) * spokes / (Math.PI * 2) + CorpseNoise.hash(hs, 10, 11, 12), 1.0) - 0.5);
						boolean vein = r > 0.28 && r < 0.97 && spoke > 0.478;
						double pick = CorpseNoise.hash(c.seed(), x, bowl, z);
						BlockState ground = vein ? (pick < 0.06 ? Blocks.SHROOMLIGHT.defaultBlockState() : pick < 0.45 ? Blocks.NETHER_WART_BLOCK.defaultBlockState()
								: pick < 0.75 ? Blocks.PACKED_MUD.defaultBlockState() : Blocks.MUD.defaultBlockState())
								: r < 0.3 + 0.08 * CorpseNoise.noise2(hs ^ 0xA5L, x / 5.0, z / 5.0) ? Blocks.SCULK.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState();
						chunk.setBlockState(pos.set(x, bowl, z), ground, false);
						chunk.setBlockState(pos.set(x, bowl - 1, z), vein ? Blocks.PACKED_MUD.defaultBlockState() : Blocks.DIRT.defaultBlockState(), false);
						changed = true;
						continue;
					}
				}
				// The rot barrens' ground: ash-grey where the grass and the soil were.
				if (CorpseLand.rot(c, x, z) > CorpseLand.ROT_FROM) {
					for (int y = top; y > top - 4; y--) {
						BlockState s = chunk.getBlockState(pos.set(x, y, z));
						if (!(s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(Blocks.SNOW_BLOCK) || s.is(Blocks.GRAVEL))) break;
						double h = CorpseNoise.hash(c.seed() ^ 0xA5L, x, y, z);
						BlockState ash = y == top ? (h < 0.4 ? Blocks.GRAVEL.defaultBlockState() : h < 0.65 ? Blocks.TUFF.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState())
								: h < 0.5 ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.TUFF.defaultBlockState();
						chunk.setBlockState(pos, ash, false);
					}
					BlockState over = chunk.getBlockState(pos.set(x, top + 1, z));
					if (over.is(Blocks.SNOW) || over.is(BlockTags.REPLACEABLE_BY_TREES)) chunk.setBlockState(pos, Blocks.AIR.defaultBlockState(), false);
				}
			}
		}
		if (changed) Heightmap.primeHeightmaps(chunk, EnumSet.of(Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG));
	}

	// --- The body under the land (after the features: the ores stay where vanilla laid them, the body round them) ---

	/** Where a column's bone begins under the ordinary rock (y; it wavers over the land), its core, and how far its bands are shifted. */
	static int[] strata(AstralPlanets.Corpse c, int x, int z) {
		// The bone from some 22 up (round 2's takes: from 4 up the cliffs showed it only far down, under 60 blocks of plain stone).
		return new int[] {(int) Math.round(22 + 6 * (CorpseNoise.noise2(c.seed() ^ 0xB07L, x / 90.0, z / 90.0) - 0.5)),
				-36 + (int) Math.round(6 * (CorpseNoise.noise2(c.seed() ^ 0xC07L, x / 70.0, z / 70.0) - 0.5)),
				(int) Math.round(3 * CorpseNoise.noise2(c.seed() ^ 0xBA1L, x / 40.0, z / 40.0))};
	}

	/** What the body is at (x, y, z) of a column of {@code strata} ({@link #strata}): null over its bone (the ordinary rock stays). */
	static BlockState stratum(AstralPlanets.Corpse c, int[] strata, int x, int y, int z) {
		if (y >= strata[0]) return null;
		if (y >= strata[1]) {
			// Bands of bone, calcite and a darker one (old marrow's stain), wavering a little.
			int band = Math.floorMod(y + strata[2], 8);
			return band <= 2 || band == 5 || band == 6 ? Blocks.BONE_BLOCK.defaultBlockState() : band <= 4 ? Blocks.CALCITE.defaultBlockState()
					: Blocks.DRIPSTONE_BLOCK.defaultBlockState();
		}
		// The decayed core, its marrow's columns standing through it.
		if (Math.floorMod(x, 13) < 2 && Math.floorMod(z, 13) < 2) return Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
		return CorpseNoise.hash(c.seed() ^ 0xC0EL, x, y, z) < 0.62 ? Blocks.SOUL_SOIL.defaultBlockState() : Blocks.PACKED_MUD.defaultBlockState();
	}

	/** A qi vein's thread at (x, y, z): where two slow patterns both cross their middles (dark red flesh through the rock). */
	static boolean vein(AstralPlanets.Corpse c, int x, int y, int z) {
		double a = CorpseNoise.noise3(c.seed() ^ 0x7E1L, x / 22.0, y / 14.0, z / 22.0) - 0.5;
		if (Math.abs(a) > 0.04) return false;
		double b = CorpseNoise.noise3(c.seed() ^ 0x7E2L, x / 22.0, y / 14.0, z / 22.0) - 0.5;
		return Math.abs(b) < 0.04;
	}

	private static void theBody(AstralPlanets.Corpse c, ChunkAccess chunk) {
		int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ(), min = chunk.getMinBuildHeight();
		LevelChunkSection[] sections = chunk.getSections();
		BlockState wart = Blocks.NETHER_WART_BLOCK.defaultBlockState();
		for (LevelChunkSection section : sections) section.acquire();
		try {
			for (int dz = 0; dz < 16; dz++) {
				for (int dx = 0; dx < 16; dx++) {
					int x = x0 + dx, z = z0 + dz;
					double depth = CorpseLand.depth(c, x, z);
					if (depth < 0) continue;
					int top = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, dx, dz);
					// By the edge, no water at all: vanilla's springs (laid after the edge was cut) ran down the cliffs (f6). Nor a cave: the
					// carvers (after the edge was made solid) opened some in the cliffs, and water just in ran out through them (round 1's
					// technical review).
					if (depth < CorpseLand.SOLID_EDGE) {
						// Its ground: under any tree's crown and trunk (the heightmap's top counts them).
						int ground = top;
						while (ground > min + 1) {
							BlockState s = sections[chunk.getSectionIndex(ground)].getBlockState(dx, ground & 15, dz);
							if (!(s.isAir() || s.is(BlockTags.LEAVES) || s.is(BlockTags.LOGS) || s.is(BlockTags.REPLACEABLE_BY_TREES) || s.is(Blocks.VINE)
									|| s.is(Blocks.SNOW) || !s.getFluidState().isEmpty())) break;
							ground--;
						}
						// Water over its ground (a swamp's, a lake's at the lip) filled with soil, grassed on top, so the land runs on to the
						// edge (round 2's takes: turned to stone it lay in grey squares along the lip); any under it, and the caves, stone.
						int filled = Integer.MIN_VALUE;
						for (int y = min + 1; y < chunk.getMaxBuildHeight(); y++) {
							LevelChunkSection section = sections[chunk.getSectionIndex(y)];
							BlockState s = section.getBlockState(dx, y & 15, dz);
							if (!s.getFluidState().isEmpty() && y > ground) {
								section.setBlockState(dx, y & 15, dz, Blocks.DIRT.defaultBlockState(), false);
								filled = y;
							} else if (!s.getFluidState().isEmpty() || y < ground && s.isAir()) {
								section.setBlockState(dx, y & 15, dz, y < 0 ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.STONE.defaultBlockState(), false);
							}
						}
						if (filled > ground && filled + 1 < chunk.getMaxBuildHeight()) {
							LevelChunkSection over = sections[chunk.getSectionIndex(filled + 1)];
							if (over.getBlockState(dx, (filled + 1) & 15, dz).is(Blocks.LILY_PAD)) over.setBlockState(dx, (filled + 1) & 15, dz, Blocks.AIR.defaultBlockState(), false);
							if (over.getBlockState(dx, (filled + 1) & 15, dz).isAir()) {
								sections[chunk.getSectionIndex(filled)].setBlockState(dx, filled & 15, dz, Blocks.GRASS_BLOCK.defaultBlockState(), false);
							}
						}
					}
					int[] strata = strata(c, x, z);
					for (int y = min + 5; y < top - 5; y++) {
						LevelChunkSection section = sections[chunk.getSectionIndex(y)];
						BlockState s = section.getBlockState(dx, y & 15, dz);
						if (!s.is(BlockTags.BASE_STONE_OVERWORLD)) continue;
						BlockState body = vein(c, x, y, z) ? wart : stratum(c, strata, x, y, z);
						if (body != null) section.setBlockState(dx, y & 15, dz, body, false);
					}
				}
			}
		} finally {
			for (LevelChunkSection section : sections) section.release();
		}
	}

	/** Each essence hollow's sealed vault under its floor: a room of old bone and stone, its chest in the middle. */
	private static void vaults(AstralPlanets.Corpse c, WorldGenLevel level, ChunkAccess chunk) {
		int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
		for (CorpseLand.Hollow h : CorpseLand.hollows(c)) {
			if (h.x() + 5 < x0 || h.x() - 5 > x0 + 15 || h.z() + 5 < z0 || h.z() - 5 > z0 + 15) continue;
			int floor = CorpseNoise.floor(c, h);
			int bottom = floor - 10, ceiling = floor - 4;
			BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
			for (int dx = -5; dx <= 5; dx++) {
				for (int dz = -5; dz <= 5; dz++) {
					int x = h.x() + dx, z = h.z() + dz;
					if (x < x0 || x > x0 + 15 || z < z0 || z > z0 + 15) continue;
					for (int y = bottom; y <= ceiling; y++) {
						boolean wall = Math.abs(dx) == 5 || Math.abs(dz) == 5 || y == bottom || y == ceiling;
						BlockState s;
						if (!wall) s = Blocks.AIR.defaultBlockState();
						else if (y == bottom) s = (dx + dz & 1) == 0 ? Blocks.POLISHED_DEEPSLATE.defaultBlockState() : Blocks.BONE_BLOCK.defaultBlockState();
						else if (y == ceiling && dx == 0 && dz == 0) s = Blocks.SHROOMLIGHT.defaultBlockState();
						else s = CorpseNoise.hash(c.seed(), x, y, z) < 0.18 ? Blocks.NETHER_WART_BLOCK.defaultBlockState()
								: (y - bottom & 1) == 0 ? Blocks.BONE_BLOCK.defaultBlockState() : Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState();
						chunk.setBlockState(pos.set(x, y, z), s, false);
					}
				}
			}
			int cx = h.x(), cz = h.z();
			if (cx >= x0 && cx <= x0 + 15 && cz >= z0 && cz <= z0 + 15) {
				BlockPos chest = new BlockPos(cx, bottom + 1, cz);
				level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 2);
				RandomizableContainerBlockEntity.setLootTable(level, level.getRandom(), chest, VAULT_LOOT);
			}
		}
	}

	/** The gate: a flat ring of old bone, set with cold light, under the lid over one end of the land (open each dawn: CorpseRealms). */
	private static void gateRing(AstralPlanets.Corpse c, ChunkAccess chunk) {
		int[] gate = CorpseLand.gate(c);
		int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
		int reach = CorpseLand.GATE_RADIUS + 3;
		if (gate[0] + reach < x0 || gate[0] - reach > x0 + 15 || gate[2] + reach < z0 || gate[2] - reach > z0 + 15) return;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int dx = -reach; dx <= reach; dx++) {
			for (int dz = -reach; dz <= reach; dz++) {
				int x = gate[0] + dx, z = gate[2] + dz;
				if (x < x0 || x > x0 + 15 || z < z0 || z > z0 + 15) continue;
				double r = Math.sqrt(dx * dx + dz * dz);
				if (r < CorpseLand.GATE_RADIUS || r > CorpseLand.GATE_RADIUS + 2) continue;
				double angle = Math.atan2(dz, dx);
				boolean light = Math.abs(Mth.positiveModulo(angle * 12 / (Math.PI * 2), 1.0) - 0.5) > 0.42 && r < CorpseLand.GATE_RADIUS + 1;
				chunk.setBlockState(pos.set(x, gate[1], z), light ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.BONE_BLOCK.defaultBlockState(), false);
				// Old bone hanging from the ring here and there.
				if (!light && r > CorpseLand.GATE_RADIUS + 1 && CorpseNoise.hash(c.seed(), x, 1, z) < 0.25) {
					int drop = 1 + (int) (CorpseNoise.hash(c.seed(), x, 2, z) * 3);
					for (int k = 1; k <= drop; k++) chunk.setBlockState(pos.set(x, gate[1] - k, z), Blocks.BONE_BLOCK.defaultBlockState(), false);
				}
			}
		}
	}
}
