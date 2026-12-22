package io.github.catsightgk.confect.entity.monster.jelly;

import io.github.catsightgk.confect.entity.CandyMobHelper;
import io.github.catsightgk.confect.entity.CandyTargeting;
import io.github.catsightgk.confect.entity.projectile.GummyBallEntity;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCFluids;
import io.github.catsightgk.confect.registry.CCItems;
import io.github.catsightgk.confect.registry.CCSoundEvents;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public abstract class BasicCandySlimeEntity extends Slime {
    protected static final Direction[] DIRECTIONS = Direction.values();
    private static final Vec3[] DIRECTION_VECTORS = createDirectionVectors();
    public static final int JELLY_QUEEN_SLEEP_MODE = 0;
    public static final int JELLY_QUEEN_PINK_MODE = 1;
    public static final int JELLY_QUEEN_BLUE_MODE = 2;
    public static final int JELLY_QUEEN_BROWN_MODE = 3;
    public static final int BOSS_SLAM_POSE_TICKS = 52;
    public static final int BOSS_SLAM_LANDING_TICKS = 26;
    public static final int KING_EXPAND_POSE_TICKS = 36;
    public static final int KING_EXPAND_IMPACT_TICKS = 12;
    public static final int KING_DASH_POSE_TICKS = 54;
    public static final int KING_DASH_CHARGE_TICKS = 22;
    public static final int KING_DASH_TRAVEL_TICKS = 12;
    public static final int KING_DASH_RECOVERY_TICKS =
            KING_DASH_POSE_TICKS - KING_DASH_CHARGE_TICKS - KING_DASH_TRAVEL_TICKS;
    private static final int BOSS_BOUNCE_POSE_TICKS = 64;
    private static final int BOSS_BOUNCE_CHARGE_TICKS = 40;
    private static final int BOSS_REST_TICKS = 40;
    private static final int INHERITED_TARGET_RESOLVE_INTERVAL = 10;
    private static final int BOSS_LOST_TARGET_TICKS = 200;
    private static final int BOSS_JELLY_BALL_MIN_DROP = 16;
    private static final int BOSS_JELLY_BALL_MAX_DROP = 32;
    private static final double BOSS_TARGET_RANGE = 64.0;
    private static final EntityDataAccessor<Boolean> BOSS_AWAKE =
            SynchedEntityData.defineId(BasicCandySlimeEntity.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Integer> JELLY_QUEEN_MODE =
            SynchedEntityData.defineId(BasicCandySlimeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BOSS_SLAM_TICKS =
            SynchedEntityData.defineId(BasicCandySlimeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> KING_EXPAND_TICKS =
            SynchedEntityData.defineId(BasicCandySlimeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> KING_DASH_TICKS =
            SynchedEntityData.defineId(BasicCandySlimeEntity.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Integer> PEZ_ROLL_TICKS =
            SynchedEntityData.defineId(BasicCandySlimeEntity.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Integer> PEZ_ATTACH_FACE =
            SynchedEntityData.defineId(BasicCandySlimeEntity.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Integer> PEZ_PREVIOUS_ATTACH_FACE =
            SynchedEntityData.defineId(BasicCandySlimeEntity.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Integer> PEZ_ATTACH_TRANSITION_TICKS =
            SynchedEntityData.defineId(BasicCandySlimeEntity.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Integer> PEZ_ROLL_DIRECTION =
            SynchedEntityData.defineId(BasicCandySlimeEntity.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Integer> PEZ_ROLL_STEPS =
            SynchedEntityData.defineId(BasicCandySlimeEntity.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Float> PEZ_ROLL_DISTANCE =
            SynchedEntityData.defineId(BasicCandySlimeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> BOSS_BOUNCE_TICKS =
            SynchedEntityData.defineId(BasicCandySlimeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BOSS_RESTING_TICKS =
            SynchedEntityData.defineId(BasicCandySlimeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BOSS_SLAM_LANDED =
            SynchedEntityData.defineId(BasicCandySlimeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DASH_IMPACT_TICKS =
            SynchedEntityData.defineId(BasicCandySlimeEntity.class, EntityDataSerializers.INT);
    private final Set<Integer> dashHitTargets = new HashSet<>();
    private Vec3 dashDirection = Vec3.ZERO;
    private int clientAwakeTicks;
    private int previousClientAwakeTicks;
    protected int specialAttackCooldown;
    private boolean dormantRotationInitialized;
    private float dormantYRot;
    private float dormantYHeadRot;
    protected int bossJumpCooldown;
    protected int bossLostTargetTicks;
    private int bossRangedCooldown;
    protected int kingExpandCooldown;
    private int kingDashCooldown;
    private int kingDashChargeTicks;
    private int bossBounceCooldown;
    private int inheritedTargetResolveCooldown;
    private boolean bossBounceDamageReady;
    private boolean kingExpandDamageReady;
    @Nullable private LivingEntity kingDashTarget;
    private int bossMultiTargetSlamCount;
    private boolean bossWasOnGround = true;
    private float bossLastFallDistance;
    protected boolean bossSlamAttackActive;
    protected boolean bossSlamDamageReady;
    private int bossSlamBlockedTicks;
    private int bossSlamStrafeSide = 1;
    private final ServerBossEvent bossEvent =
            new ServerBossEvent(
                    this.getDisplayName(), BossBarColor.PURPLE, BossBarOverlay.PROGRESS);
    @Nullable private LivingEntity bossRetaliationTarget;
    @Nullable private UUID jellySummonerUuid;
    @Nullable private UUID inheritedBossTargetUuid;

    public BasicCandySlimeEntity(EntityType<? extends BasicCandySlimeEntity> type, Level level) {
        super(type, level);
        if (this.isCandyBoss()) {
            this.bossEvent.setName(type.getDescription());
            this.bossEvent.setColor(this.getBossBarColor());
        }
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.targetSelector.removeAllGoals(goal -> true);
        this.targetSelector.addGoal(
                1,
                new NearestAttackableTargetGoal<>(
                        this,
                        Player.class,
                        10,
                        true,
                        false,
                        entity -> {
                            if (entity instanceof Player player
                                    && CandyTargeting.canAttackPlayer(player)) {
                                return true;
                            }

                            return false;
                        }));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        if (this.isCandyBoss()) {
            this.entityData.define(BOSS_AWAKE, false);
            this.entityData.define(BOSS_SLAM_TICKS, 0);
            this.entityData.define(BOSS_SLAM_LANDED, false);
            this.entityData.define(KING_EXPAND_TICKS, 0);
            this.entityData.define(BOSS_RESTING_TICKS, 0);
        }

        if (this.isJellyQueen()) {
            this.entityData.define(JELLY_QUEEN_MODE, 0);
        }

        if (this.isKingSlime() || this.isJellyQueen()) {
            this.entityData.define(KING_DASH_TICKS, 0);
            this.entityData.define(DASH_IMPACT_TICKS, 0);
            this.entityData.define(BOSS_BOUNCE_TICKS, 0);
        }

        if (this.isPezJelly()) {
            this.entityData.define(PEZ_ROLL_TICKS, 0);
            this.entityData.define(PEZ_ATTACH_FACE, Direction.UP.ordinal());
            this.entityData.define(PEZ_PREVIOUS_ATTACH_FACE, Direction.UP.ordinal());
            this.entityData.define(PEZ_ATTACH_TRANSITION_TICKS, 0);
            this.entityData.define(PEZ_ROLL_DIRECTION, Direction.NORTH.ordinal());
            this.entityData.define(PEZ_ROLL_STEPS, 0);
            this.entityData.define(PEZ_ROLL_DISTANCE, 0.0F);
        }
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            MobSpawnType spawnType,
            @Nullable SpawnGroupData spawnData,
            @Nullable CompoundTag tag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnData, tag);
        this.applyLegacySpawnSize();
        return data;
    }

    @Override
    public void aiStep() {
        boolean candyBoss = this.isCandyBoss();
        boolean clientSide = this.level().isClientSide;
        if (!clientSide && this.isPezRollingMovement()) {
            this.setDeltaMovement(Vec3.ZERO);
        }

        if (candyBoss && !this.isBossAwake()) {
            this.freezeSleepingBoss();
        }

        if (!clientSide && this.isBossSpecialMovementLocked()) {
            this.stopHorizontalMovement(true);
            this.getNavigation().stop();
        }
        super.aiStep();
        if (!clientSide && this.inheritedBossTargetUuid != null) {
            this.tickInheritedBossTarget();
        }

        if (candyBoss && !clientSide) {
            this.updateBossBar();
        }

        if (this.specialAttackCooldown > 0) {
            this.specialAttackCooldown--;
        }

        if (clientSide) {
            if (candyBoss) {
                this.previousClientAwakeTicks = this.clientAwakeTicks;
                this.clientAwakeTicks =
                        Mth.clamp(this.clientAwakeTicks + (this.isBossAwake() ? 1 : -1), 0, 12);
            }
            this.tickClientJellyEffects();
        }

        if (candyBoss && !clientSide) {
            this.tickServerBossBehavior();
        }

        if (candyBoss && !this.isBossAwake()) {
            this.freezeSleepingBoss();
        }

        if (!clientSide) {
            this.tickRetaliationTarget();
        }
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.level().isClientSide || !this.isPezRollingMovement()) {
            super.travel(travelVector);
        }
    }

    protected boolean isPezRollingMovement() {
        return false;
    }

    private void tickServerBossBehavior() {
        this.tickBossSlamLandingAndAnimation();
        this.tickKingBossSpecialAnimation();
        this.tickBossBounceAndRest();
        this.tickPezRollSkill();
        this.tickBossAwakeBehavior();
    }

    @Override
    protected void jumpFromGround() {
        if (!this.isCandyBoss()
                || (this.isBossAwake()
                        && !this.bossSlamAttackActive
                        && !this.isBossSpecialMovementLocked())) {
            super.jumpFromGround();
        }
    }

    @Override
    public void playerTouch(Player player) {
        if (!this.isBossSpecialMovementLocked()
                && CandyTargeting.canAttackPlayer(player)
                && this.isAlive()
                && this.specialAttackCooldown <= 0
                && (!this.isCandyBoss() || this.isBossAwake())) {
            this.attackTouchingPlayer(player);
        }
    }

    @Override
    protected boolean isDealsDamage() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        LivingEntity livingAttacker = getLivingAttacker(source);
        if (livingAttacker instanceof BasicCandySlimeEntity slimeAttacker
                && this.isSummonedAlly(slimeAttacker)) {
            return false;
        }

        if (source.getEntity() == null
                && source.getDirectEntity() == null
                && this.isInGrenadine()) {
            return false;
        } else if (this.isCandyBoss() && source.is(DamageTypeTags.IS_PROJECTILE)) {
            boolean wasAwake = this.isBossAwake();
            if (!this.level().isClientSide
                    && livingAttacker != null
                    && (wasAwake || this.shouldDormantBossWakeFromMobAttack(livingAttacker))) {
                this.activateBossFromDamage(livingAttacker);
            }

            this.reflectProjectile(source);
            if (!wasAwake) {
                return false;
            } else {
                return this.isBossAwake() && this.random.nextInt(4) != 0
                        ? false
                        : super.hurt(source, amount * 0.5F);
            }
        } else {
            if (source.getEntity() instanceof BasicCandySlimeEntity slimeAttacker
                    && !this.isCandyBoss()
                    && !this.isPezJelly()
                    && !isForcedJellyConflict(slimeAttacker, this)) {
                return false;
            }

            if (!this.level().isClientSide && livingAttacker != null) {
                if (this.isCandyBoss()) {
                    this.activateBossFromDamage(livingAttacker);
                } else {
                    this.setRetaliationTarget(livingAttacker);
                }
            }

            if (this.isCandyBoss() && source.is(DamageTypeTags.IS_FALL)) {
                return false;
            } else if (this.isJellyQueen()) {
                return this.hurtAsBoss(source, amount, livingAttacker);
            } else {
                if (this.isKingSlime() && !this.level().isClientSide && this.getSize() > 1) {
                    this.shrinkKingSlimeFromHealth();
                }

                if (this.isCandyBoss()
                        && !this.level().isClientSide
                        && source.getEntity() != null
                        && source.getEntity() instanceof Player player
                        && amount > 1.0F
                        && !player.getAbilities().instabuild) {
                    this.knockbackAttackingPlayer(player);
                }

                boolean hurt = super.hurt(source, amount);
                if (!this.level().isClientSide
                        && hurt
                        && this.isCandyBoss()
                        && livingAttacker != null) {
                    this.activateBossFromDamage(livingAttacker);
                }

                return hurt;
            }
        }
    }

    @Nullable
    private static LivingEntity getLivingAttacker(DamageSource source) {
        return CandyMobHelper.getLivingAttacker(source);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!this.canAttackTarget(target)) {
            this.setTarget(null);
            return false;
        } else if (!this.isAlive()
                || this.specialAttackCooldown > 0
                || this.isBossSpecialMovementLocked()) {
            return false;
        } else if (this.isCandyBoss() && !this.isBossAwake()) {
            return false;
        }
        return this.attackTarget(target);
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (this.isCandyBoss()) {
            this.bossEvent.addPlayer(player);
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide && reason == RemovalReason.KILLED && this.getSize() > 1) {
            this.splitPezJellyOnDeath();
            this.setSize(1, false);
        }

        super.remove(reason);
    }

    protected void dropBossJellyBalls(Item jellyBall) {
        int count = 16 + this.random.nextInt(17);
        this.spawnAtLocation(new ItemStack(jellyBall, count));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.isCandyBoss()) {
            if (this.isBossAwake()) {
                tag.putBoolean("BossAwake", true);
            }

            putIntIfNonZero(tag, "BossLostTargetTicks", this.bossLostTargetTicks);
            putIntIfNonZero(tag, "BossRangedCooldown", this.bossRangedCooldown);
            putIntIfNonZero(tag, "KingExpandCooldown", this.kingExpandCooldown);
            if (this.isKingSlime() || this.isJellyQueen()) {
                putIntIfNonZero(tag, "KingDashCooldown", this.kingDashCooldown);
                putIntIfNonZero(tag, "BossMultiTargetSlamCount", this.bossMultiTargetSlamCount);
            }
        }

        if (this.jellySummonerUuid != null) {
            tag.putUUID("JellySummoner", this.jellySummonerUuid);
        }

        if (this.inheritedBossTargetUuid != null) {
            tag.putUUID("InheritedBossTarget", this.inheritedBossTargetUuid);
        }
    }

    protected static void putIntIfNonZero(CompoundTag tag, String key, int value) {
        if (value != 0) {
            tag.putInt(key, value);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (this.isCandyBoss()) {
            this.setBossAwake(tag.getBoolean("BossAwake"));
            this.bossLostTargetTicks = tag.getInt("BossLostTargetTicks");
            this.bossRangedCooldown = tag.getInt("BossRangedCooldown");
            this.kingExpandCooldown = tag.getInt("KingExpandCooldown");
            if (this.isKingSlime() || this.isJellyQueen()) {
                this.kingDashCooldown = tag.getInt("KingDashCooldown");
                this.bossMultiTargetSlamCount = tag.getInt("BossMultiTargetSlamCount");
            }
        }

        this.jellySummonerUuid = tag.hasUUID("JellySummoner") ? tag.getUUID("JellySummoner") : null;
        this.inheritedBossTargetUuid =
                tag.hasUUID("InheritedBossTarget") ? tag.getUUID("InheritedBossTarget") : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SLIME_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SLIME_DEATH;
    }

    @Override
    protected SoundEvent getSquishSound() {
        return SoundEvents.SLIME_SQUISH;
    }

    @Override
    protected SoundEvent getJumpSound() {
        return SoundEvents.SLIME_JUMP;
    }

    @Override
    protected ParticleOptions getParticleType() {
        return this.jellyLandingParticle();
    }

    @Override
    protected boolean spawnCustomParticles() {
        if (!this.level().isClientSide) {
            return true;
        } else {
            int size = this.getSize();
            ParticleOptions particle = this.getParticleType();

            for (int i = 0; i < size * 8; i++) {
                float angle = this.random.nextFloat() * (float) (Math.PI * 2);
                float radius = this.random.nextFloat() * 0.5F + 0.5F;
                double dx = (double) (Mth.sin(angle) * (float) size * 0.5F * radius);
                double dz = (double) (Mth.cos(angle) * (float) size * 0.5F * radius);
                this.level()
                        .addParticle(
                                particle,
                                this.getX() + dx,
                                this.getY(),
                                this.getZ() + dz,
                                0.0,
                                0.0,
                                0.0);
            }

            return true;
        }
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(
                CCSoundEvents.STEP_JELLY.get(), 0.18F, 0.9F + this.random.nextFloat() * 0.2F);
    }

    private void tickBossAwakeBehavior() {
        if (this.isCandyBoss() && !this.level().isClientSide) {
            if (!this.isBossAwake()) {
                this.tickDormantBossRegeneration();
            }

            if (this.isJellyQueen()) {
                this.tickJellyQueenBossBehavior();
            } else {
                LivingEntity target = this.findBossAttackTarget();
                AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
                if (target == null) {
                    this.tickBossLostTarget(speed);
                } else {
                    this.bossLostTargetTicks = 200;
                    if (this.isBossSpecialMovementLocked()) {
                        setBaseValueIfChanged(speed, 0.0);
                        this.stopHorizontalMovement(true);
                        this.getNavigation().stop();
                    } else {
                        if (this.isBossAwake()) {
                            setBaseValueIfChanged(speed, this.awakeMovementSpeed());
                        }

                        this.tickBossRangedAttack(target);
                        if (this.isKingSlime() && this.tickKingSlimeSpecials(target)) {
                            return;
                        }

                        if (this.isPezJelly()) {
                            this.tickPezExpandSpecial(target);
                            this.tickPezRollTrigger(target);
                            if (this.getPezRollTicks() > 0) {
                                setBaseValueIfChanged(speed, 0.0);
                                return;
                            }
                        }

                        if (this.bossJumpCooldown > 0) {
                            this.bossJumpCooldown--;
                        }

                        if (this.isBossAwake() && this.onGround() && this.bossJumpCooldown <= 0) {
                            this.bossJumpCooldown = this.nextSlamCooldown();
                            if (!this.tryReplaceSlam(target)) {
                                this.launchBossSlamAt(target);
                            }
                        }
                    }
                }
            }
        }
    }

    protected boolean tryReplaceSlam(LivingEntity target) {
        return false;
    }

    protected final boolean isBossSpecialMovementLocked() {
        return this.isBossResting()
                || this.getKingExpandTicks() > 0
                || this.getKingDashTicks() > 0
                || this.getBossBounceTicks() > 0;
    }

    protected void tickJellyQueenBossBehavior() {}

    private void tickBossSlamLandingAndAnimation() {
        if (this.isCandyBoss() && !this.level().isClientSide) {
            int slamTicks = this.getBossSlamTicks();
            if (slamTicks > 0) {
                this.setBossSlamTicks(slamTicks - 1);
            }

            boolean grounded = this.onGround();
            if (this.bossSlamAttackActive && !this.bossWasOnGround && grounded) {
                this.bossLastFallDistance = this.fallDistance;
                this.setBossSlamTicks(BOSS_SLAM_LANDING_TICKS);
                this.entityData.set(BOSS_SLAM_LANDED, true);
                int hits = this.damageBossSlamTargets();
                this.trackBossSlamCombo(hits);
                this.triggerBossSlamLandingEffects();
                if (!this.isBossSpecialMovementLocked()) {
                    this.tryStartHeightBonusDash();
                }
                this.bossSlamAttackActive = false;
                this.bossSlamDamageReady = false;
            } else if (this.bossSlamAttackActive
                    && !grounded
                    && this.getDeltaMovement().y < -0.05) {
                this.damageBossSlamTargets();
            }

            if (this.bossSlamAttackActive && !grounded && this.horizontalCollision) {
                this.bossSlamBlockedTicks = Math.min(20, this.bossSlamBlockedTicks + 1);
            } else if (!this.bossSlamAttackActive) {
                this.bossSlamBlockedTicks = Math.max(0, this.bossSlamBlockedTicks - 1);
            }

            this.bossWasOnGround = grounded;
        }
    }

    private void tickKingBossSpecialAnimation() {
        if ((this.isPezJelly() || this.isKingSlime() || this.isJellyQueen())
                && !this.level().isClientSide) {
            if (this.kingExpandCooldown > 0) {
                this.kingExpandCooldown--;
            }

            if (this.kingDashCooldown > 0) {
                this.kingDashCooldown--;
            }

            int expandTicks = this.getKingExpandTicks();
            if (expandTicks > 0) {
                this.setKingExpandTicks(expandTicks - 1);
                this.setDeltaMovement(0.0, Math.min(0.0, this.getDeltaMovement().y), 0.0);
                this.getNavigation().stop();
                int impactTicks = this.isKingSlime() ? KING_EXPAND_IMPACT_TICKS + 1 : 10;
                if (this.kingExpandDamageReady && expandTicks <= impactTicks) {
                    this.kingExpandDamageReady = false;
                    this.damageKingExpandTargets();
                }

                if (expandTicks - 1 <= 0) {
                    this.startBossResting();
                }
            }

            this.tickKingDash();
        }
    }

    private void tickBossBounceAndRest() {
        if (this.isCandyBoss() && !this.level().isClientSide) {
            int restTicks = this.getBossRestingTicks();
            if (restTicks > 0) {
                this.setBossRestingTicks(restTicks - 1);
                this.setDeltaMovement(0.0, Math.min(0.0, this.getDeltaMovement().y), 0.0);
                this.getNavigation().stop();
                if (this.level() instanceof ServerLevel serverLevel && this.tickCount % 4 == 0) {
                    serverLevel.sendParticles(
                            ParticleTypes.FALLING_WATER,
                            this.getX(),
                            this.getY() + (double) this.getBbHeight() * 0.7,
                            this.getZ(),
                            10,
                            (double) this.getBbWidth() * 0.32,
                            (double) this.getBbHeight() * 0.22,
                            (double) this.getBbWidth() * 0.32,
                            0.035);
                }
            }

            if (this.bossBounceCooldown > 0) {
                this.bossBounceCooldown--;
            }

            int bounceTicks = this.getBossBounceTicks();
            if (bounceTicks > 0) {
                this.setBossBounceTicks(bounceTicks - 1);
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                this.getNavigation().stop();
                if (this.bossBounceDamageReady && bounceTicks <= 24) {
                    this.bossBounceDamageReady = false;
                    this.damageBossBounceTargets();
                }

                if (bounceTicks - 1 <= 0) {
                    this.startBossResting();
                }
            }
        }
    }

    protected void launchBossSlamAt(LivingEntity target) {
        this.getLookControl().setLookAt(target);
        double horizontalPower = this.bossSlamHorizontalPower();
        double yPower = this.isInWater() ? 4.0 : 1.5;
        Vec3 horizontal = this.chooseBossSlamVector(target, horizontalPower);
        this.setJumping(true);
        this.setDeltaMovement(horizontal.x, yPower, horizontal.z);
        this.hasImpulse = true;
        this.bossSlamAttackActive = true;
        this.bossSlamDamageReady = true;
        this.bossWasOnGround = false;
        this.entityData.set(BOSS_SLAM_LANDED, false);
        this.setBossSlamTicks(BOSS_SLAM_POSE_TICKS);
        this.performBossSlamSpecials(target);
        this.playSound(
                this.getJumpSound(),
                this.getSoundVolume(),
                ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) * 0.8F);
    }

    private Vec3 chooseBossSlamVector(LivingEntity target, double horizontalPower) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double distance = Math.max(0.1, Math.sqrt(dx * dx + dz * dz));
        Vec3 direct = new Vec3(dx / distance, 0.0, dz / distance);
        boolean shouldStrafe = this.bossSlamBlockedTicks >= 3 || !this.hasLineOfSight(target);
        if (shouldStrafe && !this.isBossSlamPathOpen(direct, horizontalPower)) {
            double[] angles = new double[] {24.0, -24.0, 42.0, -42.0, 62.0, -62.0};
            Vec3 best = direct;
            double bestScore = -999.0;

            for (double angle : angles) {
                double signedAngle = angle * (double) this.bossSlamStrafeSide;
                Vec3 candidate = rotateHorizontal(direct, signedAngle);
                if (this.isBossSlamPathOpen(candidate, horizontalPower)) {
                    Vec3 projected =
                            this.position().add(candidate.scale(Math.max(2.0, distance * 0.55)));
                    double targetScore = -projected.distanceToSqr(target.position());
                    double sideScore = Math.abs(angle) < 45.0 ? 0.35 : 0.0;
                    double score = targetScore + sideScore;
                    if (score > bestScore) {
                        best = candidate;
                        bestScore = score;
                    }
                }
            }

            this.bossSlamStrafeSide *= -1;
            return best.scale(horizontalPower);
        } else {
            return direct.scale(horizontalPower);
        }
    }

    private boolean isBossSlamPathOpen(Vec3 direction, double horizontalPower) {
        if (direction.lengthSqr() < 1.0E-4) {
            return false;
        } else {
            Vec3 normalized = direction.normalize();
            double step = Math.max(0.45, horizontalPower * 1.15);

            for (int i = 1; i <= 4; i++) {
                Vec3 offset = normalized.scale(step * (double) i);
                if (!this.level()
                        .noCollision(
                                this,
                                this.getBoundingBox()
                                        .move(offset.x, 0.35 + (double) i * 0.12, offset.z))) {
                    return false;
                }
            }

            return true;
        }
    }

    private static Vec3 rotateHorizontal(Vec3 direction, double degrees) {
        double radians = Math.toRadians(degrees);
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        return new Vec3(
                        direction.x * cos - direction.z * sin,
                        0.0,
                        direction.x * sin + direction.z * cos)
                .normalize();
    }

    private static Vec3[] createDirectionVectors() {
        Vec3[] vectors = new Vec3[DIRECTIONS.length];

        for (Direction direction : DIRECTIONS) {
            vectors[direction.ordinal()] = Vec3.atLowerCornerOf(direction.getNormal());
        }

        return vectors;
    }

    protected static Vec3 directionVector(Direction direction) {
        return DIRECTION_VECTORS[direction.ordinal()];
    }

    protected void tickBossRangedAttack(LivingEntity target) {
        if (this.isBossAwake() && this.level() instanceof ServerLevel serverLevel) {
            if (this.bossRangedCooldown > 0) {
                this.bossRangedCooldown--;
            } else {
                double distanceSqr = this.distanceToSqr(target);
                boolean highOrFar = target.getY() - this.getY() > 4.0 || distanceSqr > 144.0;
                if (highOrFar && this.hasLineOfSight(target)) {
                    this.shootBossJellyBall(serverLevel, target);
                    this.bossRangedCooldown = this.nextBossRangedCooldown();
                }
            }
        }
    }

    private void shootBossJellyBall(ServerLevel level, LivingEntity target) {
        GummyBallEntity ball = new GummyBallEntity(level, this, 5);
        ball.setVisualVariant(this.bossJellyBallVisual());
        ball.setBonusDamage(5.0F);
        ball.setPos(this.getX(), this.getEyeY() - 0.1, this.getZ());
        double dx = target.getX() - this.getX();
        double dy = target.getEyeY() - ball.getY();
        double dz = target.getZ() - this.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        ball.shoot(dx, dy + distance * 0.08, dz, 1.25F, 6.0F);
        level.addFreshEntity(ball);
        this.playSound(SoundEvents.SNOWBALL_THROW, 1.0F, 0.85F + this.random.nextFloat() * 0.25F);
    }

    protected int bossJellyBallVisual() {
        return 0;
    }

    protected boolean tickKingSlimeSpecials(LivingEntity target) {
        if (!this.onGround() || this.bossSlamAttackActive || this.isBossSpecialMovementLocked()) {
            return false;
        }

        double distance = this.distanceToSqr(target);
        if (this.isJellyQueen()
                && this.kingExpandCooldown <= 0
                && distance < 196.0
                && Math.abs(this.getDeltaMovement().y) < 0.05
                && this.random.nextInt(28) == 0) {
            this.startKingExpandAttack();
        } else if (this.bossBounceCooldown <= 0
                && distance < 81.0
                && this.random.nextInt(this.isJellyQueen() ? 48 : 36) == 0) {
            this.startBossBounceAttack();
        } else if (this.kingDashCooldown <= 0
                && distance > 49.0
                && Math.abs(target.getY() - this.getY()) < 4.0
                && this.hasLineOfSight(target)
                && this.random.nextInt(28) == 0) {
            this.startKingDashAttack(target);
        }
        return this.isBossSpecialMovementLocked();
    }

    private void startBossBounceAttack() {
        this.setBossBounceTicks(64);
        this.bossBounceCooldown =
                this.isJellyQueen()
                        ? 210 + this.random.nextInt(100)
                        : 170 + this.random.nextInt(90);
        this.bossBounceDamageReady = true;
        this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
        this.getNavigation().stop();
        this.playSound(SoundEvents.SLIME_SQUISH, 1.35F, 0.5F);
    }

    private void damageBossBounceTargets() {
        if (this.level() instanceof ServerLevel serverLevel) {
            double radius =
                    Math.max(this.isJellyQueen() ? 4.25 : 5.25, (double) this.getSize() * 0.58);

            for (LivingEntity target :
                    serverLevel.getEntitiesOfClass(
                            LivingEntity.class,
                            this.getBoundingBox().inflate(radius, 1.8, radius),
                            this::canBossTarget)) {
                if (target != this
                        && target.hurt(
                                this.damageSources().mobAttack(this),
                                this.isJellyQueen() ? 4.0F : 8.0F)) {
                    double dx = target.getX() - this.getX();
                    double dz = target.getZ() - this.getZ();
                    double length = Math.max(0.1, Math.sqrt(dx * dx + dz * dz));
                    double push = this.isJellyQueen() ? 1.35 : 2.0;
                    target.push(
                            dx / length * push,
                            this.isJellyQueen() ? 0.52 : 0.8,
                            dz / length * push);
                    target.hurtMarked = true;
                }
            }

            serverLevel.sendParticles(
                    this.jellyLandingParticle(),
                    this.getX(),
                    this.getY() + 0.2,
                    this.getZ(),
                    42,
                    radius * 0.22,
                    0.22,
                    radius * 0.22,
                    0.09);
            this.playSound(SoundEvents.SLIME_ATTACK, 1.55F, 0.62F);
        }
    }

    private void startBossResting() {
        this.setBossRestingTicks(40);
        this.setDeltaMovement(0.0, Math.min(0.0, this.getDeltaMovement().y), 0.0);
        this.getNavigation().stop();
    }

    protected void startKingExpandAttack() {
        this.setBossSlamTicks(0);
        this.setKingExpandTicks(KING_EXPAND_POSE_TICKS);
        this.kingExpandCooldown =
                this.isPezJelly()
                        ? 180 + this.random.nextInt(80)
                        : (this.isJellyQueen() ? 190 + this.random.nextInt(90) : 60);
        this.kingExpandDamageReady = true;
        this.setDeltaMovement(0.0, 0.0, 0.0);
        this.getNavigation().stop();
        this.playSound(SoundEvents.SLIME_SQUISH, 1.2F, 0.55F);
    }

    private void tryStartHeightBonusDash() {
        LivingEntity target = this.findBossAttackTarget();
        if (target != null
                && (this.isKingSlime() || this.isJellyQueen())
                && this.getKingDashTicks() <= 0
                && this.kingDashCooldown <= 0) {
            float fall = Math.max(this.bossLastFallDistance, this.fallDistance);
            if (!(fall < 5.0F)) {
                int chance = Mth.clamp(10 - (int) (fall * 0.9F), 2, 10);
                if (this.random.nextInt(chance) == 0) {
                    this.startKingDashAttack(target);
                }
            }
        }
    }

    protected void damageKingExpandTargets() {
        double radius =
                Math.max(
                        this.isPezJelly() ? 5.25 : (this.isJellyQueen() ? 7.5 : 9.0),
                        (double) this.getSize() * 1.05);
        if (this.level() instanceof ServerLevel serverLevel) {
            for (LivingEntity target :
                    serverLevel.getEntitiesOfClass(
                            LivingEntity.class,
                            this.getBoundingBox().inflate(radius, 3.2, radius),
                            this::canBossTarget)) {
                if (target != this
                        && target.hurt(
                                this.damageSources().mobAttack(this),
                                this.isPezJelly() ? 5.5F : (this.isJellyQueen() ? 4.5F : 9.0F))) {
                    double dx = target.getX() - this.getX();
                    double dz = target.getZ() - this.getZ();
                    double length = Math.max(0.1, Math.sqrt(dx * dx + dz * dz));
                    double push = this.isPezJelly() ? 1.65 : (this.isJellyQueen() ? 1.8 : 2.7);
                    target.push(
                            dx / length * push,
                            this.isPezJelly() ? 0.62 : (this.isJellyQueen() ? 0.7 : 1.05),
                            dz / length * push);
                    target.hurtMarked = true;
                }
            }

            serverLevel.sendParticles(
                    this.jellyLandingParticle(),
                    this.getX(),
                    this.getY() + 0.2,
                    this.getZ(),
                    76,
                    radius * 0.33,
                    0.38,
                    radius * 0.33,
                    0.12);
            this.playSound(SoundEvents.SLIME_ATTACK, 1.9F, 0.54F);
        }
    }

    private void startKingDashAttack(LivingEntity target) {
        this.kingDashTarget = target;
        this.kingDashChargeTicks = KING_DASH_CHARGE_TICKS;
        this.kingDashCooldown =
                this.isJellyQueen()
                        ? 220 + this.random.nextInt(100)
                        : 170 + this.random.nextInt(90);
        this.dashHitTargets.clear();
        this.dashDirection = Vec3.ZERO;
        this.setBossSlamTicks(0);
        this.setKingDashTicks(KING_DASH_POSE_TICKS);
        this.stopHorizontalMovement(true);
        this.getNavigation().stop();
        this.playSound(SoundEvents.SLIME_SQUISH, 1.3F, 0.72F);
    }

    private void tickKingDash() {
        int dashTicks = this.getKingDashTicks();
        if (dashTicks <= 0) {
            return;
        }
        int impactTicks = this.getDashImpactTicks();
        if (impactTicks > 0) {
            this.entityData.set(DASH_IMPACT_TICKS, impactTicks - 1);
        }

        this.setKingDashTicks(dashTicks - 1);
        if (this.kingDashChargeTicks > 0) {
            if (this.kingDashTarget == null || !this.canBossTarget(this.kingDashTarget)) {
                this.setKingDashTicks(KING_DASH_RECOVERY_TICKS);
                this.kingDashChargeTicks = 0;
                return;
            }
            Vec3 aim =
                    this.kingDashTarget
                            .position()
                            .subtract(this.position())
                            .multiply(1.0, 0.0, 1.0);
            if (aim.lengthSqr() > 1.0E-4) {
                this.dashDirection = aim.normalize();
                float yaw = (float) (Mth.atan2(-aim.x, aim.z) * Mth.RAD_TO_DEG);
                this.setYRot(yaw);
                this.setYHeadRot(yaw);
                this.yBodyRot = yaw;
            }
            if (--this.kingDashChargeTicks == 0) {
                this.playSound(SoundEvents.SLIME_JUMP, 1.55F, this.isJellyQueen() ? 1.1F : 0.65F);
            }
        } else if (dashTicks > KING_DASH_RECOVERY_TICKS && this.dashDirection.lengthSqr() > 0.0) {
            int elapsed = KING_DASH_POSE_TICKS - KING_DASH_CHARGE_TICKS - dashTicks;
            double speed =
                    (this.isJellyQueen() ? 1.65 : 1.9)
                            * (0.54 + 0.46 * Math.sin(Math.PI * elapsed / KING_DASH_TRAVEL_TICKS));
            Vec3 from = this.getBoundingBox().getCenter();
            this.move(MoverType.SELF, this.dashDirection.scale(speed).add(0.0, -0.045, 0.0));
            this.hasImpulse = true;
            if (this.damageKingDashTargets(from) || this.horizontalCollision) {
                this.entityData.set(DASH_IMPACT_TICKS, 9);
            }
            if (this.horizontalCollision) {
                this.setKingDashTicks(KING_DASH_RECOVERY_TICKS);
                this.playSound(SoundEvents.SLIME_ATTACK, 1.65F, 0.62F);
            } else {
                this.spawnKingDashTrail();
            }
        }
    }

    private boolean damageKingDashTargets(Vec3 from) {
        boolean hit = false;
        AABB body = this.getBoundingBox();
        Vec3 to = body.getCenter();
        AABB path = body.expandTowards(from.subtract(to)).inflate(0.25);
        for (LivingEntity target :
                this.level().getEntitiesOfClass(LivingEntity.class, path, this::canBossTarget)) {
            AABB reach =
                    target.getBoundingBox()
                            .inflate(
                                    body.getXsize() * 0.5 + 0.25,
                                    body.getYsize() * 0.5,
                                    body.getZsize() * 0.5 + 0.25);
            if (target == this
                    || (!reach.contains(from) && reach.clip(from, to).isEmpty())
                    || !this.hasLineOfSight(target)
                    || !this.dashHitTargets.add(target.getId())) {
                continue;
            }
            if (target.hurt(
                    this.damageSources().mobAttack(this), this.isJellyQueen() ? 8.0F : 14.0F)) {
                double push = this.isJellyQueen() ? 1.25 : 1.8;
                target.push(this.dashDirection.x * push, 0.18, this.dashDirection.z * push);
                target.hurtMarked = true;
                hit = true;
            }
        }
        return hit;
    }

    private void spawnKingDashTrail() {
        if (this.level() instanceof ServerLevel serverLevel && this.kingDashChargeTicks <= 0) {
            serverLevel.sendParticles(
                    new ItemParticleOption(
                            ParticleTypes.ITEM,
                            new ItemStack(
                                    this.isJellyQueen()
                                            ? CCItems.STRAWBERRY_QUEEN_JELLY_BALL.get()
                                            : CCItems.CARAMEL_KING_JELLY_BALL.get())),
                    this.getX() - this.dashDirection.x * this.getBbWidth() * 0.5,
                    this.getY() + this.getBbHeight() * 0.22,
                    this.getZ() - this.dashDirection.z * this.getBbWidth() * 0.5,
                    4,
                    (double) this.getBbWidth() * 0.2,
                    (double) this.getBbHeight() * 0.15,
                    (double) this.getBbWidth() * 0.2,
                    0.03);
            return;
        }
    }

    protected void tickPezRollTrigger(LivingEntity target) {}

    protected void tickPezExpandSpecial(LivingEntity target) {}

    protected void tickPezRollSkill() {}

    public boolean debugStartPezRoll(LivingEntity target) {
        return false;
    }

    protected double bossSlamHorizontalPower() {
        return 0.58;
    }

    private int damageBossSlamTargets() {
        if (this.bossSlamDamageReady && !this.level().isClientSide) {
            double radius = 0.6 * (double) this.getSize();
            int hits = 0;

            for (LivingEntity target :
                    this.level()
                            .getEntitiesOfClass(
                                    LivingEntity.class,
                                    this.getBoundingBox().inflate(radius, 1.25, radius),
                                    this::canBossTarget)) {
                if (target != this
                        && this.hasLineOfSight(target)
                        && !(this.distanceToSqr(target) >= radius * radius)
                        && target.hurt(
                                this.damageSources().mobAttack(this), this.bossSlamDamage())) {
                    this.playSound(
                            SoundEvents.SLIME_ATTACK,
                            1.0F,
                            (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
                    hits++;
                }
            }

            if (hits > 0) {
                this.bossSlamDamageReady = false;
            }

            return hits;
        } else {
            return 0;
        }
    }

    protected float bossSlamDamage() {
        return this.getSize();
    }

    protected void trackBossSlamCombo(int hits) {
        if (this.isJellyQueen()) {
            if (hits >= 2) {
                this.bossMultiTargetSlamCount++;
            }

            if (this.bossMultiTargetSlamCount >= 3
                    && this.getKingExpandTicks() == 0
                    && this.kingExpandCooldown <= 0) {
                this.startKingExpandAttack();
                this.bossMultiTargetSlamCount = 0;
            }
        }
    }

    protected void triggerBossSlamLandingEffects() {}

    protected void performBossSlamSpecials(LivingEntity target) {}

    private boolean hurtPlayerWithLegacyBossContact(Player player) {
        int size = this.getSize();
        double range = 0.6 * (double) size;
        if (this.hasLineOfSight(player) && !(this.distanceToSqr(player) >= range * range)) {
            float damage = this.bossSlamDamage();
            if (player.hurt(this.damageSources().mobAttack(this), damage)) {
                this.playSound(
                        SoundEvents.SLIME_ATTACK,
                        1.0F,
                        (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private void tickRetaliationTarget() {
        LivingEntity target = this.getTarget();
        if (target != null) {
            if (!this.canAttackTarget(target)) {
                this.setTarget(null);
            } else {
                AABB bounds = this.getBoundingBox();
                AABB targetBounds = target.getBoundingBox();
                double padding = 0.15;
                if (bounds.minX - padding < targetBounds.maxX
                        && bounds.maxX + padding > targetBounds.minX
                        && bounds.minY - padding < targetBounds.maxY
                        && bounds.maxY + padding > targetBounds.minY
                        && bounds.minZ - padding < targetBounds.maxZ
                        && bounds.maxZ + padding > targetBounds.minZ) {
                    this.doHurtTarget(target);
                }
            }
        }
    }

    private boolean hurtLegacyBossTarget(Entity target) {
        int size = this.getSize();
        double range = 0.6 * (double) size;
        if (this.canAttackTarget(target)
                && this.hasLineOfSight(target)
                && !(this.distanceToSqr(target) >= range * range)) {
            float damage = this.bossSlamDamage();
            return this.hurtCandyTarget(target, damage);
        } else {
            return false;
        }
    }

    protected boolean hurtCandyTarget(Entity target, float damage) {
        if (!this.canAttackTarget(target)) {
            return false;
        } else if (target.hurt(this.damageSources().mobAttack(this), damage)) {
            this.playSound(
                    SoundEvents.SLIME_ATTACK,
                    1.0F,
                    (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            return true;
        } else {
            return false;
        }
    }

    private void setRetaliationTarget(LivingEntity attacker) {
        if (this.canRetaliateAgainst(attacker)) {
            this.setTarget(attacker);
            if (this.isCandyBoss()) {
                this.setBossAwake(true);
            }
        }
    }

    protected void activateBossFromDamage(LivingEntity attacker) {
        if (this.canBossWakeFrom(attacker)) {
            this.bossLostTargetTicks = 200;
            this.bossRetaliationTarget = attacker;
            this.setBossAwake(true);
            this.updateJellyQueenMode();
            if (CandyTargeting.canAttackEntity(attacker)) {
                this.setTarget(attacker);
                this.getNavigation().stop();
                setBaseValueIfChanged(
                        this.getAttribute(Attributes.MOVEMENT_SPEED), this.awakeMovementSpeed());
            }
        }
    }

    private boolean canAttackTarget(Entity target) {
        return this.isCandyBoss() ? this.canBossTarget(target) : this.canRetaliateAgainst(target);
    }

    protected boolean canBossTarget(Entity target) {
        return target instanceof LivingEntity
                && target.isAlive()
                && (!(target instanceof BasicCandySlimeEntity slimeTarget)
                        || !this.isSummonedAlly(slimeTarget))
                && (!(target instanceof BasicCandySlimeEntity bossSlimeTarget)
                        || this.isBossRetaliationTarget(bossSlimeTarget)
                        || isForcedJellyConflict(this, bossSlimeTarget))
                && CandyTargeting.canAttackEntity(target);
    }

    private boolean isBossRetaliationTarget(Entity target) {
        return this.bossRetaliationTarget != null && this.bossRetaliationTarget == target;
    }

    protected final boolean canBossWakeFrom(Entity source) {
        return source instanceof LivingEntity
                && source.isAlive()
                && (!(source instanceof BasicCandySlimeEntity slimeSource)
                        || !this.isSummonedAlly(slimeSource))
                && (!(source instanceof BasicCandySlimeEntity wakeSlimeSource)
                        || this.isCandyBoss()
                        || isForcedJellyConflict(wakeSlimeSource, this));
    }

    private boolean canRetaliateAgainst(Entity target) {
        return target instanceof LivingEntity
                && target.isAlive()
                && (!(target instanceof BasicCandySlimeEntity slimeTarget)
                        || !this.isSummonedAlly(slimeTarget))
                && (!(target instanceof BasicCandySlimeEntity retaliationSlimeTarget)
                        || isForcedJellyConflict(this, retaliationSlimeTarget))
                && CandyTargeting.canAttackEntity(target);
    }

    private static boolean isForcedJellyConflict(
            BasicCandySlimeEntity attacker, BasicCandySlimeEntity victim) {
        return attacker.getTarget() == victim || victim.getTarget() == attacker;
    }

    private boolean shouldDormantBossWakeFromMobAttack(LivingEntity attacker) {
        return this.isCandyBoss()
                && !this.isBossAwake()
                && !(attacker instanceof Player)
                && !isPlayerAlliedEntity(attacker)
                && this.canBossWakeFrom(attacker)
                && CandyTargeting.canAttackEntity(attacker);
    }

    private static boolean isPlayerAlliedEntity(Entity entity) {
        if (entity instanceof TamableAnimal tamable
                && tamable.isTame()
                && tamable.getOwner() instanceof Player) {
            return true;
        }

        return false;
    }

    protected LivingEntity findBossAttackTarget() {
        LivingEntity target = this.getTarget();
        if (target != null) {
            if (!this.canBossTarget(target)) {
                this.setTarget(null);
                return null;
            }

            if (this.distanceToSqr(target) <= 4096.0) {
                return target;
            }
        }

        LivingEntity retaliationTarget = this.bossRetaliationTarget;
        if (retaliationTarget != null) {
            if (!this.canBossTarget(retaliationTarget)) {
                this.bossRetaliationTarget = null;
            } else if (this.distanceToSqr(retaliationTarget) <= 4096.0) {
                this.setTarget(retaliationTarget);
                return retaliationTarget;
            }
        }

        return null;
    }

    private void setJellySummoner(BasicCandySlimeEntity summoner, @Nullable LivingEntity target) {
        this.jellySummonerUuid = summoner.getUUID();
        if (target != null && this.canInheritBossTarget(target)) {
            this.inheritedBossTargetUuid = target.getUUID();
            this.inheritedTargetResolveCooldown = 0;
            this.setTarget(target);
        }
    }

    private void tickInheritedBossTarget() {
        if (!this.level().isClientSide
                && this.inheritedBossTargetUuid != null
                && this.level() instanceof ServerLevel serverLevel) {
            LivingEntity currentTarget = this.getTarget();
            if (currentTarget != null
                    && this.inheritedBossTargetUuid.equals(currentTarget.getUUID())) {
                if (!this.canInheritBossTarget(currentTarget)) {
                    this.setTarget(null);
                    this.inheritedBossTargetUuid = null;
                    this.inheritedTargetResolveCooldown = 0;
                }
            } else if (this.inheritedTargetResolveCooldown > 0) {
                this.inheritedTargetResolveCooldown--;
            } else {
                this.inheritedTargetResolveCooldown = 10;
                Entity inheritedTarget = serverLevel.getEntity(this.inheritedBossTargetUuid);
                if (inheritedTarget instanceof LivingEntity livingTarget
                        && this.canInheritBossTarget(livingTarget)) {
                    this.setTarget(livingTarget);
                    return;
                }

                if (inheritedTarget != null) {
                    if (this.getTarget() == inheritedTarget) {
                        this.setTarget(null);
                    }

                    this.inheritedBossTargetUuid = null;
                    this.inheritedTargetResolveCooldown = 0;
                }
            }
        }
    }

    private boolean canInheritBossTarget(Entity target) {
        return target instanceof LivingEntity
                && target.isAlive()
                && (!(target instanceof BasicCandySlimeEntity slimeTarget)
                        || !this.isSummonedAlly(slimeTarget))
                && CandyTargeting.canAttackEntity(target);
    }

    private boolean isSummonedAlly(BasicCandySlimeEntity other) {
        UUID thisId = this.getUUID();
        UUID otherId = other.getUUID();
        return this.jellySummonerUuid != null
                        && (this.jellySummonerUuid.equals(otherId)
                                || this.jellySummonerUuid.equals(other.jellySummonerUuid))
                || other.jellySummonerUuid != null && other.jellySummonerUuid.equals(thisId);
    }

    protected void tickBossLostTarget(@Nullable AttributeInstance speed) {
        setBaseValueIfChanged(speed, 0.0);
        this.stopHorizontalMovement(false);
        this.getNavigation().stop();
        this.setJumping(false);
        if (!this.isBossAwake()) {
            if (this.isJellyQueen()) {
                this.setJellyQueenMode(0);
            }
        } else if (this.bossLostTargetTicks > 0) {
            this.bossLostTargetTicks--;
            this.updateJellyQueenMode();
        } else {
            this.putBossToSleep();
            this.setBossSlamTicks(0);
            this.setKingExpandTicks(0);
            this.setKingDashTicks(0);
            if (this.isJellyQueen()) {
                this.setJellyQueenMode(0);
            }
        }
    }

    private void tickDormantBossRegeneration() {
        CandyMobHelper.tickDormantBossRegeneration(this);
    }

    protected void updateJellyQueenMode() {}

    protected void setJellyQueenMode(int mode) {}

    private void setBossSlamTicks(int ticks) {
        if (this.isCandyBoss()) {
            this.entityData.set(BOSS_SLAM_TICKS, Mth.clamp(ticks, 0, 52));
        }
    }

    private void setKingExpandTicks(int ticks) {
        if (this.isCandyBoss()) {
            this.entityData.set(KING_EXPAND_TICKS, Mth.clamp(ticks, 0, 36));
        }
    }

    private void setKingDashTicks(int ticks) {
        if (this.isKingSlime() || this.isJellyQueen()) {
            this.entityData.set(KING_DASH_TICKS, Mth.clamp(ticks, 0, KING_DASH_POSE_TICKS));
            if (ticks <= 0) {
                this.entityData.set(DASH_IMPACT_TICKS, 0);
                this.kingDashTarget = null;
                this.kingDashChargeTicks = 0;
                this.dashDirection = Vec3.ZERO;
                this.dashHitTargets.clear();
            }
        }
    }

    private void setBossBounceTicks(int ticks) {
        if (this.isKingSlime() || this.isJellyQueen()) {
            this.entityData.set(BOSS_BOUNCE_TICKS, Mth.clamp(ticks, 0, 64));
        }
    }

    private void setBossRestingTicks(int ticks) {
        if (this.isCandyBoss()) {
            this.entityData.set(BOSS_RESTING_TICKS, Mth.clamp(ticks, 0, 40));
        }
    }

    public int getJellyQueenMode() {
        return 0;
    }

    public int getBossSlamTicks() {
        return this.isCandyBoss() ? this.entityData.get(BOSS_SLAM_TICKS) : 0;
    }

    public boolean hasBossSlamLanded() {
        return this.isCandyBoss() && this.entityData.get(BOSS_SLAM_LANDED);
    }

    public int getDashImpactTicks() {
        return (this.isKingSlime() || this.isJellyQueen())
                ? this.entityData.get(DASH_IMPACT_TICKS)
                : 0;
    }

    public float getBossAwakeProgress(float partialTick) {
        return Mth.lerp(partialTick, this.previousClientAwakeTicks, this.clientAwakeTicks) / 12.0F;
    }

    public int getKingExpandTicks() {
        return this.isCandyBoss() ? this.entityData.get(KING_EXPAND_TICKS) : 0;
    }

    public int getKingDashTicks() {
        return !this.isKingSlime() && !this.isJellyQueen()
                ? 0
                : this.entityData.get(KING_DASH_TICKS);
    }

    public int getPezRollTicks() {
        return 0;
    }

    public Direction getPezAttachFace() {
        return Direction.UP;
    }

    public Direction getPezPreviousAttachFace() {
        return Direction.UP;
    }

    public float getPezAttachTransitionProgress(float partialTicks) {
        return 1.0F;
    }

    public Direction getPezRollDirection() {
        return Direction.NORTH;
    }

    public int getPezRollSteps() {
        return 0;
    }

    public float getPezRollDistance() {
        return 0.0F;
    }

    public int getBossBounceTicks() {
        return !this.isKingSlime() && !this.isJellyQueen()
                ? 0
                : this.entityData.get(BOSS_BOUNCE_TICKS);
    }

    public int getBossRestingTicks() {
        return this.isCandyBoss() ? this.entityData.get(BOSS_RESTING_TICKS) : 0;
    }

    protected final ParticleOptions jellyLandingParticle() {
        return new ItemParticleOption(
                ParticleTypes.ITEM, new ItemStack(this.jellyLandingParticleItem()));
    }

    protected abstract Item jellyLandingParticleItem();

    public float getJellyQueenSlamProgress(float partialTicks) {
        return this.getBossSlamProgress(partialTicks);
    }

    public float getBossSlamProgress(float partialTicks) {
        if (!this.isCandyBoss()) {
            return 0.0F;
        } else {
            float ticks = Math.max(0.0F, (float) this.getBossSlamTicks() - partialTicks);
            return Mth.clamp(ticks / 52.0F, 0.0F, 1.0F);
        }
    }

    public float getKingExpandProgress(float partialTicks) {
        if (!this.isPezJelly() && !this.isKingSlime() && !this.isJellyQueen()) {
            return 0.0F;
        } else {
            float ticks = Math.max(0.0F, (float) this.getKingExpandTicks() - partialTicks);
            return Mth.clamp(ticks / 36.0F, 0.0F, 1.0F);
        }
    }

    public float getKingDashProgress(float partialTicks) {
        if (!this.isKingSlime() && !this.isJellyQueen()) {
            return 0.0F;
        } else {
            float ticks = Math.max(0.0F, (float) this.getKingDashTicks() - partialTicks);
            return Mth.clamp(ticks / 54.0F, 0.0F, 1.0F);
        }
    }

    public float getKingDashChargeProgress(float partialTicks) {
        float dashProgress = this.getKingDashProgress(partialTicks);
        if (dashProgress <= 0.0F) {
            return 0.0F;
        } else {
            float elapsed = (1.0F - dashProgress) * 54.0F;
            return Mth.clamp(elapsed / 22.0F, 0.0F, 1.0F);
        }
    }

    public float getPezRollProgress(float partialTicks) {
        return 0.0F;
    }

    public float getPezRollElapsed(float partialTicks) {
        return 0.0F;
    }

    public float getBossBounceProgress(float partialTicks) {
        if (!this.isKingSlime() && !this.isJellyQueen()) {
            return 0.0F;
        } else {
            float ticks = Math.max(0.0F, (float) this.getBossBounceTicks() - partialTicks);
            return Mth.clamp(ticks / 64.0F, 0.0F, 1.0F);
        }
    }

    public float getBossRestingProgress(float partialTicks) {
        if (!this.isCandyBoss()) {
            return 0.0F;
        } else {
            float ticks = Math.max(0.0F, (float) this.getBossRestingTicks() - partialTicks);
            return Mth.clamp(ticks / 40.0F, 0.0F, 1.0F);
        }
    }

    public boolean isBossResting() {
        return this.getBossRestingTicks() > 0;
    }

    public boolean isBossAwake() {
        return this.isCandyBoss() && this.entityData.get(BOSS_AWAKE);
    }

    protected void setBossAwake(boolean awake) {
        if (this.isCandyBoss()) {
            if (this.isBossAwake() != awake) {
                this.dormantRotationInitialized = false;
            }

            this.entityData.set(BOSS_AWAKE, awake);
            if (!this.level().isClientSide) {
                this.bossEvent.setVisible(awake);
            }

            if (this.isJellyQueen()) {
                this.setJellyQueenMode(
                        awake ? (this.getJellyQueenMode() == 0 ? 1 : this.getJellyQueenMode()) : 0);
            }
        }
    }

    public void prepareDungeonBossSpawn() {
        this.applyLegacySpawnSize();
        this.putBossToSleep();
        this.bossJumpCooldown = 0;
        this.bossLostTargetTicks = 0;
        this.bossRangedCooldown = 0;
        this.kingExpandCooldown = 0;
        this.kingDashCooldown = 0;
        this.kingDashChargeTicks = 0;
        this.kingDashTarget = null;
        this.kingExpandDamageReady = false;
        this.bossMultiTargetSlamCount = 0;
        this.preparePezRollState();
        this.bossSlamAttackActive = false;
        this.bossSlamDamageReady = false;
        this.setBossSlamTicks(0);
        this.setKingExpandTicks(0);
        this.setKingDashTicks(0);
        this.setBossBounceTicks(0);
        this.setBossRestingTicks(0);
        this.setDeltaMovement(0.0, 0.0, 0.0);
        if (this.isJellyQueen()) {
            this.setJellyQueenMode(0);
        }
    }

    private void putBossToSleep() {
        this.setBossAwake(false);
        this.bossRetaliationTarget = null;
        this.bossLostTargetTicks = 0;
        this.bossSlamAttackActive = false;
        this.bossSlamDamageReady = false;
        this.setKingDashTicks(0);
        this.setKingExpandTicks(0);
        this.resetPezRollState();
        this.setBossBounceTicks(0);
        this.setBossRestingTicks(0);
        this.setNoGravity(false);
        this.setTarget(null);
    }

    protected void shrinkKingSlimeFromHealth() {}

    protected void splitPezJellyOnDeath() {}

    protected void knockbackAttackingPlayer(Player player) {
        double dx = this.getX() - player.getX();

        double dz;
        for (dz = this.getZ() - player.getZ();
                dx * dx + dz * dz < 1.0E-4;
                dz = (this.random.nextDouble() - this.random.nextDouble()) * 0.01) {
            dx = (this.random.nextDouble() - this.random.nextDouble()) * 0.01;
        }

        player.knockback(2.0, dx, dz);
    }

    private void freezeSleepingBoss() {
        if (!this.dormantRotationInitialized) {
            this.dormantYRot = this.getYRot();
            this.dormantYHeadRot = this.getYHeadRot();
            this.dormantRotationInitialized = true;
        }

        if (this.getTarget() != null) {
            this.setTarget(null);
        }

        this.getNavigation().stop();
        this.setJumping(false);
        this.setYRot(this.dormantYRot);
        this.yRotO = this.dormantYRot;
        this.yBodyRot = this.dormantYRot;
        this.yBodyRotO = this.dormantYRot;
        this.yHeadRot = this.dormantYHeadRot;
        this.yHeadRotO = this.dormantYHeadRot;
        this.stopHorizontalMovement(true);
        setBaseValueIfChanged(this.getAttribute(Attributes.MOVEMENT_SPEED), 0.0);
    }

    protected static void setBaseValueIfChanged(
            @Nullable AttributeInstance attribute, double value) {
        CandyMobHelper.setBaseValueIfChanged(attribute, value);
    }

    protected void stopHorizontalMovement(boolean clampUpwardMovement) {
        CandyMobHelper.stopHorizontalMovement(this, clampUpwardMovement);
    }

    private void reflectProjectile(DamageSource source) {
        if (!this.level().isClientSide
                && source.getDirectEntity() instanceof Projectile projectile) {
            Vec3 reflectionDirection = projectile.getDeltaMovement().scale(-1.0);
            Entity attacker = source.getEntity();
            if (attacker != null) {
                reflectionDirection = attacker.getEyePosition().subtract(projectile.position());
            }

            if (reflectionDirection.lengthSqr() < 1.0E-4) {
                reflectionDirection = projectile.position().subtract(this.position());
            }

            if (reflectionDirection.lengthSqr() < 1.0E-4) {
                reflectionDirection = new Vec3(0.0, 0.15, 1.0);
            }

            double speed = Math.max(1.2, projectile.getDeltaMovement().length());
            Vec3 reflected = reflectionDirection.normalize().scale(speed * 1.25);
            projectile.setDeltaMovement(reflected);
            projectile.setYRot((float) (Mth.atan2(reflected.x, reflected.z) * (180.0 / Math.PI)));
            projectile.setXRot(
                    (float)
                            (Mth.atan2(reflected.y, reflected.horizontalDistance())
                                    * (180.0 / Math.PI)));
            projectile.hasImpulse = true;
        }
    }

    private void updateBossBar() {
        if (this.isCandyBoss() && !this.level().isClientSide) {
            if (this.isJellyQueen()) {
                this.bossEvent.setColor(this.getBossBarColor());
            }

            this.bossEvent.setProgress(
                    Math.max(0.0F, Math.min(1.0F, this.getHealth() / this.getMaxHealth())));
            this.bossEvent.setVisible(this.isBossAwake());
        }
    }

    protected BossBarColor getBossBarColor() {
        return BossBarColor.PURPLE;
    }

    public boolean isYellowJelly() {
        return this.getType() == CCEntityTypes.YELLOW_JELLY.get();
    }

    public boolean isRedJelly() {
        return this.getType() == CCEntityTypes.RED_JELLY.get();
    }

    public boolean isTornadoJelly() {
        return this.getType() == CCEntityTypes.TORNADO_JELLY.get();
    }

    public boolean isPezJelly() {
        return this.getType() == CCEntityTypes.PEZ_JELLY.get();
    }

    public boolean isKingSlime() {
        return this.getType() == CCEntityTypes.KING_SLIME.get();
    }

    public boolean isJellyQueen() {
        return this.getType() == CCEntityTypes.JELLY_QUEEN.get();
    }

    private boolean isCandyBoss() {
        return this.isPezJelly() || this.isKingSlime() || this.isJellyQueen();
    }

    private boolean isInGrenadine() {
        return isGrenadine(this.level().getFluidState(this.blockPosition()))
                || isGrenadine(
                        this.level()
                                .getFluidState(
                                        BlockPos.containing(
                                                this.getX(), this.getEyeY(), this.getZ())));
    }

    private static boolean isGrenadine(FluidState state) {
        return state.is(CCFluids.SOURCE_GRENADINE.get())
                || state.is(CCFluids.FLOWING_GRENADINE.get());
    }

    private void applyLegacySpawnSize() {
        this.setSize(this.legacySpawnSize(), true);
    }

    protected void tickClientJellyEffects() {}

    protected void attackTouchingPlayer(Player player) {
        this.specialAttackCooldown = 15;
        this.hurtPlayerWithLegacyBossContact(player);
    }

    protected boolean attackTarget(Entity target) {
        this.specialAttackCooldown = 15;
        return this.hurtLegacyBossTarget(target);
    }

    protected final void explodeOnContact(Player player, float power) {
        this.specialAttackCooldown = 20;
        if (!this.level().isClientSide) {
            player.hurt(this.damageSources().mobAttack(this), 6.0F);
            this.explodeAndDiscard(power);
        }
    }

    protected final boolean explodeOnAttack(Entity target, float power) {
        this.specialAttackCooldown = 20;
        if (!this.level().isClientSide) {
            this.hurtCandyTarget(target, 6.0F);
            this.explodeAndDiscard(power);
        }
        return true;
    }

    private void explodeAndDiscard(float power) {
        this.level()
                .explode(
                        this,
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        power,
                        ExplosionInteraction.NONE);
        this.discard();
    }

    protected abstract int legacySpawnSize();

    protected int nextBossRangedCooldown() {
        return 0;
    }

    protected int nextSlamCooldown() {
        return 0;
    }

    protected double awakeMovementSpeed() {
        return 0.0;
    }

    protected final void summonJelly(
            ServerLevel level, EntityType<BasicCandySlimeEntity> type, LivingEntity target) {
        BasicCandySlimeEntity jelly = type.create(level);
        if (jelly != null) {
            jelly.setJellySummoner(this, target);
            jelly.moveTo(
                    this.getX(),
                    this.getY() + 0.5,
                    this.getZ(),
                    this.random.nextFloat() * 360.0F,
                    0.0F);
            level.addFreshEntity(jelly);
        }
    }

    protected boolean hurtAsBoss(
            DamageSource source, float amount, @Nullable LivingEntity livingAttacker) {
        return this.hurtAsSlime(source, amount);
    }

    protected final boolean hurtAsSlime(DamageSource source, float amount) {
        return super.hurt(source, amount);
    }

    protected void preparePezRollState() {}

    protected void resetPezRollState() {}
}
