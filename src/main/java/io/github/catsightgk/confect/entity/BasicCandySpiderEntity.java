package io.github.catsightgk.confect.entity;

import io.github.catsightgk.confect.entity.projectile.GummyBallEntity;
import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import org.joml.Vector3f;

public class BasicCandySpiderEntity extends Monster {
    private static final EntityDataAccessor<Boolean> ANGRY =
            SynchedEntityData.defineId(BasicCandySpiderEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CHILD =
            SynchedEntityData.defineId(BasicCandySpiderEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> BOSS_AWAKE =
            SynchedEntityData.defineId(BasicCandySpiderEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> BOSS_MELEE_MODE =
            SynchedEntityData.defineId(BasicCandySpiderEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> BOSS_ATTACK_STATE =
            SynchedEntityData.defineId(BasicCandySpiderEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BOSS_SHOOT_TICKS =
            SynchedEntityData.defineId(BasicCandySpiderEntity.class, EntityDataSerializers.INT);
    private static final EntityDimensions BEETLE_DIMENSIONS = EntityDimensions.scalable(1.0F, 0.8F);
    private static final EntityDimensions CHILD_BEETLE_DIMENSIONS =
            EntityDimensions.scalable(0.5F, 0.4F);
    private static final int BOSS_VOLLEY_CHARGE_DURATION = 100;
    private static final int BOSS_SINGLE_SHOT_ANIMATION_DURATION = 12;
    private static final int BOSS_NO_TARGET_SLEEP_DELAY = 240;
    public static final int BOSS_ATTACK_NONE = 0;
    public static final int BOSS_ATTACK_VOLLEY_CHARGE = 1;
    public static final int BOSS_ATTACK_VOLLEY = 2;
    public static final int BOSS_ATTACK_SPIN = 3;
    private static final DustParticleOptions BOSS_BEETLE_LICORICE_SWIRL =
            new DustParticleOptions(new Vector3f(0.09F, 0.02F, 0.06F), 1.25F);
    private static final DustParticleOptions BOSS_BEETLE_CANDY_SWIRL =
            new DustParticleOptions(new Vector3f(0.92F, 0.34F, 0.55F), 0.95F);
    private static final DustParticleOptions BOSS_BEETLE_SUGAR_GLEAM =
            new DustParticleOptions(new Vector3f(1.0F, 0.74F, 0.88F), 0.65F);
    private boolean bossAwake;
    private boolean bossHealthBarRevealed;
    private int bossCooldown = 100;
    private int bossVolleyChargeTicks;
    private int bossVolleyTicks;
    private int bossSpinTicks;
    private int bossMeleeCooldown;
    private int bossNoTargetTicks;
    private int bossDormantShootCooldown;
    private int bossQueuedForcedVolleys;
    private boolean bossVolley75Triggered;
    private boolean bossVolley45Triggered;
    private int chewingGumCooldown;
    private int clientBossAnimationKey = Integer.MIN_VALUE;
    private float clientBossAnimationStartTick;
    private final ServerBossEvent bossEvent =
            new ServerBossEvent(this.getDisplayName(), BossBarColor.RED, BossBarOverlay.PROGRESS);

    public BasicCandySpiderEntity(EntityType<? extends BasicCandySpiderEntity> type, Level level) {
        super(type, level);
        if (this.isBossBeetle()) {
            this.xpReward = 500;
            this.bossEvent.setName(type.getDescription());
            this.bossEvent.setVisible(false);
        }
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ANGRY, false);
        this.entityData.define(CHILD, false);
        this.entityData.define(BOSS_AWAKE, false);
        this.entityData.define(BOSS_MELEE_MODE, false);
        this.entityData.define(BOSS_ATTACK_STATE, 0);
        this.entityData.define(BOSS_SHOOT_TICKS, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        if (!this.isBossBeetle()) {
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.3, false));
            this.goalSelector.addGoal(3, new RandomStrollGoal(this, 0.3));
        }

        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        if (this.isBossBeetle()) {
            this.targetSelector.addGoal(
                    1,
                    new NearestAttackableTargetGoal<>(
                            this,
                            Player.class,
                            10,
                            true,
                            false,
                            entity ->
                                    entity instanceof Player player
                                            && CandyTargeting.canAttackPlayer(player)));
            this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
        } else {
            this.targetSelector.addGoal(1, new BasicCandySpiderEntity.AngryPlayerTargetGoal(this));
            this.targetSelector.addGoal(2, new BasicCandySpiderEntity.AngryHurtByTargetGoal(this));
        }
    }

    public boolean isAngry() {
        return this.entityData.get(ANGRY);
    }

    public void setAngry(boolean angry) {
        this.entityData.set(ANGRY, angry);
        if (angry
                && this.getAttribute(Attributes.MOVEMENT_SPEED) != null
                && this.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(this.isBeetle() ? 1.5 : 0.5);
            this.getAttribute(Attributes.ATTACK_DAMAGE)
                    .setBaseValue(this.isChildBeetle() ? 7.0 : (this.isBeetle() ? 15.0 : 2.0));
        }
    }

    public boolean isChildBeetle() {
        return this.entityData.get(CHILD);
    }

    public boolean isBossAwake() {
        return this.entityData.get(BOSS_AWAKE);
    }

    public int getBossAttackState() {
        return this.entityData.get(BOSS_ATTACK_STATE);
    }

    public int getBossShootTicks() {
        return this.entityData.get(BOSS_SHOOT_TICKS);
    }

    public boolean isBossMeleeMode() {
        return this.entityData.get(BOSS_MELEE_MODE);
    }

    public float getClientBossAnimationSeconds(int animationKey, float ageInTicks) {
        if (this.clientBossAnimationKey != animationKey) {
            this.clientBossAnimationKey = animationKey;
            this.clientBossAnimationStartTick = ageInTicks;
        }

        return Math.max(0.0F, ageInTicks - this.clientBossAnimationStartTick) / 20.0F;
    }

    private void setBossAwake(boolean awake) {
        this.bossAwake = awake;
        this.entityData.set(BOSS_AWAKE, awake);
        if (awake) {
            this.bossHealthBarRevealed = true;
        }

        if (!awake) {
            this.bossNoTargetTicks = 0;
        }
    }

    public void setChildBeetle(boolean child) {
        this.entityData.set(CHILD, child);
        if (this.isBeetle()
                && this.getAttribute(Attributes.ATTACK_DAMAGE) != null
                && !this.isAngry()) {
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(child ? 1.5 : 3.0);
        }

        this.refreshDimensions();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        if (!this.isBeetle()) {
            return super.getDimensions(pose);
        } else {
            return this.isChildBeetle() ? CHILD_BEETLE_DIMENSIONS : BEETLE_DIMENSIONS;
        }
    }

    @Override
    public double getPassengersRidingOffset() {
        return this.isBeetle() ? 0.62 : super.getPassengersRidingOffset();
    }

    @Override
    public void aiStep() {
        LivingEntity target = this.getTarget();
        if (target != null && !CandyTargeting.canAttackEntity(target)) {
            this.setTarget(null);
        }

        boolean bossBeetle = this.isBossBeetle();
        boolean beetle = this.isBeetle();
        if (this.isNoGravity()) {
            this.setNoGravity(false);
        }

        if (bossBeetle) {
            if (!this.level().isClientSide && !this.getActiveEffects().isEmpty()) {
                this.removeAllEffects();
            }

            this.tickBossBeetleBehavior();
        } else if (this.level().isClientSide && this.isAngry()) {
            this.tickAngryParticles();
        } else if (!this.level().isClientSide && beetle && !this.isChildBeetle()) {
            this.tickServerBeetleBehavior();
        }

        if (beetle && this.getVehicle() instanceof BasicCandySpiderEntity vehicle) {
            this.setYRot(vehicle.getYRot());
            this.yRotO = vehicle.yRotO;
            this.yBodyRot = vehicle.yBodyRot;
            this.yHeadRot = vehicle.yHeadRot;
            this.setXRot(vehicle.getXRot());
            this.xRotO = vehicle.xRotO;
        }

        if (bossBeetle) {
            this.updateBossBar();
        }

        super.aiStep();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isBossBeetle()) {
            if (source.is(DamageTypeTags.IS_FIRE)) {
                this.clearFire();
                return false;
            } else {
                Entity directEntity = source.getDirectEntity();
                if (!this.level().isClientSide
                        && source.getEntity() instanceof LivingEntity attacker
                        && this.canBossTarget(attacker)) {
                    this.bossHealthBarRevealed = true;
                    this.setBossAwake(true);
                    this.setTarget(attacker);
                }

                if (this.isBossMeleeHealth()) {
                    boolean hurt = super.hurt(source, Math.min(amount, 3.0F));
                    if (hurt
                            && source.getEntity() instanceof LivingEntity attacker
                            && this.canBossTarget(attacker)) {
                        this.setTarget(attacker);
                    }

                    if (hurt) {
                        this.checkBossVolleyHealthTriggers();
                    }

                    return hurt;
                } else if (directEntity instanceof GummyBallEntity ball && ball.getPower() == 3) {
                    this.setBossAwake(true);
                    boolean hurtx = super.hurt(source, 8.0F);
                    if (hurtx) {
                        this.checkBossVolleyHealthTriggers();
                    }

                    return hurtx;
                } else {
                    if (source.getEntity() instanceof LivingEntity && !this.level().isClientSide) {
                        this.setBossAwake(true);
                    }

                    return false;
                }
            }
        } else {
            return super.hurt(source, amount);
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (this.isBossBeetle()) {
            this.bossEvent.addPlayer(player);
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (CandyTargeting.canAttackEntity(target) && (!this.isBeetle() || this.isAngry())) {
            return this.isBossBeetle() ? false : super.doHurtTarget(target);
        } else {
            this.setTarget(null);
            return false;
        }
    }

    @Override
    public boolean isPushable() {
        return !this.isBossBeetle() && super.isPushable();
    }

    @Override
    protected void doPush(Entity entity) {
        if (!this.isBossBeetle()) {
            super.doPush(entity);
        }
    }

    @Override
    public void knockback(double strength, double x, double z) {
        if (!this.isBossBeetle()) {
            super.knockback(strength, x, z);
        } else {
            if (this.isBossMeleeMode() && this.hasSafeKnockbackLanding(strength, x, z)) {
                super.knockback(strength * 0.6, x, z);
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !this.isBossBeetle() && super.removeWhenFarAway(distanceToClosestPlayer);
    }

    @Override
    public boolean shouldDespawnInPeaceful() {
        return !this.isBossBeetle() && super.shouldDespawnInPeaceful();
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !this.isBossBeetle() && super.canBeAffected(effect);
    }

    @Override
    public boolean isAffectedByPotions() {
        return !this.isBossBeetle() && super.isAffectedByPotions();
    }

    @Override
    public void die(DamageSource source) {
        if (this.isChildBeetle() && source.getEntity() instanceof Player) {
            for (BasicCandySpiderEntity beetle :
                    this.level()
                            .getEntitiesOfClass(
                                    BasicCandySpiderEntity.class,
                                    this.getBoundingBox().inflate(32.0),
                                    entity -> entity != this && entity.isBeetle())) {
                beetle.setAngry(true);
            }
        }

        super.die(source);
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
        if (this.isBeetle()
                && !this.isChildBeetle()
                && level instanceof ServerLevel serverLevel
                && this.random.nextInt(10) == 0) {
            BasicCandySpiderEntity child = CCEntityTypes.BEETLE.get().create(serverLevel);
            if (child != null) {
                child.setChildBeetle(true);
                child.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
                child.startRiding(this);
                serverLevel.addFreshEntity(child);
            }
        }

        if (this.isBeetle()) {
            this.refreshDimensions();
        }

        return data;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (this.isBossBeetle()) {
            this.spawnAtLocation(CCItems.RECORD_4.get());
            this.spawnAtLocation(CCItems.BEETLE_KEY.get());
        } else if (this.isBeetle() && !this.isChildBeetle() && this.random.nextInt(80) == 0) {
            this.spawnAtLocation(CCBlocks.BEETLE_EGG_BLOCK.get());
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Angry", this.isAngry());
        tag.putBoolean("Child", this.isChildBeetle());
        tag.putBoolean("BossAwake", this.bossAwake);
        tag.putBoolean("BossHealthBarRevealed", this.bossHealthBarRevealed);
        tag.putBoolean("BossVolley75Triggered", this.bossVolley75Triggered);
        tag.putBoolean("BossVolley45Triggered", this.bossVolley45Triggered);
        tag.putInt("BossNoTargetTicks", this.bossNoTargetTicks);
        tag.putInt("BossQueuedForcedVolleys", this.bossQueuedForcedVolleys);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setAngry(tag.getBoolean("Angry"));
        this.setChildBeetle(tag.getBoolean("Child"));
        this.setBossAwake(tag.getBoolean("BossAwake"));
        this.bossHealthBarRevealed = tag.getBoolean("BossHealthBarRevealed") || this.bossAwake;
        this.bossVolley75Triggered = tag.getBoolean("BossVolley75Triggered");
        this.bossVolley45Triggered = tag.getBoolean("BossVolley45Triggered");
        this.bossNoTargetTicks = tag.getInt("BossNoTargetTicks");
        this.bossQueuedForcedVolleys = tag.getInt("BossQueuedForcedVolleys");
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isBossBeetle() ? null : super.getAmbientSound();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return !this.isBeetle() && !this.isBossBeetle() ? super.getHurtSound(source) : null;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return !this.isBeetle() && !this.isBossBeetle() ? super.getDeathSound() : null;
    }

    private void tickAngryParticles() {
        if (this.random.nextInt(20) == 0) {
            for (int i = 0; i < 2; i++) {
                this.level()
                        .addParticle(
                                ParticleTypes.ANGRY_VILLAGER,
                                this.getRandomX(1.0),
                                this.getRandomY(),
                                this.getRandomZ(1.0),
                                0.0,
                                0.0,
                                0.0);
            }
        }
    }

    private void tickServerBeetleBehavior() {
        this.stopNarrowPassageNavigation();
        if (this.chewingGumCooldown > 0) {
            this.chewingGumCooldown--;
        }

        Entity target = this.getTarget();
        if (this.chewingGumCooldown <= 0 && this.shouldPlaceChewingGumTrap(target)) {
            BlockPos center = target.blockPosition();
            BlockState trapState = CCBlocks.CHEWING_GUM_PUDDLE.get().defaultBlockState();
            boolean placed = false;

            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    BlockPos pos = center.offset(x, 0, z);
                    if (this.random.nextBoolean()
                            && this.canReplaceWithChewingGum(pos)
                            && trapState.canSurvive(this.level(), pos)) {
                        this.level().setBlock(pos, trapState, 3);
                        placed = true;
                    }
                }
            }

            if (placed) {
                this.chewingGumCooldown = 400;
            }
        }
    }

    private void stopNarrowPassageNavigation() {
        Path path = this.getNavigation().getPath();
        if (path != null && !path.isDone()) {
            Node node = path.getNextNode();
            BlockPos next = new BlockPos(node.x, node.y, node.z);
            BlockPos current = this.blockPosition();
            int dx = Integer.compare(next.getX(), current.getX());
            int dz = Integer.compare(next.getZ(), current.getZ());
            if (dx != 0 || dz != 0) {
                boolean wideEnough =
                        dx != 0
                                ? this.hasAdultBeetleClearance(next.north())
                                        && this.hasAdultBeetleClearance(next.south())
                                : this.hasAdultBeetleClearance(next.east())
                                        && this.hasAdultBeetleClearance(next.west());
                if (!wideEnough) {
                    this.getNavigation().stop();
                }
            }
        }
    }

    private boolean hasAdultBeetleClearance(BlockPos pos) {
        BlockPos above = pos.above();
        BlockState state = this.level().getBlockState(pos);
        BlockState aboveState = this.level().getBlockState(above);
        return state.getCollisionShape(this.level(), pos).isEmpty()
                && aboveState.getCollisionShape(this.level(), above).isEmpty();
    }

    private boolean shouldPlaceChewingGumTrap(@Nullable Entity target) {
        return target instanceof Player
                && (this.distanceToSqr(target) > 4.0 || !this.hasLineOfSight(target));
    }

    private boolean canReplaceWithChewingGum(BlockPos pos) {
        BlockState state = this.level().getBlockState(pos);
        return state.isAir()
                || state.is(CCBlocks.SWEET_GRASS_PINK.get())
                || state.is(CCBlocks.SWEET_GRASS_PALE.get())
                || state.is(CCBlocks.SWEET_GRASS_YELLOW.get())
                || state.is(CCBlocks.SWEET_GRASS_RED.get());
    }

    private void tickBossBeetleBehavior() {
        if (!this.level().isClientSide) {
            int shootTicks = this.getBossShootTicks();
            if (shootTicks > 0) {
                this.entityData.set(BOSS_SHOOT_TICKS, shootTicks - 1);
            }

            if (!this.bossAwake) {
                this.entityData.set(BOSS_MELEE_MODE, false);
                this.entityData.set(BOSS_ATTACK_STATE, 0);
                this.entityData.set(BOSS_SHOOT_TICKS, 0);
                this.tickDormantBossRegeneration();
                this.stopHorizontalMovement();
                this.setMovementSpeedBase(0.0);
                this.tickDormantBossBeetleShooting();
            } else {
                this.setMovementSpeedBase(0.35);
                LivingEntity target = this.getTarget();
                if (!this.canBossTarget(target) || this.distanceToSqr(target) > 2304.0) {
                    target = null;
                }

                if (target == null) {
                    this.bossNoTargetTicks++;
                    this.bossVolleyChargeTicks = 0;
                    this.bossVolleyTicks = 0;
                    this.bossSpinTicks = 0;
                    this.bossMeleeCooldown = 0;
                    this.entityData.set(BOSS_MELEE_MODE, false);
                    this.entityData.set(BOSS_ATTACK_STATE, 0);
                    this.entityData.set(BOSS_SHOOT_TICKS, 0);
                    this.stopHorizontalMovement();
                    this.getNavigation().stop();
                    if (this.bossNoTargetTicks >= 240) {
                        this.setBossAwake(false);
                    }
                } else {
                    this.bossNoTargetTicks = 0;
                    this.setTarget(target);
                    this.getLookControl().setLookAt(target, 10.0F, this.getMaxHeadXRot());
                    if (!this.isBossMeleeHealth()) {
                        this.faceBossBeetleTarget(target);
                    }

                    if (this.tryStartForcedBossVolley()) {
                        this.entityData.set(BOSS_MELEE_MODE, false);
                        this.entityData.set(BOSS_ATTACK_STATE, 1);
                    } else {
                        if (this.bossCooldown > 0) {
                            this.bossCooldown--;
                        }

                        if (this.bossVolleyChargeTicks > 0) {
                            this.entityData.set(BOSS_MELEE_MODE, false);
                            this.entityData.set(BOSS_ATTACK_STATE, 1);
                            this.spawnBossBeetleVolleyChargeParticles((ServerLevel) this.level());
                            this.bossVolleyChargeTicks--;
                            if (this.bossVolleyChargeTicks <= 0) {
                                this.bossVolleyTicks = 50;
                            }
                        } else {
                            if (this.bossVolleyTicks > 0 && this.tickCount % 2 == 0) {
                                this.entityData.set(BOSS_MELEE_MODE, false);
                                this.entityData.set(BOSS_ATTACK_STATE, 2);
                                this.bossVolleyTicks--;
                                this.shootBossBall(target, 3, true);
                            }

                            if (this.bossSpinTicks > 0) {
                                this.entityData.set(BOSS_MELEE_MODE, false);
                                this.entityData.set(BOSS_ATTACK_STATE, 3);
                                this.spawnBossBeetleSpinParticles((ServerLevel) this.level());
                                this.bossSpinTicks--;
                                if (this.bossSpinTicks < 100) {
                                    this.shootBossBall(target, 2, false);
                                }
                            }

                            if (this.bossVolleyChargeTicks <= 0
                                    && this.bossVolleyTicks <= 0
                                    && this.bossSpinTicks <= 0
                                    && this.isBossMeleeHealth()) {
                                this.tickBossMeleeMode(target);
                            } else {
                                if (this.bossVolleyTicks <= 0 && this.bossSpinTicks <= 0) {
                                    this.entityData.set(BOSS_MELEE_MODE, false);
                                    this.entityData.set(BOSS_ATTACK_STATE, 0);
                                }

                                if (this.bossCooldown <= 0) {
                                    double healthPercent = this.getHealth() / this.getMaxHealth();
                                    this.bossCooldown =
                                            (int) (40.0 - (35.0 - healthPercent * 35.0));
                                    if (healthPercent < 0.5 && this.random.nextInt(6) == 0) {
                                        this.beginBossVolley();
                                    } else if (healthPercent < 0.84
                                            && this.random.nextInt(10) == 0) {
                                        this.bossSpinTicks = 200;
                                    } else {
                                        this.shootBossBall(target, 3, false);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean tryStartForcedBossVolley() {
        if (this.bossVolleyChargeTicks > 0 || this.bossVolleyTicks > 0) {
            return false;
        } else if (this.bossQueuedForcedVolleys > 0) {
            this.bossQueuedForcedVolleys--;
            this.beginBossVolley();
            return true;
        } else {
            this.checkBossVolleyHealthTriggers();
            if (this.bossQueuedForcedVolleys > 0) {
                this.bossQueuedForcedVolleys--;
                this.beginBossVolley();
                return true;
            } else {
                return false;
            }
        }
    }

    private void checkBossVolleyHealthTriggers() {
        if (this.isBossBeetle()) {
            if (!this.bossVolley75Triggered && this.getHealth() <= 75.0F) {
                this.bossVolley75Triggered = true;
                this.bossQueuedForcedVolleys++;
            }

            if (!this.bossVolley45Triggered && this.getHealth() <= 45.0F) {
                this.bossVolley45Triggered = true;
                this.bossQueuedForcedVolleys++;
            }
        }
    }

    private void beginBossVolley() {
        this.bossVolleyChargeTicks = 100;
        this.bossVolleyTicks = 0;
        this.bossSpinTicks = 0;
        this.bossCooldown = 80;
    }

    private void tickDormantBossRegeneration() {
        CandyMobHelper.tickDormantBossRegeneration(this);
    }

    private void tickBossMeleeMode(LivingEntity target) {
        this.entityData.set(BOSS_MELEE_MODE, true);
        this.entityData.set(BOSS_ATTACK_STATE, 0);
        this.setMovementSpeedBase(0.46);
        this.getLookControl().setLookAt(target, 10.0F, this.getMaxHeadXRot());
        this.getNavigation().moveTo(target, 0.46);
        if (this.bossCooldown <= 0) {
            this.shootBossBall(target, 3, false, true);
            double healthPercent = this.getHealth() / this.getMaxHealth();
            this.bossCooldown = (int) (40.0 - (35.0 - healthPercent * 35.0));
        }

        if (this.bossMeleeCooldown > 0) {
            this.bossMeleeCooldown--;
        }

        if (this.distanceToSqr(target) <= 9.0
                && this.hasLineOfSight(target)
                && this.bossMeleeCooldown <= 0) {
            target.hurt(this.damageSources().mobAttack(this), 4.0F);
            target.knockback(1.15, this.getX() - target.getX(), this.getZ() - target.getZ());
            this.bossMeleeCooldown = 28;
            this.swing(InteractionHand.MAIN_HAND);
        }
    }

    private boolean isBossMeleeHealth() {
        return this.isBossBeetle() && this.getHealth() <= this.getMaxHealth() * 0.3F;
    }

    private boolean hasSafeKnockbackLanding(double strength, double x, double z) {
        double length = Math.sqrt(x * x + z * z);
        if (length < 1.0E-4) {
            return true;
        } else {
            double distance = Math.min(2.5, Math.max(0.4, strength * 1.8));
            double dx = x / length * distance;
            double dz = z / length * distance;
            BlockPos landing =
                    BlockPos.containing(this.getX() - dx, this.getY() - 0.1, this.getZ() - dz);

            for (int yOffset = 0; yOffset <= 2; yOffset++) {
                BlockPos feet = landing.below(yOffset);
                if (this.level()
                        .getBlockState(feet)
                        .isFaceSturdy(this.level(), feet, Direction.UP)) {
                    return true;
                }
            }

            return false;
        }
    }

    private void faceBossBeetleTarget(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dy = target.getEyeY() - this.getEyeY();
        double dz = target.getZ() - this.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        if (!(horizontal < 1.0E-4)) {
            float yaw = (float) (Mth.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
            float pitch = (float) (-(Mth.atan2(dy, horizontal) * 180.0 / Math.PI));
            this.turnBossBeetle(yaw, pitch);
        }
    }

    private void turnBossBeetle(float yaw, float pitch) {
        this.setYRot(yaw);
        this.setXRot(pitch);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
    }

    private void updateBossBar() {
        if (this.isBossBeetle() && !this.level().isClientSide) {
            this.bossEvent.setProgress(
                    Math.max(0.0F, Math.min(1.0F, this.getHealth() / this.getMaxHealth())));
            this.bossEvent.setVisible(this.bossAwake);
        }
    }

    private void spawnBossBeetleVolleyChargeParticles(ServerLevel level) {
        double chargeProgress = 1.0 - this.bossVolleyChargeTicks / 100.0;
        double centerY = this.getY() + 3.0 + chargeProgress * 0.2;
        double spiralSpin = this.tickCount * 0.38;
        double maxRadius = 0.55 + chargeProgress * 0.95;

        for (int i = 0; i < 24; i++) {
            double step = i / 23.0;
            double radius = 0.12 + maxRadius * step;
            double waveY = Math.sin(spiralSpin + i * 0.5) * 0.055;

            for (int arm = 0; arm < 2; arm++) {
                double angle = spiralSpin * (arm == 0 ? 1.0 : -1.0) + i * 0.42 + arm * Math.PI;
                double x = this.getX() + Math.cos(angle) * radius;
                double z = this.getZ() + Math.sin(angle) * radius;
                DustParticleOptions particle =
                        (i + arm) % 3 == 0 ? BOSS_BEETLE_CANDY_SWIRL : BOSS_BEETLE_LICORICE_SWIRL;
                level.sendParticles(particle, x, centerY + waveY, z, 1, 0.0, 0.0, 0.0, 0.0);
                if ((i + arm + this.tickCount) % 4 == 0) {
                    level.sendParticles(
                            ParticleTypes.FLAME, x, centerY + waveY, z, 1, 0.0, 0.02, 0.0, 0.0);
                }
            }
        }

        for (int i = 0; i < 10; i++) {
            double angle = this.tickCount * 0.22 + i * Math.PI * 2.0 / 10.0;
            double petalRadius =
                    maxRadius * (0.72 + Math.sin(angle * 3.0 + this.tickCount * 0.12) * 0.18);
            double x = this.getX() + Math.cos(angle) * petalRadius;
            double z = this.getZ() + Math.sin(angle) * petalRadius;
            level.sendParticles(
                    BOSS_BEETLE_SUGAR_GLEAM, x, centerY + 0.05, z, 1, 0.0, 0.0, 0.0, 0.0);
        }

        if (this.tickCount % 3 == 0) {
            level.sendParticles(
                    ParticleTypes.REVERSE_PORTAL,
                    this.getX(),
                    centerY,
                    this.getZ(),
                    3,
                    0.2,
                    0.04,
                    0.2,
                    0.02);
        }
    }

    private void spawnBossBeetleSpinParticles(ServerLevel level) {
        for (int i = 0; i <= 16; i++) {
            double angle = (i * 11.25 + this.tickCount) / 90.0 * Math.PI;
            double radius = Math.cos(this.tickCount * 0.05) * 2.5;
            double x = this.getX() - Math.sin(angle) * radius;
            double z = this.getZ() + Math.cos(angle) * radius;
            double yWave =
                    i % 2 == 0
                            ? Math.cos(this.tickCount * 0.05)
                            : Math.cos((this.tickCount + 10) * 0.05);
            level.sendParticles(
                    ParticleTypes.FLAME, x, this.getY() + 3.0 + yWave, z, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    private void shootBossBall(LivingEntity target, int power, boolean lob) {
        this.shootBossBall(target, power, lob, true);
    }

    private void shootBossBall(LivingEntity target, int power, boolean lob, boolean turnBody) {
        if (this.level() instanceof ServerLevel serverLevel) {
            double dx = target.getX() - this.getX();
            double dy = target.getEyeY() - this.getEyeY();
            double dz = target.getZ() - this.getZ();
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            float aimYaw =
                    horizontal < 1.0E-4
                            ? this.getYRot()
                            : (float) (Mth.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
            float aimPitch =
                    horizontal < 1.0E-4
                            ? this.getXRot()
                            : (float) (-(Mth.atan2(dy, horizontal) * 180.0 / Math.PI));
            if (turnBody) {
                this.turnBossBeetle(aimYaw, aimPitch);
            }

            GummyBallEntity ball = new GummyBallEntity(serverLevel, this, power);
            ball.setBossBeetleProjectile(true);
            if (lob) {
                ball.setAirState(1);
                ball.setPower(3);
                ball.setPos(this.getX(), this.getY() + 2.0, this.getZ());
                ball.setDeltaMovement(
                        ((this.random.nextBoolean() ? -1.0 : 1.0) * 3.0
                                        + this.random.nextDouble() * 6.0)
                                / 40.0,
                        1.5,
                        ((this.random.nextBoolean() ? -1.0 : 1.0) * 3.0
                                        + this.random.nextDouble() * 6.0)
                                / 40.0);
            } else {
                float velocity = power == 3 ? 0.8F : 1.5F;
                ball.shootFromCandySource(this, aimYaw, aimPitch, velocity);
                if (power == 2) {
                    ball.setAirState(3);
                }
            }

            serverLevel.addFreshEntity(ball);
            if (power == 3 && this.getBossShootTicks() <= 2) {
                this.entityData.set(BOSS_SHOOT_TICKS, 12);
            }

            this.playSound(SoundEvents.ARROW_SHOOT, 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
        }
    }

    private void tickDormantBossBeetleShooting() {
        LivingEntity target = this.nearestDormantBossPlayer();
        if (target == null) {
            if (this.bossDormantShootCooldown > 0) {
                this.bossDormantShootCooldown--;
            }
        } else {
            this.faceBossBeetleTarget(target);
            this.getLookControl().setLookAt(target, 10.0F, this.getMaxHeadXRot());
            if (this.bossDormantShootCooldown > 0) {
                this.bossDormantShootCooldown--;
            } else {
                this.shootBossBall(target, 3, false, true);
                this.bossDormantShootCooldown = 36 + this.random.nextInt(18);
            }
        }
    }

    @Nullable
    private LivingEntity nearestDormantBossPlayer() {
        Player nearest = null;
        double nearestDistanceSqr = Double.MAX_VALUE;

        for (Player player : this.level().players()) {
            if (CandyTargeting.canAttackPlayer(player) && this.isDormantBossPlayerInFront(player)) {
                double distanceSqr = this.distanceToSqr(player);
                if (distanceSqr < nearestDistanceSqr) {
                    nearest = player;
                    nearestDistanceSqr = distanceSqr;
                }
            }
        }

        return nearest;
    }

    private boolean isDormantBossPlayerInFront(Player player) {
        if (this.hasLineOfSight(player)
                && !(Math.abs(player.getY() - this.getY()) > 2.25)
                && !(player.getEyeY() < this.getY() + 0.45)) {
            double dx = player.getX() - this.getX();
            double dz = player.getZ() - this.getZ();
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            if (!(horizontal < 1.0E-4) && !(horizontal > 5.0)) {
                float yawRad = this.getYRot() * (float) (Math.PI / 180.0);
                double lookX = -Mth.sin(yawRad);
                double lookZ = Mth.cos(yawRad);
                double dot = lookX * (dx / horizontal) + lookZ * (dz / horizontal);
                return dot >= 0.35;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private boolean canBossTarget(@Nullable Entity entity) {
        if (!(entity instanceof LivingEntity living && entity != this && living.isAlive())) {
            return false;
        } else {
            return entity instanceof BasicCandySpiderEntity spider && spider.isBossBeetle()
                    ? false
                    : CandyTargeting.canAttackEntity(entity);
        }
    }

    private void setMovementSpeedBase(double value) {
        CandyMobHelper.setMovementSpeedBase(this, value);
    }

    private void stopHorizontalMovement() {
        CandyMobHelper.stopHorizontalMovement(this, false);
    }

    private boolean isBeetle() {
        return this.getType() == CCEntityTypes.BEETLE.get();
    }

    public boolean isBossBeetle() {
        return this.getType() == CCEntityTypes.BOSS_BEETLE.get();
    }

    private static final class AngryHurtByTargetGoal extends HurtByTargetGoal {
        private final BasicCandySpiderEntity beetle;

        private AngryHurtByTargetGoal(BasicCandySpiderEntity beetle) {
            super(beetle);
            this.beetle = beetle;
        }

        @Override
        public boolean canUse() {
            return this.beetle.isAngry() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return this.beetle.isAngry() && super.canContinueToUse();
        }
    }

    private static final class AngryPlayerTargetGoal extends NearestAttackableTargetGoal<Player> {
        private final BasicCandySpiderEntity beetle;

        private AngryPlayerTargetGoal(BasicCandySpiderEntity beetle) {
            super(
                    beetle,
                    Player.class,
                    10,
                    true,
                    false,
                    entity ->
                            entity instanceof Player player
                                    && CandyTargeting.canAttackPlayer(player));
            this.beetle = beetle;
        }

        @Override
        public boolean canUse() {
            return this.beetle.isAngry() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return this.beetle.isAngry() && super.canContinueToUse();
        }
    }
}
