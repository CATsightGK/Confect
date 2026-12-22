package io.github.catsightgk.confect.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WaferStickBlock extends RotatedPillarBlock {
    private static final VoxelShape SHAPE =
            Shapes.join(
                    Shapes.join(
                            box(3.0, 0.0, 13.0, 13.0, 16.0, 16.0),
                            box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0),
                            BooleanOp.OR),
                    Shapes.join(
                            box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0),
                            box(3.0, 0.0, 0.0, 13.0, 16.0, 3.0),
                            BooleanOp.OR),
                    BooleanOp.OR);

    public WaferStickBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacentState, Direction side) {
        return adjacentState.is(this) || super.skipRendering(state, adjacentState, side);
    }
}
