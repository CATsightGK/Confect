package io.github.catsightgk.confect.block;

import io.github.catsightgk.confect.registry.CCBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CherryBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    private static final VoxelShape UP_SHAPE = Block.box(4.8, 9.6, 4.8, 11.2, 16.0, 11.2);
    private static final VoxelShape DOWN_SHAPE = Block.box(4.8, 0.0, 4.8, 11.2, 6.4, 11.2);
    private static final VoxelShape NORTH_SHAPE = Block.box(4.8, 4.8, 0.0, 11.2, 11.2, 6.4);
    private static final VoxelShape SOUTH_SHAPE = Block.box(4.8, 4.8, 9.6, 11.2, 11.2, 16.0);
    private static final VoxelShape WEST_SHAPE = Block.box(0.0, 4.8, 4.8, 6.4, 11.2, 11.2);
    private static final VoxelShape EAST_SHAPE = Block.box(9.6, 4.8, 4.8, 16.0, 11.2, 11.2);

    public CherryBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        if (face == Direction.DOWN
                && isValidLeafSupport(context.getLevel().getBlockState(context.getClickedPos()))) {
            return this.defaultBlockState().setValue(FACING, Direction.UP);
        } else {
            return !face.getAxis().isVertical()
                            && isValidSideSupport(
                                    context.getLevel().getBlockState(context.getClickedPos()))
                    ? this.defaultBlockState().setValue(FACING, face.getOpposite())
                    : null;
        }
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction supportDirection = state.getValue(FACING);
        BlockPos supportPos = pos.relative(supportDirection);
        BlockState supportState = level.getBlockState(supportPos);
        return supportDirection == Direction.UP
                ? isValidLeafSupport(supportState)
                : supportDirection.getAxis().isHorizontal() && isValidSideSupport(supportState);
    }

    @Override
    public BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos) {
        return direction == state.getValue(FACING) && !this.canSurvive(state, level, pos)
                ? Blocks.AIR.defaultBlockState()
                : state;
    }

    @Override
    public VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state.getValue(FACING));
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state.getValue(FACING));
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    private static VoxelShape shapeFor(Direction direction) {
        return switch (direction) {
            case DOWN -> DOWN_SHAPE;
            case NORTH -> NORTH_SHAPE;
            case SOUTH -> SOUTH_SHAPE;
            case WEST -> WEST_SHAPE;
            case EAST -> EAST_SHAPE;
            default -> UP_SHAPE;
        };
    }

    public static boolean isValidSideSupport(BlockState state) {
        return state.is(CCBlocks.MARSHMALLOW_LOG.get())
                || state.is(CCBlocks.MARSHMALLOW_LOG_DARK.get())
                || state.is(CCBlocks.MARSHMALLOW_LOG_LIGHT.get());
    }

    public static boolean isValidLeafSupport(BlockState state) {
        return state.is(CCBlocks.CANDY_LEAVES.get())
                || state.is(CCBlocks.CANDY_LEAVES_DARK.get())
                || state.is(CCBlocks.CANDY_LEAVES_LIGHT.get())
                || state.is(CCBlocks.CANDY_LEAVES_CHERRY.get())
                || state.is(CCBlocks.CANDY_LEAVES_ENCHANT.get());
    }
}
