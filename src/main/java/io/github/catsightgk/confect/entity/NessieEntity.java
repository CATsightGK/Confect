package io.github.catsightgk.confect.entity;

import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import io.github.catsightgk.confect.registry.CCSoundEvents;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;

public class NessieEntity extends Animal {
    private static final int SOCIAL_TARGET_SEARCH_INTERVAL = 10;
    private static final double TEMPT_RANGE_SQR = 100.0;
    private static final double FAMILY_RANGE_SQR = 64.0;
    private static final TargetingConditions SOCIAL_TARGETING = TargetingConditions.forNonCombat();
    private static final EntityDataAccessor<Integer> VARIANT =
            SynchedEntityData.defineId(NessieEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SADDLED =
            SynchedEntityData.defineId(NessieEntity.class, EntityDataSerializers.BOOLEAN);
    @Nullable private BlockPos swimTarget;
    private int socialTargetSearchCooldown;
    @Nullable private Player cachedTemptingPlayer;
    @Nullable private NessieEntity cachedMate;
    @Nullable private NessieEntity cachedParent;

    public NessieEntity(EntityType<? extends NessieEntity> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(BlockPathTypes.WATER, 1.0F);
    }

    public static Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 60.0)
                .add(Attributes.MOVEMENT_SPEED, 0.4);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(VARIANT, 0);
        this.entityData.define(SADDLED, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(
                2, new TemptGoal(this, 1.0, Ingredient.of(CCItems.CRANBERRY_FISH.get()), false));
        this.goalSelector.addGoal(3, new FollowParentGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(CCItems.CRANBERRY_FISH.get());
    }

    @Override
    public void aiStep() {
        if (this.getAirSupply() != this.getMaxAirSupply()) {
            this.setAirSupply(this.getMaxAirSupply());
        }

        boolean inWater = this.isInWater();
        LivingEntity controllingPassenger = this.getControllingPassenger();
        if (!this.level().isClientSide && inWater && controllingPassenger == null) {
            this.tickSwimming();
        } else if (!inWater && this.onGround()) {
            this.swimTarget = null;
            this.clearCachedSocialTargets();
            this.zza = 0.0F;
            this.setDeltaMovement(
                    this.getDeltaMovement().multiply(0.15, 1.0, 0.15).add(0.0, 0.01, 0.0));
        } else if (!this.level().isClientSide && controllingPassenger != null) {
            this.clearCachedSocialTargets();
        }

        super.aiStep();
    }

    @Override
    public void travel(Vec3 travelVector) {
        LivingEntity rider = this.getControllingPassenger();
        if (rider != null) {
            this.getNavigation().stop();
            this.setYRot(rider.getYRot());
            this.yRotO = this.getYRot();
            this.setXRot(rider.getXRot() * 0.5F);
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
            float forward = rider.zza;
            float strafe = rider.xxa * 0.35F;
            if (forward <= 0.0F) {
                forward *= 0.25F;
            }

            if (this.isInWater()) {
                this.moveRelative(0.055F, new Vec3(strafe, -rider.getXRot() / 45.0F, forward));
                this.move(MoverType.SELF, this.getDeltaMovement());
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.86, 0.86, 0.86));
            } else {
                this.setSpeed(0.12F);
                super.travel(new Vec3(strafe, travelVector.y, forward));
            }

            this.calculateEntityAnimation(false);
        } else if (this.isEffectiveAi() && this.isInWater()) {
            this.moveRelative(0.03F, travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(
                    this.getDeltaMovement().multiply(0.8, 0.8, 0.8).add(0.0, -0.02, 0.0));
        } else {
            super.travel(travelVector);
        }
    }

    private void tickSwimming() {
        this.tickCachedSocialTargets();
        Player temptedBy = this.cachedTemptingPlayer;
        if (temptedBy != null) {
            this.swimToward(
                    temptedBy.getX(),
                    temptedBy.getY() + temptedBy.getBbHeight() * 0.5,
                    temptedBy.getZ());
        } else {
            if (this.isInLove()) {
                NessieEntity mate = this.cachedMate;
                if (mate != null) {
                    this.swimToward(mate.getX(), mate.getY(), mate.getZ());
                    return;
                }
            }

            if (this.isBaby()) {
                NessieEntity parent = this.cachedParent;
                if (parent != null) {
                    this.swimToward(parent.getX(), parent.getY(), parent.getZ());
                    return;
                }
            }

            if (!this.isValidSwimTarget(this.swimTarget)
                    || this.random.nextInt(100) == 0
                    || this.swimTarget.distToCenterSqr(this.getX(), this.getY(), this.getZ())
                            < 4.0) {
                this.swimTarget = this.chooseSwimTarget();
            }

            if (this.swimTarget != null) {
                this.swimToward(
                        this.swimTarget.getX() + 0.5,
                        this.swimTarget.getY() + 0.1,
                        this.swimTarget.getZ() + 0.5);
            }
        }
    }

    private void tickCachedSocialTargets() {
        if (this.cachedTemptingPlayer != null
                && !this.isValidTemptingPlayer(this.cachedTemptingPlayer)) {
            this.cachedTemptingPlayer = null;
            this.socialTargetSearchCooldown = 0;
        }

        if (this.cachedMate != null
                && (!this.isInLove()
                        || !this.canMate(this.cachedMate)
                        || this.distanceToSqr(this.cachedMate) > 64.0)) {
            this.cachedMate = null;
            this.socialTargetSearchCooldown = 0;
        }

        if (this.cachedParent != null
                && (!this.isBaby()
                        || !this.cachedParent.isAlive()
                        || this.cachedParent.isBaby()
                        || this.distanceToSqr(this.cachedParent) > 64.0)) {
            this.cachedParent = null;
            this.socialTargetSearchCooldown = 0;
        }

        if (this.socialTargetSearchCooldown > 0) {
            this.socialTargetSearchCooldown--;
        } else {
            Player nearestPlayer = this.level().getNearestPlayer(this, 10.0);
            this.cachedTemptingPlayer =
                    this.isValidTemptingPlayer(nearestPlayer) ? nearestPlayer : null;
            this.cachedMate =
                    this.isInLove()
                            ? this.level()
                                    .getNearestEntity(
                                            this.level()
                                                    .getEntitiesOfClass(
                                                            NessieEntity.class,
                                                            this.getBoundingBox().inflate(8.0),
                                                            this::canMate),
                                            SOCIAL_TARGETING,
                                            this,
                                            this.getX(),
                                            this.getY(),
                                            this.getZ())
                            : null;
            this.cachedParent =
                    this.isBaby()
                            ? this.level()
                                    .getNearestEntity(
                                            this.level()
                                                    .getEntitiesOfClass(
                                                            NessieEntity.class,
                                                            this.getBoundingBox().inflate(8.0),
                                                            entity -> !entity.isBaby()),
                                            SOCIAL_TARGETING,
                                            this,
                                            this.getX(),
                                            this.getY(),
                                            this.getZ())
                            : null;
            this.socialTargetSearchCooldown = 9;
        }
    }

    private boolean isValidTemptingPlayer(@Nullable Player player) {
        return player != null
                && player.isAlive()
                && !player.isSpectator()
                && this.distanceToSqr(player) <= 100.0
                && (player.getMainHandItem().is(CCItems.CRANBERRY_FISH.get())
                        || player.getOffhandItem().is(CCItems.CRANBERRY_FISH.get()));
    }

    private void clearCachedSocialTargets() {
        this.cachedTemptingPlayer = null;
        this.cachedMate = null;
        this.cachedParent = null;
        this.socialTargetSearchCooldown = 0;
    }

    private void swimToward(double x, double y, double z) {
        double dx = x - this.getX();
        double dy = y - this.getY();
        double dz = z - this.getZ();
        Vec3 movement = this.getDeltaMovement();
        this.setDeltaMovement(
                movement.x + (Math.signum(dx) * 0.15 - movement.x) * 0.1,
                movement.y + (Math.signum(dy) * 0.7 - movement.y) * 0.1,
                movement.z + (Math.signum(dz) * 0.15 - movement.z) * 0.1);
        float yaw =
                (float)
                                (Mth.atan2(this.getDeltaMovement().z, this.getDeltaMovement().x)
                                        * 180.0F
                                        / (float) Math.PI)
                        - 90.0F;
        this.setYRot(this.getYRot() + Mth.wrapDegrees(yaw - this.getYRot()));
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
        this.zza = 0.5F;
    }

    @Nullable
    private BlockPos chooseSwimTarget() {
        BlockPos origin = this.blockPosition();

        for (int i = 0; i < 12; i++) {
            BlockPos candidate =
                    origin.offset(
                            this.random.nextInt(17) - 8,
                            this.random.nextInt(5) - 2,
                            this.random.nextInt(17) - 8);
            if (this.isValidSwimTarget(candidate)) {
                return candidate;
            }
        }

        return this.isValidSwimTarget(origin) ? origin : null;
    }

    private boolean isValidSwimTarget(@Nullable BlockPos pos) {
        return pos != null
                && pos.getY() > this.level().getMinBuildHeight()
                && this.level().getFluidState(pos).is(FluidTags.WATER)
                && this.level().getFluidState(pos.above()).is(FluidTags.WATER);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.isFood(stack)) {
            return super.mobInteract(player, hand);
        } else if (!this.isBaby() && !this.isNessieSaddled() && stack.is(Items.SADDLE)) {
            if (!this.level().isClientSide) {
                this.setNessieSaddled(true);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }

            return InteractionResult.sidedSuccess(this.level().isClientSide);
        } else if (this.isNessieSaddled() && player.isShiftKeyDown()) {
            if (!this.level().isClientSide) {
                this.setNessieSaddled(false);
                this.spawnAtLocation(Items.SADDLE);
            }

            return InteractionResult.sidedSuccess(this.level().isClientSide);
        } else if (this.isNessieSaddled() && this.getFirstPassenger() == null) {
            if (!this.level().isClientSide) {
                player.startRiding(this);
            }

            return InteractionResult.sidedSuccess(this.level().isClientSide);
        } else {
            return super.mobInteract(player, hand);
        }
    }

    @Nullable
    public NessieEntity getBreedOffspring(ServerLevel level, AgeableMob partner) {
        NessieEntity child = CCEntityTypes.NESSIE.get().create(level);
        if (child != null) {
            child.randomizeVariant();
            if (this.random.nextInt(4) == 0) {
                this.spawnAtLocation(CCItems.WATER_EMBLEM.get());
            }
        }

        return child;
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
        this.randomizeVariant();
        return data;
    }

    private void randomizeVariant() {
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
            selected = 0;
        }

        this.entityData.set(VARIANT, selected);
    }

    public int getLegacyVariant() {
        return this.entityData.get(VARIANT);
    }

    public boolean isNessieSaddled() {
        return this.entityData.get(SADDLED);
    }

    private void setNessieSaddled(boolean saddled) {
        this.entityData.set(SADDLED, saddled);
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return this.isNessieSaddled() && this.getFirstPassenger() instanceof Player player
                ? player
                : null;
    }

    @Override
    public double getPassengersRidingOffset() {
        return this.getBbHeight() * 0.5 - 0.55;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return this.getControllingPassenger() != source.getEntity() && super.hurt(source, amount);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Variant", this.getLegacyVariant());
        tag.putBoolean("Saddle", this.isNessieSaddled());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(VARIANT, Mth.clamp(tag.getInt("Variant"), 0, 6));
        this.setNessieSaddled(tag.getBoolean("Saddle"));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return CCSoundEvents.MOB_NESSIE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return CCSoundEvents.MOB_NESSIE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CCSoundEvents.MOB_NESSIE_HURT.get();
    }
}
