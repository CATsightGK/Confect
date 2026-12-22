package io.github.catsightgk.confect.block;

import io.github.catsightgk.confect.entity.NougatGolemEntity;
import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;

public class NougatHeadBlock extends FacingModelBlock {
    public NougatHeadBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void onPlace(
            BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        if (!level.isClientSide && !moving && level instanceof ServerLevel serverLevel) {
            if (isNougatBody(level.getBlockState(pos.below()))
                    && isNougatBody(level.getBlockState(pos.below(2)))) {
                int bodySegments = 0;

                for (BlockPos cursor = pos.below();
                        cursor.getY() > level.getMinBuildHeight()
                                && isNougatBody(level.getBlockState(cursor));
                        cursor = cursor.below()) {
                    level.removeBlock(cursor, false);
                    bodySegments++;
                }

                level.removeBlock(pos, false);
                NougatGolemEntity base = CCEntityTypes.NOUGAT_GOLEM.get().create(serverLevel);
                if (base != null) {
                    base.moveTo(
                            pos.getX() + 0.5,
                            pos.getY() - bodySegments,
                            pos.getZ() + 0.5,
                            state.getValue(FACING).toYRot(),
                            0.0F);
                    serverLevel.addFreshEntity(base);
                    NougatGolemEntity.createStack(serverLevel, base, bodySegments);
                }
            }
        }
    }

    private static boolean isNougatBody(BlockState state) {
        return state.is(CCBlocks.NOUGAT_BLOCK.get())
                || state.is(CCBlocks.CHISELED_NOUGAT_BLOCK.get())
                || state.is(CCBlocks.SQUARE_PATTERN_NOUGAT_BLOCK.get());
    }
}
