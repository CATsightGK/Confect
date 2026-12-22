package io.github.catsightgk.confect.mixin;

import io.github.catsightgk.confect.entity.CandyStuckProjectileCarrier;
import io.github.catsightgk.confect.entity.PropolisSurfaceCarrier;
import io.github.catsightgk.confect.registry.CCFluids;
import io.github.catsightgk.confect.registry.CCMobEffects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin
        implements CandyStuckProjectileCarrier, PropolisSurfaceCarrier {
    private static final double MAX_CHOCOLATE_SURFACE_DEPTH = 0.35;
    private static final float MIN_MOVEMENT_INPUT = 0.01F;
    private static final int STUCK_PROJECTILE_LIFETIME = 1200;

    @Unique
    private static final EntityDataAccessor<Integer> CONFECT_HONEY_ARROWS =
            SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.INT);

    @Unique
    private static final EntityDataAccessor<Integer> CONFECT_HONEY_BOLTS =
            SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.INT);

    @Unique
    private static final EntityDataAccessor<Boolean> CONFECT_PROPOLIS_SURFACE =
            SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.BOOLEAN);

    @Unique private int confect$removeStuckProjectileTime;
    @Unique private boolean confect$hasStuckProjectiles;

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void confect$defineStuckProjectileData(CallbackInfo callback) {
        LivingEntity entity = (LivingEntity) (Object) this;
        entity.getEntityData().define(CONFECT_HONEY_ARROWS, 0);
        entity.getEntityData().define(CONFECT_HONEY_BOLTS, 0);
        entity.getEntityData().define(CONFECT_PROPOLIS_SURFACE, false);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void confect$tickStuckProjectiles(CallbackInfo callback) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!entity.level().isClientSide) {
            boolean hasPropolis = entity.hasEffect(CCMobEffects.HONEY_GLUE.get());
            if (this.confect$hasPropolisSurface() != hasPropolis) {
                entity.getEntityData().set(CONFECT_PROPOLIS_SURFACE, hasPropolis);
            }

            if (this.confect$hasStuckProjectiles) {
                int arrowCount = this.confect$getHoneyArrowCount();
                int boltCount = this.confect$getHoneyBoltCount();
                if (arrowCount + boltCount <= 0) {
                    this.confect$hasStuckProjectiles = false;
                    this.confect$removeStuckProjectileTime = 0;
                } else {
                    if (++this.confect$removeStuckProjectileTime >= 1200) {
                        this.confect$removeStuckProjectileTime = 0;
                        if (arrowCount > 0) {
                            this.confect$setHoneyArrowCount(arrowCount - 1);
                        } else {
                            this.confect$setHoneyBoltCount(boltCount - 1);
                        }
                    }
                }
            }
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void confect$saveStuckProjectiles(CompoundTag tag, CallbackInfo callback) {
        int arrowCount = this.confect$getHoneyArrowCount();
        int boltCount = this.confect$getHoneyBoltCount();
        if (arrowCount > 0) {
            tag.putInt("ConfectHoneyArrows", arrowCount);
        }

        if (boltCount > 0) {
            tag.putInt("ConfectHoneyBolts", boltCount);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void confect$loadStuckProjectiles(CompoundTag tag, CallbackInfo callback) {
        this.confect$setHoneyArrowCount(tag.getInt("ConfectHoneyArrows"));
        this.confect$setHoneyBoltCount(tag.getInt("ConfectHoneyBolts"));
    }

    @Override
    public int confect$getHoneyArrowCount() {
        return ((LivingEntity) (Object) this).getEntityData().get(CONFECT_HONEY_ARROWS);
    }

    @Override
    public void confect$setHoneyArrowCount(int count) {
        int clampedCount = Math.max(0, count);
        ((LivingEntity) (Object) this).getEntityData().set(CONFECT_HONEY_ARROWS, clampedCount);
        this.confect$hasStuckProjectiles = clampedCount > 0 || this.confect$getHoneyBoltCount() > 0;
    }

    @Override
    public int confect$getHoneyBoltCount() {
        return ((LivingEntity) (Object) this).getEntityData().get(CONFECT_HONEY_BOLTS);
    }

    @Override
    public void confect$setHoneyBoltCount(int count) {
        int clampedCount = Math.max(0, count);
        ((LivingEntity) (Object) this).getEntityData().set(CONFECT_HONEY_BOLTS, clampedCount);
        this.confect$hasStuckProjectiles =
                clampedCount > 0 || this.confect$getHoneyArrowCount() > 0;
    }

    @Override
    public boolean confect$hasPropolisSurface() {
        return ((LivingEntity) (Object) this).getEntityData().get(CONFECT_PROPOLIS_SURFACE);
    }

    @Inject(method = "canStandOnFluid", at = @At("HEAD"), cancellable = true)
    private void confect$walkOnChocolateWhileMoving(
            FluidState fluidState, CallbackInfoReturnable<Boolean> callback) {
        if (fluidState.getFluidType() == CCFluids.LIQUID_CHOCOLATE_TYPE.get()) {
            LivingEntity entity = (LivingEntity) (Object) this;
            if (entity instanceof Player player
                    && !player.isShiftKeyDown()
                    && !player.isSwimming()
                    && player.getEyeInFluidType() != CCFluids.LIQUID_CHOCOLATE_TYPE.get()
                    && !(player.getFluidTypeHeight(CCFluids.LIQUID_CHOCOLATE_TYPE.get()) > 0.35)) {
                if (Math.abs(player.xxa) > 0.01F || Math.abs(player.zza) > 0.01F) {
                    callback.setReturnValue(true);
                }
            }
        }
    }
}
