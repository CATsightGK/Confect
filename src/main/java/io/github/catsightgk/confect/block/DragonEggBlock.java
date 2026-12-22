package io.github.catsightgk.confect.block;

import io.github.catsightgk.confect.block.entity.DragonEggBlockEntity;
import io.github.catsightgk.confect.registry.CCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

public class DragonEggBlock extends BaseEntityBlock implements EntityBlock {
    private static final DustParticleOptions HATCH_PARTICLE =
            new DustParticleOptions(new Vector3f(0.95F, 0.75F, 0.4F), 1.0F);

    public DragonEggBlock(Properties properties) {
        super(properties.randomTicks());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DragonEggBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(
                type, CCBlockEntities.DRAGON_EGG.get(), DragonEggBlockEntity::tick);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isRedstoneConductor(level, pos.below());
    }

    @Override
    public void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block block,
            BlockPos fromPos,
            boolean moving) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (DragonEggBlockEntity.hasSugarEssenceRing(level, pos)) {
            for (int i = 0; i < 7; i++) {
                double x = pos.getX() + 0.25 + random.nextDouble() * 0.5;
                double y = pos.getY() + 0.6 + random.nextDouble() * 0.4;
                double z = pos.getZ() + 0.25 + random.nextDouble() * 0.5;
                level.addParticle(HATCH_PARTICLE, x, y, z, 0.0, 0.0, 0.0);
            }
        }
    }
}
