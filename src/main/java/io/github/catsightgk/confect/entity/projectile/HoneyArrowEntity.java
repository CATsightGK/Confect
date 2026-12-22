package io.github.catsightgk.confect.entity.projectile;

import io.github.catsightgk.confect.entity.CandyStuckProjectileCarrier;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import io.github.catsightgk.confect.registry.CCMobEffects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class HoneyArrowEntity extends AbstractArrow {
    private static final double CROSSBOW_DAMAGE_MULTIPLIER = 1.75;
    private static final int BOSS_SUGUARD_GROUND_DESPAWN_TICKS = 200;
    private static final int HONEY_GLUE_DURATION_TICKS = 100;
    private boolean crossbowDamageApplied;
    private boolean honeyGlue;
    private boolean bossSuguardProjectile;
    private int bossSuguardGroundTicks;

    public HoneyArrowEntity(EntityType<? extends HoneyArrowEntity> entityType, Level level) {
        super(entityType, level);
    }

    public HoneyArrowEntity(Level level, LivingEntity owner) {
        super(CCEntityTypes.HONEY_ARROW.get(), owner, level);
    }

    public HoneyArrowEntity(Level level, double x, double y, double z) {
        super(CCEntityTypes.HONEY_ARROW.get(), x, y, z, level);
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(CCItems.HONEY_ARROW.get());
    }

    public void setHoneyGlue(boolean honeyGlue) {
        this.honeyGlue = honeyGlue;
    }

    public void markBossSuguardProjectile() {
        this.bossSuguardProjectile = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.bossSuguardProjectile) {
            if (this.inGround) {
                if (++this.bossSuguardGroundTicks >= 200) {
                    this.discard();
                    return;
                }
            } else {
                this.bossSuguardGroundTicks = 0;
            }
        }

        if (!this.inGround && !this.isInWater() && this.isInFluidType()) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
        }
    }

    @Override
    protected float getWaterInertia() {
        return 0.6F;
    }

    @Override
    protected void doPostHurtEffects(LivingEntity living) {
        super.doPostHurtEffects(living);
        if (!this.level().isClientSide && this.honeyGlue) {
            living.addEffect(
                    new MobEffectInstance(CCMobEffects.HONEY_GLUE.get(), 100),
                    this.getEffectSource());
        }

        if (!this.level().isClientSide
                && this.getPierceLevel() <= 0
                && living instanceof CandyStuckProjectileCarrier carrier) {
            living.setArrowCount(Math.max(0, living.getArrowCount() - 1));
            carrier.confect$setHoneyArrowCount(carrier.confect$getHoneyArrowCount() + 1);
        }
    }

    @Override
    public void setShotFromCrossbow(boolean shotFromCrossbow) {
        super.setShotFromCrossbow(shotFromCrossbow);
        if (shotFromCrossbow && !this.crossbowDamageApplied) {
            this.setBaseDamage(this.getBaseDamage() * 1.75);
            this.crossbowDamageApplied = true;
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("HoneyGlue", this.honeyGlue);
        tag.putBoolean("CrossbowDamageApplied", this.crossbowDamageApplied);
        tag.putBoolean("BossSuguardProjectile", this.bossSuguardProjectile);
        tag.putInt("BossSuguardGroundTicks", this.bossSuguardGroundTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.honeyGlue =
                tag.getBoolean("HoneyGlue") || tag.getBoolean("Propolis") || tag.getBoolean("Slow");
        this.crossbowDamageApplied = tag.getBoolean("CrossbowDamageApplied");
        this.bossSuguardProjectile = tag.getBoolean("BossSuguardProjectile");
        this.bossSuguardGroundTicks = tag.getInt("BossSuguardGroundTicks");
    }
}
