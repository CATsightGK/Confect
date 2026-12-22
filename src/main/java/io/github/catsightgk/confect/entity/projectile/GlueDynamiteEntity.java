package io.github.catsightgk.confect.entity.projectile;

import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class GlueDynamiteEntity extends DynamiteEntity {
    private static final int STUCK_FUSE_TICKS = 65;
    private static final DustParticleOptions GLUE_PARTICLE =
            new DustParticleOptions(new Vector3f(0.64F, 0.32F, 0.86F), 1.0F);
    private static final EntityDataAccessor<Boolean> GLUED =
            SynchedEntityData.defineId(GlueDynamiteEntity.class, EntityDataSerializers.BOOLEAN);
    private Entity stuckEntity;

    public GlueDynamiteEntity(EntityType<? extends GlueDynamiteEntity> entityType, Level level) {
        super(entityType, level);
    }

    public GlueDynamiteEntity(Level level, LivingEntity owner) {
        super(CCEntityTypes.GLUE_DYNAMITE.get(), level);
        this.setOwner(owner);
        this.setPos(owner.getX(), owner.getEyeY() - 0.1, owner.getZ());
    }

    public GlueDynamiteEntity(Level level, double x, double y, double z) {
        super(CCEntityTypes.GLUE_DYNAMITE.get(), level);
        this.setPos(x, y, z);
    }

    @Override
    protected Item getDefaultItem() {
        return CCItems.GLUE_DYNAMITE.get();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(GLUED, false);
    }

    @Override
    protected float getGravity() {
        return this.isGlued() ? 0.0F : super.getGravity();
    }

    @Override
    public void tick() {
        if (this.isGlued()) {
            this.noPhysics = true;
            if (this.stuckEntity != null && this.stuckEntity.isAlive()) {
                Vec3 center =
                        this.stuckEntity
                                .position()
                                .add(0.0, this.stuckEntity.getBbHeight() * 0.6, 0.0);
                this.setPos(center.x, center.y, center.z);
                this.setBoundingBox(this.makeBoundingBox(center));
            }

            this.setDeltaMovement(Vec3.ZERO);
            if (this.level().isClientSide) {
                for (int i = 0; i < 2; i++) {
                    this.level()
                            .addParticle(
                                    ParticleTypes.LARGE_SMOKE,
                                    this.getX()
                                            + (this.random.nextDouble() - 0.5) * this.getBbWidth(),
                                    this.getY() + this.random.nextDouble() * this.getBbHeight(),
                                    this.getZ()
                                            + (this.random.nextDouble() - 0.5) * this.getBbWidth(),
                                    0.0,
                                    0.0,
                                    0.0);
                }

                for (int i = 0; i < 10; i++) {
                    this.level()
                            .addParticle(
                                    GLUE_PARTICLE,
                                    this.getX()
                                            + (this.random.nextDouble() * 2.0 - 1.0)
                                                    * this.getBbWidth(),
                                    this.getY() + this.random.nextDouble() * this.getBbHeight(),
                                    this.getZ()
                                            + (this.random.nextDouble() * 2.0 - 1.0)
                                                    * this.getBbWidth(),
                                    0.0,
                                    0.0,
                                    0.0);
                }
            }

            if (!this.level().isClientSide && --this.fuse <= 0) {
                this.explode();
            }
        } else {
            super.tick();
        }
    }

    @Override
    protected void onEntityImpact(EntityHitResult result) {
        if (!this.level().isClientSide && !this.chocked) {
            Entity entity = result.getEntity();
            entity.hurt(this.damageSources().thrown(this, this.getOwner()), 0.0F);
            if (entity instanceof LivingEntity) {
                this.stuckEntity = entity;
                this.stickAt(
                        entity.position().add(0.0, entity.getBbHeight() * 0.6, 0.0), Direction.UP);
            }
        }
    }

    @Override
    protected void onBlockImpact(BlockHitResult result) {
        if (!this.chocked
                && !this.level()
                        .getBlockState(result.getBlockPos())
                        .getCollisionShape(this.level(), result.getBlockPos())
                        .isEmpty()) {
            this.stickAt(this.surfaceCenter(result), result.getDirection());
        }
    }

    protected void stickAt(Vec3 center, Direction face) {
        this.chocked = true;
        this.entityData.set(GLUED, true);
        this.stuckFace = face;
        this.fuse = Math.max(this.fuse, 65);
        this.noPhysics = true;
        this.setDeltaMovement(Vec3.ZERO);
        this.setPos(center.x, center.y, center.z);
        this.xo = center.x;
        this.yo = center.y;
        this.zo = center.z;
        this.setBoundingBox(this.makeBoundingBox(center));
    }

    private boolean isGlued() {
        return this.entityData.get(GLUED);
    }

    @Override
    protected void spawnExplosionParticles() {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    new ItemParticleOption(
                            ParticleTypes.ITEM, new ItemStack(CCItems.CHEWING_GUM.get())),
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    70,
                    0.9,
                    0.7,
                    0.9,
                    0.18);
            serverLevel.sendParticles(
                    GLUE_PARTICLE, this.getX(), this.getY(), this.getZ(), 50, 0.9, 0.7, 0.9, 0.08);
            serverLevel.sendParticles(
                    ParticleTypes.EXPLOSION,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    1,
                    0.0,
                    0.0,
                    0.0,
                    0.0);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Glued", this.isGlued());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(GLUED, tag.getBoolean("Glued"));
        this.noPhysics = this.isGlued();
    }
}
