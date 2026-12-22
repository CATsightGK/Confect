package io.github.catsightgk.confect.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** A gelato block that settles into a rounded, supported scoop on a waffle tray. */
public final class GelatoScoopBlock extends Block {
    public static final BooleanProperty ON_TRAY = BooleanProperty.create("on_tray");

    public GelatoScoopBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(ON_TRAY, false));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState()
                .setValue(
                        ON_TRAY,
                        isTray(context.getLevel().getBlockState(context.getClickedPos().below())));
    }

    @Override
    public BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos) {
        if (direction == Direction.DOWN) {
            return state.setValue(ON_TRAY, isTray(neighborState));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ON_TRAY);
    }

    private static boolean isTray(BlockState state) {
        return state.getBlock() instanceof WaffleConeBlock;
    }
}
