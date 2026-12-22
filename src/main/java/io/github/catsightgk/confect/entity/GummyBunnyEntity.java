package io.github.catsightgk.confect.entity;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class GummyBunnyEntity extends Animal {
    private static final EntityDataAccessor<Integer> RED =
            SynchedEntityData.defineId(GummyBunnyEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GREEN =
            SynchedEntityData.defineId(GummyBunnyEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BLUE =
            SynchedEntityData.defineId(GummyBunnyEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SWAMP_GUMMY_VARIANT =
            SynchedEntityData.defineId(GummyBunnyEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int[][] GUMMY_SWAMP_COLORS =
            new int[][] {
                {224, 52, 72}, {244, 151, 42}, {247, 228, 68}, {230, 248, 221}, {107, 221, 93}
            };
    private float lastJumpYaw;
    private int jumpDelay;
    private boolean jumpLocked;
    private boolean legacyJumping;

    public GummyBunnyEntity(EntityType<? extends GummyBunnyEntity> type, Level level) {
        super(type, level);
    }

    public static Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2F);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 2.0));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(
                3, new TemptGoal(this, 1.25, Ingredient.of(CCItems.LICORICE.get()), false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.25));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(RED, 255);
        this.entityData.define(GREEN, 255);
        this.entityData.define(BLUE, 255);
        this.entityData.define(SWAMP_GUMMY_VARIANT, false);
    }

    public int getRed() {
        return this.entityData.get(RED);
    }

    public int getGreen() {
        return this.entityData.get(GREEN);
    }

    public int getBlue() {
        return this.entityData.get(BLUE);
    }

    public void setColor(int red, int green, int blue) {
        this.entityData.set(RED, red);
        this.entityData.set(GREEN, green);
        this.entityData.set(BLUE, blue);
    }

    public boolean isSwampGummyVariant() {
        return this.entityData.get(SWAMP_GUMMY_VARIANT);
    }

    public void randomizeColor() {
        this.setColor(
                this.random.nextInt(230) + 20,
                this.random.nextInt(230) + 20,
                this.random.nextInt(230) + 20);
    }

    public void randomizeSwampColor() {
        int[] color = GUMMY_SWAMP_COLORS[this.random.nextInt(GUMMY_SWAMP_COLORS.length)];
        this.setColor(color[0], color[1], color[2]);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(CCItems.LICORICE.get());
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 6;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return null;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return null;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.SLIME_JUMP_SMALL, 0.15F, 1.0F);
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide && !this.isInWaterOrBubble()) {
            boolean grounded = this.onGround();
            AttributeInstance movementSpeed = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (this.jumpDelay > 0 && grounded) {
                this.jumpDelay--;
                if (this.getSpeed() != 0.0F) {
                    this.setSpeed(0.0F);
                }

                this.stopHorizontalMovement();
            }

            if (this.jumpDelay <= 0) {
                setMovementSpeedIfChanged(movementSpeed, 0.2F);
            }

            if (grounded) {
                this.jumpLocked = false;
            }

            if (this.hasHorizontalMovement() && !this.jumpLocked && this.jumpDelay <= 0) {
                this.legacyJumping = true;
                this.setJumping(true);
                this.jumpDelay = 10;
            }

            if (this.legacyJumping) {
                this.setDeltaMovement(
                        this.getDeltaMovement().x,
                        this.isInLove() ? 0.45 : 0.55,
                        this.getDeltaMovement().z);
                this.setJumping(false);
                this.legacyJumping = false;
                this.jumpLocked = true;
                this.playSound(SoundEvents.SLIME_JUMP_SMALL, 0.15F, 1.0F);
            }

            if (this.jumpLocked && !grounded) {
                this.setYRot(this.lastJumpYaw);
                if (!this.isInLove()) {
                    setMovementSpeedIfChanged(movementSpeed, 0.40000000298023225);
                }
            }

            this.lastJumpYaw = this.getYRot();
        }

        super.aiStep();
    }

    private static void setMovementSpeedIfChanged(@Nullable AttributeInstance speed, double value) {
        if (speed != null && speed.getBaseValue() != value) {
            speed.setBaseValue(value);
        }
    }

    private void stopHorizontalMovement() {
        Vec3 movement = this.getDeltaMovement();
        if (movement.x != 0.0 || movement.z != 0.0) {
            this.setDeltaMovement(0.0, movement.y, 0.0);
        }
    }

    @Nullable
    public GummyBunnyEntity getBreedOffspring(ServerLevel level, AgeableMob partner) {
        GummyBunnyEntity bunny = CCEntityTypes.GUMMY_BUNNY.get().create(level);
        if (bunny != null) {
            bunny.randomizeColor();
            bunny.entityData.set(SWAMP_GUMMY_VARIANT, false);
        }

        return bunny;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        int count = this.random.nextInt(3) + this.random.nextInt(looting + 1);
        if (count > 0) {
            this.spawnAtLocation(new ItemStack(CCItems.GUMMY.get(), count));
        }
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            MobSpawnType spawnType,
            @Nullable SpawnGroupData spawnGroupData,
            @Nullable CompoundTag tag) {
        SpawnGroupData data =
                super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData, tag);
        boolean swampVariant = this.isGummySwamp(level);
        this.entityData.set(SWAMP_GUMMY_VARIANT, swampVariant);
        if (swampVariant) {
            this.randomizeSwampColor();
        } else {
            this.randomizeColor();
        }

        return data;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("red", this.getRed());
        tag.putInt("green", this.getGreen());
        tag.putInt("blue", this.getBlue());
        tag.putBoolean("SwampGummyVariant", this.entityData.get(SWAMP_GUMMY_VARIANT));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setColor(tag.getInt("red"), tag.getInt("green"), tag.getInt("blue"));
        this.entityData.set(SWAMP_GUMMY_VARIANT, tag.getBoolean("SwampGummyVariant"));
    }

    private boolean hasHorizontalMovement() {
        return Math.abs(this.getDeltaMovement().x) > 0.003
                || Math.abs(this.getDeltaMovement().z) > 0.003;
    }

    private boolean isGummySwamp(LevelAccessor level) {
        return level.getBiome(this.blockPosition())
                .unwrapKey()
                .map(key -> key.location())
                .filter(id -> Confect.MODID.equals(id.getNamespace()))
                .map(ResourceLocation::getPath)
                .filter("gummy_swamp"::equals)
                .isPresent();
    }
}
