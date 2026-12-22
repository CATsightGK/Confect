package io.github.catsightgk.confect.entity.projectile;

import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class ThrownForkEntity extends AbstractArrow {
    private static final EntityDataAccessor<ItemStack> FORK_STACK =
            SynchedEntityData.defineId(ThrownForkEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Boolean> EMBEDDED_IN_BLOCK =
            SynchedEntityData.defineId(ThrownForkEntity.class, EntityDataSerializers.BOOLEAN);
    private float bonusDamage;
    private boolean dealtDamage;

    public ThrownForkEntity(EntityType<? extends ThrownForkEntity> entityType, Level level) {
        super(entityType, level);
        this.setBaseDamage(8.0);
    }

    public ThrownForkEntity(Level level, LivingEntity owner, ItemStack stack) {
        super(CCEntityTypes.THROWN_FORK.get(), owner, level);
        this.setBaseDamage(8.0);
        this.setForkStack(stack);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(FORK_STACK, new ItemStack(CCItems.FORK.get()));
        this.entityData.define(EMBEDDED_IN_BLOCK, false);
    }

    @Override
    protected ItemStack getPickupItem() {
        return this.getForkStack().copy();
    }

    @Override
    public void tick() {
        if (this.inGroundTime > 4) {
            this.dealtDamage = true;
        }

        super.tick();
        this.applyNonWaterFluidDrag();
    }

    @Override
    protected EntityHitResult findHitEntity(Vec3 start, Vec3 end) {
        return this.dealtDamage ? null : super.findHitEntity(start, end);
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        Entity target = hitResult.getEntity();
        float damage = (float) this.getBaseDamage();
        if (target instanceof LivingEntity livingTarget) {
            damage +=
                    EnchantmentHelper.getDamageBonus(
                            this.getForkStack(), livingTarget.getMobType());
        }

        Entity owner = this.getOwner();
        this.dealtDamage = true;
        boolean hurt =
                target.hurt(
                        this.damageSources().trident(this, (Entity) (owner == null ? this : owner)),
                        damage);
        if (hurt && target instanceof LivingEntity livingTarget) {
            if (!(target instanceof EnderMan) && owner instanceof LivingEntity livingOwner) {
                EnchantmentHelper.doPostHurtEffects(livingTarget, livingOwner);
                EnchantmentHelper.doPostDamageEffects(livingOwner, livingTarget);
            }

            if (!(target instanceof EnderMan)) {
                this.doPostHurtEffects(livingTarget);
            }
        }

        this.setDeltaMovement(this.getDeltaMovement().multiply(-0.01, -0.1, -0.01));
        this.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 1.0F);
    }

    @Override
    protected void onHitBlock(BlockHitResult hitResult) {
        super.onHitBlock(hitResult);
        this.entityData.set(EMBEDDED_IN_BLOCK, true);
        this.setSoundEvent(SoundEvents.TRIDENT_HIT_GROUND);
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }

    @Override
    protected float getWaterInertia() {
        return 0.6F;
    }

    private void applyNonWaterFluidDrag() {
        if (!this.inGround && !this.isInWater() && this.isInFluidType()) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
        }
    }

    public ItemStack getForkStack() {
        ItemStack stack = this.entityData.get(FORK_STACK);
        return stack.isEmpty() ? new ItemStack(CCItems.FORK.get()) : stack;
    }

    public boolean isEmbeddedInBlock() {
        return this.entityData.get(EMBEDDED_IN_BLOCK);
    }

    public void setBonusDamage(float bonusDamage) {
        this.bonusDamage = Math.max(0.0F, bonusDamage);
        this.setBaseDamage(8.0 + this.bonusDamage);
    }

    private void setForkStack(ItemStack stack) {
        ItemStack copy = stack.copy();
        copy.setCount(1);
        this.entityData.set(FORK_STACK, copy);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("Fork", this.getForkStack().save(new CompoundTag()));
        tag.putFloat("BonusDamage", this.bonusDamage);
        tag.putBoolean("DealtDamage", this.dealtDamage);
        tag.putBoolean("EmbeddedInBlock", this.isEmbeddedInBlock());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Fork", 10)) {
            this.setForkStack(ItemStack.of(tag.getCompound("Fork")));
        }

        if (tag.contains("BonusDamage")) {
            this.setBonusDamage(tag.getFloat("BonusDamage"));
        }

        this.dealtDamage = tag.getBoolean("DealtDamage");
        this.entityData.set(
                EMBEDDED_IN_BLOCK,
                tag.contains("EmbeddedInBlock")
                        ? tag.getBoolean("EmbeddedInBlock")
                        : this.inGround);
    }
}
