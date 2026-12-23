package io.github.catsightgk.confect.client.extension;

import java.util.function.Supplier;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.client.extensions.common.IClientBlockExtensions;

public final class JellyBlockClientExtensions implements IClientBlockExtensions {
    private final Supplier<? extends ParticleOptions> fragmentParticle;

    public JellyBlockClientExtensions(Supplier<? extends ParticleOptions> fragmentParticle) {
        this.fragmentParticle = fragmentParticle;
    }

    @Override
    public boolean addDestroyEffects(
            BlockState state, Level level, BlockPos pos, ParticleEngine manager) {
        if (this.fragmentParticle == null) {
            return false;
        }
        ParticleOptions particle = this.fragmentParticle.get();
        if (particle == null) {
            return false;
        }
        for (AABB box : state.getShape(level, pos).toAabbs()) {
            int xSteps = Math.max(1, (int) Math.ceil((box.maxX - box.minX) * 4.0));
            int ySteps = Math.max(1, (int) Math.ceil((box.maxY - box.minY) * 4.0));
            int zSteps = Math.max(1, (int) Math.ceil((box.maxZ - box.minZ) * 4.0));

            for (int x = 0; x < xSteps; x++) {
                for (int y = 0; y < ySteps; y++) {
                    for (int z = 0; z < zSteps; z++) {
                        double localX = box.minX + (x + 0.5) * (box.maxX - box.minX) / xSteps;
                        double localY = box.minY + (y + 0.5) * (box.maxY - box.minY) / ySteps;
                        double localZ = box.minZ + (z + 0.5) * (box.maxZ - box.minZ) / zSteps;
                        double velocityX =
                                (localX - 0.5) * 0.16 + level.getRandom().nextGaussian() * 0.025;
                        double velocityY = 0.08 + level.getRandom().nextDouble() * 0.08;
                        double velocityZ =
                                (localZ - 0.5) * 0.16 + level.getRandom().nextGaussian() * 0.025;
                        level.addParticle(
                                particle,
                                pos.getX() + localX,
                                pos.getY() + localY,
                                pos.getZ() + localZ,
                                velocityX,
                                velocityY,
                                velocityZ);
                    }
                }
            }
        }

        return true;
    }
}
