package com.example.defyingtheheavens;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;

import java.util.ArrayList;
import java.util.List;

/**
 * The land drawn up to the sects' and the cities' buildings' paving (NoiseBasedChunkGeneratorMixin). Their structures are {@code beard_thin}
 * (each building on its own ground, the land shaped round it: the user's ask, 2026-10-25), and vanilla's Beardifier draws the land up to the
 * floor of a piece's box only for a village's pieces (their "ground level delta" of 1: the box's floor is their ground); every other piece's
 * land it leaves a block under its box's floor. A building's box's floor is its paving, the ground's top block there (as the Immortal
 * Realm's capital has it, ImmortalCapital#beard), so the land lay a block under every door: a meditation hall's step a block and a half
 * up, the palace's first stair two, and no walker went in (the user, 2026-10-27: "none of the NPCs are cultivating"; tour survey1). Here each
 * such piece is reckoned again with the village's delta, and as vanilla reckoned it taken away: the rest of vanilla's shaping is as it was.
 * Not the grounds' own pieces (their boxes lie at the world's floor).
 * <p>
 * On the planets (Part D) and in the Overworld (the user's word, 2026-11-28: "Overworld sects should get the same ground banking fix") the
 * land is also banked up under each building ({@link #bank}): vanilla's beard fades with depth, so where a building stands more than some
 * five blocks over the land, a hollow was left between the ground drawn up under it and the land below.
 */
public final class SectBeard {
	private SectBeard() {}

	/** The Overworld's own generator, while a server runs (its land banked under the sects' and dens' buildings, as the planets' is). */
	private static volatile ChunkGenerator overworld;
	/** Dev only (the capture harness's before-and-after): the Overworld's land made unbanked, as before 2026-11-28. */
	public static volatile boolean devUnbanked;

	/** Notes the Overworld's generator as its level loads (before any of its land is made), and lets it go as the server stops. */
	public static void register() {
		ServerWorldEvents.LOAD.register((server, level) -> {
			if (level.dimension() == Level.OVERWORLD) overworld = level.getChunkSource().getGenerator();
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> overworld = null);
	}

	/** Whether the land {@code generator} makes is banked under the buildings: the new planets' (Part D) and the Overworld's. */
	public static boolean banked(Object generator) {
		return generator != null && (generator == overworld && !devUnbanked || PlanetNoise.isPlanets(generator));
	}

	/** How near a chunk a piece's box must come to shape its land (vanilla's reach, Beardifier#forStructuresInChunk). */
	private static final int REACH = 12;
	/** How far under a building's paving the land is banked up to it ({@link #bank}; blocks), and how firmly (density). */
	static final int BANK_DEPTH = 16;
	static final double BANK = 0.8;
	/** How near a lower building (blocks, each way from its box) no bank comes: its doors and walls stay as vanilla shapes them. */
	static final int BANK_CLEAR = 3;

	/** Vanilla's Beardifier for {@code pos}, with the sects' and cities' buildings' land drawn up a block more, or vanilla's when there are none near. */
	public static Beardifier raised(StructureManager structures, ChunkPos pos, Beardifier vanilla) {
		return raised(structures, pos, vanilla, false);
	}

	/** {@link #raised(StructureManager, ChunkPos, Beardifier)}, {@code banked}: with the land banked up under each building too ({@link #banked}). */
	public static Beardifier raised(StructureManager structures, ChunkPos pos, Beardifier vanilla, boolean banked) {
		ObjectList<Beardifier.Rigid> raised = new ObjectArrayList<>(), asVanilla = new ObjectArrayList<>();
		List<BoundingBox> boxes = new ArrayList<>();
		for (var start : structures.startsForStructure(pos, structure -> structure.terrainAdaptation() == TerrainAdjustment.BEARD_THIN)) {
			for (StructurePiece piece : start.getPieces()) {
				if (!(piece instanceof SectPiece sect) || grounds(sect.kind())) continue;
				// Banked land reaches its depth out from a box, past vanilla's reach: a box that near shapes this chunk's land.
				if (banked && piece.isCloseToChunk(pos, BANK_DEPTH)) boxes.add(piece.getBoundingBox());
				if (!piece.isCloseToChunk(pos, REACH)) continue;
				raised.add(new Beardifier.Rigid(piece.getBoundingBox(), TerrainAdjustment.BEARD_THIN, 1));
				asVanilla.add(new Beardifier.Rigid(piece.getBoundingBox(), TerrainAdjustment.BEARD_THIN, 0));
			}
		}
		if (raised.isEmpty() && boxes.isEmpty()) return vanilla;
		return new Raised(vanilla, raised, asVanilla, boxes.isEmpty() ? null : boxes);
	}

	/**
	 * The land banked up under the buildings {@code boxes} at (x, y, z), as density to add to vanilla's shaping: under a box's paving (its
	 * floor, as this class reckons it) and in a slope of 45° out from its sides, down to {@link #BANK_DEPTH} under it, {@link #BANK} (the most
	 * of any box's), easing off at the slope's face. None in a building's room or within {@link #BANK_CLEAR} of a building whose paving
	 * lies under (x, y, z): its doors and walls are left as vanilla shapes them. Vanilla's beard fades with depth, so ground drawn up more than
	 * some five blocks over the land left a hollow between it and the land (Part D's visual review, round 2: a den's plaza 8 blocks over a
	 * lake's shore stood on a shelf over a gap of 3).
	 */
	static double bank(List<BoundingBox> boxes, int x, int y, int z) {
		double most = 0;
		for (BoundingBox box : boxes) {
			int under = box.minY() + 1 - y;
			if (under < 1 || under > BANK_DEPTH) continue;
			int dx = Math.max(0, Math.max(box.minX() - x, x - box.maxX())), dz = Math.max(0, Math.max(box.minZ() - z, z - box.maxZ()));
			double out = Math.sqrt(dx * dx + dz * dz);
			if (out > under) continue;
			most = Math.max(most, BANK * Math.min(1, under - out + 0.5));
		}
		if (most == 0) return 0;
		for (BoundingBox box : boxes) {
			if (y <= box.minY()) continue;
			int dx = Math.max(0, Math.max(box.minX() - x, x - box.maxX())), dz = Math.max(0, Math.max(box.minZ() - z, z - box.maxZ()));
			if (dx <= BANK_CLEAR && dz <= BANK_CLEAR) return 0;
		}
		return most;
	}

	/** The grounds' pieces, laid on the land as it lies, their boxes at the world's floor. */
	private static boolean grounds(SectPiece.Kind kind) {
		return kind == SectPiece.Kind.TERRACE || kind == SectPiece.Kind.CITY_GROUNDS;
	}

	/** Vanilla's shaping, the buildings' as vanilla had them taken away, theirs drawn a block higher put in; and the banks, where asked. */
	private static final class Raised extends Beardifier {
		private final Beardifier vanilla, asVanilla;
		/** The buildings banked under (null: none), and the heights between which a bank can stand (a quick no for the rest). */
		private final List<BoundingBox> banks;
		private final int bankLow, bankHigh;

		Raised(Beardifier vanilla, ObjectList<Beardifier.Rigid> raised, ObjectList<Beardifier.Rigid> asVanilla, List<BoundingBox> banks) {
			super(raised.iterator(), new ObjectArrayList<JigsawJunction>().iterator());
			this.vanilla = vanilla;
			this.asVanilla = new Beardifier(asVanilla.iterator(), new ObjectArrayList<JigsawJunction>().iterator()) {};
			this.banks = banks;
			int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
			if (banks != null) {
				for (BoundingBox box : banks) {
					low = Math.min(low, box.minY() + 1 - BANK_DEPTH);
					high = Math.max(high, box.minY());
				}
			}
			bankLow = low;
			bankHigh = high;
		}

		@Override
		public double compute(DensityFunction.FunctionContext context) {
			double shaped = vanilla.compute(context) - asVanilla.compute(context) + super.compute(context);
			int y = context.blockY();
			return banks == null || y < bankLow || y > bankHigh ? shaped : shaped + bank(banks, context.blockX(), y, context.blockZ());
		}
	}
}
