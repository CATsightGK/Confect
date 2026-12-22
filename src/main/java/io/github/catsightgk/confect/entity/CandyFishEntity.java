package io.github.catsightgk.confect.entity;

import io.github.catsightgk.confect.registry.CCItems;
import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.animal.AbstractSchoolingFish;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;

public class CandyFishEntity extends AbstractSchoolingFish {
    private static final int SURFACE_FLUID_CHECK_INTERVAL = 5;
    public float current;
    @Nullable private BlockPos cachedSurfaceCheckPos;
    private int surfaceFluidCheckCooldown;
    private boolean cachedWaterAbove;

    public CandyFishEntity(EntityType<? extends CandyFishEntity> type, Level level) {
        super(type, level);
    }

    public static Builder createAttributes() {
        return AbstractSchoolingFish.createAttributes()
                .add(Attributes.MAX_HEALTH, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 2.0);
    }

    public static boolean canSpawn(
            EntityType<CandyFishEntity> type,
            LevelAccessor level,
            MobSpawnType reason,
            BlockPos pos,
            RandomSource random) {
        return WaterAnimal.checkSurfaceWaterAnimalSpawnRules(type, level, reason, pos, random);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new CandyFishEntity.StayBelowSurfaceGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            this.current += 0.2F;
        } else if (!this.isInWater()) {
            this.cachedSurfaceCheckPos = null;
            this.surfaceFluidCheckCooldown = 0;
        } else {
            BlockPos currentPos = this.blockPosition();
            if (currentPos.equals(this.cachedSurfaceCheckPos)
                    && this.surfaceFluidCheckCooldown > 0) {
                this.surfaceFluidCheckCooldown--;
            } else {
                this.cachedSurfaceCheckPos = currentPos.immutable();
                this.cachedWaterAbove =
                        this.level().getFluidState(currentPos.above()).is(FluidTags.WATER);
                this.surfaceFluidCheckCooldown = 4;
            }

            if (!this.cachedWaterAbove) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.04, 0.0));
            }
        }
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isEffectiveAi() && this.isInWater()) {
            this.moveRelative(0.01F, travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
        } else {
            super.travel(travelVector);
        }
    }

    @Override
    public ItemStack getBucketItemStack() {
        return ItemStack.EMPTY;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.COD_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.COD_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.COD_DEATH;
    }

    @Override
    protected SoundEvent getFlopSound() {
        return SoundEvents.COD_FLOP;
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        this.spawnAtLocation(CCItems.CRANBERRY_FISH.get());
        int scales = this.random.nextInt(3);

        for (int i = 0; i < scales; i++) {
            this.spawnAtLocation(CCItems.CRANBERRY_SCALE.get());
        }

        if (this.random.nextInt(50) == 0) {
            this.spawnAtLocation(CCItems.CRANBERRY_EMBLEM.get());
        }
    }

    private static final class StayBelowSurfaceGoal extends Goal {
        private final CandyFishEntity fish;
        private Vec3 target;

        private StayBelowSurfaceGoal(CandyFishEntity fish) {
            this.fish = fish;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.fish.isInWater() && this.fish.getRandom().nextInt(12) == 0) {
                this.target = this.findSubmergedTarget();
                return this.target != null;
            } else {
                return false;
            }
        }

        @Override
        public boolean canContinueToUse() {
            return this.target != null
                    && this.fish.isInWater()
                    && !this.fish.getNavigation().isDone();
        }

        @Override
        public void start() {
            this.fish.getNavigation().moveTo(this.target.x, this.target.y, this.target.z, 1.0);
        }

        @Override
        public void stop() {
            this.target = null;
        }

        private Vec3 findSubmergedTarget() {
            BlockPos origin = this.fish.blockPosition();

            for (int tries = 0; tries < 12; tries++) {
                int x = origin.getX() + this.fish.getRandom().nextInt(17) - 8;
                int z = origin.getZ() + this.fish.getRandom().nextInt(17) - 8;
                int y = origin.getY() + this.fish.getRandom().nextInt(7) - 5;
                BlockPos pos = new BlockPos(x, Math.max(46, Math.min(59, y)), z);
                if (this.isGoodWater(pos)) {
                    return Vec3.atCenterOf(pos);
                }
            }

            BlockPos down = origin.below(2);
            return this.isGoodWater(down) ? Vec3.atCenterOf(down) : null;
        }

        private boolean isGoodWater(BlockPos pos) {
            return this.fish.level().getFluidState(pos).is(FluidTags.WATER)
                    && this.fish.level().getFluidState(pos.above()).is(FluidTags.WATER)
                    && this.fish.level().getFluidState(pos.above(2)).is(FluidTags.WATER);
        }
    }
}
