package io.github.catsightgk.confect.block;

import io.github.catsightgk.confect.registry.CCBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class MintPlantBlock extends SeaweedBlock {
    public MintPlantBlock(BlockBehaviour.Properties properties) {
        super(false, properties);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (!level.getBlockState(pos.below()).is(CCBlocks.FLOUR.get())
                || !level.getFluidState(pos).is(FluidTags.WATER)
                || !level.getFluidState(pos.above()).is(FluidTags.WATER)) {
            return false;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighbor = level.getBlockState(neighborPos);
            if (!neighbor.getFluidState().is(FluidTags.WATER)
                    && !neighbor.isSolidRender(level, neighborPos)) {
                return false;
            }
        }
        return true;
    }
}
