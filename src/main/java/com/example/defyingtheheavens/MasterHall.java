package com.example.defyingtheheavens;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * A corpse realm's Master's Hall (the Astral brief's Part G, §8.1; the vault's plan-G-sacred-masters, stage G2a): a pavilion of white jade and
 * pale gold on its Sacred Mountain (RealmSeat#place), built the first time a player stands within {@link #TRIGGER} blocks of it with the ground
 * loaded, as settlements are.
 * <ul>
 *   <li><b>The terrace:</b> a level octagon {@link #TERRACE} round, at the middle height of the ground under it (half cut, half built up:
 *   cleared {@link #CLEAR} up, calcite under it down to the ground, the body's own bone), steps down on its south side.</li>
 *   <li><b>The hall:</b> 11 by 11, pillars round it, back and side walls with lattice windows, open to the south; a double roof with upturned
 *   eaves, a finial on its peak. Inside, a dais at the north wall with the Seat (SacredSeatBlock) and candles; lanterns at the eaves' corners;
 *   before it the true-name stele (TrueNameSteleBlock).</li>
 *   <li><b>Kept and unkept</b> ({@link #applyLook}): kept, the candles burn, the lanterns hang and the Seat glows; unkept, all dark and the hall
 *   overgrown (vines on its corner pillars, moss on its terrace, cobwebs under its roof), placed and cleared only where its own pattern puts
 *   them.</li>
 *   <li><b>Styles</b> ({@link Style}): the hall's own blocks swapped in place ({@link #restyle}); nothing the keeper put inside is touched.</li>
 *   <li><b>Its barrier</b> ({@link #protects}): only its keeper (and creative) breaks or places blocks on it and its terrace.</li>
 * </ul>
 */
public final class MasterHall {
	/** A hall is built when a player comes this near its place (blocks). */
	public static final double TRIGGER = 160;
	/** The terrace's reach round the hall's middle (an octagon), how far up it's cleared, how far down its foundation may go. */
	public static final int TERRACE = 14, CLEAR = 19, FOUNDATION = 32;
	/** The pavilion's half-width (its walls), the lower eave's and the upper wall's. */
	static final int WALL = 5, EAVE = 7, UPPER = 4;
	/** Its barrier: so far round its middle, from so far under its floor to so far over it. */
	static final int GUARD = 16, GUARD_DOWN = 4, GUARD_UP = 20;
	/** The highest a hall's floor may stand (blocks under the lid). */
	static final int UNDER_LID = 24;

	/** A palace style: its floor, walls, pillars, roof, trim and finial, and its lattice. All vanilla blocks. */
	public enum Style {
		JADE("jade", Blocks.SMOOTH_QUARTZ, Blocks.QUARTZ_BRICKS, Blocks.QUARTZ_PILLAR, Blocks.SMOOTH_QUARTZ_STAIRS, Blocks.SMOOTH_SANDSTONE,
				Blocks.SMOOTH_SANDSTONE_STAIRS, Blocks.SMOOTH_SANDSTONE_SLAB, Blocks.GOLD_BLOCK, Blocks.BIRCH_TRAPDOOR),
		VERMILION("vermilion", Blocks.SMOOTH_STONE, Blocks.RED_TERRACOTTA, Blocks.STRIPPED_MANGROVE_LOG, Blocks.DEEPSLATE_TILE_STAIRS,
				Blocks.SMOOTH_SANDSTONE, Blocks.SMOOTH_SANDSTONE_STAIRS, Blocks.SMOOTH_SANDSTONE_SLAB, Blocks.GOLD_BLOCK, Blocks.MANGROVE_TRAPDOOR),
		MOON("moon", Blocks.POLISHED_DIORITE, Blocks.CALCITE, Blocks.QUARTZ_PILLAR, Blocks.PRISMARINE_BRICK_STAIRS, Blocks.POLISHED_DIORITE,
				Blocks.POLISHED_DIORITE_STAIRS, Blocks.POLISHED_DIORITE_SLAB, Blocks.SEA_LANTERN, Blocks.BIRCH_TRAPDOOR),
		INK("ink", Blocks.POLISHED_BLACKSTONE, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.POLISHED_BASALT, Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,
				Blocks.SMOOTH_SANDSTONE, Blocks.SMOOTH_SANDSTONE_STAIRS, Blocks.SMOOTH_SANDSTONE_SLAB, Blocks.GOLD_BLOCK, Blocks.DARK_OAK_TRAPDOOR);

		private final String id;
		final Block floor, wall, pillar, roof, trim, trimStairs, trimSlab, finial, lattice;

		Style(String id, Block floor, Block wall, Block pillar, Block roof, Block trim, Block trimStairs, Block trimSlab, Block finial, Block lattice) {
			this.id = id;
			this.floor = floor;
			this.wall = wall;
			this.pillar = pillar;
			this.roof = roof;
			this.trim = trim;
			this.trimStairs = trimStairs;
			this.trimSlab = trimSlab;
			this.finial = finial;
			this.lattice = lattice;
		}

		public String getId() { return id; }

		public static Style byId(String id) {
			for (Style s : values()) if (s.id.equals(id)) return s;
			return null;
		}

		public static Style byIndex(int i) {
			return values()[Math.floorMod(i, values().length)];
		}
	}

	static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 40 != 13) return;
			try {
				tick(server);
			} catch (Exception e) {
				DefyingTheHeavens.LOGGER.error("The Masters' Halls failed", e);
			}
		});
		// Its barrier: nobody but its keeper (and creative) breaks a block of a hall or its terrace...
		PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
			if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer p) || !protects(server, pos, p)) return true;
			p.displayClientMessage(Component.translatable(ModLang.MSG_HALL_BARRIER).withStyle(ChatFormatting.GRAY), true);
			return false;
		});
		// ...nor sets one there.
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer p) || !sets(p.getItemInHand(hand))) return InteractionResult.PASS;
			BlockState used = server.getBlockState(hit.getBlockPos());
			if (used.is(ModBlocks.SACRED_SEAT) || used.is(ModBlocks.TRUE_NAME_STELE)) return InteractionResult.PASS; // the Seat's own use
			BlockPos at = hit.getBlockPos().relative(hit.getDirection());
			if (!protects(server, at, p) && !protects(server, hit.getBlockPos(), p)) return InteractionResult.PASS;
			p.displayClientMessage(Component.translatable(ModLang.MSG_HALL_BARRIER).withStyle(ChatFormatting.GRAY), true);
			return InteractionResult.FAIL;
		});
		// ...nor pours or scoops a fluid there (a bucket is used at what it's pointed at, not on a block: the G2 sweep, lava poured in a hall).
		UseItemCallback.EVENT.register((player, level, hand) -> {
			ItemStack held = player.getItemInHand(hand);
			if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer p) || !(held.getItem() instanceof BucketItem)) return InteractionResultHolder.pass(held);
			Vec3 eye = p.getEyePosition();
			BlockHitResult hit = server.clip(new ClipContext(eye, eye.add(p.getViewVector(1).scale(6)), ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, p));
			if (hit.getType() != HitResult.Type.BLOCK) return InteractionResultHolder.pass(held);
			BlockPos at = hit.getBlockPos().relative(hit.getDirection());
			if (!protects(server, at, p) && !protects(server, hit.getBlockPos(), p)) return InteractionResultHolder.pass(held);
			p.displayClientMessage(Component.translatable(ModLang.MSG_HALL_BARRIER).withStyle(ChatFormatting.GRAY), true);
			p.inventoryMenu.sendAllDataToRemote(); // the client's bucket as it was
			return InteractionResultHolder.fail(held);
		});
	}

	/** Whether {@code stack} sets something in the world where it's used on a block: a block, fire. */
	static boolean sets(ItemStack stack) {
		return stack.getItem() instanceof BlockItem || stack.getItem() instanceof FlintAndSteelItem || stack.getItem() instanceof FireChargeItem;
	}

	/** Every two seconds: a hall built for a realm a player has come near; a built hall's look brought in line with its keeper. */
	static void tick(MinecraftServer server) {
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		if (realms == null || realms.players().isEmpty()) return;
		java.util.Set<Integer> seen = new java.util.HashSet<>();
		for (ServerPlayer p : realms.players()) {
			AstralPlanets.Corpse c = RealmSeat.landOf(p);
			if (c == null || !SacredMasters.hasSeat(c) || !seen.add(c.index())) continue;
			RealmSeat.Seat s = RealmSeat.seat(server, c);
			if (s.hall == null) {
				int[] at = RealmSeat.place(c);
				if (Math.hypot(at[0] + 0.5 - p.getX(), at[1] + 0.5 - p.getZ()) > TRIGGER || !loaded(realms, at[0], at[1])) continue;
				build(realms, c, s);
			} else if (s.hallKept != s.kept() && loaded(realms, s.hall.getX(), s.hall.getZ())) {
				applyLook(realms, s, s.kept(), c.seed());
			}
		}
	}

	/** Whether the ground under a hall round ({@code x}, {@code z}) is loaded. */
	static boolean loaded(ServerLevel level, int x, int z) {
		for (int cx = (x - GUARD) >> 4; cx <= (x + GUARD) >> 4; cx++) {
			for (int cz = (z - GUARD) >> 4; cz <= (z + GUARD) >> 4; cz++) if (!level.getChunkSource().hasChunk(cx, cz)) return false;
		}
		return true;
	}

	/** Corpse realm {@code c}'s hall built round its place, its Seat {@code s} told where (its middle, its Seat block), its look its keeper's. */
	static void build(ServerLevel level, AstralPlanets.Corpse c, RealmSeat.Seat s) {
		int[] at = RealmSeat.place(c);
		int y0 = Math.min(CorpseLand.LID_Y - UNDER_LID, groundMiddle(level, at[0], at[1]));
		BlockPos centre = new BlockPos(at[0], y0, at[1]);
		long started = System.nanoTime();
		buildAt(level, centre, s.style, true);
		s.hall = centre;
		s.seatBlock = seatAt(centre);
		if (level.getBlockEntity(steleAt(centre)) instanceof TrueNameSteleBlockEntity stele) stele.setCorpse(c.index());
		applyLook(level, s, s.kept(), c.seed());
		RealmSeat.dirty(level.getServer());
		DefyingTheHeavens.LOGGER.info("[DTH-HALL] {}'s Master's Hall built at {} {} {} in {} ms", c.name(), centre.getX(), centre.getY(), centre.getZ(),
				(System.nanoTime() - started) / 1_000_000);
	}

	/** Where a hall round {@code centre} has its Seat (on its dais, at the north wall). */
	static BlockPos seatAt(BlockPos centre) {
		return centre.offset(0, 2, -4);
	}

	/** Where a hall round {@code centre} has its true-name stele (on the terrace before it). */
	static BlockPos steleAt(BlockPos centre) {
		return centre.offset(0, 0, 9);
	}

	/** The middle height of the ground under a terrace round ({@code x}, {@code z}): the first open block over it, the median of a grid of them. */
	static int groundMiddle(ServerLevel level, int x, int z) {
		List<Integer> heights = new ArrayList<>();
		for (int dx = -TERRACE; dx <= TERRACE; dx += 2) {
			for (int dz = -TERRACE; dz <= TERRACE; dz += 2) {
				if (onTerrace(dx, dz)) heights.add(level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + dx, z + dz));
			}
		}
		heights.sort(Integer::compare);
		return heights.isEmpty() ? level.getSeaLevel() : heights.get(heights.size() / 2);
	}

	/** Whether ({@code dx}, {@code dz}) from a hall's middle lies on its terrace (an octagon {@link #TERRACE} round). */
	static boolean onTerrace(int dx, int dz) {
		return Math.abs(dx) <= TERRACE && Math.abs(dz) <= TERRACE && Math.abs(dx) + Math.abs(dz) <= TERRACE + TERRACE / 2;
	}

	/**
	 * A hall of {@code style} round {@code centre} (its floor's level: one stands at its y), any level (so the game tests can): {@code fresh},
	 * the ground cleared and built up under its terrace and its steps laid first; else only its own blocks laid again (a new style).
	 */
	static void buildAt(ServerLevel level, BlockPos centre, Style style, boolean fresh) {
		if (fresh) ground(level, centre);
		terrace(level, centre, style);
		pavilion(level, centre, style);
		steps(level, centre, style, fresh);
		BlockPos stele = steleAt(centre);
		BlockState steleState = ModBlocks.TRUE_NAME_STELE.defaultBlockState().setValue(TrueNameSteleBlock.FACING, Direction.SOUTH);
		set(level, stele, steleState.setValue(TrueNameSteleBlock.HALF, DoubleBlockHalf.LOWER));
		set(level, stele.above(), steleState.setValue(TrueNameSteleBlock.HALF, DoubleBlockHalf.UPPER));
		BlockPos seat = seatAt(centre);
		boolean lit = level.getBlockState(seat).is(ModBlocks.SACRED_SEAT) && level.getBlockState(seat).getValue(SacredSeatBlock.LIT);
		BlockState seatState = ModBlocks.SACRED_SEAT.defaultBlockState().setValue(SacredSeatBlock.FACING, Direction.SOUTH).setValue(SacredSeatBlock.LIT, lit);
		set(level, seat, seatState.setValue(SacredSeatBlock.HALF, DoubleBlockHalf.LOWER));
		set(level, seat.above(), seatState.setValue(SacredSeatBlock.HALF, DoubleBlockHalf.UPPER));
	}

	/** The terrace's ground: cleared over it, its foundation of calcite under it down to the ground. */
	private static void ground(ServerLevel level, BlockPos c) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		BlockState air = Blocks.AIR.defaultBlockState(), bone = Blocks.CALCITE.defaultBlockState();
		for (int dx = -TERRACE; dx <= TERRACE; dx++) {
			for (int dz = -TERRACE; dz <= TERRACE; dz++) {
				if (!onTerrace(dx, dz)) continue;
				for (int dy = 0; dy < CLEAR; dy++) {
					pos.set(c.getX() + dx, c.getY() + dy, c.getZ() + dz);
					// Never a block with a block entity (a chest, a furnace, a bed: someone's things, on a world whose corpse realms were
					// lived in before their halls came: Checkpoint G's technical review).
					if (!level.getBlockState(pos).isAir() && level.getBlockEntity(pos) == null) level.setBlock(pos, air, Block.UPDATE_CLIENTS);
				}
				for (int dy = -2; dy >= -FOUNDATION; dy--) {
					pos.set(c.getX() + dx, c.getY() + dy, c.getZ() + dz);
					if (!fill(level.getBlockState(pos))) break;
					level.setBlock(pos, bone, Block.UPDATE_CLIENTS);
				}
			}
		}
	}

	/** Whether a foundation goes on down through {@code s}: open air, water, plants, leaves. */
	private static boolean fill(BlockState s) {
		return s.isAir() || s.canBeReplaced() || !s.getFluidState().isEmpty() || s.is(BlockTags.LEAVES) || s.is(BlockTags.LOGS);
	}

	/** The terrace's floor of the style's floor, its balustrade of the trim round its edge (open on its south side for the steps). */
	private static void terrace(ServerLevel level, BlockPos c, Style style) {
		BlockState floor = style.floor.defaultBlockState(), post = style.trim.defaultBlockState(), rail = style.trimSlab.defaultBlockState();
		for (int dx = -TERRACE; dx <= TERRACE; dx++) {
			for (int dz = -TERRACE; dz <= TERRACE; dz++) {
				if (!onTerrace(dx, dz)) continue;
				set(level, c.offset(dx, -1, dz), floor);
				boolean edge = !onTerrace(dx + 1, dz) || !onTerrace(dx - 1, dz) || !onTerrace(dx, dz + 1) || !onTerrace(dx, dz - 1);
				if (!edge || dz > 0 && Math.abs(dx) <= 2) continue;
				set(level, c.offset(dx, 0, dz), Math.floorMod(dx + dz, 4) == 0 ? post : rail);
			}
		}
	}

	/** The pavilion: its pillars, walls and lattices, its dais and Seat's place, and its double roof. */
	private static void pavilion(ServerLevel level, BlockPos c, Style style) {
		BlockState wall = style.wall.defaultBlockState(), trim = style.trim.defaultBlockState();
		BlockState pillar = style.pillar.defaultBlockState().hasProperty(RotatedPillarBlock.AXIS)
				? style.pillar.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y) : style.pillar.defaultBlockState();
		// Its walls and pillars, six high.
		for (int dx = -WALL; dx <= WALL; dx++) {
			for (int dz = -WALL; dz <= WALL; dz++) {
				if (Math.max(Math.abs(dx), Math.abs(dz)) != WALL) continue;
				boolean isPillar = Math.abs(dx) == WALL && Math.abs(dz) == WALL || Math.abs(dx) == WALL && Math.abs(dz) == 2 || Math.abs(dz) == WALL && Math.abs(dx) == 2;
				boolean front = dz == WALL && !isPillar;
				int along = Math.abs(dx) == WALL ? dz : dx;
				for (int dy = 0; dy <= 5; dy++) {
					BlockPos pos = c.offset(dx, dy, dz);
					if (isPillar) set(level, pos, pillar);
					else if (front) set(level, pos, dy == 5 ? trim : Blocks.AIR.defaultBlockState());
					else if ((dy == 2 || dy == 3) && (Math.abs(along) == 3 || Math.abs(along) == 4)) set(level, pos, lattice(style, dx, dz));
					else set(level, pos, wall);
				}
			}
		}
		// The dais at the north wall: two steps up to the Seat, candles either side of it.
		BlockState up = style.trimStairs.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
		for (int dx = -2; dx <= 2; dx++) {
			set(level, c.offset(dx, 0, -2), up);
			set(level, c.offset(dx, 0, -3), trim);
			set(level, c.offset(dx, 1, -3), up);
			set(level, c.offset(dx, 0, -4), trim);
			set(level, c.offset(dx, 1, -4), trim);
		}
		// The roof: the lower eave, its ceiling, the upper wall, the upper eave and its hip to the peak (stairs facing in: their tall side toward
		// the middle, so each ring slopes down and out).
		roofRing(level, c, 6, EAVE, style);
		fillRing(level, c, 6, EAVE - 1, trim);
		roofRing(level, c, 7, EAVE - 1, style);
		fillRing(level, c, 7, EAVE - 2, trim);
		roofRing(level, c, 8, WALL, style);
		for (int dy = 8; dy <= 9; dy++) {
			for (int dx = -UPPER; dx <= UPPER; dx++) {
				for (int dz = -UPPER; dz <= UPPER; dz++) {
					if (Math.max(Math.abs(dx), Math.abs(dz)) != UPPER) continue;
					boolean corner = Math.abs(dx) == UPPER && Math.abs(dz) == UPPER;
					int along = Math.abs(dx) == UPPER ? dz : dx;
					set(level, c.offset(dx, dy, dz), corner ? pillar : dy == 9 && Math.abs(along) == 2 ? lattice(style, dx, dz) : wall);
				}
			}
		}
		roofRing(level, c, 10, EAVE - 1, style);
		fillRing(level, c, 10, EAVE - 2, trim);
		for (int r = EAVE - 2, dy = 11; r >= 1; r--, dy++) {
			roofRing(level, c, dy, r, style);
			fillRing(level, c, dy, r - 1, trim);
		}
		set(level, c.offset(0, 16, 0), style.finial.defaultBlockState());
		// The eaves' corners turned up: a stair of the trim a step out from each corner and a step up.
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				BlockState flick = style.trimStairs.defaultBlockState().setValue(StairBlock.FACING, sx > 0 ? Direction.WEST : Direction.EAST);
				set(level, c.offset(sx * EAVE, 6, sz * EAVE), trim);
				set(level, c.offset(sx * (EAVE + 1), 7, sz * (EAVE + 1)), flick);
				set(level, c.offset(sx * (EAVE - 1), 10, sz * (EAVE - 1)), trim);
				set(level, c.offset(sx * EAVE, 11, sz * EAVE), flick);
			}
		}
		// The stairs' corners shaped by their neighbours.
		for (int dy = 6; dy <= 15; dy++) {
			for (int dx = -EAVE; dx <= EAVE; dx++) {
				for (int dz = -EAVE; dz <= EAVE; dz++) {
					BlockPos pos = c.offset(dx, dy, dz);
					BlockState s = level.getBlockState(pos);
					if (s.getBlock() instanceof StairBlock) level.setBlock(pos, Block.updateFromNeighbourShapes(s, level, pos), Block.UPDATE_CLIENTS);
				}
			}
		}
	}

	/** A lattice window in the wall at ({@code dx}, {@code dz}): the style's trapdoor stood open in the wall's plane. */
	private static BlockState lattice(Style style, int dx, int dz) {
		Direction facing = Math.abs(dx) >= Math.abs(dz) ? (dx > 0 ? Direction.WEST : Direction.EAST) : (dz > 0 ? Direction.NORTH : Direction.SOUTH);
		return style.lattice.defaultBlockState().setValue(TrapDoorBlock.FACING, facing).setValue(TrapDoorBlock.OPEN, true);
	}

	/** A ring of roof stairs {@code r} round the middle, {@code dy} over the floor, each facing in. */
	private static void roofRing(ServerLevel level, BlockPos c, int dy, int r, Style style) {
		for (int dx = -r; dx <= r; dx++) {
			for (int dz = -r; dz <= r; dz++) {
				if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
				Direction in = Math.abs(dx) >= Math.abs(dz) ? (dx > 0 ? Direction.WEST : Direction.EAST) : (dz > 0 ? Direction.NORTH : Direction.SOUTH);
				set(level, c.offset(dx, dy, dz), style.roof.defaultBlockState().setValue(StairBlock.FACING, in).setValue(StairBlock.HALF, Half.BOTTOM));
			}
		}
	}

	/** Everything {@code r} round the middle and in, {@code dy} over the floor, filled with {@code state}. */
	private static void fillRing(ServerLevel level, BlockPos c, int dy, int r, BlockState state) {
		for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) set(level, c.offset(dx, dy, dz), state);
	}

	/** Its steps down from the terrace's south side, five wide, till they meet the ground (laid again in a new style where they stand). */
	private static void steps(ServerLevel level, BlockPos c, Style style, boolean fresh) {
		BlockState step = style.trimStairs.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
		BlockState bone = Blocks.CALCITE.defaultBlockState(), air = Blocks.AIR.defaultBlockState();
		for (int i = 0; i < 26; i++) {
			int z = c.getZ() + TERRACE + 1 + i, y = c.getY() - 1 - i;
			boolean met = false;
			for (int dx = -2; dx <= 2; dx++) {
				BlockPos pos = new BlockPos(c.getX() + dx, y, z);
				if (!fresh) {
					if (level.getBlockState(pos).getBlock() instanceof StairBlock) set(level, pos, step);
					continue;
				}
				if (level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), z) - 1 >= y) met = true;
				set(level, pos, step);
				for (int up = 1; up <= 4; up++) if (!level.getBlockState(pos.above(up)).isAir()) level.setBlock(pos.above(up), air, Block.UPDATE_CLIENTS);
				for (int down = 1; down <= FOUNDATION; down++) {
					BlockPos under = pos.below(down);
					if (!fill(level.getBlockState(under))) break;
					level.setBlock(under, bone, Block.UPDATE_CLIENTS);
				}
			}
			if (met && fresh) break;
		}
	}

	/**
	 * A hall's look as its realm is {@code kept} or not: kept, its candles lit, its lanterns hung, its Seat aglow, its overgrowth cleared; unkept,
	 * all dark and its overgrowth (by its realm's {@code seed}) grown. Its Seat {@code s} notes the look.
	 */
	static void applyLook(ServerLevel level, RealmSeat.Seat s, boolean kept, long seed) {
		BlockPos c = s.hall;
		if (c == null) return;
		BlockPos seat = seatAt(c);
		for (BlockPos half : new BlockPos[] {seat, seat.above()}) {
			BlockState seatState = level.getBlockState(half);
			if (seatState.is(ModBlocks.SACRED_SEAT)) set(level, half, seatState.setValue(SacredSeatBlock.LIT, kept));
		}
		for (int sx = -2; sx <= 2; sx += 4) {
			BlockPos candle = c.offset(sx, 2, -4);
			set(level, candle, Blocks.WHITE_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3).setValue(CandleBlock.LIT, kept));
		}
		for (BlockPos lantern : lanterns(c)) {
			if (kept) set(level, lantern, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
			else if (level.getBlockState(lantern).is(Blocks.LANTERN)) set(level, lantern, Blocks.AIR.defaultBlockState());
		}
		RandomSource r = RandomSource.create(seed ^ 0x6A11L);
		for (Growth g : overgrowth(c, r)) {
			BlockState there = level.getBlockState(g.pos());
			if (kept) {
				if (there.is(g.state().getBlock())) set(level, g.pos(), Blocks.AIR.defaultBlockState());
			} else if (there.isAir()) {
				set(level, g.pos(), g.state());
			}
		}
		s.hallKept = kept;
	}

	/**
	 * Where a hall round {@code c} hangs its lanterns: under its lower eave's corners, and two inside from its ceiling either side of the way to
	 * the Seat (the first capture, 2026-11-29: kept, its inside at night lit by two candles alone).
	 */
	static List<BlockPos> lanterns(BlockPos c) {
		List<BlockPos> out = new ArrayList<>();
		for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) out.add(c.offset(sx * (EAVE - 1), 5, sz * (EAVE - 1)));
		for (int sx = -1; sx <= 1; sx += 2) out.add(c.offset(sx * 3, 5, 0));
		return out;
	}

	/** A piece of an unkept hall's overgrowth: where, and what. */
	record Growth(BlockPos pos, BlockState state) {}

	/**
	 * An unkept hall's overgrowth round {@code c}, by {@code r} (its realm's seed): vines on the outer faces of its corner pillars, moss on parts
	 * of its terrace (clear of its steps, its stele and its edge), cobwebs in the corners under its roof.
	 */
	static List<Growth> overgrowth(BlockPos c, RandomSource r) {
		List<Growth> out = new ArrayList<>();
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				// The pillar at (sx·5, sz·5): vines on the cells beside it outside the walls, holding to it.
				for (int dy = 0; dy <= 4; dy++) {
					if (r.nextFloat() < 0.6f) out.add(new Growth(c.offset(sx * (WALL + 1), dy, sz * WALL), vine(sx > 0 ? Direction.WEST : Direction.EAST)));
					if (r.nextFloat() < 0.6f) out.add(new Growth(c.offset(sx * WALL, dy, sz * (WALL + 1)), vine(sz > 0 ? Direction.NORTH : Direction.SOUTH)));
				}
				out.add(new Growth(c.offset(sx * (WALL - 1), 5, sz * (WALL - 1)), Blocks.COBWEB.defaultBlockState()));
			}
		}
		for (int dx = -TERRACE + 1; dx <= TERRACE - 1; dx++) {
			for (int dz = -TERRACE + 1; dz <= TERRACE - 1; dz++) {
				if (!onTerrace(dx + 1, dz) || !onTerrace(dx - 1, dz) || !onTerrace(dx, dz + 1) || !onTerrace(dx, dz - 1)) continue;
				if (Math.max(Math.abs(dx), Math.abs(dz)) <= EAVE + 1 || Math.abs(dx) <= 2 && dz > 0) continue;
				if (r.nextFloat() < 0.18f) out.add(new Growth(c.offset(dx, 0, dz), Blocks.MOSS_CARPET.defaultBlockState()));
			}
		}
		return out;
	}

	/** A vine holding to the block on its {@code side}. */
	private static BlockState vine(Direction side) {
		return Blocks.VINE.defaultBlockState().setValue(VineBlock.getPropertyForFace(side), true);
	}

	/** Corpse realm {@code c}'s hall laid again in {@code style} (its keeper's word: RealmSeat#setStyle), its look kept. */
	static void restyle(ServerLevel level, AstralPlanets.Corpse c, RealmSeat.Seat s, Style style) {
		s.style = style;
		if (s.hall == null) return;
		buildAt(level, s.hall, style, false);
		applyLook(level, s, s.hallKept, c.seed());
	}

	/** Whether {@code pos} of {@code level} lies under a hall's barrier, and {@code p} isn't one it lets through (its keeper, creative). */
	static boolean protects(ServerLevel level, BlockPos pos, ServerPlayer p) {
		if (!ModDimensions.isCorpseRealm(level.dimension()) || p.isCreative()) return false;
		AstralPlanets.Corpse c = CorpseLand.at(pos.getX(), pos.getZ());
		if (c == null || !SacredMasters.hasSeat(c)) return false;
		RealmSeat.Seat s = CorpseUnrest.Data.get(level.getServer()).seats.get(c.index());
		if (s == null || s.hall == null || !guards(s.hall, pos)) return false;
		return !(s.keeper() == RealmSeat.PLAYER && p.getUUID().equals(s.player()));
	}

	/** Whether {@code pos} lies inside the barrier of the hall round {@code c}. */
	static boolean guards(BlockPos c, BlockPos pos) {
		int dy = pos.getY() - c.getY();
		return Math.abs(pos.getX() - c.getX()) <= GUARD && Math.abs(pos.getZ() - c.getZ()) <= GUARD && dy >= -GUARD_DOWN && dy <= GUARD_UP;
	}

	private static void set(ServerLevel level, BlockPos pos, BlockState state) {
		if (level.getBlockState(pos) != state) level.setBlock(pos, state, Block.UPDATE_CLIENTS);
	}

	/** The styles' words, for the commands. */
	static List<String> styleIds() {
		return Arrays.stream(Style.values()).map(Style::getId).toList();
	}

	static String words(Style style) {
		return style.getId().substring(0, 1).toUpperCase(Locale.ROOT) + style.getId().substring(1);
	}

	private MasterHall() {}
}
