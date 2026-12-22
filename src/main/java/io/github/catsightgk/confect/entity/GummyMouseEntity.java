package io.github.catsightgk.confect.entity;

import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class GummyMouseEntity extends Animal {
    private static final EntityDataAccessor<Byte> COLOR =
            SynchedEntityData.defineId(GummyMouseEntity.class, EntityDataSerializers.BYTE);

    public GummyMouseEntity(EntityType<? extends GummyMouseEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(COLOR, (byte) 0);
    }

    public SweetscapeGummyColor getColor() {
        return SweetscapeGummyColor.byId(this.entityData.get(COLOR));
    }

    public void setColor(SweetscapeGummyColor color) {
        this.entityData.set(COLOR, (byte) color.id());
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.2));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Ocelot.class, 8.0F, 0.85, 1.33));
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Player.class, 1.2F, 0.85, 1.33));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 8;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RABBIT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RABBIT_DEATH;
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
        this.setColor(
                colorFromGround(level.getBlockState(this.blockPosition().below()), this.random));
        return data;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        this.spawnAtLocation(
                new ItemStack(itemForColor(this.getColor()), 1 + this.random.nextInt(2 + looting)));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Color", (byte) this.getColor().id());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setColor(SweetscapeGummyColor.byId(tag.getByte("Color")));
    }

    public static Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3);
    }

    public static boolean canSpawn(
            EntityType<? extends GummyMouseEntity> type,
            ServerLevelAccessor level,
            MobSpawnType reason,
            BlockPos pos,
            RandomSource random) {
        return level.getRawBrightness(pos, 0) > 8
                && isGummySurface(level.getBlockState(pos.below()));
    }

    public static boolean isGummySurface(BlockState state) {
        return state.is(CCBlocks.RED_GUMMY_BLOCK.get())
                || state.is(CCBlocks.ORANGE_GUMMY_BLOCK.get())
                || state.is(CCBlocks.YELLOW_GUMMY_BLOCK.get())
                || state.is(CCBlocks.WHITE_GUMMY_BLOCK.get())
                || state.is(CCBlocks.GREEN_GUMMY_BLOCK.get())
                || state.is(CCBlocks.RED_HARDENED_GUMMY_BLOCK.get())
                || state.is(CCBlocks.ORANGE_HARDENED_GUMMY_BLOCK.get())
                || state.is(CCBlocks.YELLOW_HARDENED_GUMMY_BLOCK.get())
                || state.is(CCBlocks.WHITE_HARDENED_GUMMY_BLOCK.get())
                || state.is(CCBlocks.GREEN_HARDENED_GUMMY_BLOCK.get())
                || state.is(CCBlocks.RED_GUMMY_WORM_BLOCK.get())
                || state.is(CCBlocks.ORANGE_GUMMY_WORM_BLOCK.get())
                || state.is(CCBlocks.YELLOW_GUMMY_WORM_BLOCK.get())
                || state.is(CCBlocks.WHITE_GUMMY_WORM_BLOCK.get())
                || state.is(CCBlocks.GREEN_GUMMY_WORM_BLOCK.get());
    }

    static SweetscapeGummyColor colorFromGround(BlockState state, RandomSource random) {
        if (state.is(CCBlocks.ORANGE_GUMMY_BLOCK.get())
                || state.is(CCBlocks.ORANGE_HARDENED_GUMMY_BLOCK.get())
                || state.is(CCBlocks.ORANGE_GUMMY_WORM_BLOCK.get())) {
            return SweetscapeGummyColor.ORANGE;
        } else if (state.is(CCBlocks.YELLOW_GUMMY_BLOCK.get())
                || state.is(CCBlocks.YELLOW_HARDENED_GUMMY_BLOCK.get())
                || state.is(CCBlocks.YELLOW_GUMMY_WORM_BLOCK.get())) {
            return SweetscapeGummyColor.YELLOW;
        } else if (state.is(CCBlocks.WHITE_GUMMY_BLOCK.get())
                || state.is(CCBlocks.WHITE_HARDENED_GUMMY_BLOCK.get())
                || state.is(CCBlocks.WHITE_GUMMY_WORM_BLOCK.get())) {
            return SweetscapeGummyColor.WHITE;
        } else if (state.is(CCBlocks.GREEN_GUMMY_BLOCK.get())
                || state.is(CCBlocks.GREEN_HARDENED_GUMMY_BLOCK.get())
                || state.is(CCBlocks.GREEN_GUMMY_WORM_BLOCK.get())) {
            return SweetscapeGummyColor.GREEN;
        } else {
            return !state.is(CCBlocks.RED_GUMMY_BLOCK.get())
                            && !state.is(CCBlocks.RED_HARDENED_GUMMY_BLOCK.get())
                            && !state.is(CCBlocks.RED_GUMMY_WORM_BLOCK.get())
                    ? SweetscapeGummyColor.random(random)
                    : SweetscapeGummyColor.RED;
        }
    }

    static Item itemForColor(SweetscapeGummyColor color) {
        return switch (color) {
            case ORANGE -> (Item) CCItems.ORANGE_GUMMY.get();
            case YELLOW -> (Item) CCItems.YELLOW_GUMMY.get();
            case WHITE -> (Item) CCItems.WHITE_GUMMY.get();
            case GREEN -> (Item) CCItems.GREEN_GUMMY.get();
            case RED -> (Item) CCItems.RED_GUMMY.get();
        };
    }
}
