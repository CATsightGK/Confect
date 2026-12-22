package io.github.catsightgk.confect.entity;

import io.github.catsightgk.confect.registry.CCItems;
import io.github.catsightgk.confect.registry.CCMobEffects;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class CaramelBeeEntity extends Monster {
    private static final int HONEY_GLUE_DURATION_TICKS = 100;
    private static final int NATURAL_ANGER_DURATION_TICKS = 600;
    private static final double SUGUARD_WITNESS_RANGE = 16.0;
    private static final EntityDataAccessor<Boolean> ANGRY =
            SynchedEntityData.defineId(CaramelBeeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HANGED =
            SynchedEntityData.defineId(CaramelBeeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final String TAG_ANGRY = "Angry";
    private static final String TAG_ALWAYS_HOSTILE = "AlwaysHostile";
    private static final String TAG_ANGER_TARGET = "AngerTarget";
    private static final String TAG_ANGER_TICKS = "AngerTicks";
    private static final String TAG_HANGED = "Hanged";
    private BlockPos flightTarget;
    private Vec3 hangedOrigin;
    private int attackTick;
    private boolean alwaysHostile;
    @Nullable private UUID angerTarget;
    private int angerTicks;

    public CaramelBeeEntity(EntityType<? extends CaramelBeeEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public static Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 15.0)
                .add(Attributes.MOVEMENT_SPEED, 2.0)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    public double getPassengersRidingOffset() {
        return super.getPassengersRidingOffset() - 0.3;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ANGRY, false);
        this.entityData.define(HANGED, false);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(
                1, new CaramelBeeEntity.CaramelBeeHurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new CaramelBeeEntity.AngryPlayerTargetGoal(this));
    }

    public boolean isAngry() {
        return this.entityData.get(ANGRY);
    }

    public void setAngry(boolean angry) {
        this.entityData.set(ANGRY, angry);
    }

    public void setAlwaysHostile(boolean alwaysHostile) {
        this.alwaysHostile = alwaysHostile;
        if (alwaysHostile) {
            this.angerTarget = null;
            this.angerTicks = 0;
        }

        this.setAngry(alwaysHostile || this.angerTicks > 0 && this.angerTarget != null);
    }

    public void provoke(Player player) {
        if (!this.alwaysHostile && CandyTargeting.canAttackPlayer(player)) {
            this.angerTarget = player.getUUID();
            this.angerTicks = 600;
            this.setAngry(true);
            this.setTarget(player);
        }
    }

    public static void alertSuguardAttackWitnesses(
            ServerLevel level, Entity suguard, Player attacker) {
        if (CandyTargeting.canAttackPlayer(attacker)) {
            AABB searchBounds = suguard.getBoundingBox().inflate(16.0);

            for (CaramelBeeEntity bee :
                    level.getEntitiesOfClass(CaramelBeeEntity.class, searchBounds)) {
                if (!bee.alwaysHostile
                        && !(bee.distanceToSqr(suguard) > 256.0)
                        && bee.hasLineOfSight(suguard)
                        && bee.hasLineOfSight(attacker)) {
                    bee.provoke(attacker);
                }
            }
        }
    }

    public boolean isHanged() {
        return this.entityData.get(HANGED);
    }

    public void setHanged(boolean hanged) {
        this.entityData.set(HANGED, hanged);
        if (hanged) {
            this.hangedOrigin = this.position();
            this.setTarget(null);
        }
    }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide) {
            this.tickAnger();
        }

        if (this.isHanged()) {
            this.tickHanged();
            super.aiStep();
        } else {
            if (!CandyTargeting.canAttackEntity(this.getTarget())
                    || this.getTarget() instanceof Player player && !this.canTargetPlayer(player)) {
                this.setTarget(null);
            }

            this.setNoGravity(true);
            if (!this.level().isClientSide) {
                this.tickFlight();
            }

            super.aiStep();
        }
    }

    private void tickHanged() {
        this.setNoGravity(false);
        this.getNavigation().stop();
        this.setTarget(null);
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.0, 1.0, 0.0));
        if (!this.level().isClientSide
                && this.hangedOrigin != null
                && this.position().distanceToSqr(this.hangedOrigin) > 0.04) {
            this.setHanged(false);
        }
    }

    private void tickFlight() {
        Player player = null;
        double followRange = this.getAttributeValue(Attributes.FOLLOW_RANGE);
        if (this.isAngry()) {
            if (this.getTarget() instanceof Player currentTarget
                    && this.canTargetPlayer(currentTarget)
                    && this.distanceToSqr(currentTarget) <= followRange * followRange) {
                player = currentTarget;
            } else if (this.alwaysHostile) {
                player = CandyTargeting.nearestAttackablePlayer(this.level(), this, followRange);
            } else if (this.level() instanceof ServerLevel serverLevel
                    && this.angerTarget != null) {
                Player provoker = serverLevel.getPlayerByUUID(this.angerTarget);
                if (this.canTargetPlayer(provoker)
                        && this.distanceToSqr(provoker) <= followRange * followRange) {
                    player = provoker;
                }
            }
        }

        this.attackTick = Math.max(this.attackTick - 1, 0);
        if (player != null) {
            this.setTarget(player);
        } else if (!this.isAngry()) {
            this.setTarget(null);
        }

        if (player != null && this.canAttackPlayer(player)) {
            double reach =
                    this.getBbWidth() * 2.0F * this.getBbWidth() * 2.0F + player.getBbWidth();
            if (this.distanceToSqr(player.getX(), player.getBoundingBox().minY, player.getZ())
                            <= reach
                    && this.attackTick <= 0) {
                this.attackTick = 20;
                this.doHurtTarget(player);
            }
        }

        if (this.flightTarget == null
                || !this.level().isEmptyBlock(this.flightTarget)
                || this.flightTarget.getY() < this.level().getMinBuildHeight()
                || this.random.nextInt(100) == 0
                || this.flightTarget.closerToCenterThan(this.position(), 2.0)) {
            this.flightTarget =
                    this.blockPosition()
                            .offset(
                                    this.random.nextInt(14) - this.random.nextInt(14),
                                    this.random.nextInt(6) - 2,
                                    this.random.nextInt(14) - this.random.nextInt(14));
        }

        double dx = this.flightTarget.getX() + 0.5 - this.getX();
        double dy = this.flightTarget.getY() + 0.1 - this.getY();
        double dz = this.flightTarget.getZ() + 0.5 - this.getZ();
        if (this.isAngry() && player != null) {
            dx = player.getX() - this.getX();
            dy = player.getY() + 1.1 - this.getY();
            dz = player.getZ() - this.getZ();
            this.flightTarget = player.blockPosition();
        }

        Vec3 movement = this.getDeltaMovement();
        Vec3 toTarget = new Vec3(dx, dy, dz);
        if (toTarget.lengthSqr() > 1.0E-4) {
            Vec3 direction = toTarget.normalize();
            double speed = this.isAngry() && player != null ? 0.3 : 0.2;
            Vec3 desired =
                    new Vec3(
                            direction.x * speed,
                            Mth.clamp(direction.y * speed, -0.16, 0.2),
                            direction.z * speed);
            double blend = this.isAngry() && player != null ? 0.12 : 0.08;
            this.setDeltaMovement(movement.lerp(desired, blend));
        } else {
            this.setDeltaMovement(movement.scale(0.92));
        }

        float targetYaw =
                (float)
                                (Math.atan2(this.getDeltaMovement().z, this.getDeltaMovement().x)
                                        * 180.0
                                        / Math.PI)
                        - 90.0F;
        this.setYRot(this.getYRot() + Mth.wrapDegrees(targetYaw - this.getYRot()) * 0.22F);
        this.yBodyRot = this.getYRot();
    }

    private boolean canAttackPlayer(Player player) {
        return this.isAngry() && this.canTargetPlayer(player);
    }

    private boolean canTargetPlayer(@Nullable Player player) {
        return CandyTargeting.canAttackPlayer(player)
                && (this.alwaysHostile
                        || this.angerTicks > 0
                                && this.angerTarget != null
                                && this.angerTarget.equals(player.getUUID()));
    }

    private void tickAnger() {
        if (this.alwaysHostile) {
            if (!this.isAngry()) {
                this.setAngry(true);
            }
        } else {
            if (this.angerTicks > 0) {
                this.angerTicks--;
            }

            if (this.angerTicks > 0 && this.angerTarget != null) {
                if (!this.isAngry()) {
                    this.setAngry(true);
                }
            } else {
                this.angerTicks = 0;
                this.angerTarget = null;
                this.setAngry(false);
                if (this.getTarget() instanceof Player) {
                    this.setTarget(null);
                }
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!CandyTargeting.canAttackEntity(target)) {
            this.setTarget(null);
            return false;
        } else {
            float damage = this.level().getDifficulty() == Difficulty.HARD ? 3.0F : 2.0F;
            boolean success = target.hurt(this.damageSources().mobAttack(this), damage);
            if (success && target instanceof Player player && this.random.nextBoolean()) {
                player.addEffect(new MobEffectInstance(CCMobEffects.HONEY_GLUE.get(), 100), this);
            }

            return success;
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {}

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isHanged()) {
            super.travel(travelVector);
        } else {
            this.move(MoverType.SELF, this.getDeltaMovement());
        }
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return true;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return null;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return null;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        int count = this.random.nextInt(3) + this.random.nextInt(looting + 1);

        for (int i = 0; i < count; i++) {
            this.spawnAtLocation(CCItems.HONEY_SHARD.get());
        }
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            MobSpawnType reason,
            @Nullable SpawnGroupData spawnData,
            @Nullable CompoundTag tag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, tag);
        this.setAlwaysHostile(reason == MobSpawnType.SPAWNER);
        return data;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Angry", this.isAngry());
        tag.putBoolean("AlwaysHostile", this.alwaysHostile);
        tag.putInt("AngerTicks", this.angerTicks);
        if (this.angerTarget != null) {
            tag.putUUID("AngerTarget", this.angerTarget);
        }

        tag.putBoolean("Hanged", this.isHanged());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.alwaysHostile = tag.getBoolean("AlwaysHostile");
        this.angerTicks = tag.getInt("AngerTicks");
        this.angerTarget = tag.hasUUID("AngerTarget") ? tag.getUUID("AngerTarget") : null;
        this.setAngry(this.alwaysHostile || this.angerTicks > 0 && this.angerTarget != null);
        if (tag.contains("Hanged")) {
            this.setHanged(tag.getBoolean("Hanged"));
        }
    }

    private static final class AngryPlayerTargetGoal extends NearestAttackableTargetGoal<Player> {
        private final CaramelBeeEntity bee;

        private AngryPlayerTargetGoal(CaramelBeeEntity bee) {
            super(
                    bee,
                    Player.class,
                    10,
                    true,
                    false,
                    entity -> entity instanceof Player player && bee.canTargetPlayer(player));
            this.bee = bee;
        }

        @Override
        public boolean canUse() {
            return this.bee.isAngry() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return this.bee.isAngry() && super.canContinueToUse();
        }
    }

    private static final class CaramelBeeHurtByTargetGoal extends HurtByTargetGoal {
        private final CaramelBeeEntity bee;

        private CaramelBeeHurtByTargetGoal(CaramelBeeEntity bee) {
            super(bee);
            this.bee = bee;
        }

        @Override
        public void start() {
            if (this.bee.getLastHurtByMob() instanceof Player player) {
                this.bee.provoke(player);
            }

            super.start();
        }

        @Override
        protected void alertOther(Mob mob, LivingEntity target) {
            if (mob instanceof CaramelBeeEntity otherBee && target instanceof Player player) {
                otherBee.provoke(player);
            } else {
                super.alertOther(mob, target);
            }
        }
    }
}
