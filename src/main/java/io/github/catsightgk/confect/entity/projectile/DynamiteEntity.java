package io.github.catsightgk.confect.entity.projectile;

import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

public class DynamiteEntity extends ThrowableItemProjectile {
    protected static final float EXPLOSION_RADIUS = 3.0F;
    protected int fuse = 65;
    protected boolean chocked;
    protected Direction stuckFace = Direction.UP;

    public DynamiteEntity(EntityType<? extends DynamiteEntity> entityType, Level level) {
        super(entityType, level);
    }

    public DynamiteEntity(Level level, LivingEntity owner) {
        super(CCEntityTypes.DYNAMITE.get(), owner, level);
    }

    public DynamiteEntity(Level level, double x, double y, double z) {
        super(CCEntityTypes.DYNAMITE.get(), x, y, z, level);
    }

    public void setFuse(int fuse) {
        this.fuse = fuse;
    }

    public int getFuse() {
        return this.fuse;
    }

    @Override
    protected Item getDefaultItem() {
        return CCItems.DYNAMITE.get();
    }

    @Override
    protected float getGravity() {
        return super.getGravity();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            for (int i = 0; i < 2; i++) {
                this.level()
                        .addParticle(
                                ParticleTypes.LARGE_SMOKE,
                                this.getX() + (this.random.nextDouble() - 0.5) * this.getBbWidth(),
                                this.getY() + this.random.nextDouble() * this.getBbHeight(),
                                this.getZ() + (this.random.nextDouble() - 0.5) * this.getBbWidth(),
                                0.0,
                                0.0,
                                0.0);
            }
        }

        if (!this.level().isClientSide && --this.fuse <= 0) {
            this.explode();
        }
    }

    protected void explode() {
        this.spawnExplosionParticles();
        boolean mobGriefing = this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
        this.level()
                .explode(
                        this,
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        3.0F,
                        mobGriefing ? ExplosionInteraction.MOB : ExplosionInteraction.NONE);
        this.discard();
    }

    protected void spawnExplosionParticles() {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    new ItemParticleOption(
                            ParticleTypes.ITEM, new ItemStack(CCItems.NOUGAT_POWDER.get())),
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    60,
                    0.9,
                    0.7,
                    0.9,
                    0.18);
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
    protected void onHit(HitResult result) {
        if (result.getType() == Type.ENTITY) {
            this.onEntityImpact((EntityHitResult) result);
        } else if (result.getType() == Type.BLOCK) {
            this.onBlockImpact((BlockHitResult) result);
        }
    }

    protected void onEntityImpact(EntityHitResult result) {
        if (!this.level().isClientSide && !this.chocked) {
            Entity entity = result.getEntity();
            Entity owner = this.getOwner();
            entity.hurt(this.damageSources().thrown(this, owner), 0.0F);
            if (entity instanceof LivingEntity) {
                this.setDeltaMovement(Vec3.ZERO);
                this.chocked = true;
            }
        }
    }

    protected void onBlockImpact(BlockHitResult result) {
        if (!this.level().isClientSide) {
            BlockState state = this.level().getBlockState(result.getBlockPos());
            if (!state.getCollisionShape(this.level(), result.getBlockPos()).isEmpty()) {
                this.chockAt(result);
            }
        }
    }

    protected void chockAt(BlockHitResult result) {
        Vec3 motion = this.getDeltaMovement();
        Direction face = result.getDirection();
        Vec3 center = this.surfaceCenter(result);
        this.chocked = true;
        this.stuckFace = face;
        this.noPhysics = false;
        this.setPos(center.x, center.y, center.z);
        this.xo = center.x;
        this.yo = center.y;
        this.zo = center.z;
        this.setBoundingBox(this.makeBoundingBox(center));
        if (face == Direction.NORTH || face == Direction.SOUTH) {
            this.setDeltaMovement(motion.x * 0.1, 0.0, 0.0);
        } else if (face == Direction.EAST || face == Direction.WEST) {
            this.setDeltaMovement(0.0, 0.0, motion.z * 0.1);
        } else if (face == Direction.UP) {
            this.setDeltaMovement(motion.x * 0.1, 0.0, motion.z * 0.1);
        } else {
            this.setDeltaMovement(motion.x * 0.2, 0.0, motion.z * 0.2);
        }
    }

    protected Vec3 surfaceCenter(BlockHitResult result) {
        Vec3 hit = result.getLocation();
        double inset = this.getBbWidth() * 0.5 + 0.002;
        return hit.add(
                result.getDirection().getStepX() * inset,
                result.getDirection().getStepY() * inset,
                result.getDirection().getStepZ() * inset);
    }

    protected AABB makeBoundingBox(Vec3 center) {
        double halfWidth = this.getBbWidth() * 0.5;
        double halfHeight = this.getBbHeight() * 0.5;
        return new AABB(
                center.x - halfWidth,
                center.y - halfHeight,
                center.z - halfWidth,
                center.x + halfWidth,
                center.y + halfHeight,
                center.z + halfWidth);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Fuse", this.fuse);
        tag.putBoolean("Chocked", this.chocked);
        tag.putInt("StuckFace", this.stuckFace.get3DDataValue());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.fuse = tag.getInt("Fuse");
        this.chocked = tag.getBoolean("Chocked");
        if (tag.contains("Stopped")) {
            this.chocked = tag.getBoolean("Stopped");
        }

        this.noPhysics = false;
        this.stuckFace = Direction.from3DDataValue(tag.getInt("StuckFace"));
    }
}
