package com.example.defyingtheheavens;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The true-name stele before a Master's Hall (the Astral brief's Part G, §8.3: the realm shows its true name on a stele): two blocks of white
 * stone on a calcite base with a pale-gold cap (each half's model inside its own block: a piece standing out of a block is lit wrongly, black,
 * under Sodium), its face toward its facing. Its lower half's block entity knows its realm; the client draws the realm's true name in gold on
 * its face once the true name is known (TrueNameSteleRenderer), the face bare before. Never broken; no item.
 */
public class TrueNameSteleBlock extends HorizontalDirectionalBlock implements EntityBlock {
	public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
	private static final VoxelShape ALONG_X = Block.box(2, 0, 5, 14, 16, 11), ALONG_Z = Block.box(5, 0, 2, 11, 16, 14);
	private static final VoxelShape TOP_X = Block.box(1, 0, 4, 15, 9, 12), TOP_Z = Block.box(4, 0, 1, 12, 9, 15);

	public TrueNameSteleBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH).setValue(HALF, DoubleBlockHalf.LOWER));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, HALF);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		boolean alongX = state.getValue(FACING).getAxis() == Direction.Axis.Z;
		if (state.getValue(HALF) == DoubleBlockHalf.UPPER) return alongX ? TOP_X : TOP_Z;
		return alongX ? ALONG_X : ALONG_Z;
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return state.getValue(HALF) == DoubleBlockHalf.LOWER ? new TrueNameSteleBlockEntity(pos, state) : null;
	}
}
