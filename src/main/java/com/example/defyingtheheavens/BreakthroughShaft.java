package com.example.defyingtheheavens;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The pillar breaking through to the sky (the user, 2026-11-22: "allow the breakthrough to break actual blocks, this way, when under a
 * roof or in a cave, the pillar goes up to the sky and breaks through actual blocks to get to it").
 * <p>
 * <b>When:</b> it is planned as a breakthrough's film begins (Cinematics#start), wherever a roof stands over the player (a block over
 * their head within {@link #ROOF_REACH}; an island floating higher is the sky's). It is carved as the pillar strikes
 * (CinematicTimes.Times#pillar), up to the surface in a fast wave, {@link #LAYERS_PER_TICK} layers a tick; once begun, it is carved whole
 * however the film ends (a skip in the moment it opens in: Cinematics#end).
 * The blocks are obliterated by the light: no drops, only their dust.
 * <p>
 * <b>Its shape:</b> a round shaft five blocks across, from just over their head to the open sky. Every client is told its top as the film
 * begins (Cinematics#sendStart), so the film plays as under open sky; the rock hides the sky's effects until the shaft opens.
 * <p>
 * <b>What it may break:</b> the mod's own rule for anything that carves the land, by a rule of its own (HeavenSpells#couldCarve to plan,
 * #carvableAnyway to take), and gentler still, for a breakthrough is no blow aimed at anyone. It never breaks:
 * <ul>
 * <li>what is unbreakable or harder than obsidian, or a spell's own block;</li>
 * <li>ground a barrier shelters from the player, guarded ground (the Ghost Gate, a secret realm's walls, a sealed treasury), or what they
 * couldn't dig by hand (Adventure mode, the server's spawn protection);</li>
 * <li>a sect's grounds not their own: no trespass (SectManager#spoiled);</li>
 * <li>what holds something (a chest, any block entity) or a barrier's cell: they stand and the light passes them, nothing lost and no
 * barrier battered (where an aimed spell would batter it: Formations#yields);</li>
 * <li>a liquid, or a block a liquid touches from above or a side, so nothing floods.</li>
 * </ul>
 * If the middle of the shaft can't reach the sky (bedrock, water or protected ground over it), or holds nothing to break, nothing is carved
 * and the pillar strikes the ceiling as before. The gamerule breakthroughCarves turns it off.
 */
public final class BreakthroughShaft {
	/** Its columns: round, five blocks across (every column within the square root of 5 of the middle's). */
	private static final int REACH = 2, REACH_SQ = 5;
	/** How many of its layers are carved a tick, from the bottom up: a shaft 120 blocks tall opens in half a second. */
	static final int LAYERS_PER_TICK = 12;

	/** What the shaft does with a block: passes it (air, or what stands in the light), takes it, or stops under it. */
	private enum Verdict { PASS, TAKE, STOP }

	/**
	 * One column: carved from {@code from} up to under {@code to}, {@code taken} of its blocks to break; {@code open}: it reaches the
	 * surface (else it stops under a block it may not take).
	 */
	private record Column(int x, int z, int from, int to, int taken, boolean open) {}

	private final List<Column> columns;
	/** Its top: the open sky starts here (the highest of its columns' tops). */
	final int top;
	private int next;
	/** Whether its carving has begun: its pillar has struck. */
	private boolean begun;

	private BreakthroughShaft(List<Column> columns, int bottom, int top) {
		this.columns = columns;
		this.top = top;
		this.next = bottom;
	}

	/**
	 * Why the last {@link #plan} made no shaft (null: it made one), for the log and the tests: the gamerule off; no roof within reach (the
	 * sky open over them, or only an island floating high above, the sky's); nothing over them to break; or the block the middle stops
	 * under, and why (then the pillar strikes the ceiling, as before). Server thread only.
	 */
	static String lastRefusal;

	/** The shaft over {@code p}, sitting at {@code at}; or null ({@link #lastRefusal} says why). */
	static BreakthroughShaft plan(ServerLevel level, ServerPlayer p, Vec3 at) {
		lastRefusal = null;
		if (!level.getGameRules().getBoolean(ModGameRules.BREAKTHROUGH_CARVES)) {
			lastRefusal = "the gamerule breakthroughCarves is off";
			return null;
		}
		int cx = Mth.floor(at.x), cz = Mth.floor(at.z), from = Mth.floor(at.y) + 2; // just over their head
		if (!roofed(level, cx, cz, from)) {
			lastRefusal = "no roof within " + ROOF_REACH + " blocks over them";
			return null;
		}
		Column middle = column(level, p, cx, cz, from);
		if (middle.taken() == 0) {
			lastRefusal = "nothing over them to break";
			return null;
		}
		if (!middle.open()) {
			lastRefusal = "the middle stops under " + why(level, p, new BlockPos(cx, middle.to(), cz));
			return null;
		}
		List<Column> columns = new ArrayList<>();
		int top = middle.to();
		for (int dx = -REACH; dx <= REACH; dx++) {
			for (int dz = -REACH; dz <= REACH; dz++) {
				if (dx * dx + dz * dz > REACH_SQ) continue;
				Column c = dx == 0 && dz == 0 ? middle : column(level, p, cx + dx, cz + dz, from);
				if (c.taken() == 0) continue; // nothing of it to break
				columns.add(c);
				top = Math.max(top, c.to());
			}
		}
		return new BreakthroughShaft(columns, from, top);
	}

	/**
	 * How far over their head a roof may begin for the pillar to carve through it: a cave's, a building's, a tree's. Past that, what hangs
	 * over them (an island floating high in the Upper Realm's sky, 2026-11-22) is the sky's, never bored through.
	 */
	static final int ROOF_REACH = 48;

	/** Whether a block stands over (x, z) within {@link #ROOF_REACH} of {@code from}. */
	private static boolean roofed(ServerLevel level, int x, int z, int from) {
		for (int y = from; y < from + ROOF_REACH && y < level.getMaxBuildHeight(); y++) {
			if (!level.getBlockState(new BlockPos(x, y, z)).isAir()) return true;
		}
		return false;
	}

	/** Column (x, z) from {@code from} up toward the surface: carved up to under the first block it may not take. */
	private static Column column(ServerLevel level, ServerPlayer p, int x, int z, int from) {
		int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z), taken = 0;
		for (int y = from; y < surface; y++) {
			Verdict v = verdict(level, p, new BlockPos(x, y, z), false);
			if (v == Verdict.STOP) return new Column(x, z, from, y, taken, false);
			if (v == Verdict.TAKE) taken++;
		}
		return new Column(x, z, from, Math.max(from, surface), taken, true);
	}

	/** What the shaft of {@code p} does with the block at {@code pos}: only asked while it is planned, taken by the rule as it is carved. */
	private static Verdict verdict(ServerLevel level, ServerPlayer p, BlockPos pos, boolean taking) {
		BlockState state = level.getBlockState(pos);
		if (state.isAir()) return Verdict.PASS;
		if (!state.getFluidState().isEmpty()) return Verdict.STOP; // a liquid, or a block holding one
		// What holds something (a chest, any block entity) and a barrier's cell stand: nothing lost, no barrier battered or breached.
		if (state.hasBlockEntity() || state.getBlock() instanceof SectBarrierBlock) return Verdict.PASS;
		if (letsLiquidIn(level, pos) || othersGrounds(level, p, pos)) return Verdict.STOP;
		return (taking ? HeavenSpells.carvableAnyway(level, pos, p) : HeavenSpells.couldCarve(level, pos, p)) ? Verdict.TAKE : Verdict.STOP;
	}

	/** The block at {@code pos} that stops a column, and why ({@link #lastRefusal}): the carve rule's own reasons told apart. */
	private static String why(ServerLevel level, ServerPlayer p, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		String what = state.getBlock().getDescriptionId() + " at " + pos.toShortString() + ": ";
		if (!state.getFluidState().isEmpty()) return what + "a liquid";
		if (letsLiquidIn(level, pos)) return what + "a liquid over it or beside it";
		if (othersGrounds(level, p, pos)) return what + "the grounds of the sect " + SectManager.sectAt(level, pos).name;
		float hardness = state.getDestroySpeed(level, pos);
		if (hardness < 0 || hardness >= 50) return what + "too hard (" + hardness + ")";
		if (HeavenSpells.isTemporary(level, pos)) return what + "a spell's block";
		if (Formations.sheltersFrom(level, pos, p)) return what + "sheltered by a formation's barrier";
		if (HeavenSpells.guarded(level, pos, p)) return what + "guarded ground";
		if (!p.mayBuild() || !level.mayInteract(p, pos)) return what + "not theirs to dig (spawn protection, Adventure mode)";
		if (Formations.protectsGroundQuietly(p, pos)) return what + "a formation's ground";
		return what + "the carve rule";
	}

	/** Whether a liquid touches {@code pos} from above or a side: taking it would let the liquid in. */
	private static boolean letsLiquidIn(ServerLevel level, BlockPos pos) {
		if (!level.getFluidState(pos.above()).isEmpty()) return true;
		for (Direction side : Direction.Plane.HORIZONTAL) {
			if (!level.getFluidState(pos.relative(side)).isEmpty()) return true;
		}
		return false;
	}

	/** Whether {@code pos} lies in a living sect's grounds not {@code p}'s own, as SectManager#spoiled reckons them. */
	private static boolean othersGrounds(ServerLevel level, ServerPlayer p, BlockPos pos) {
		Sect sect = SectManager.sectAt(level, pos);
		if (sect == null || sect.members.isEmpty()) return false;
		UUID own = Possession.inhabits(p.getUUID()) ? Possession.sectOfBody(p.getUUID())
				: sect.disciples.containsKey(p.getUUID()) ? sect.id : null;
		return !sect.id.equals(own);
	}

	/** Its next layers carved, from the bottom up ({@link #LAYERS_PER_TICK} a tick). @return whether it is all carved */
	boolean carve(ServerLevel level, ServerPlayer p) {
		begun = true;
		int until = Math.min(top, next + LAYERS_PER_TICK);
		for (int y = next; y < until; y++) {
			for (Column c : columns) {
				if (y < c.from() || y >= c.to()) continue;
				BlockPos pos = new BlockPos(c.x(), y, c.z());
				BlockState state = level.getBlockState(pos);
				// Asked again as it is taken: the world may have changed in the film's first seconds.
				if (verdict(level, p, pos, true) != Verdict.TAKE) continue;
				// Gone in the light: no drops, and no neighbour stirred (no sand falling, no water let loose).
				level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
				if (((c.x() + y + c.z()) & 3) == 0) {
					level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), c.x() + 0.5, y + 0.5, c.z() + 0.5, 4, 0.35, 0.35, 0.35, 0.05);
				}
			}
		}
		next = until;
		return next >= top;
	}

	/** Whether its carving has begun (its pillar struck): then it is carved whole however its film ends (Cinematics#end). */
	boolean begun() {
		return begun;
	}

	/** How many of its columns are carved (for the log). */
	int width() {
		return columns.size();
	}
}
