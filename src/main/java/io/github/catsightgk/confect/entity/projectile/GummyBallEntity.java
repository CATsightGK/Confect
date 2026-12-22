package io.github.catsightgk.confect.entity.projectile;

import io.github.catsightgk.confect.entity.BasicCandySpiderEntity;
import io.github.catsightgk.confect.entity.monster.jelly.BasicCandySlimeEntity;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

public class GummyBallEntity extends ThrowableItemProjectile {
    public static final int LEMON_JELLY_VISUAL = 101;
    public static final int RASPBERRY_JELLY_VISUAL = 102;
    public static final int MINT_JELLY_VISUAL = 103;
    public static final int PEZ_JELLY_VISUAL = 104;
    public static final int CARAMEL_KING_JELLY_VISUAL = 105;
    public static final int STRAWBERRY_QUEEN_JELLY_VISUAL = 106;
    private static final EntityDataAccessor<Integer> POWER =
            SynchedEntityData.defineId(GummyBallEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> VISUAL_VARIANT =
            SynchedEntityData.defineId(GummyBallEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> BONUS_DAMAGE =
            SynchedEntityData.defineId(GummyBallEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> BOSS_BEETLE_PROJECTILE =
            SynchedEntityData.defineId(GummyBallEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> AIR_STATE =
            SynchedEntityData.defineId(GummyBallEntity.class, EntityDataSerializers.INT);

    public GummyBallEntity(EntityType<? extends GummyBallEntity> entityType, Level level) {
        super(entityType, level);
    }

    public GummyBallEntity(Level level, LivingEntity owner, int power) {
        super(CCEntityTypes.GUMMY_BALL.get(), owner, level);
        this.setPower(power);
    }

    public GummyBallEntity(Level level, double x, double y, double z) {
        super(CCEntityTypes.GUMMY_BALL.get(), x, y, z, level);
    }

    public void setPower(int power) {
        this.entityData.set(POWER, power);
    }

    public int getPower() {
        return this.entityData.get(POWER);
    }

    public void setVisualVariant(int variant) {
        if (variant >= 101 && variant <= 106) {
            this.entityData.set(VISUAL_VARIANT, variant);
        } else {
            this.entityData.set(VISUAL_VARIANT, 0);
        }
    }

    public int getVisualVariant() {
        return this.entityData.get(VISUAL_VARIANT);
    }

    public void setBonusDamage(float damage) {
        this.entityData.set(BONUS_DAMAGE, Math.max(0.0F, damage));
    }

    public float getBonusDamage() {
        return this.entityData.get(BONUS_DAMAGE);
    }

    public void setBossBeetleProjectile(boolean bossBeetleProjectile) {
        this.entityData.set(BOSS_BEETLE_PROJECTILE, bossBeetleProjectile);
    }

    public boolean isBossBeetleProjectile() {
        Entity owner = this.getOwner();
        return this.entityData.get(BOSS_BEETLE_PROJECTILE)
                || owner != null && owner.getType() == CCEntityTypes.BOSS_BEETLE.get();
    }

    public void setAirState(int airState) {
        this.entityData.set(AIR_STATE, airState);
    }

    public int getAirState() {
        return this.entityData.get(AIR_STATE);
    }

    public void shootFromCandySource(LivingEntity owner, float velocityOverride) {
        this.shootFromCandySource(owner, owner.getYRot(), owner.getXRot(), velocityOverride);
    }

    public void shootFromCandySource(
            LivingEntity owner, float yaw, float pitch, float velocityOverride) {
        float yawRad = yaw / 180.0F * (float) Math.PI;
        float pitchRad = pitch / 180.0F * (float) Math.PI;
        float offsetX = this.random.nextFloat() / 20.0F - 0.05F;
        float offsetZ = this.random.nextFloat() / 20.0F - 0.05F;
        if (this.getPower() == 0 || this.getPower() == 3) {
            offsetX = 0.0F;
            offsetZ = 0.0F;
        }

        this.setPos(
                owner.getX() - Mth.cos(yawRad) * 0.16,
                owner.getY() + owner.getEyeHeight() - 0.1F,
                owner.getZ() - Mth.sin(yawRad) * 0.16);
        float baseVelocity = this.getPower() == 3 ? 0.002F : 0.4F;
        double motionX = -Mth.sin(yawRad) * Mth.cos(pitchRad) * baseVelocity;
        double motionZ = Mth.cos(yawRad) * Mth.cos(pitchRad) * baseVelocity;
        double motionY = -Mth.sin((pitch + 1.0F) / 180.0F * (float) Math.PI) * baseVelocity;
        this.shoot(motionX + offsetX, motionY, motionZ + offsetZ, velocityOverride, 1.0F);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(POWER, 0);
        this.entityData.define(VISUAL_VARIANT, 0);
        this.entityData.define(BONUS_DAMAGE, 0.0F);
        this.entityData.define(BOSS_BEETLE_PROJECTILE, false);
        this.entityData.define(AIR_STATE, 0);
    }

    @Override
    protected Item getDefaultItem() {
        return CCItems.GUMMY_BALL.get();
    }

    @Override
    public ItemStack getItem() {
        int variant = this.getVisualVariant();
        if (variant == 101) {
            return new ItemStack(CCItems.LEMON_JELLY_BALL.get());
        } else if (variant == 102) {
            return new ItemStack(CCItems.RASPBERRY_JELLY_BALL.get());
        } else if (variant == 103) {
            return new ItemStack(CCItems.MINT_JELLY_BALL.get());
        } else if (variant == 104) {
            return new ItemStack(CCItems.PEZ_JELLY_BALL.get());
        } else if (variant == 105) {
            return new ItemStack(CCItems.CARAMEL_KING_JELLY_BALL.get());
        } else if (variant == 106) {
            return new ItemStack(CCItems.STRAWBERRY_QUEEN_JELLY_BALL.get());
        } else if (this.getPower() == 2) {
            return this.gummyBallVariant(1);
        } else {
            return this.getPower() == 3
                    ? this.gummyBallVariant(2)
                    : new ItemStack(this.getDefaultItem());
        }
    }

    private ItemStack gummyBallVariant(int customModelData) {
        ItemStack stack = new ItemStack(CCItems.GUMMY_BALL.get());
        stack.getOrCreateTag().putInt("CustomModelData", customModelData);
        return stack;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide || this.getPower() != 1 && this.getPower() < 3) {
            if (this.level().isClientSide && this.getPower() == 2) {
                Vec3 motion = this.getDeltaMovement();

                for (int i = 0; i < 2; i++) {
                    double step = i * 0.45 + this.random.nextDouble() * 0.2;
                    this.level()
                            .addParticle(
                                    ParticleTypes.FLAME,
                                    this.getX()
                                            - motion.x * step
                                            + (this.random.nextDouble() - 0.5) * 0.12,
                                    this.getY()
                                            - motion.y * step
                                            + (this.random.nextDouble() - 0.5) * 0.12,
                                    this.getZ()
                                            - motion.z * step
                                            + (this.random.nextDouble() - 0.5) * 0.12,
                                    0.0,
                                    0.0,
                                    0.0);
                }
            }
        } else {
            this.spawnBreakParticle();
        }
    }

    @Override
    protected float getGravity() {
        if (this.isBossBeetleProjectile() && this.getAirState() != 1) {
            return 0.0F;
        } else {
            return this.getAirState() == 1 ? 0.05F : 0.03F;
        }
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        Vec3 direction = new Vec3(x, y, z).normalize();
        if (this.getPower() > 0 && this.getPower() != 3) {
            direction =
                    direction
                            .add(
                                    this.random.nextGaussian() * 0.0075F * inaccuracy,
                                    this.random.nextGaussian() * 0.0075F * inaccuracy,
                                    this.random.nextGaussian() * 0.0075F * inaccuracy)
                            .normalize();
        }

        this.setDeltaMovement(direction.scale(velocity));
        this.hasImpulse = true;
        double horizontal = direction.horizontalDistance();
        this.setYRot((float) (Mth.atan2(direction.x, direction.z) * 180.0 / Math.PI));
        this.setXRot((float) (Mth.atan2(direction.y, horizontal) * 180.0 / Math.PI));
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public float getPickRadius() {
        return 1.0F;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.getPower() == 3 && source.getEntity() != null) {
            Vec3 look = source.getEntity().getLookAngle();
            this.setOwner(source.getEntity());
            this.setDeltaMovement(look.x, look.y, look.z);
            this.hasImpulse = true;
            this.markHurt();
            return true;
        } else {
            return false;
        }
    }

    @Override
    protected void onHit(HitResult result) {
        if (result.getType() != Type.ENTITY
                || !(((EntityHitResult) result).getEntity() instanceof GummyBallEntity)) {
            if (result.getType() != Type.ENTITY
                    || ((EntityHitResult) result).getEntity() != this.getOwner()
                    || this.tickCount >= 8) {
                super.onHit(result);
                if (result.getType() != Type.ENTITY || this.hitEntity((EntityHitResult) result)) {
                    if (this.level().isClientSide) {
                        for (int i = 0; i < 8; i++) {
                            this.spawnBreakParticle();
                        }
                    } else {
                        this.level().broadcastEntityEvent(this, (byte) 3);
                    }

                    if (!this.level().isClientSide) {
                        this.discard();
                    }
                }
            }
        }
    }

    private boolean hitEntity(EntityHitResult result) {
        if (this.level().isClientSide) {
            return true;
        } else {
            Entity entity = result.getEntity();
            int power = this.getPower();
            boolean bossBeetleProjectile = this.isBossBeetleProjectile();
            float damage =
                    this.getBonusDamage() > 0.0F
                            ? this.getBonusDamage()
                            : this.getSourceDamage(power);
            if (!(entity instanceof BasicCandySlimeEntity candy
                    && (candy.isPezJelly() || candy.isKingSlime() || candy.isJellyQueen()))) {
                entity.hurt(this.damageSources().thrown(this, this.getOwner()), damage);
                if (power == 5) {
                    return true;
                } else {
                    if (power != 3
                            || !bossBeetleProjectile
                            || entity instanceof BasicCandySpiderEntity beetle
                                    && beetle.getType() == CCEntityTypes.BOSS_BEETLE.get()) {
                        if (entity instanceof LivingEntity living && (power == 3 || power == 4)) {
                            living.addEffect(
                                    new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 0));
                        } else if (entity instanceof LivingEntity living && power < 2) {
                            living.addEffect(
                                    new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
                        } else if (power == 2) {
                            entity.setSecondsOnFire(7);
                        }
                    } else {
                        Vec3 motion = this.getDeltaMovement();
                        double horizontal = motion.horizontalDistance();
                        if (horizontal > 1.0E-4) {
                            entity.push(
                                    motion.x * 0.6F / horizontal,
                                    0.1,
                                    motion.z * 0.6F / horizontal);
                        }
                    }

                    return true;
                }
            } else {
                entity.hurt(this.damageSources().thrown(this, this.getOwner()), damage);
                return false;
            }
        }
    }

    private float getSourceDamage(int power) {
        if (power == 1) {
            return 6.0F;
        } else if (power == 2) {
            return 4.0F;
        } else if (power == 3) {
            return 3.0F;
        } else {
            return power == 4 ? 8.0F : 0.1F;
        }
    }

    private void spawnBreakParticle() {
        if (this.level().isClientSide) {
            this.level()
                    .addParticle(
                            new ItemParticleOption(ParticleTypes.ITEM, this.getItem()),
                            this.getX(),
                            this.getY(),
                            this.getZ(),
                            (this.random.nextDouble() - 0.5) * 0.1,
                            (this.random.nextDouble() - 0.5) * 0.1,
                            (this.random.nextDouble() - 0.5) * 0.1);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id != 3) {
            super.handleEntityEvent(id);
        } else {
            for (int i = 0; i < 8; i++) {
                this.spawnBreakParticle();
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Power", this.getPower());
        tag.putInt("VisualVariant", this.getVisualVariant());
        tag.putFloat("BonusDamage", this.getBonusDamage());
        tag.putBoolean("BossBeetleProjectile", this.entityData.get(BOSS_BEETLE_PROJECTILE));
        tag.putInt("AirState", this.getAirState());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setPower(tag.getInt("Power"));
        this.setVisualVariant(tag.getInt("VisualVariant"));
        this.setBonusDamage(tag.getFloat("BonusDamage"));
        this.setBossBeetleProjectile(tag.getBoolean("BossBeetleProjectile"));
        this.setAirState(tag.getInt("AirState"));
    }
}
