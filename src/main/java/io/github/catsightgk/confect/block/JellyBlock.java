package io.github.catsightgk.confect.block;

import io.github.catsightgk.confect.entity.PurpleJellyStuckEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class JellyBlock extends Block {
    public static final double PURPLE_JUMP_STRENGTH = 2.1;
    private final double jump;

    public JellyBlock(double jump, Properties properties) {
        super(properties);
        this.jump = jump;
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.jump == -1.0
                ? super.getCollisionShape(state, level, pos, context)
                : box(0.0, 0.0, 0.0, 16.0, 15.92, 16.0);
    }

    @Override
    public void fallOn(
            Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        if ((this.jump == -1.0 || this.jump == PURPLE_JUMP_STRENGTH)
                && entity instanceof LivingEntity) {
            entity.resetFallDistance();
            if (entity instanceof PurpleJellyStuckEntity stuckEntity) {
                stuckEntity.confect$setPurpleJellyStuck();
            }
        } else {
            super.fallOn(level, state, pos, entity, fallDistance);
        }
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (this.jump != -1.0 && entity instanceof LivingEntity && !entity.isShiftKeyDown()) {
            Vec3 movement = entity.getDeltaMovement();
            if (movement.y <= 0.0) {
                entity.setDeltaMovement(movement.x, movement.y + this.jump, movement.z);
                if (this.jump == 1.0) {
                    Vec3 bounced = entity.getDeltaMovement();
                    entity.setDeltaMovement(
                            Math.abs(bounced.x) < 0.25 ? bounced.x * 4.0 : bounced.x,
                            bounced.y,
                            Math.abs(bounced.z) < 0.25 ? bounced.z * 4.0 : bounced.z);
                }

                entity.resetFallDistance();
                entity.hasImpulse = true;
            }
        }
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacentState, Direction side) {
        return adjacentState.is(this) || super.skipRendering(state, adjacentState, side);
    }
}
