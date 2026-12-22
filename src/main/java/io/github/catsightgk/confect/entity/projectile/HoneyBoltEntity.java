package io.github.catsightgk.confect.entity.projectile;

import io.github.catsightgk.confect.entity.CandyStuckProjectileCarrier;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class HoneyBoltEntity extends AbstractArrow {
    private static final double CROSSBOW_DAMAGE = 4.0;

    public HoneyBoltEntity(EntityType<? extends HoneyBoltEntity> entityType, Level level) {
        super(entityType, level);
        this.setBaseDamage(4.0);
    }

    public HoneyBoltEntity(Level level, LivingEntity owner) {
        super(CCEntityTypes.HONEY_BOLT.get(), owner, level);
        this.setBaseDamage(4.0);
    }

    public HoneyBoltEntity(Level level, double x, double y, double z) {
        super(CCEntityTypes.HONEY_BOLT.get(), x, y, z, level);
        this.setBaseDamage(4.0);
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(CCItems.HONEY_BOLT.get());
    }

    @Override
    public void tick() {
        super.tick();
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
        if (!this.level().isClientSide
                && this.getPierceLevel() <= 0
                && living instanceof CandyStuckProjectileCarrier carrier) {
            living.setArrowCount(Math.max(0, living.getArrowCount() - 1));
            carrier.confect$setHoneyBoltCount(carrier.confect$getHoneyBoltCount() + 1);
        }
    }
}
