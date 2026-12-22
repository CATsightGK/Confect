package io.github.catsightgk.confect.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PorousBiscuitSliceBlock extends Block implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape SHAPE =
            Shapes.or(
                            box(1.0, 0.0, 1.0, 15.0, 1.0, 15.0),
                            box(0.25, 1.0, 0.25, 15.75, 2.0, 15.75),
                            box(1.0, 2.0, 1.0, 15.0, 3.0, 15.0),
                            box(0.0, 0.25, 1.0, 1.0, 2.75, 3.0),
                            box(0.0, 0.25, 5.0, 1.0, 2.75, 7.0),
                            box(0.0, 0.25, 9.0, 1.0, 2.75, 11.0),
                            box(0.0, 0.25, 13.0, 1.0, 2.75, 15.0),
                            box(1.0, 0.25, 15.0, 3.0, 2.75, 16.0),
                            box(5.0, 0.25, 15.0, 7.0, 2.75, 16.0),
                            box(9.0, 0.25, 15.0, 11.0, 2.75, 16.0),
                            box(13.0, 0.25, 15.0, 15.0, 2.75, 16.0),
                            box(15.0, 0.25, 13.0, 16.0, 2.75, 15.0),
                            box(15.0, 0.25, 9.0, 16.0, 2.75, 11.0),
                            box(15.0, 0.25, 5.0, 16.0, 2.75, 7.0),
                            box(15.0, 0.25, 1.0, 16.0, 2.75, 3.0),
                            box(13.0, 0.25, 0.0, 15.0, 2.75, 1.0),
                            box(9.0, 0.25, 0.0, 11.0, 2.75, 1.0),
                            box(5.0, 0.25, 0.0, 7.0, 2.75, 1.0),
                            box(1.0, 0.25, 0.0, 3.0, 2.75, 1.0))
                    .optimize();

    public PorousBiscuitSliceBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, false));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return this.defaultBlockState().setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    public BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED)
                ? Fluids.WATER.getSource(false)
                : super.getFluidState(state);
    }

    @Override
    public VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED);
    }
}
