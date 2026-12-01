package com.example.defyingtheheavens;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A corpse realm's Seat (the Astral brief's Part G, §8.1; MasterHall builds it on its dais): a throne of white jade with pale-gold arms, two
 * blocks tall (each half's model inside its own block: a piece standing out of a block is lit wrongly, black, under Sodium), lit while the
 * realm is kept, dark while it isn't. Used (either half): an empty Seat begins the Seating rite (RealmSeat#take), one offered or handed to
 * the one using it is accepted (RealmSeat#accept), its keeper sees the Seat's state (G2b's screen replaces that). Never broken (the hall's
 * barrier, and it's as hard as bedrock); no item.
 */
public class SacredSeatBlock extends HorizontalDirectionalBlock {
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
	/** Its base and seat (its front, where one sits, toward its facing), and its back by facing (north, east, south, west), low and high. */
	private static final VoxelShape BASE = Block.box(1, 0, 1, 15, 7, 15);
	private static final VoxelShape[] BACK = {Block.box(2, 7, 12, 14, 16, 15), Block.box(1, 7, 2, 4, 16, 14), Block.box(2, 7, 1, 14, 16, 4),
			Block.box(12, 7, 2, 15, 16, 14)};
	private static final VoxelShape[] TOP = {Block.box(1, 0, 11, 15, 9, 15), Block.box(1, 0, 1, 5, 9, 15), Block.box(1, 0, 1, 15, 9, 5),
			Block.box(11, 0, 1, 15, 9, 15)};

	public SacredSeatBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH).setValue(LIT, false).setValue(HALF, DoubleBlockHalf.LOWER));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, LIT, HALF);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		int i = switch (state.getValue(FACING)) {
			case EAST -> 1;
			case SOUTH -> 2;
			case WEST -> 3;
			default -> 0;
		};
		return state.getValue(HALF) == DoubleBlockHalf.UPPER ? TOP[i] : Shapes.or(BASE, BACK[i]);
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (level.isClientSide) return InteractionResult.SUCCESS;
		if (hand != InteractionHand.MAIN_HAND || !(player instanceof ServerPlayer p)) return InteractionResult.PASS;
		RealmSeat.useSeat(p);
		return InteractionResult.CONSUME;
	}
}
