package io.github.catsightgk.confect.entity;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.block.DungeonTeleporterBlock;
import io.github.catsightgk.confect.entity.projectile.GummyBallEntity;
import io.github.catsightgk.confect.entity.projectile.HoneyArrowEntity;
import io.github.catsightgk.confect.item.SugarPillItem;
import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCFluids;
import io.github.catsightgk.confect.registry.CCItems;
import io.github.catsightgk.confect.registry.CCSoundEvents;
import io.github.catsightgk.confect.world.dungeon.DungeonProgressData;
import java.util.ArrayList;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;

public class BasicCandyZombieEntity extends PathfinderMob implements PlayerRideableJumping {
    private static final int PLAYER_TARGET_SEARCH_INTERVAL = 10;
    private static final int BOSS_SUGUARD_LOST_TARGET_TICKS = 200;
    private static final int BOSS_SUGUARD_BOW_DRAW_DURATION = 14;
    private static final double BOSS_SUGUARD_CLOSE_BARRAGE_RANGE_SQR = 9.0;
    private static final int BOSS_SUGUARD_CLOSE_BARRAGE_VOLLEYS = 5;
    private static final double DRAGON_MIN_ASCENT_SPEED = 0.16;
    private static final double DRAGON_MAX_ASCENT_SPEED = 0.42;
    private static final String TAG_ANGRY = "Angry";
    private static final String TAG_WAITING = "Waiting";
    private static final String TAG_SPAWNED = "Spawned";
    private static final String TAG_COUNTDOWN = "CountDown";
    private static final EntityDataAccessor<Integer> LEGACY_VARIANT =
            SynchedEntityData.defineId(BasicCandyZombieEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SADDLED =
            SynchedEntityData.defineId(BasicCandyZombieEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> BABY_DRAGON =
            SynchedEntityData.defineId(BasicCandyZombieEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> MOUNT_POWER =
            SynchedEntityData.defineId(BasicCandyZombieEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DRAGON_FALLING =
            SynchedEntityData.defineId(BasicCandyZombieEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DRAGON_FLYING =
            SynchedEntityData.defineId(BasicCandyZombieEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> BOSS_BOW_DRAW_TICKS =
            SynchedEntityData.defineId(BasicCandyZombieEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BOSS_SUGUARD_AWAKE =
            SynchedEntityData.defineId(BasicCandyZombieEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> BOSS_SUGUARD_STAT =
            SynchedEntityData.defineId(BasicCandyZombieEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CHOCOLATE_FOREST_SUGUARD =
            SynchedEntityData.defineId(BasicCandyZombieEntity.class, EntityDataSerializers.BOOLEAN);
    private boolean angry;
    private boolean waiting;
    private boolean spawnedMinions;
    private int summonCooldown;
    private int rangedCooldown;
    private int mageTargetSearchCooldown;
    private int bossTargetSearchCooldown;
    private int bossSuguardCounter = 300;
    private int bossSuguardSeeTicks;
    private int bossSuguardLostTargetTicks;
    private boolean bossSuguardDormantRotationInitialized;
    private float bossSuguardDormantYRot;
    private float bossSuguardDormantYHeadRot;
    private boolean bossHealthBarRevealed;
    private int dragonShootTicks;
    private int kingBeetleExplosionCount;
    private int dragonAgeTicks;
    private boolean mountJumpRequested;
    private float mountJumpCharge;
    @Nullable private BlockPos mermaidSwimTarget;
    @Nullable private BlockPos nessieSwimTarget;
    private final ServerBossEvent bossEvent =
            new ServerBossEvent(this.getDisplayName(), BossBarColor.WHITE, BossBarOverlay.PROGRESS);

    public BasicCandyZombieEntity(EntityType<? extends BasicCandyZombieEntity> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(BlockPathTypes.WATER, this.isNessie() ? 1.0F : -1.0F);
        this.waiting = this.isMageSuguard();
        this.angry = this.isMageSuguard();
        if (this.isBossSuguard()) {
            this.bossEvent.setName(type.getDescription());
            this.bossEvent.setColor(BossBarColor.WHITE);
            this.bossEvent.setVisible(false);
            this.xpReward = 500;
        }

        if (this.isDragon()) {
            this.setMountPower(this.getMountMaxPower());
        }

        if (this.isMermaid()) {
            this.rangedCooldown = 20;
        }
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        if (!this.level().isClientSide) {
            this.ensureDefaultEquipment();
        }
    }

    public static Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 6.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(LEGACY_VARIANT, 0);
        this.entityData.define(SADDLED, false);
        this.entityData.define(BABY_DRAGON, false);
        this.entityData.define(MOUNT_POWER, 0);
        this.entityData.define(DRAGON_FALLING, false);
        this.entityData.define(DRAGON_FLYING, false);
        this.entityData.define(BOSS_BOW_DRAW_TICKS, 0);
        this.entityData.define(BOSS_SUGUARD_AWAKE, false);
        this.entityData.define(BOSS_SUGUARD_STAT, 0);
        this.entityData.define(CHOCOLATE_FOREST_SUGUARD, false);
    }

    @Override
    protected void registerGoals() {
        if (!this.isMermaid()) {
            this.goalSelector.addGoal(1, new FloatGoal(this));
        }

        if (this.isPassiveCreature()) {
            this.goalSelector.addGoal(2, new PanicGoal(this, 1.1));
            this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.2));
            this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
            this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        } else if (this.isBossSuguard()) {
            this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
            this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
            this.targetSelector.addGoal(1, new BasicCandyZombieEntity.SuguardTargetGoal(this));
            this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
        } else if (this.isMermaid()) {
            this.targetSelector.addGoal(
                    1, new NearestAttackableTargetGoal<>(this, Player.class, true));
            this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
        } else {
            this.goalSelector.addGoal(4, new BasicCandyZombieEntity.SuguardAttackGoal(this));
            this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.2));
            this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
            this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
            this.targetSelector.addGoal(1, new BasicCandyZombieEntity.SuguardTargetGoal(this));
            this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
        }
    }

    @Override
    public boolean canBreatheUnderwater() {
        return this.isBossSuguard() || this.isMermaid() || super.canBreatheUnderwater();
    }

    @Override
    public boolean isPushedByFluid() {
        return !this.isMermaid() && super.isPushedByFluid();
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !effect.getEffect().equals(MobEffects.POISON) && super.canBeAffected(effect);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            MobSpawnType reason,
            @Nullable SpawnGroupData spawnData,
            @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        this.ensureDefaultEquipment();
        if ((this.isSuguard() || this.isMageSuguard())
                && reason != MobSpawnType.MOB_SUMMONED
                && level instanceof ServerLevel serverLevel
                && this.random.nextInt(50) == 0) {
            CaramelBeeEntity bee = CCEntityTypes.CARAMEL_BEE.get().create(serverLevel);
            if (bee != null) {
                bee.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
                bee.setAlwaysHostile(true);
                serverLevel.addFreshEntity(bee);
                this.startRiding(bee, true);
            }
        }

        return data;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Angry", this.angry);
        tag.putBoolean("Waiting", this.waiting);
        tag.putBoolean("Spawned", this.spawnedMinions);
        tag.putInt("CountDown", this.summonCooldown);
        tag.putInt("Power", this.getMountPower());
        tag.putInt("BossSuguardStat", this.getBossSuguardStat());
        tag.putInt("BossSuguardCounter", this.bossSuguardCounter);
        tag.putInt("BossSuguardLostTargetTicks", this.bossSuguardLostTargetTicks);
        tag.putBoolean("BossHealthBarRevealed", this.bossHealthBarRevealed);
        tag.putInt("DragonShootTicks", this.dragonShootTicks);
        tag.putInt("KingBeetleExplosionCount", this.kingBeetleExplosionCount);
        tag.putInt("Variant", this.getLegacyVariant());
        tag.putBoolean("ChocolateForestSuguard", this.isChocolateForestSuguard());
        tag.putBoolean("Saddle", this.isNessieSaddled());
        tag.putBoolean("BabyDragon", this.isBabyDragon());
        tag.putInt("DragonAgeTicks", this.dragonAgeTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.angry = tag.getBoolean("Angry");
        this.setBossSuguardAwake(this.angry);
        this.waiting = tag.getBoolean("Waiting");
        this.spawnedMinions = tag.getBoolean("Spawned");
        this.summonCooldown = tag.getInt("CountDown");
        this.setMountPower(tag.getInt("Power"));
        this.setBossSuguardStat(tag.getInt("BossSuguardStat"));
        this.bossSuguardCounter =
                tag.contains("BossSuguardCounter") ? tag.getInt("BossSuguardCounter") : 300;
        this.bossSuguardLostTargetTicks =
                tag.contains("BossSuguardLostTargetTicks")
                        ? tag.getInt("BossSuguardLostTargetTicks")
                        : (this.angry ? 200 : 0);
        this.bossHealthBarRevealed =
                tag.getBoolean("BossHealthBarRevealed") || this.isBossSuguard() && this.angry;
        this.dragonShootTicks = tag.getInt("DragonShootTicks");
        this.kingBeetleExplosionCount = tag.getInt("KingBeetleExplosionCount");
        this.setLegacyVariant(tag.getInt("Variant"));
        this.setChocolateForestSuguard(tag.getBoolean("ChocolateForestSuguard"));
        this.setNessieSaddled(tag.getBoolean("Saddle"));
        this.setBabyDragon(tag.getBoolean("BabyDragon"));
        this.dragonAgeTicks = tag.getInt("DragonAgeTicks");
        this.ensureDefaultEquipment();
    }

    @Override
    public void aiStep() {
        boolean mermaid = this.isMermaid();
        boolean bossSuguard = this.isBossSuguard();
        boolean mageSuguard = this.isMageSuguard();
        boolean dragon = this.isDragon();
        boolean kingBeetle = this.isKingBeetle();
        boolean nessie = this.isNessie();
        if ((nessie || dragon || kingBeetle) && this.getTarget() != null) {
            this.setTarget(null);
        }

        if (bossSuguard && !this.isBossSuguardAwake()) {
            this.tickDormantBossSuguard();
            this.updateBossBar();
            super.aiStep();
            this.freezeDormantBossSuguard();
        } else {
            LivingEntity target = this.getTarget();
            if (target != null && !CandyTargeting.canAttackEntity(target)) {
                this.setTarget(null);
            }

            if (bossSuguard) {
                this.updateBossBar();
            }

            if (!bossSuguard
                    && !nessie
                    && !mermaid
                    && !dragon
                    && (this.isInWaterRainOrBubble() || this.isInGrenadine())) {
                this.hurt(this.damageSources().drown(), 1.0F);
            }

            if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
                if (mageSuguard) {
                    this.tickMageBehavior(serverLevel);
                }

                if (mermaid || bossSuguard) {
                    if (this.rangedCooldown > 0) {
                        this.rangedCooldown--;
                    }

                    if (mermaid) {
                        this.tickMermaidRangedBehavior(serverLevel);
                    } else {
                        this.tickBossSuguard(serverLevel);
                    }
                }
            }

            if (nessie || dragon || kingBeetle || mermaid) {
                this.tickMovementAbilities(nessie, dragon, kingBeetle, mermaid);
            }

            if (this.level().isClientSide) {
                this.spawnLegacyParticles();
            }

            super.aiStep();
        }
    }

    @Override
    public void travel(Vec3 travelVector) {
        if ((this.isNessie() || this.isDragon() || this.isKingBeetle())
                && this.getControllingPassenger() != null) {
            LivingEntity rider = this.getControllingPassenger();
            this.setYRot(rider.getYRot());
            this.yRotO = this.getYRot();
            this.setXRot(this.isKingBeetle() ? 0.0F : rider.getXRot() * 0.5F);
            this.setRot(this.getYRot(), this.getXRot());
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.yBodyRot;
            float forward = rider.zza;
            float strafe = rider.xxa * 0.35F;
            if (forward <= 0.0F) {
                forward *= 0.25F;
            }

            if (this.isDragon()) {
                this.travelDragon(rider, strafe, forward);
            } else if (this.isKingBeetle()) {
                this.travelKingBeetle(rider, strafe, forward);
            } else {
                double speed = 0.12;
                if (this.isNessie() && this.isInWater()) {
                    this.setDeltaMovement(
                            this.getDeltaMovement().add(0.0, -rider.getXRot() / 900.0, 0.0));
                }

                this.setSpeed((float) speed);
                super.travel(new Vec3(strafe, travelVector.y, forward));
            }
        } else if (this.isNessie() && this.isEffectiveAi() && this.isInWater()) {
            this.moveRelative(0.03F, travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(
                    this.getDeltaMovement().multiply(0.8, 0.8, 0.8).add(0.0, -0.02, 0.0));
        } else if (this.isMermaid()) {
            if (!this.isInWater() && !this.isNoGravity()) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.08, 0.0));
            }

            this.move(MoverType.SELF, this.getDeltaMovement());
            if (this.isInWater()) {
                this.setDeltaMovement(
                        this.getDeltaMovement().multiply(0.8, 0.8, 0.8).add(0.0, -0.02, 0.0));
            } else {
                double groundFriction = this.onGround() ? 0.55 : 0.98;
                this.setDeltaMovement(
                        this.getDeltaMovement().multiply(groundFriction, 0.98, groundFriction));
            }
        } else {
            super.travel(travelVector);
        }
    }

    private void travelDragon(LivingEntity rider, float strafe, float forward) {
        this.getNavigation().stop();
        this.setTarget(null);
        boolean exhausted = this.isDragonFalling();
        boolean airborne = !this.onGround();
        float ascentCharge = this.consumeMountJumpCharge();
        Vec3 look = rider.getLookAngle();
        Vec3 horizontalLook = new Vec3(look.x, 0.0, look.z);
        if (horizontalLook.lengthSqr() < 1.0E-4) {
            horizontalLook =
                    Vec3.directionFromRotation(0.0F, rider.getYRot()).multiply(1.0, 0.0, 1.0);
        }

        horizontalLook = horizontalLook.normalize();
        if (exhausted) {
            if (airborne) {
                this.travelExhaustedDragonGlide(horizontalLook, forward, strafe);
            } else {
                this.setNoGravity(false);
                this.setDragonFlying(false);
                this.setSpeed(0.15F);
                super.travel(new Vec3(strafe * 0.35F, 0.0, forward * 0.45F));
            }
        } else {
            if (ascentCharge > 0.0F) {
                airborne = true;
            }

            double forwardInput = Mth.clamp(forward, -0.35F, 1.0F);
            double strafeInput = Mth.clamp(strafe, -0.35F, 0.35F);
            Vec3 side =
                    new Vec3(horizontalLook.z, 0.0, -horizontalLook.x).scale(strafeInput * 0.42);
            Vec3 travelDirection = airborne ? look.normalize() : horizontalLook;
            Vec3 desired = travelDirection.scale(forwardInput * 0.52).add(side);
            Vec3 current = this.getDeltaMovement();
            if (airborne && Math.abs(forwardInput) < 0.05) {
                desired = new Vec3(current.x * 0.72, current.y * 0.45, current.z * 0.72).add(side);
            }

            double response = airborne ? 0.32 : 0.45;
            Vec3 motion = current.scale(1.0 - response).add(desired.scale(response));
            motion =
                    new Vec3(
                            Mth.clamp(motion.x, -0.62, 0.62),
                            Mth.clamp(motion.y, -0.48, 0.48),
                            Mth.clamp(motion.z, -0.62, 0.62));
            if (ascentCharge > 0.0F) {
                double ascentSpeed = Mth.lerp((double) ascentCharge, 0.16, 0.42);
                motion = new Vec3(motion.x, Math.max(motion.y, ascentSpeed), motion.z);
            }

            this.setNoGravity(airborne);
            this.setDragonFlying(airborne);
            this.setDeltaMovement(motion);
            this.move(MoverType.SELF, motion);
            this.hasImpulse = true;
            this.calculateEntityAnimation(false);
        }
    }

    private void travelExhaustedDragonGlide(Vec3 horizontalLook, float forward, float strafe) {
        Vec3 current = this.getDeltaMovement();
        double forwardSpeed = Mth.clamp(forward, 0.0F, 1.0F) * 0.26;
        double strafeSpeed = Mth.clamp(strafe, -0.35F, 0.35F) * 0.16;
        Vec3 side = new Vec3(horizontalLook.z, 0.0, -horizontalLook.x).scale(strafeSpeed);
        Vec3 desiredHorizontal = horizontalLook.scale(forwardSpeed).add(side);
        Vec3 horizontal =
                new Vec3(current.x, 0.0, current.z).scale(0.94).add(desiredHorizontal.scale(0.06));
        double descent = Mth.clamp(current.y - 0.012, -0.16, -0.035);
        Vec3 motion = new Vec3(horizontal.x, descent, horizontal.z);
        this.setNoGravity(true);
        this.setDragonFlying(true);
        this.setDeltaMovement(motion);
        this.move(MoverType.SELF, motion);
        this.hasImpulse = true;
        this.calculateEntityAnimation(false);
    }

    private void travelKingBeetle(LivingEntity rider, float strafe, float forward) {
        this.getNavigation().stop();
        this.setTarget(null);
        if (this.getMountPower() < this.getMountMaxPower()) {
            this.setMountPower(this.getMountPower() + 1);
        }

        if (this.consumeMountJumpRequest() && this.onGround()) {
            this.jumpFromGround();
        }

        if (forward <= 0.0F) {
            forward *= 0.2F;
        }

        Vec3 input = new Vec3(strafe, 0.0, forward);
        if (input.lengthSqr() > 1.0) {
            input = input.normalize();
        }

        this.moveRelative(0.32F, input);
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setSpeed(0.32F);
        if (!this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.67, 1.0, 0.67));
        } else {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.6, 1.0, 0.6));
        }

        this.calculateEntityAnimation(false);
    }

    private boolean consumeMountJumpRequest() {
        boolean requested = this.mountJumpRequested;
        this.mountJumpRequested = false;
        this.mountJumpCharge = 0.0F;
        return requested;
    }

    private float consumeMountJumpCharge() {
        if (!this.mountJumpRequested) {
            return 0.0F;
        } else {
            float charge = this.mountJumpCharge;
            this.mountJumpRequested = false;
            this.mountJumpCharge = 0.0F;
            return charge;
        }
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        if (this.getFirstPassenger() instanceof Player player) {
            if (this.isNessie() && !this.isNessieSaddled()) {
                return null;
            } else {
                return this.isDragon() && this.isBabyDragon() ? null : player;
            }
        } else {
            return null;
        }
    }

    @Override
    public void onPlayerJump(int jumpPower) {
        if (this.canJump() && jumpPower > 0) {
            this.mountJumpRequested = true;
            this.mountJumpCharge = Mth.clamp(jumpPower / 100.0F, 0.0F, 1.0F);
        }
    }

    @Override
    public boolean canJump() {
        return this.isKingBeetle()
                || this.isDragon() && !this.isBabyDragon() && !this.isDragonFalling();
    }

    @Override
    public void handleStartJump(int jumpPower) {}

    @Override
    public void handleStopJump() {}

    @Override
    public double getPassengersRidingOffset() {
        if (this.isDragon()) {
            return this.getBbHeight() - 1.2 - Math.sin(this.tickCount * 0.05F) / 6.0;
        } else {
            return this.isKingBeetle()
                    ? this.getBbHeight() - 0.05
                    : super.getPassengersRidingOffset();
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.isNessie()) {
            if (!this.level().isClientSide && !this.isNessieSaddled() && stack.is(Items.SADDLE)) {
                this.setNessieSaddled(true);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }

                return InteractionResult.SUCCESS;
            }

            if (!this.level().isClientSide && this.isNessieSaddled() && player.isShiftKeyDown()) {
                this.setNessieSaddled(false);
                this.spawnAtLocation(Items.SADDLE);
                return InteractionResult.SUCCESS;
            }

            if (!this.level().isClientSide
                    && this.isNessieSaddled()
                    && this.getControllingPassenger() == null) {
                player.startRiding(this);
                return InteractionResult.SUCCESS;
            }
        } else {
            if (this.isDragon()
                    && !this.isBabyDragon()
                    && !this.level().isClientSide
                    && this.getControllingPassenger() == null) {
                player.startRiding(this);
                this.dragonShootTicks = 0;
                return InteractionResult.SUCCESS;
            }

            if (this.isKingBeetle()
                    && !this.level().isClientSide
                    && this.getControllingPassenger() == null) {
                player.startRiding(this);
                this.kingBeetleExplosionCount = 0;
                return InteractionResult.SUCCESS;
            }
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        LivingEntity livingAttacker = getLivingAttacker(source);
        Player attackingPlayer = livingAttacker instanceof Player player ? player : null;
        Player playerAttacker =
                attackingPlayer != null && CandyTargeting.canAttackPlayer(attackingPlayer)
                        ? attackingPlayer
                        : null;
        if (this.isSuguard() && source.getEntity() instanceof LivingEntity) {
            this.angry = true;
        }

        if (this.isBossSuguard()) {
            if (!this.level().isClientSide && livingAttacker != null && livingAttacker != this) {
                this.activateBossSuguard(
                        CandyTargeting.canAttackEntity(livingAttacker) ? livingAttacker : null);
            }

            if (source.is(DamageTypes.DROWN)) {
                return false;
            } else if (!source.is(DamageTypeTags.IS_PROJECTILE)
                    && !source.is(DamageTypeTags.IS_FIRE)) {
                boolean hurt = super.hurt(source, amount);
                if (hurt) {
                    this.alertCaramelBeeWitnesses(playerAttacker);
                }

                return hurt;
            } else {
                return false;
            }
        } else if ((this.isDragon() || this.isKingBeetle())
                && this.getControllingPassenger() != null
                && this.getControllingPassenger().equals(source.getEntity())) {
            return false;
        } else if (this.isKingBeetle() && source.is(DamageTypeTags.IS_EXPLOSION)) {
            return false;
        } else {
            boolean hurt = super.hurt(source, amount);
            if (hurt) {
                this.alertCaramelBeeWitnesses(playerAttacker);
            }

            return hurt;
        }
    }

    @Nullable
    private static LivingEntity getLivingAttacker(DamageSource source) {
        return CandyMobHelper.getLivingAttacker(source);
    }

    private void alertCaramelBeeWitnesses(@Nullable Player attacker) {
        if (attacker != null
                && this.level() instanceof ServerLevel serverLevel
                && (this.isSuguard() || this.isMageSuguard() || this.isBossSuguard())) {
            CaramelBeeEntity.alertSuguardAttackWitnesses(serverLevel, this, attacker);
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier, DamageSource source) {
        return this.isDragon() ? false : super.causeFallDamage(distance, damageMultiplier, source);
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (this.isBossSuguard()) {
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
        if (this.isPassiveCreature()) {
            this.setTarget(null);
            return false;
        } else if (!CandyTargeting.canAttackEntity(target)) {
            this.setTarget(null);
            return false;
        } else {
            ItemStack held = this.getItemBySlot(EquipmentSlot.MAINHAND);
            if (this.isMageSuguard()) {
                boolean success = super.doHurtTarget(target);
                if (success) {
                    target.setSecondsOnFire(6);
                }

                return success;
            } else if (this.isBossSuguard()) {
                return false;
            } else {
                if (held.is(CCItems.DYNAMITE.get())) {
                    if (target.getBoundingBox().maxY > this.getBoundingBox().minY
                            && target.getBoundingBox().minY < this.getBoundingBox().maxY) {
                        boolean mobGriefing =
                                this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
                        this.level()
                                .explode(
                                        this,
                                        this.getX(),
                                        this.getY(),
                                        this.getZ(),
                                        2.0F,
                                        mobGriefing
                                                ? ExplosionInteraction.MOB
                                                : ExplosionInteraction.NONE);
                        this.discard();
                        return true;
                    }
                } else if (this.random.nextInt(10) == 0 && this.onGround()) {
                    double dx = target.getX() - this.getX();
                    double dz = target.getZ() - this.getZ();
                    double distance = Math.max(Math.sqrt(dx * dx + dz * dz), 1.0E-4);
                    this.setDeltaMovement(
                            dx / distance * 0.4 + this.getDeltaMovement().x * 0.2,
                            0.6,
                            dz / distance * 0.4 + this.getDeltaMovement().z * 0.2);
                }

                if (this.isSuguard() && this.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
                    this.getAttribute(Attributes.ATTACK_DAMAGE)
                            .setBaseValue(this.getSuguardAttackDamage());
                }

                return super.doHurtTarget(target);
            }
        }
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        if (!this.isMageSuguard()) {
            if (this.isBossSuguard()) {
                this.spawnAtLocation(CCItems.RECORD_2.get());
                this.spawnAtLocation(CCItems.SUGUARD_KEY.get());
                this.spawnAtLocation(CCItems.SUGUARD_EMBLEM.get());
                if (this.level() instanceof ServerLevel serverLevel) {
                    DungeonProgressData.get(serverLevel.getServer())
                            .markBossDefeated(
                                    DungeonTeleporterBlock.DungeonKind.SUGUARD,
                                    this.blockPosition());
                }
            } else {
                ItemStack held = this.getItemBySlot(EquipmentSlot.MAINHAND);
                if (this.isSuguard()
                        && held.is(CCItems.LICORICE_SPEAR.get())
                        && this.random.nextFloat() <= 0.1F) {
                    ItemStack drop = held.copy();
                    int maxDamage = Math.max(drop.getMaxDamage() - 25, 1);
                    int remaining =
                            drop.getMaxDamage()
                                    - this.random.nextInt(this.random.nextInt(maxDamage) + 1);
                    remaining = Math.max(1, Math.min(maxDamage, remaining));
                    drop.setDamageValue(remaining);
                    this.spawnAtLocation(drop);
                }
            }
        } else {
            ItemStack stack = new ItemStack(CCItems.SUGAR_PILL.get());
            MobEffect[] choices =
                    new MobEffect[] {
                        MobEffects.MOVEMENT_SPEED,
                        MobEffects.MOVEMENT_SLOWDOWN,
                        MobEffects.DIG_SPEED,
                        MobEffects.DIG_SLOWDOWN,
                        MobEffects.DAMAGE_BOOST,
                        MobEffects.HEAL,
                        MobEffects.HARM,
                        MobEffects.JUMP,
                        MobEffects.CONFUSION,
                        MobEffects.REGENERATION,
                        MobEffects.DAMAGE_RESISTANCE,
                        MobEffects.FIRE_RESISTANCE,
                        MobEffects.WATER_BREATHING,
                        MobEffects.INVISIBILITY,
                        MobEffects.BLINDNESS,
                        MobEffects.NIGHT_VISION,
                        MobEffects.HUNGER,
                        MobEffects.WEAKNESS,
                        MobEffects.POISON,
                        MobEffects.WITHER
                    };
            ArrayList<MobEffectInstance> effects = new ArrayList<>(4);
            int[] colors = new int[4];

            for (int i = 0; i < 4; i++) {
                MobEffect effect = choices[this.random.nextInt(choices.length)];
                effects.add(new MobEffectInstance(effect, 1200, 0));
                colors[i] = effect.getColor();
            }

            SugarPillItem.setData(stack, effects, colors);
            this.spawnAtLocation(stack);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        if (this.usesLegacySilentSounds()) {
            return null;
        } else {
            return this.isNessie() ? CCSoundEvents.MOB_NESSIE.get() : SoundEvents.ZOMBIE_AMBIENT;
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        if (this.usesLegacySilentSounds()) {
            return null;
        } else {
            return this.isNessie() ? CCSoundEvents.MOB_NESSIE_HURT.get() : SoundEvents.ZOMBIE_HURT;
        }
    }

    @Override
    protected SoundEvent getDeathSound() {
        if (this.usesLegacySilentSounds()) {
            return null;
        } else {
            return this.isNessie() ? CCSoundEvents.MOB_NESSIE_HURT.get() : SoundEvents.ZOMBIE_DEATH;
        }
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        if (!this.usesLegacySilentSounds() && !this.isNessie()) {
            super.playStepSound(pos, state);
        }
    }

    private void ensureDefaultEquipment() {
        if (this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
            if (this.isMermaid()) {
                this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(CCItems.CARAMEL_BOW.get()));
            } else if (this.isMageSuguard()) {
                this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(CCItems.JUMP_WAND.get()));
                this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
            } else if (this.isBossSuguard()) {
                this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(CCItems.CARAMEL_BOW.get()));
                this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
            } else if (this.isSuguard()) {
                this.setItemSlot(
                        EquipmentSlot.MAINHAND, new ItemStack(CCItems.LICORICE_SPEAR.get()));
                this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
            }
        }
    }

    private void tickMovementAbilities(
            boolean nessie, boolean dragon, boolean kingBeetle, boolean mermaid) {
        if (nessie) {
            this.setAirSupply(this.getMaxAirSupply());
            if (this.isInWater()
                    && this.getControllingPassenger() == null
                    && !this.level().isClientSide) {
                this.tickNessieSwimming();
            } else if (!this.isInWater() && this.onGround()) {
                this.nessieSwimTarget = null;
                this.zza = 0.0F;
                this.setDeltaMovement(
                        this.getDeltaMovement().multiply(0.15, 1.0, 0.15).add(0.0, 0.01, 0.0));
            }
        } else if (dragon) {
            this.tickDragonGrowth();
            this.tickDragonStamina();
            this.tickDragonPower();
        } else if (kingBeetle) {
            if (this.getMountPower() < this.getMountMaxPower()) {
                this.setMountPower(this.getMountPower() + 1);
            }

            this.tickKingBeetlePower();
        } else if (mermaid) {
            this.setAirSupply(this.getMaxAirSupply());
            if (this.isInWater()) {
                LivingEntity target = this.getTarget();
                if (target != null && CandyTargeting.canAttackEntity(target)) {
                    this.mermaidSwimTarget = target.blockPosition();
                } else if (!this.isValidMermaidSwimTarget(this.mermaidSwimTarget)
                        || this.random.nextInt(100) == 0
                        || this.mermaidSwimTarget.distToCenterSqr(this.position()) < 4.0) {
                    this.mermaidSwimTarget = this.chooseMermaidSwimTarget();
                }

                if (this.mermaidSwimTarget != null) {
                    this.swimToward(
                            this.mermaidSwimTarget.getX() + 0.5,
                            this.mermaidSwimTarget.getY() + 0.1,
                            this.mermaidSwimTarget.getZ() + 0.5,
                            0.15,
                            0.26);
                }
            } else if (this.onGround() && this.tickCount % 10 == 0) {
                this.mermaidSwimTarget = null;
                this.playSound(SoundEvents.GUARDIAN_FLOP, 1.0F, 1.0F);
                this.setDeltaMovement(
                        this.random.nextFloat() - 0.5F,
                        this.getDeltaMovement().y + 0.34,
                        this.random.nextFloat() - 0.5F);
                this.setYRot(this.random.nextFloat() * 360.0F);
                this.yRotO = this.getYRot();
            }
        }
    }

    @Nullable
    private BlockPos chooseMermaidSwimTarget() {
        BlockPos origin = this.blockPosition();

        for (int i = 0; i < 12; i++) {
            BlockPos candidate =
                    origin.offset(
                            this.random.nextInt(14) - this.random.nextInt(14),
                            this.random.nextInt(3) - 1,
                            this.random.nextInt(14) - this.random.nextInt(14));
            if (this.isValidMermaidSwimTarget(candidate)) {
                return candidate;
            }
        }

        return this.isValidMermaidSwimTarget(origin) ? origin : null;
    }

    private boolean isValidMermaidSwimTarget(@Nullable BlockPos pos) {
        return pos != null
                && pos.getY() > this.level().getMinBuildHeight()
                && this.level().getFluidState(pos).is(FluidTags.WATER);
    }

    private void tickNessieSwimming() {
        LivingEntity target = this.getTarget();
        if (target != null && CandyTargeting.canAttackEntity(target) && target.isInWater()) {
            this.swimToward(
                    target.getX(),
                    target.getY() + target.getBbHeight() * 0.4,
                    target.getZ(),
                    0.18,
                    0.75);
        } else {
            if (!this.isValidNessieSwimTarget(this.nessieSwimTarget)
                    || this.random.nextInt(100) == 0
                    || this.nessieSwimTarget.distToCenterSqr(this.position()) < 4.0) {
                this.nessieSwimTarget = this.chooseNessieSwimTarget();
            }

            if (this.nessieSwimTarget != null) {
                this.swimToward(
                        this.nessieSwimTarget.getX() + 0.5,
                        this.nessieSwimTarget.getY() + 0.1,
                        this.nessieSwimTarget.getZ() + 0.5,
                        0.15,
                        0.7);
            }
        }
    }

    private void swimToward(
            double x, double y, double z, double horizontalSpeed, double verticalSpeed) {
        double dx = x - this.getX();
        double dy = y - this.getY();
        double dz = z - this.getZ();
        Vec3 movement = this.getDeltaMovement();
        this.setDeltaMovement(
                movement.x + (Math.signum(dx) * horizontalSpeed - movement.x) * 0.1,
                movement.y + (Math.signum(dy) * verticalSpeed - movement.y) * 0.1,
                movement.z + (Math.signum(dz) * horizontalSpeed - movement.z) * 0.1);
        float yaw =
                (float)
                                (Mth.atan2(this.getDeltaMovement().z, this.getDeltaMovement().x)
                                        * 180.0F
                                        / (float) Math.PI)
                        - 90.0F;
        float yawDelta = Mth.wrapDegrees(yaw - this.getYRot());
        this.setYRot(this.getYRot() + yawDelta);
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
        this.zza = 0.5F;
    }

    @Nullable
    private BlockPos chooseNessieSwimTarget() {
        BlockPos origin = this.blockPosition();

        for (int i = 0; i < 12; i++) {
            BlockPos candidate =
                    origin.offset(
                            this.random.nextInt(17) - 8,
                            this.random.nextInt(5) - 2,
                            this.random.nextInt(17) - 8);
            if (this.isValidNessieSwimTarget(candidate)) {
                return candidate;
            }
        }

        return this.isValidNessieSwimTarget(origin) ? origin : null;
    }

    private boolean isValidNessieSwimTarget(@Nullable BlockPos pos) {
        return pos != null
                && pos.getY() > this.level().getMinBuildHeight()
                && this.level().getFluidState(pos).is(FluidTags.WATER)
                && this.level().getFluidState(pos.above()).is(FluidTags.WATER);
    }

    private void tickMermaidRangedBehavior(ServerLevel level) {
        if (this.rangedCooldown <= 0) {
            LivingEntity target = this.getTarget();
            if (target != null && !CandyTargeting.canAttackEntity(target)) {
                this.setTarget(null);
                target = null;
            }

            if (target != null
                    && this.distanceToSqr(target) <= 245.0
                    && this.hasLineOfSight(target)) {
                float attackStrength = Mth.clamp(this.distanceTo(target) / 15.0F, 0.1F, 1.0F);
                this.rangedCooldown = Mth.floor(attackStrength * 10.0F + 20.0F);
                HoneyArrowEntity ball = new HoneyArrowEntity(level, this);
                double dx = target.getX() - this.getX();
                double dy = target.getEyeY() - ball.getY();
                double dz = target.getZ() - this.getZ();
                ball.setBaseDamage(
                        attackStrength * 3.0F
                                + this.random.nextGaussian() * 0.25
                                + level.getDifficulty().getId() * 0.11F);
                ball.shoot(dx, dy, dz, 1.4F, 8.0F);
                level.addFreshEntity(ball);
                this.playSound(
                        SoundEvents.ARROW_SHOOT,
                        1.0F,
                        1.0F / (this.random.nextFloat() * 0.4F + 0.8F));
            }
        }
    }

    private void tickBossSuguard(ServerLevel level) {
        if (!this.isBossSuguardAwake()) {
            this.tickDormantBossSuguard();
        } else {
            this.setMovementSpeedBase(0.35);
            if (--this.bossSuguardCounter <= 0) {
                this.bossSuguardCounter = 300;
                this.setBossSuguardStat((this.getBossSuguardStat() + 1) % 4);
            }

            LivingEntity target = this.getTarget();
            if (target != null
                    && (!CandyTargeting.canAttackEntity(target)
                            || this.distanceToSqr(target) > 2304.0)) {
                this.setTarget(null);
                target = null;
            }

            if (this.bossTargetSearchCooldown > 0) {
                this.bossTargetSearchCooldown--;
            }

            if (target == null && this.bossTargetSearchCooldown <= 0) {
                target = CandyTargeting.nearestAttackablePlayer(level, this, 48.0);
                this.bossTargetSearchCooldown = 10;
            }

            if (target == null) {
                this.bossSuguardSeeTicks = 0;
                this.getNavigation().stop();
                this.entityData.set(BOSS_BOW_DRAW_TICKS, 0);
                if (this.bossSuguardLostTargetTicks > 0) {
                    this.bossSuguardLostTargetTicks--;
                } else {
                    this.setBossSuguardAwake(false);
                    this.tickDormantBossSuguard();
                }
            } else {
                this.bossSuguardLostTargetTicks = 200;
                this.setTarget(target);
                this.getLookControl().setLookAt(target, 10.0F, this.getMaxHeadXRot());
                double distanceSqr = this.distanceToSqr(target);
                boolean canSee = this.getSensing().hasLineOfSight(target);
                if (canSee && (this.getBossBowDrawTicks() > 0 || distanceSqr <= 245.0)) {
                    this.faceBossSuguardTarget(target);
                }

                this.bossSuguardSeeTicks = canSee ? this.bossSuguardSeeTicks + 1 : 0;
                if (distanceSqr <= 245.0 && this.bossSuguardSeeTicks >= 20) {
                    this.getNavigation().stop();
                } else {
                    this.getNavigation().moveTo(target, 1.0);
                }

                if (distanceSqr < 9.0) {
                    this.getNavigation().stop();
                    this.faceBossSuguardTarget(target);
                    this.entityData.set(BOSS_BOW_DRAW_TICKS, 1);
                    this.fireBossSuguardCloseBarrage(level, target);
                } else {
                    int drawTicks = this.getBossBowDrawTicks();
                    if (drawTicks > 0) {
                        if (!(distanceSqr > 245.0) && canSee) {
                            int remainingTicks = drawTicks - 1;
                            this.entityData.set(BOSS_BOW_DRAW_TICKS, remainingTicks);
                            if (remainingTicks <= 0) {
                                this.fireBossSuguardVolley(level, target, distanceSqr);
                            }
                        } else {
                            this.entityData.set(BOSS_BOW_DRAW_TICKS, 0);
                        }
                    } else if (this.rangedCooldown <= 0 && !(distanceSqr > 245.0) && canSee) {
                        this.entityData.set(BOSS_BOW_DRAW_TICKS, 14);
                    }
                }
            }
        }
    }

    private void fireBossSuguardCloseBarrage(ServerLevel level, LivingEntity target) {
        int shotsPerVolley = this.getBossSuguardStat() == 1 ? 4 : 1;

        for (int volley = 0; volley < 5; volley++) {
            for (int shot = 0; shot < shotsPerVolley; shot++) {
                this.shootBossSuguardArrow(level, target, 1.0F);
            }
        }
    }

    private void faceBossSuguardTarget(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        float targetYaw = (float) (Mth.atan2(dz, dx) * 180.0F / (float) Math.PI) - 90.0F;
        float facingYaw = Mth.rotLerp(30.0F, this.getYRot(), targetYaw);
        this.setYRot(facingYaw);
        this.yBodyRot = facingYaw;
        this.yHeadRot = facingYaw;
    }

    private void fireBossSuguardVolley(ServerLevel level, LivingEntity target, double distanceSqr) {
        float distanceFactor = Mth.sqrt((float) distanceSqr) / 15.0F;
        float attackStrength = Mth.clamp(distanceFactor, 0.1F, 1.0F);
        this.rangedCooldown = Mth.floor(distanceFactor * 10.0F + 20.0F);
        int shots = this.getBossSuguardStat() == 1 ? 4 : 1;

        for (int i = 0; i < shots; i++) {
            this.shootBossSuguardArrow(level, target, attackStrength);
        }
    }

    private void shootBossSuguardArrow(
            ServerLevel level, LivingEntity target, float attackStrength) {
        HoneyArrowEntity arrow = new HoneyArrowEntity(level, this);
        arrow.markBossSuguardProjectile();
        arrow.setPos(this.getX(), this.getEyeY() - 0.05, this.getZ());
        arrow.setBaseDamage(
                attackStrength * 3.0F
                        + this.random.nextGaussian() * 0.25
                        + level.getDifficulty().getId() * 0.11F);
        arrow.setSecondsOnFire(this.getBossSuguardStat() == 3 ? 5 : 0);
        arrow.setHoneyGlue(this.getBossSuguardStat() == 2);
        if (this.distanceTo(target) < 3.0F) {
            arrow.setKnockback(2);
        }

        float inaccuracy = 14.0F - level.getDifficulty().getId() * 4.0F;
        arrow.shoot(
                target.getX() - this.getX(),
                target.getEyeY() - arrow.getY(),
                target.getZ() - this.getZ(),
                1.6F,
                inaccuracy);
        level.addFreshEntity(arrow);
        this.playSound(
                SoundEvents.ARROW_SHOOT, 1.0F, 1.0F / (this.random.nextFloat() * 0.4F + 0.8F));
    }

    private void activateBossSuguard(@Nullable LivingEntity target) {
        if (this.isBossSuguard()) {
            this.setBossSuguardAwake(true);
            this.bossSuguardLostTargetTicks = 200;
            this.rangedCooldown = Math.max(this.rangedCooldown, 20);
            if (target != null) {
                this.setTarget(target);
            }
        }
    }

    public int getMountMaxPower() {
        return this.isKingBeetle() ? 1200 : 1500;
    }

    private int getMountPowerUsed() {
        return 1200;
    }

    public int getMountPower() {
        return this.entityData.get(MOUNT_POWER);
    }

    private void setMountPower(int value) {
        this.entityData.set(MOUNT_POWER, Mth.clamp(value, 0, this.getMountMaxPower()));
    }

    public boolean isDragonFalling() {
        return this.isDragon() && this.entityData.get(DRAGON_FALLING);
    }

    public boolean isDragonFlying() {
        return this.isDragon() && this.entityData.get(DRAGON_FLYING);
    }

    private void setDragonFalling(boolean falling) {
        if (this.isDragon()) {
            this.entityData.set(DRAGON_FALLING, falling);
        }
    }

    private void setDragonFlying(boolean flying) {
        if (this.isDragon()) {
            this.entityData.set(DRAGON_FLYING, flying);
        }
    }

    private void tickDragonStamina() {
        if (!this.level().isClientSide) {
            LivingEntity controller = this.getControllingPassenger();
            if (controller == null) {
                this.setDragonFlying(false);
                this.setNoGravity(false);
                if (this.onGround()) {
                    this.setDragonFalling(false);
                    this.setMountPower(Math.min(this.getMountMaxPower(), this.getMountPower() + 8));
                }
            } else {
                if (!this.onGround()) {
                    this.setDragonFlying(true);
                }

                if (controller != null && !this.onGround() && !this.isDragonFalling()) {
                    this.setMountPower(this.getMountPower() - 2);
                    if (this.getMountPower() <= 0) {
                        this.setDragonFalling(true);
                    }
                } else if (this.onGround()) {
                    this.setDragonFlying(false);
                    this.setNoGravity(false);
                    this.setMountPower(Math.min(this.getMountMaxPower(), this.getMountPower() + 8));
                    if (this.isDragonFalling()
                            && this.getMountPower() >= this.getMountMaxPower() / 5) {
                        this.setDragonFalling(false);
                    }
                }
            }
        }
    }

    private void tryUnleashMountPower() {
        if (this.getMountPower() >= this.getMountPowerUsed()) {
            if (this.isKingBeetle()) {
                this.setMountPower(0);
                this.kingBeetleExplosionCount = 8 + this.random.nextInt(8);
            }
        }
    }

    private void tickDragonPower() {
        if (this.isBabyDragon()) {
            this.dragonShootTicks = 0;
        } else {
            LivingEntity controller = this.getControllingPassenger();
            if (controller == null) {
                this.dragonShootTicks = 0;
            } else {
                if (controller.swinging && this.dragonShootTicks <= 0) {
                    this.dragonShootTicks = 10 + this.random.nextInt(8);
                }

                if (this.dragonShootTicks > 0
                        && this.tickCount % 2 == 0
                        && !this.level().isClientSide
                        && this.level() instanceof ServerLevel serverLevel) {
                    this.setYRot(controller.getYRot());
                    GummyBallEntity ball = new GummyBallEntity(serverLevel, controller, 2);
                    double yaw = controller.getYRot() * Math.PI / 180.0;
                    double offsetX = Math.sin(yaw) * 3.5;
                    double offsetZ = -Math.cos(yaw) * 3.5;
                    ball.setPos(
                            this.getX() - offsetX,
                            this.getY() + controller.getEyeHeight(),
                            this.getZ() - offsetZ);
                    ball.shoot(-offsetX, -controller.getXRot() * 0.05, -offsetZ, 1.4F, 1.0F);
                    serverLevel.addFreshEntity(ball);
                    this.setDeltaMovement(offsetX / 3.4, this.getDeltaMovement().y, offsetZ / 3.4);
                    this.playSound(
                            SoundEvents.ARROW_SHOOT,
                            0.5F,
                            0.4F / (this.random.nextFloat() * 0.4F + 0.8F));
                    this.dragonShootTicks--;
                }
            }
        }
    }

    private void tickKingBeetlePower() {
        LivingEntity controller = this.getControllingPassenger();
        if (controller == null) {
            this.kingBeetleExplosionCount = 0;
        } else {
            if (controller.swinging && this.kingBeetleExplosionCount <= 0) {
                this.tryUnleashMountPower();
            }

            if (!this.level().isClientSide
                    && this.kingBeetleExplosionCount > 0
                    && this.tickCount % 5 == 0
                    && this.level() instanceof ServerLevel serverLevel) {
                double x = this.getX() + this.random.nextInt(6) - 3.0;
                double y = this.getY() + this.random.nextInt(5) - 2.0;
                double z = this.getZ() + this.random.nextInt(6) - 3.0;
                serverLevel.explode(controller, x, y, z, 2.0F, ExplosionInteraction.NONE);

                for (int dx = -3; dx <= 3; dx++) {
                    for (int dz = -3; dz <= 3; dz++) {
                        BlockPos pos = this.blockPosition().offset(dx, 0, dz);
                        if (this.random.nextBoolean()
                                && serverLevel.getBlockState(pos).isAir()
                                && CCBlocks.CHEWING_GUM_PUDDLE
                                        .get()
                                        .defaultBlockState()
                                        .canSurvive(serverLevel, pos)) {
                            serverLevel.setBlockAndUpdate(
                                    pos, CCBlocks.CHEWING_GUM_PUDDLE.get().defaultBlockState());
                        }
                    }
                }

                this.kingBeetleExplosionCount--;
            }
        }
    }

    private void tickDragonGrowth() {
        if (this.isBabyDragon() && !this.level().isClientSide) {
            this.dragonAgeTicks++;
            if (this.dragonAgeTicks >= 24000) {
                this.setBabyDragon(false);
                this.dragonAgeTicks = 0;
            }
        }
    }

    private void updateBossBar() {
        if (!this.level().isClientSide) {
            this.bossEvent.setProgress(
                    Math.max(0.0F, Math.min(1.0F, this.getHealth() / this.getMaxHealth())));
            this.bossEvent.setVisible(this.bossHealthBarRevealed && this.isBossSuguardAwake());
        }
    }

    private void tickMageBehavior(ServerLevel level) {
        LivingEntity currentTarget = this.getTarget();
        if (currentTarget != null && !CandyTargeting.canAttackEntity(currentTarget)) {
            this.setTarget(null);
            currentTarget = null;
        }

        if (this.mageTargetSearchCooldown > 0) {
            this.mageTargetSearchCooldown--;
        }

        Player nearby = null;
        if (currentTarget == null && this.mageTargetSearchCooldown <= 0) {
            nearby = CandyTargeting.nearestAttackablePlayer(level, this, 8.0);
            this.mageTargetSearchCooldown = 10;
        }

        LivingEntity trigger = (LivingEntity) (currentTarget != null ? currentTarget : nearby);
        this.waiting = trigger == null;
        if (this.waiting) {
            this.getNavigation().stop();
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
        }

        if (this.summonCooldown > 0) {
            this.summonCooldown--;
            if (this.summonCooldown == 0) {
                this.spawnedMinions = false;
            }
        }

        if (trigger != null) {
            this.setTarget(trigger);
            this.clearFire();
            if (this.random.nextFloat() < 0.05F) {
                BlockPos firePos = this.blockPosition();
                BlockState fire = Blocks.FIRE.defaultBlockState();
                if (level.getBlockState(firePos).isAir() && fire.canSurvive(level, firePos)) {
                    level.setBlock(firePos, fire, 3);
                }
            }

            if (!this.spawnedMinions) {
                this.summonSupportCircle(level, trigger);
                this.spawnedMinions = true;
                this.summonCooldown = 2400;
            }
        }
    }

    private void summonSupportCircle(ServerLevel level, LivingEntity target) {
        for (int i = 0; i <= 8; i++) {
            double angle = i / 3.75F * Math.PI;
            double x = -Math.sin(angle) * 2.5 + this.getX();
            double z = Math.cos(angle) * 2.5 + this.getZ();
            double y = this.getY() + 2.0;
            BasicCandyZombieEntity summoned = CCEntityTypes.SUGUARD.get().create(level);
            if (summoned != null) {
                summoned.angry = true;
                summoned.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(CCItems.DYNAMITE.get()));
                summoned.setTarget(target);
                if (summoned.getAttribute(Attributes.MAX_HEALTH) != null) {
                    summoned.getAttribute(Attributes.MAX_HEALTH).setBaseValue(10.0);
                }

                if (summoned.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
                    summoned.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(6.0);
                }

                summoned.setHealth(10.0F);
                BlockPos spawnPos = BlockPos.containing(x, y, z);
                if (!level.getBlockState(spawnPos).isAir()
                        || !level.getBlockState(spawnPos.above()).isAir()) {
                    spawnPos = this.blockPosition();
                }

                summoned.moveTo(
                        spawnPos.getX() + 0.5,
                        spawnPos.getY(),
                        spawnPos.getZ() + 0.5,
                        this.getYRot(),
                        0.0F);
                if (!level.noCollision(summoned)) {
                    summoned.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
                }

                level.addFreshEntityWithPassengers(summoned);
            }
        }
    }

    private void spawnLegacyParticles() {
        if (this.random.nextInt(30) == 0) {
            if (this.isMageSuguard()) {
                for (int i = 0; i < 5; i++) {
                    this.level()
                            .addParticle(
                                    ParticleTypes.FLAME,
                                    this.getX()
                                            + (this.random.nextDouble() - 0.5)
                                                    * this.getBbWidth()
                                                    * 2.0,
                                    this.getY() + this.random.nextDouble() * this.getBbHeight(),
                                    this.getZ()
                                            + (this.random.nextDouble() - 0.5)
                                                    * this.getBbWidth()
                                                    * 2.0,
                                    0.0,
                                    0.0,
                                    0.0);
                }
            } else {
                for (int i = 0; i < 2; i++) {
                    this.level()
                            .addParticle(
                                    ParticleTypes.CLOUD,
                                    this.getX()
                                            + (this.random.nextDouble() - 0.5) * this.getBbWidth(),
                                    this.getY() + this.random.nextDouble() * this.getBbHeight(),
                                    this.getZ()
                                            + (this.random.nextDouble() - 0.5) * this.getBbWidth(),
                                    0.0,
                                    0.0,
                                    0.0);
                }
            }
        }
    }

    private boolean isMageSuguard() {
        return this.getType() == CCEntityTypes.MAGE_SUGUARD.get();
    }

    private boolean isSuguard() {
        return this.getType() == CCEntityTypes.SUGUARD.get();
    }

    private boolean isBossSuguard() {
        return this.getType() == CCEntityTypes.BOSS_SUGUARD.get();
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return !this.isSuguard() && !this.isMageSuguard() && !this.isBossSuguard()
                ? super.getStandingEyeHeight(pose, dimensions)
                : dimensions.height * 0.85F;
    }

    private boolean hasSuguardJumpClearance() {
        return this.level().noCollision(this, this.getBoundingBox().move(0.0, 0.42, 0.0));
    }

    public boolean isBossSuguardAwake() {
        return this.isBossSuguard() && this.entityData.get(BOSS_SUGUARD_AWAKE);
    }

    private void setBossSuguardAwake(boolean awake) {
        if (this.isBossSuguardAwake() != awake) {
            this.bossSuguardDormantRotationInitialized = false;
        }

        this.angry = awake;
        this.entityData.set(BOSS_SUGUARD_AWAKE, awake);
        if (this.isBossSuguard()) {
            this.setNoGravity(false);
            this.bossHealthBarRevealed = awake;
            if (!this.level().isClientSide) {
                this.bossEvent.setVisible(awake);
            }
        }

        if (!awake) {
            this.bossSuguardLostTargetTicks = 0;
        }
    }

    private void tickDormantBossSuguard() {
        this.setNoGravity(false);
        this.bossSuguardSeeTicks = 0;
        if (this.getBossSuguardStat() != 0) {
            this.setBossSuguardStat(0);
        }

        CandyMobHelper.tickDormantBossRegeneration(this);
        if (this.getTarget() != null) {
            this.setTarget(null);
        }

        this.getNavigation().stop();
        this.setJumping(false);
        this.setMovementSpeedBase(0.0);
        this.entityData.set(BOSS_BOW_DRAW_TICKS, 0);
        this.freezeDormantBossSuguard();
    }

    private void freezeDormantBossSuguard() {
        if (!this.bossSuguardDormantRotationInitialized) {
            this.bossSuguardDormantYRot = this.getYRot();
            this.bossSuguardDormantYHeadRot = this.getYHeadRot();
            this.bossSuguardDormantRotationInitialized = true;
        }

        if (this.getTarget() != null) {
            this.setTarget(null);
        }

        this.getNavigation().stop();
        this.setJumping(false);
        this.stopHorizontalMovement();
        this.setYRot(this.bossSuguardDormantYRot);
        this.yRotO = this.bossSuguardDormantYRot;
        this.yBodyRot = this.bossSuguardDormantYRot;
        this.yBodyRotO = this.bossSuguardDormantYRot;
        this.yHeadRot = this.bossSuguardDormantYHeadRot;
        this.yHeadRotO = this.bossSuguardDormantYHeadRot;
    }

    private void setMovementSpeedBase(double value) {
        CandyMobHelper.setMovementSpeedBase(this, value);
    }

    private void stopHorizontalMovement() {
        CandyMobHelper.stopHorizontalMovement(this, false);
    }

    public int getBossSuguardStat() {
        return this.entityData.get(BOSS_SUGUARD_STAT);
    }

    private void setBossSuguardStat(int stat) {
        this.entityData.set(BOSS_SUGUARD_STAT, Mth.clamp(stat, 0, 3));
    }

    public int getBossBowDrawTicks() {
        return this.entityData.get(BOSS_BOW_DRAW_TICKS);
    }

    public float getBossBowDrawProgress(float partialTicks) {
        int remainingTicks = this.getBossBowDrawTicks();
        if (this.isBossSuguard() && remainingTicks > 0) {
            float interpolatedRemaining = Math.max(0.0F, remainingTicks - partialTicks);
            return Mth.clamp(1.0F - interpolatedRemaining / 14.0F, 0.0F, 1.0F);
        } else {
            return 0.0F;
        }
    }

    private boolean isNessie() {
        return false;
    }

    private boolean isDragon() {
        return this.getType() == CCEntityTypes.DRAGON.get();
    }

    public boolean isBabyDragon() {
        return this.entityData.get(BABY_DRAGON);
    }

    public void setBabyDragon(boolean babyDragon) {
        this.entityData.set(BABY_DRAGON, babyDragon);
    }

    public int getLegacyVariant() {
        return this.entityData.get(LEGACY_VARIANT);
    }

    private void setLegacyVariant(int variant) {
        this.entityData.set(LEGACY_VARIANT, Math.max(0, variant));
    }

    public boolean isChocolateForestSuguard() {
        return this.entityData.get(CHOCOLATE_FOREST_SUGUARD);
    }

    public void setChocolateForestSuguard(boolean chocolateForestSuguard) {
        this.entityData.set(CHOCOLATE_FOREST_SUGUARD, chocolateForestSuguard);
    }

    public boolean isNessieSaddled() {
        return this.entityData.get(SADDLED);
    }

    private void setNessieSaddled(boolean saddled) {
        this.entityData.set(SADDLED, saddled);
    }

    private void randomizeNessieVariant() {
        int selected = this.random.nextInt(4);
        if (this.random.nextInt(20) == 0) {
            selected = 4;
        }

        if (this.random.nextInt(20) == 0) {
            selected = 5;
        }

        if (this.random.nextInt(20) == 0) {
            selected = 6;
        }

        if (this.random.nextInt(40) == 0) {
            selected = 6;
        }

        this.setLegacyVariant(selected);
    }

    private boolean isMermaid() {
        return this.getType() == CCEntityTypes.MERMAID.get();
    }

    private boolean isKingBeetle() {
        return this.getType() == CCEntityTypes.KING_BEETLE.get();
    }

    private boolean isPassiveCreature() {
        return this.isNessie() || this.isDragon() || this.isKingBeetle();
    }

    private boolean usesLegacySilentSounds() {
        return this.isSuguard()
                || this.isMageSuguard()
                || this.isBossSuguard()
                || this.isMermaid()
                || this.isDragon()
                || this.isKingBeetle();
    }

    private boolean isAquatic() {
        return this.isNessie() || this.isMermaid();
    }

    private boolean isInGrenadine() {
        FluidState state = this.level().getFluidState(this.blockPosition());
        return state.is(CCFluids.SOURCE_GRENADINE.get())
                || state.is(CCFluids.FLOWING_GRENADINE.get());
    }

    private boolean isHostileBiome() {
        ResourceLocation biomeId =
                this.level()
                        .getBiome(this.blockPosition())
                        .unwrapKey()
                        .map(key -> key.location())
                        .orElse(null);
        return biomeId != null
                && Confect.MODID.equals(biomeId.getNamespace())
                && "caramel_forest".equals(biomeId.getPath());
    }

    private boolean shouldActHostile() {
        return !this.isPassiveCreature()
                && (this.angry || this.isHostileBiome() || this.level().isNight());
    }

    @Override
    public boolean shouldDespawnInPeaceful() {
        return !this.isBossSuguard()
                && !this.isPassiveCreature()
                && super.shouldDespawnInPeaceful();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !this.isBossSuguard()
                && !this.isPassiveCreature()
                && super.removeWhenFarAway(distanceToClosestPlayer);
    }

    @Override
    public boolean isPushable() {
        return (!this.isBossSuguard() || this.isBossSuguardAwake()) && super.isPushable();
    }

    private double getSuguardAttackDamage() {
        Difficulty difficulty = this.level().getDifficulty();
        if (difficulty == Difficulty.HARD) {
            return 10.0;
        } else {
            return difficulty == Difficulty.EASY ? 5.0 : 7.0;
        }
    }

    private static final class SuguardAttackGoal extends MeleeAttackGoal {
        private final BasicCandyZombieEntity suguard;

        private SuguardAttackGoal(BasicCandyZombieEntity suguard) {
            super(suguard, 1.0, true);
            this.suguard = suguard;
        }

        @Override
        public boolean canContinueToUse() {
            if (!this.suguard.hasSuguardJumpClearance()) {
                this.suguard.setJumping(false);
            } else if (this.suguard.getRandom().nextBoolean()) {
                this.suguard.setJumping(true);
            }

            return super.canContinueToUse();
        }

        @Override
        protected double getAttackReachSqr(LivingEntity target) {
            return 4.0F + target.getBbWidth();
        }
    }

    private static final class SuguardTargetGoal extends NearestAttackableTargetGoal<Player> {
        private final BasicCandyZombieEntity suguard;

        private SuguardTargetGoal(BasicCandyZombieEntity suguard) {
            super(
                    suguard,
                    Player.class,
                    10,
                    true,
                    false,
                    entity ->
                            entity instanceof Player player
                                    && CandyTargeting.canAttackPlayer(player));
            this.suguard = suguard;
        }

        @Override
        public boolean canUse() {
            return this.suguard.shouldActHostile() && super.canUse();
        }
    }
}
