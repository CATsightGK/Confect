package io.github.catsightgk.confect.entity;

import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class NougatGolemEntity extends AbstractGolem {
    private static final EntityDataAccessor<Float> LENGTH =
            SynchedEntityData.defineId(NougatGolemEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> MODE =
            SynchedEntityData.defineId(NougatGolemEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> NATURAL_SEGMENT =
            SynchedEntityData.defineId(NougatGolemEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ATTACK_SWING_TICKS =
            SynchedEntityData.defineId(NougatGolemEntity.class, EntityDataSerializers.INT);
    private static final String TAG_LENGTH = "Length";
    private static final String TAG_STACK_CREATED = "StackCreated";
    private static final String TAG_LAUNCHED = "Launched";
    private static final String TAG_LAUNCH_DELAY = "LaunchDelay";
    private static final String TAG_LAUNCH_FUSE = "LaunchFuse";
    private static final String TAG_LAUNCH_TARGET = "LaunchTarget";
    private static final String TAG_MODE = "Mode";
    private static final String TAG_NATURAL_SEGMENT = "NaturalSegment";
    private static final String TAG_GROWTH_TICKS = "GrowthTicks";
    private static final String TAG_POWDER_PROGRESS = "PowderProgress";
    private static final int MODE_TURRET = 0;
    private static final int MODE_MOBILE_EXPLODE = 1;
    private static final int MODE_MELEE = 2;
    private static final float SEGMENT_LENGTH = 1.0F;
    private static final float TOP_LENGTH = 1.0F;
    private static final float MIN_BODY_LENGTH = 1.0F;
    private static final float BODY_LENGTH_VARIANCE = 0.0F;
    private static final float EXPLOSION_RADIUS = 4.0F;
    private static final float EXPLOSION_DAMAGE = 16.0F;
    private static final float MELEE_BASE_DAMAGE = 4.0F;
    private static final int MAX_STACK_SEGMENTS = 10;
    private static final int GROW_HEAD_TICKS = 600;
    private static final int STACK_CAPACITY_CHECK_INTERVAL = 20;
    private static final int LAUNCH_STEP_DELAY = 7;
    private static final int LAUNCH_FUSE_TICKS = 50;
    private static final int LAUNCH_COLLISION_GRACE_TICKS = 5;
    private static final double LAUNCHED_SEGMENT_SPEED = 0.86;
    private static final double LAUNCHED_SEGMENT_STEER = 0.34;
    private static final double LAUNCHED_SEGMENT_CLOSE_STEER = 0.52;
    private static final double LAUNCHED_SEGMENT_CLOSE_RANGE_SQR = 16.0;
    private static final double LAUNCHED_SEGMENT_MAX_LEAD_TICKS = 4.0;
    private int attackCooldown;
    private boolean stackCreated;
    private boolean launched;
    private int launchDelay;
    private int launchFuse;
    private int growthTicks;
    private int powderProgress;
    private int targetSearchCooldown;
    private int stackCapacityCheckCooldown;
    private boolean stackAtCapacity;
    @Nullable private LivingEntity launchTarget;
    @Nullable private UUID launchTargetUuid;
    @Nullable private ItemParticleOption cachedNougatPowderParticle;

    public NougatGolemEntity(EntityType<? extends NougatGolemEntity> type, Level level) {
        super(type, level);
        this.setLength(1.0F);
    }

    public static Builder createAttributes() {
        return AbstractGolem.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(LENGTH, 1.0F);
        this.entityData.define(MODE, 0);
        this.entityData.define(NATURAL_SEGMENT, false);
        this.entityData.define(ATTACK_SWING_TICKS, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(
                3,
                new NearestAttackableTargetGoal<>(
                        this,
                        LivingEntity.class,
                        0,
                        false,
                        true,
                        target -> target instanceof Enemy && target.isAlive()));
    }

    public float getLength() {
        return this.entityData.get(LENGTH);
    }

    public void setLength(float length) {
        this.entityData.set(LENGTH, length);
        this.refreshDimensions();
    }

    public boolean isTop() {
        return this.getPassengers().isEmpty();
    }

    public boolean isBase() {
        return this.getVehicle() == null;
    }

    public int getMode() {
        return this.entityData.get(MODE);
    }

    private void setMode(int mode) {
        this.entityData.set(MODE, Math.floorMod(mode, 3));
    }

    public float getAttackSwingProgress(float partialTicks) {
        return Math.max(0.0F, this.entityData.get(ATTACK_SWING_TICKS).intValue() - partialTicks)
                / 10.0F;
    }

    public int getVisualStackIndex() {
        int index = 0;
        Entity vehicle = this.getVehicle();

        while (vehicle instanceof NougatGolemEntity) {
            NougatGolemEntity segment = (NougatGolemEntity) vehicle;
            index++;
            vehicle = segment.getVehicle();
        }

        return index;
    }

    public boolean isStackMoving() {
        NougatGolemEntity base = this.getBase();
        return base.getMode() != 0 && base.getDeltaMovement().horizontalDistanceSqr() > 0.001;
    }

    @Override
    public boolean canAttackType(EntityType<?> type) {
        return type.getCategory().isFriendly() ? false : super.canAttackType(type);
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.launched;
    }

    @Override
    public boolean isPickable() {
        return !this.launched;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            return false;
        } else {
            boolean hurt = super.hurt(source, amount);
            if (!this.level().isClientSide
                    && hurt
                    && source.getEntity() instanceof LivingEntity attacker
                    && this.canRetaliateAgainst(attacker)) {
                this.getBase().shareTarget(attacker);
            }

            return hurt;
        }
    }

    @Override
    public void aiStep() {
        if (!this.tickLaunchedSegment()) {
            if (this.attackCooldown > 0) {
                this.attackCooldown--;
            }

            int swing = this.entityData.get(ATTACK_SWING_TICKS);
            if (swing > 0) {
                this.entityData.set(ATTACK_SWING_TICKS, swing - 1);
            }

            if (!this.launched && this.isTop() && this.getLength() != 1.0F) {
                this.setLength(1.0F);
            }

            if (!this.level().isClientSide && !this.isBase()) {
                if (this.getVehicle() instanceof NougatGolemEntity parent) {
                    int parentMode = parent.getMode();
                    if (this.getMode() != parentMode) {
                        this.setMode(parentMode);
                    }

                    LivingEntity parentTarget = parent.getTarget();
                    LivingEntity desiredTarget =
                            parentTarget != null && parentTarget.isAlive() ? parentTarget : null;
                    if (this.getTarget() != desiredTarget) {
                        super.setTarget(desiredTarget);
                    }
                }

                if (!this.getNavigation().isDone()) {
                    this.getNavigation().stop();
                }
            } else if (!this.level().isClientSide) {
                this.tickTargeting();
                this.tickGrowth();
                this.tickStackCombat();
            }

            if (this.level().isClientSide) {
                this.spawnMovementTrail();
            }

            super.aiStep();
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.fixed(0.98F, this.getLength());
    }

    @Override
    public double getPassengersRidingOffset() {
        return this.getLength();
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        if (!this.entityData.get(NATURAL_SEGMENT)) {
            this.spawnAtLocation(CCItems.NOUGAT_POWDER.get(), 2 + this.random.nextInt(3 + looting));
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        NougatGolemEntity base = this.getBase();
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(CCItems.NOUGAT_POWDER.get())) {
            if (!this.level().isClientSide) {
                base.feedPowder(player, stack);
            }

            return InteractionResult.sidedSuccess(this.level().isClientSide);
        } else {
            if (!this.level().isClientSide) {
                base.setMode(base.getMode() + 1);
                base.syncModeToStack();
                base.getNavigation().stop();
                player.displayClientMessage(
                        Component.translatable(base.modeTranslationKey()), true);
                this.level()
                        .playSound(
                                null,
                                base.getX(),
                                base.getY(),
                                base.getZ(),
                                SoundEvents.NOTE_BLOCK_BELL.value(),
                                SoundSource.NEUTRAL,
                                0.65F,
                                0.85F + base.getMode() * 0.18F);
            }

            return InteractionResult.sidedSuccess(this.level().isClientSide);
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
        if (!this.stackCreated) {
            this.setLength(1.0F);
            if ((reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION)
                    && level instanceof ServerLevel serverLevel) {
                this.setNaturalSegment(true);
                createStack(serverLevel, this, 1 + this.random.nextInt(3), true);
            }
        }

        return data;
    }

    public static void createStack(ServerLevel level, NougatGolemEntity base, int bodySegments) {
        createStack(level, base, bodySegments, false);
    }

    public static void createStack(
            ServerLevel level, NougatGolemEntity base, int bodySegments, boolean natural) {
        bodySegments = Math.min(9, Math.max(1, bodySegments));
        NougatGolemEntity previous = base;
        base.stackCreated = true;
        base.setNaturalSegment(natural);
        base.setLength(randomBodyLength(base));

        for (int i = 1; i < bodySegments + 1; i++) {
            NougatGolemEntity segment = CCEntityTypes.NOUGAT_GOLEM.get().create(level);
            if (segment != null) {
                segment.stackCreated = true;
                segment.setMode(base.getMode());
                segment.setNaturalSegment(natural);
                segment.setLength(i == bodySegments ? 1.0F : randomBodyLength(segment));
                segment.moveTo(base.getX(), base.getY(), base.getZ(), base.getYRot(), 0.0F);
                level.addFreshEntity(segment);
                segment.startRiding(previous, true);
                previous = segment;
            }
        }
    }

    private static float randomBodyLength(NougatGolemEntity entity) {
        return 1.0F;
    }

    private boolean launchTopAt(@Nullable LivingEntity target) {
        if (this.level() instanceof ServerLevel serverLevel && this.isBase()) {
            List<NougatGolemEntity> segments = this.stackSegments();
            if (segments.isEmpty()) {
                return false;
            } else {
                Vec3 aim =
                        target != null
                                ? target.getEyePosition()
                                : this.position().add(this.getLookAngle().scale(5.0));
                NougatGolemEntity segment = this.selectLaunchSegment(segments, this.getMode() == 0);
                if (segment == null) {
                    return false;
                } else {
                    boolean launchingBase = segment == this;
                    double launchY = this.getY() + this.getStackHeight() - segment.getLength();
                    if (!this.detachLaunchSegment(segments, segment)) {
                        return false;
                    } else {
                        segment.setPos(this.getX(), launchY, this.getZ());
                        segment.superSetTarget(null);
                        segment.getNavigation().stop();
                        Vec3 from = segment.position().add(0.0, segment.getLength() * 0.5, 0.0);
                        Vec3 direction = aim.subtract(from);
                        if (direction.lengthSqr() < 0.001) {
                            direction = this.getLookAngle();
                        }

                        direction = direction.normalize();
                        segment.launched = true;
                        segment.launchDelay = 0;
                        segment.launchFuse = 50;
                        segment.launchTarget = target;
                        segment.launchTargetUuid = target != null ? target.getUUID() : null;
                        segment.setDeltaMovement(direction.scale(0.86).add(0.0, 0.08, 0.0));
                        segment.hasImpulse = true;
                        if (!launchingBase && this.stackSegments().size() == 1) {
                            this.setLength(1.0F);
                        }

                        serverLevel.playSound(
                                null,
                                this.getX(),
                                this.getY(),
                                this.getZ(),
                                SoundEvents.SNOW_GOLEM_SHOOT,
                                SoundSource.HOSTILE,
                                1.0F,
                                0.65F + this.random.nextFloat() * 0.2F);
                        return true;
                    }
                }
            }
        } else {
            return false;
        }
    }

    private boolean explodeTopNearTarget() {
        if (this.level() instanceof ServerLevel serverLevel && this.isBase()) {
            List<NougatGolemEntity> segments = this.stackSegments();
            if (segments.isEmpty()) {
                return false;
            } else {
                NougatGolemEntity segment = this.selectLaunchSegment(segments, this.getMode() == 0);
                if (segment == null) {
                    return false;
                } else {
                    boolean explodingBase = segment == this;
                    double explodeY =
                            this.getY()
                                    + Math.max(0.0F, this.getStackHeight() - segment.getLength());
                    if (!this.detachLaunchSegment(segments, segment)) {
                        return false;
                    } else {
                        segment.setPos(this.getX(), explodeY, this.getZ());
                        segment.explodeSegment(serverLevel);
                        segment.discard();
                        if (!explodingBase && this.stackSegments().size() == 1) {
                            this.setLength(1.0F);
                        }

                        return true;
                    }
                }
            }
        } else {
            return false;
        }
    }

    @Nullable
    private NougatGolemEntity selectLaunchSegment(
            List<NougatGolemEntity> segments, boolean preserveTopHead) {
        if (segments.isEmpty()) {
            return null;
        } else if (!preserveTopHead) {
            return segments.get(segments.size() - 1);
        } else {
            return segments.size() <= 2 ? null : segments.get(segments.size() - 2);
        }
    }

    private boolean detachLaunchSegment(
            List<NougatGolemEntity> segments, NougatGolemEntity segment) {
        int index = segments.indexOf(segment);
        if (index < 0) {
            return false;
        } else if (index == 0) {
            return true;
        } else {
            NougatGolemEntity parent = segments.get(index - 1);
            NougatGolemEntity child = index + 1 < segments.size() ? segments.get(index + 1) : null;
            if (child != null) {
                child.stopRiding();
            }

            segment.stopRiding();
            segment.ejectPassengers();
            if (child != null && !child.isRemoved()) {
                child.startRiding(parent, true);
            }

            return true;
        }
    }

    @Nullable
    private NougatGolemEntity getTopPassenger() {
        List<Entity> passengers = this.getPassengers();
        return !passengers.isEmpty() && passengers.get(0) instanceof NougatGolemEntity segment
                ? segment
                : null;
    }

    private void explodeSegment(ServerLevel serverLevel) {
        Vec3 center = this.position().add(0.0, this.getLength() * 0.5, 0.0);
        serverLevel.playSound(
                null,
                this.getX(),
                this.getY(),
                this.getZ(),
                SoundEvents.GENERIC_EXPLODE,
                SoundSource.HOSTILE,
                4.0F,
                0.7F + this.random.nextFloat() * 0.2F);
        serverLevel.sendParticles(
                ParticleTypes.EXPLOSION, center.x, center.y, center.z, 1, 0.0, 0.0, 0.0, 0.0);
        serverLevel.sendParticles(
                new BlockParticleOption(
                        ParticleTypes.BLOCK, CCBlocks.NOUGAT_BLOCK.get().defaultBlockState()),
                center.x,
                center.y,
                center.z,
                80,
                0.55,
                0.45,
                0.55,
                0.18);
        this.gameEvent(GameEvent.EXPLODE);
        AABB area = new AABB(center, center).inflate(4.0);

        for (LivingEntity target :
                serverLevel.getEntitiesOfClass(
                        LivingEntity.class, area, this::canExplosionDamage)) {
            double distance = Math.sqrt(target.distanceToSqr(center));
            double scale = Math.max(0.0, 1.0 - distance / 4.0);
            if (!(scale <= 0.0)) {
                target.hurt(this.damageSources().explosion(this, this), (float) (16.0 * scale));
                Vec3 knockback = target.position().subtract(center).normalize().scale(0.65 * scale);
                target.push(knockback.x, 0.25 * scale, knockback.z);
            }
        }
    }

    private boolean tickLaunchedSegment() {
        if (!this.launched) {
            return false;
        } else if (this.launchDelay > 0) {
            this.launchDelay--;
            this.setDeltaMovement(Vec3.ZERO);
            return true;
        } else {
            if (!this.level().isClientSide) {
                LivingEntity hitTarget = this.findLaunchedCollisionTarget();
                if (hitTarget != null) {
                    if (this.level() instanceof ServerLevel serverLevel) {
                        this.explodeSegment(serverLevel);
                    }

                    this.discard();
                    return true;
                }

                this.guideLaunchedSegment();
                boolean collisionReady = this.launchFuse < 45;
                if (this.launchFuse-- <= 0
                        || collisionReady && (this.horizontalCollision || this.verticalCollision)) {
                    if (this.level() instanceof ServerLevel serverLevel) {
                        this.explodeSegment(serverLevel);
                    }

                    this.discard();
                    return true;
                }
            }

            if (this.level().isClientSide && this.random.nextInt(3) == 0) {
                this.level()
                        .addParticle(
                                this.nougatPowderParticle(),
                                this.getX(),
                                this.getY() + this.getLength() * 0.5,
                                this.getZ(),
                                0.0,
                                0.0,
                                0.0);
            }

            super.aiStep();
            return true;
        }
    }

    private void guideLaunchedSegment() {
        LivingEntity target = this.resolveLaunchTarget();
        if (target != null) {
            Vec3 from = this.position().add(0.0, this.getLength() * 0.5, 0.0);
            Vec3 directOffset = target.getEyePosition().subtract(from);
            double distanceSqr = directOffset.lengthSqr();
            if (!(distanceSqr < 0.001)) {
                Vec3 velocity = this.getDeltaMovement();
                double speed = Math.max(0.86, velocity.length());
                double leadTicks = Math.min(4.0, Math.sqrt(distanceSqr) / speed * 0.35);
                Vec3 targetPoint =
                        target.getEyePosition().add(target.getDeltaMovement().scale(leadTicks));
                Vec3 desiredVelocity = targetPoint.subtract(from).normalize().scale(speed);
                double steering = distanceSqr <= 16.0 ? 0.52 : 0.34;
                Vec3 steered = velocity.scale(1.0 - steering).add(desiredVelocity.scale(steering));
                if (steered.lengthSqr() > 0.001) {
                    Vec3 guidedVelocity = steered.normalize().scale(speed);
                    this.setDeltaMovement(guidedVelocity);
                    this.faceLaunchedMovement(guidedVelocity);
                    this.hasImpulse = true;
                }
            }
        }
    }

    @Nullable
    private LivingEntity resolveLaunchTarget() {
        if (this.isValidLaunchTarget(this.launchTarget)) {
            return this.launchTarget;
        } else {
            this.launchTarget = null;
            if (this.launchTargetUuid != null && this.level() instanceof ServerLevel serverLevel) {
                Entity entity = serverLevel.getEntity(this.launchTargetUuid);
                if (entity == null) {
                    return null;
                }

                if (entity instanceof LivingEntity living && this.isValidLaunchTarget(living)) {
                    this.launchTarget = living;
                    return living;
                }
            }

            this.launchTargetUuid = null;
            return null;
        }
    }

    private boolean isValidLaunchTarget(@Nullable LivingEntity target) {
        return target != null
                && target.isAlive()
                && (this.canExplosionDamage(target) || this.canRetaliateAgainst(target));
    }

    private void faceLaunchedMovement(Vec3 movement) {
        double horizontal = movement.horizontalDistance();
        this.setYRot(
                (float) (Mth.atan2(movement.z, movement.x) * 180.0F / (float) Math.PI) - 90.0F);
        this.setXRot((float) (-(Mth.atan2(movement.y, horizontal) * 180.0F / (float) Math.PI)));
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
    }

    @Nullable
    private LivingEntity findLaunchedCollisionTarget() {
        AABB area = this.getBoundingBox().inflate(0.35);
        LivingEntity target = this.launchTarget;
        if (target == null
                || !target.isAlive()
                || !area.intersects(target.getBoundingBox())
                || !this.canExplosionDamage(target) && !this.canRetaliateAgainst(target)) {
            List<LivingEntity> targets =
                    this.level()
                            .getEntitiesOfClass(
                                    LivingEntity.class,
                                    area,
                                    living -> living != this && this.canExplosionDamage(living));
            return targets.isEmpty() ? null : targets.get(0);
        } else {
            return target;
        }
    }

    private boolean canExplosionDamage(LivingEntity target) {
        return this.canTargetHostile(target);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (!this.level().isClientSide && !this.isBase()) {
            this.getBase().shareTarget(target);
            super.setTarget(target);
        } else {
            this.shareTarget(target);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (target instanceof LivingEntity living && this.canExplosionDamage(living)) {
            float damage = 4.0F + Math.max(0, this.getStackSegmentCount() - 1);
            boolean hurt = target.hurt(this.damageSources().mobAttack(this), damage);
            if (hurt) {
                this.setStackAttackSwing(10);
                Vec3 knockback =
                        target.position().subtract(this.position()).normalize().scale(0.45);
                target.push(knockback.x, 0.18, knockback.z);
                this.level()
                        .playSound(
                                null,
                                this.getX(),
                                this.getY(),
                                this.getZ(),
                                SoundEvents.SLIME_SQUISH,
                                SoundSource.HOSTILE,
                                0.9F,
                                0.65F);
            }

            return hurt;
        } else {
            return false;
        }
    }

    private float getStackHeight() {
        float height = 0.0F;

        for (NougatGolemEntity segment = this;
                segment != null;
                segment = segment.getTopPassenger()) {
            height += segment.getLength();
        }

        return Math.max(this.getLength(), height);
    }

    private List<NougatGolemEntity> stackSegments() {
        List<NougatGolemEntity> segments = new ArrayList<>();

        for (NougatGolemEntity segment = this;
                segment != null;
                segment = segment.getTopPassenger()) {
            segments.add(segment);
        }

        return segments;
    }

    private int getStackSegmentCount() {
        int count = 0;

        for (NougatGolemEntity segment = this;
                segment != null;
                segment = segment.getTopPassenger()) {
            count++;
        }

        return count;
    }

    private double distanceToStackSqr(LivingEntity target) {
        double best = Double.MAX_VALUE;

        for (NougatGolemEntity segment = this;
                segment != null;
                segment = segment.getTopPassenger()) {
            best = Math.min(best, segment.distanceToSqr(target));
        }

        return best;
    }

    private void shareTarget(@Nullable LivingEntity target) {
        if (target != null && !this.canTargetHostile(target) && !this.canRetaliateAgainst(target)) {
            target = null;
        }

        if (this.getTarget() != target) {
            super.setTarget(target);
        }

        if (this.isBase()) {
            for (NougatGolemEntity segment = this.getTopPassenger();
                    segment != null;
                    segment = segment.getTopPassenger()) {
                if (segment != this && segment.getTarget() != target) {
                    segment.superSetTarget(target);
                }
            }
        }
    }

    private void superSetTarget(@Nullable LivingEntity target) {
        super.setTarget(target);
    }

    private NougatGolemEntity getBase() {
        NougatGolemEntity base = this;

        while (base.getVehicle() instanceof NougatGolemEntity parent) {
            base = parent;
        }

        return base;
    }

    private void syncModeToStack() {
        for (NougatGolemEntity segment = this;
                segment != null;
                segment = segment.getTopPassenger()) {
            segment.setMode(this.getMode());
        }
    }

    private void setStackAttackSwing(int ticks) {
        for (NougatGolemEntity segment = this;
                segment != null;
                segment = segment.getTopPassenger()) {
            segment.entityData.set(ATTACK_SWING_TICKS, ticks);
        }
    }

    private String modeTranslationKey() {
        return switch (this.getMode()) {
            case 1 -> "message.confect.nougat_golem.mode.mobile_explode";
            case 2 -> "message.confect.nougat_golem.mode.melee";
            default -> "message.confect.nougat_golem.mode.turret";
        };
    }

    private void tickGrowth() {
        if (this.isBase() && !this.launched && this.getMode() == 0) {
            if (this.stackCapacityCheckCooldown > 0) {
                this.stackCapacityCheckCooldown--;
            } else {
                this.stackAtCapacity = this.getStackSegmentCount() >= 10;
                this.stackCapacityCheckCooldown = 19;
            }

            if (this.stackAtCapacity) {
                this.growthTicks = 0;
                this.powderProgress = 0;
            } else {
                this.growthTicks++;
                if (this.growthTicks >= 600) {
                    this.growthTicks = 0;
                    this.addNaturalHead();
                    this.stackCapacityCheckCooldown = 0;
                }
            }
        }
    }

    private void feedPowder(Player player, ItemStack stack) {
        if (this.getMode() != 0) {
            player.displayClientMessage(Component.translatable(this.modeTranslationKey()), true);
        } else if (this.getStackSegmentCount() >= 10) {
            player.displayClientMessage(
                    Component.translatable("message.confect.nougat_golem.feed", 2, 2), true);
        } else {
            this.powderProgress++;
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }

            this.level()
                    .playSound(
                            null,
                            this.getX(),
                            this.getY(),
                            this.getZ(),
                            SoundEvents.GENERIC_EAT,
                            SoundSource.NEUTRAL,
                            0.7F,
                            1.1F + this.random.nextFloat() * 0.15F);
            player.displayClientMessage(
                    Component.translatable(
                            "message.confect.nougat_golem.feed",
                            Math.min(2, this.powderProgress),
                            2),
                    true);
            if (this.powderProgress >= 2) {
                this.powderProgress = 0;
                this.growthTicks = 0;
                this.addNaturalHead();
            }
        }
    }

    private void addNaturalHead() {
        if (this.level() instanceof ServerLevel serverLevel && this.isBase()) {
            if (this.getStackSegmentCount() < 10) {
                NougatGolemEntity top = this;

                while (top.getTopPassenger() != null) {
                    top = top.getTopPassenger();
                }

                if (top == this && this.getLength() == 1.0F) {
                    this.setLength(randomBodyLength(this));
                }

                NougatGolemEntity segment = CCEntityTypes.NOUGAT_GOLEM.get().create(serverLevel);
                if (segment != null) {
                    segment.stackCreated = true;
                    segment.setMode(this.getMode());
                    segment.setNaturalSegment(true);
                    segment.setLength(1.0F);
                    segment.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
                    serverLevel.addFreshEntity(segment);
                    segment.startRiding(top, true);
                    this.refreshDimensions();
                    serverLevel.playSound(
                            null,
                            this.getX(),
                            this.getY(),
                            this.getZ(),
                            SoundEvents.SLIME_BLOCK_PLACE,
                            SoundSource.NEUTRAL,
                            0.8F,
                            0.8F + this.random.nextFloat() * 0.2F);
                }
            }
        }
    }

    private void tickTargeting() {
        LivingEntity current = this.findStackTarget();
        double followRange = this.getAttributeValue(Attributes.FOLLOW_RANGE);
        if (current != null
                && this.canTargetHostile(current)
                && this.distanceToStackSqr(current) <= followRange * followRange) {
            if (this.getTarget() != current) {
                this.shareTarget(current);
            }

            this.targetSearchCooldown = 0;
        } else if (this.targetSearchCooldown > 0) {
            this.targetSearchCooldown--;
        } else {
            this.targetSearchCooldown = 10;
            this.shareTarget(this.findNearestHostileForStack(followRange));
        }
    }

    @Nullable
    private LivingEntity findStackTarget() {
        for (NougatGolemEntity segment = this;
                segment != null;
                segment = segment.getTopPassenger()) {
            LivingEntity target = segment.getTarget();
            if (target != null
                    && target.isAlive()
                    && (this.canTargetHostile(target) || this.canRetaliateAgainst(target))) {
                return target;
            }
        }

        return null;
    }

    @Nullable
    private LivingEntity findNearestHostileForStack(double range) {
        AABB area = this.stackBoundingBox().inflate(range, Math.max(4.0, range * 0.5), range);
        LivingEntity best = null;
        double bestDistance = Double.MAX_VALUE;

        for (LivingEntity candidate :
                this.level().getEntitiesOfClass(LivingEntity.class, area, this::canTargetHostile)) {
            double distance = this.distanceToStackSqr(candidate);
            if (distance < bestDistance && this.stackHasLineOfSight(candidate)) {
                best = candidate;
                bestDistance = distance;
            }
        }

        return best;
    }

    private AABB stackBoundingBox() {
        AABB box = this.getBoundingBox();

        for (NougatGolemEntity segment = this.getTopPassenger();
                segment != null;
                segment = segment.getTopPassenger()) {
            box = box.minmax(segment.getBoundingBox());
        }

        return box;
    }

    private boolean stackHasLineOfSight(LivingEntity target) {
        for (NougatGolemEntity segment = this;
                segment != null;
                segment = segment.getTopPassenger()) {
            if (segment.hasLineOfSight(target)) {
                return true;
            }
        }

        return false;
    }

    private void tickStackCombat() {
        if (this.isBase() && !this.launched) {
            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive()) {
                if (!this.canTargetHostile(target) && !this.canRetaliateAgainst(target)) {
                    this.shareTarget(null);
                } else {
                    this.getLookControl().setLookAt(target, 30.0F, 30.0F);
                    int mode = this.getMode();
                    double distance = this.distanceToStackSqr(target);
                    if (mode == 0) {
                        this.getNavigation().stop();
                    } else {
                        double speed = mode == 2 ? 1.18 : 1.0;
                        this.getNavigation().moveTo(target, speed);
                        this.getMoveControl()
                                .setWantedPosition(
                                        target.getX(), target.getY(), target.getZ(), speed);
                        this.pushStackToward(target, mode == 2 ? 0.06 : 0.045);
                    }

                    double reach =
                            Mth.square(this.getBbWidth() * 1.25F + target.getBbWidth() + 0.35F);
                    if (distance <= reach && this.attackCooldown <= 0) {
                        if (mode == 1) {
                            if (this.launchTopAt(target)) {
                                this.attackCooldown = 18;
                            }
                        } else if (mode == 2) {
                            this.attackCooldown = 16;
                            this.doHurtTarget(target);
                        }
                    } else if (mode == 1 && this.attackCooldown <= 0 && distance <= 256.0) {
                        if (this.launchTopAt(target)) {
                            this.attackCooldown = 20;
                        }
                    } else if (mode == 1
                            && this.attackCooldown <= 0
                            && distance <= 576.0
                            && !this.getNavigation().isDone()) {
                        if (this.launchTopAt(target)) {
                            this.attackCooldown = 28;
                        }
                    } else if (mode == 0
                            && this.attackCooldown <= 0
                            && distance <= 576.0
                            && this.launchTopAt(target)) {
                        this.attackCooldown = 38;
                    }
                }
            }
        }
    }

    private void pushStackToward(LivingEntity target, double strength) {
        Vec3 toTarget = target.position().subtract(this.position());
        if (!(toTarget.horizontalDistanceSqr() <= 0.001)) {
            Vec3 push = toTarget.normalize().scale(strength);
            this.setDeltaMovement(this.getDeltaMovement().add(push.x, 0.0, push.z));
            this.hasImpulse = true;
        }
    }

    private boolean canTargetHostile(LivingEntity target) {
        if (!target.isAlive() || target instanceof NougatGolemEntity) {
            return false;
        } else if (target instanceof Player) {
            return false;
        } else {
            return !this.isAlliedTo(target) && !target.isAlliedTo(this)
                    ? target instanceof Enemy
                            || target.getType().getCategory() == MobCategory.MONSTER
                    : false;
        }
    }

    private boolean canRetaliateAgainst(LivingEntity target) {
        return !target.isAlive() || target instanceof NougatGolemEntity || target instanceof Player
                ? false
                : !this.isAlliedTo(target)
                        && !target.isAlliedTo(this)
                        && !target.getType().getCategory().isFriendly();
    }

    private void spawnMovementTrail() {
        Vec3 movement = this.getDeltaMovement();
        if (this.getMode() != 0
                && this.isBase()
                && !this.launched
                && !(movement.horizontalDistanceSqr() < 0.0025)
                && this.random.nextInt(2) == 0) {
            this.level()
                    .addParticle(
                            this.nougatPowderParticle(),
                            this.getX()
                                    - movement.x * 2.0
                                    + (this.random.nextDouble() - 0.5) * 0.35,
                            this.getY()
                                    + 0.12
                                    + this.random.nextDouble()
                                            * Math.min(1.2, (double) this.getBbHeight()),
                            this.getZ()
                                    - movement.z * 2.0
                                    + (this.random.nextDouble() - 0.5) * 0.35,
                            -movement.x * 0.1,
                            0.02,
                            -movement.z * 0.1);
        }
    }

    private ItemParticleOption nougatPowderParticle() {
        if (this.cachedNougatPowderParticle == null) {
            this.cachedNougatPowderParticle =
                    new ItemParticleOption(
                            ParticleTypes.ITEM, new ItemStack(CCItems.NOUGAT_POWDER.get()));
        }

        return this.cachedNougatPowderParticle;
    }

    private void setNaturalSegment(boolean natural) {
        this.entityData.set(NATURAL_SEGMENT, natural);
    }

    private void discardStack() {
        NougatGolemEntity segment = this;

        while (segment != null) {
            NougatGolemEntity next = segment.getTopPassenger();
            segment.discard();
            segment = next;
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Length", this.getLength());
        tag.putBoolean("StackCreated", this.stackCreated);
        tag.putBoolean("Launched", this.launched);
        tag.putInt("LaunchDelay", this.launchDelay);
        tag.putInt("LaunchFuse", this.launchFuse);
        if (this.launchTargetUuid != null) {
            tag.putUUID("LaunchTarget", this.launchTargetUuid);
        }

        tag.putInt("Mode", this.getMode());
        tag.putBoolean("NaturalSegment", this.entityData.get(NATURAL_SEGMENT));
        tag.putInt("GrowthTicks", this.growthTicks);
        tag.putInt("PowderProgress", this.powderProgress);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setLength(tag.contains("Length") ? tag.getFloat("Length") : 1.0F);
        this.stackCreated = tag.getBoolean("StackCreated");
        this.launched = tag.getBoolean("Launched");
        this.launchDelay = tag.getInt("LaunchDelay");
        this.launchFuse = tag.getInt("LaunchFuse");
        this.launchTargetUuid = tag.hasUUID("LaunchTarget") ? tag.getUUID("LaunchTarget") : null;
        this.setMode(tag.getInt("Mode"));
        this.setNaturalSegment(tag.getBoolean("NaturalSegment"));
        this.growthTicks = tag.getInt("GrowthTicks");
        this.powderProgress = tag.getInt("PowderProgress");
    }
}
