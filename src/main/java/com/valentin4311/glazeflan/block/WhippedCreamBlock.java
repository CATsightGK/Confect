package com.valentin4311.glazeflan.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class WhippedCreamBlock extends Block {
    // Powder snow uses 0.9 horizontally and 1.5 vertically.
    private static final Vec3 STUCK_SPEED = new Vec3(0.9F, 3.0, 0.9F);

    public WhippedCreamBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!entity.blockPosition().equals(pos)) {
            return;
        }
        entity.makeStuckInBlock(state, STUCK_SPEED);

        double feetY = entity.getY();
        if (feetY < entity.yOld && feetY >= pos.getY() + 0.45 && level instanceof ServerLevel server) {
            BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK, state);
            RandomSource random = level.getRandom();
            for (int i = 0; i < 3; i++) {
                double dx = (random.nextDouble() - 0.5) * 0.32;
                double dz = (random.nextDouble() - 0.5) * 0.32;
                server.sendParticles(particle, entity.getX() + dx, pos.getY() + 1.0, entity.getZ() + dz,
                        0, dx * 0.35, 0.065 + random.nextDouble() * 0.045, dz * 0.35, 1.0);
            }
        }
    }
}
