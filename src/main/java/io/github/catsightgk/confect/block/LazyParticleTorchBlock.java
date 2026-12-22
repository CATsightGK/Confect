package io.github.catsightgk.confect.block;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;

public class LazyParticleTorchBlock extends TorchBlock {
    private final Supplier<? extends ParticleOptions> particleSupplier;

    public LazyParticleTorchBlock(
            Properties properties, Supplier<? extends ParticleOptions> particleSupplier) {
        super(properties, ParticleTypes.FLAME);
        this.particleSupplier = particleSupplier;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.7;
        double z = pos.getZ() + 0.5;
        level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.0, 0.0);
        level.addParticle(this.particleSupplier.get(), x, y, z, 0.0, 0.0, 0.0);
    }

    public static class Wall extends WallTorchBlock {
        private final Supplier<? extends ParticleOptions> particleSupplier;

        public Wall(Properties properties, Supplier<? extends ParticleOptions> particleSupplier) {
            super(properties, ParticleTypes.FLAME);
            this.particleSupplier = particleSupplier;
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            Direction direction = state.getValue(FACING).getOpposite();
            double x = pos.getX() + 0.5 + 0.27 * direction.getStepX();
            double y = pos.getY() + 0.92;
            double z = pos.getZ() + 0.5 + 0.27 * direction.getStepZ();
            level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.0, 0.0);
            level.addParticle(this.particleSupplier.get(), x, y, z, 0.0, 0.0, 0.0);
        }
    }
}
