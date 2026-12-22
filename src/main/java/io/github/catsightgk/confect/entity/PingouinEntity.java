package io.github.catsightgk.confect.entity;

import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public class PingouinEntity extends Animal {
    private static final int COLOR_VARIANTS = 5;
    private static final EntityDataAccessor<Integer> COLOR =
            SynchedEntityData.defineId(PingouinEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SUPER =
            SynchedEntityData.defineId(PingouinEntity.class, EntityDataSerializers.BOOLEAN);

    public PingouinEntity(EntityType<? extends PingouinEntity> type, Level level) {
        super(type, level);
    }

    public static Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.5);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new BreedGoal(this, 0.5));
        this.goalSelector.addGoal(
                2, new TemptGoal(this, 0.5, Ingredient.of(CCItems.CRANBERRY_FISH.get()), false));
        this.goalSelector.addGoal(
                3,
                new TemptGoal(this, 0.5, Ingredient.of(CCItems.MARSHMALLOW_FLOWER.get()), false));
        this.goalSelector.addGoal(5, new FollowParentGoal(this, 0.28));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.5));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(COLOR, 0);
        this.entityData.define(SUPER, false);
    }

    public int getColor() {
        return Math.floorMod(this.entityData.get(COLOR), 5);
    }

    public void setColor(int color) {
        this.entityData.set(COLOR, Math.floorMod(color, 5));
    }

    public boolean isSuperPingouin() {
        return this.entityData.get(SUPER);
    }

    public void setSuper(boolean value) {
        this.entityData.set(SUPER, value);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.onGround() && this.getDeltaMovement().y < 0.0) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.6, 1.0));
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(CCItems.CRANBERRY_FISH.get());
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 4;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(CCItems.MARSHMALLOW_FLOWER.get())) {
            if (this.level().isClientSide) {
                return InteractionResult.SUCCESS;
            } else {
                this.spawnAtLocation(
                        new ItemStack(this.getIceCreamDrop(), this.random.nextInt(6) + 5));
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }

                return InteractionResult.SUCCESS;
            }
        } else {
            return super.mobInteract(player, hand);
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
        this.setColor(this.random.nextInt(5));
        if (this.random.nextInt(30) == 0) {
            this.setSuper(true);
        }

        return data;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Super", this.isSuperPingouin());
        tag.putInt("Color", this.getColor());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setSuper(tag.getBoolean("Super"));
        this.setColor(tag.getInt("Color"));
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        PingouinEntity child = CCEntityTypes.PINGOUIN.get().create(level);
        if (child != null) {
            child.setColor(
                    !this.random.nextBoolean() && partner instanceof PingouinEntity pingouin
                            ? pingouin.getColor()
                            : this.getColor());
        }

        return child;
    }

    @Override
    public int getExperienceReward() {
        return 1 + this.random.nextInt(3);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return null;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return null;
    }

    private Block getIceCreamDrop() {
        return switch (this.getColor()) {
            case 0 -> (Block) CCBlocks.STRAWBERRY_ICE_CREAM.get();
            case 1 -> (Block) CCBlocks.MINT_ICE_CREAM.get();
            case 2 -> (Block) CCBlocks.BLUEBERRY_ICE_CREAM.get();
            case 3 -> (Block) CCBlocks.CHOCOLATE_ICE_CREAM.get();
            case 4 -> (Block) CCBlocks.BANANA_ICE_CREAM.get();
            default -> (Block) CCBlocks.ICE_CREAM.get();
        };
    }
}
