package io.github.catsightgk.confect.entity;

import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class EasterChickenEntity extends Animal {
    private static final List<Supplier<Item>> CHOCOLATE_EGGS =
            List.of(
                    CCItems.MILK_CHOCOLATE_EGG,
                    CCItems.WHITE_CHOCOLATE_EGG,
                    CCItems.DARK_CHOCOLATE_EGG);
    public float wingRotation;
    public float destPos;
    public float oFlapSpeed;
    public float oFlap;
    public boolean explodeWhenDone;
    private float wingRotDelta = 1.0F;
    public int timeUntilNextEgg = this.random.nextInt(6000) + 6000;
    private int nextEggType = -1;
    private int eggComboAmount;

    public EasterChickenEntity(EntityType<? extends EasterChickenEntity> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.3));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(
                3,
                new TemptGoal(
                        this,
                        1.0,
                        Ingredient.of(
                                new ItemLike[] {
                                    (ItemLike) CCItems.WAFER_STICK.get(),
                                    (ItemLike) CCItems.MILK_CHOCOLATE_BAR.get(),
                                    (ItemLike) CCItems.WHITE_CHOCOLATE_BAR.get(),
                                    (ItemLike) CCItems.DARK_CHOCOLATE_BAR.get()
                                }),
                        false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!this.isBaby() && this.nextEggType == -1 && !this.explodeWhenDone) {
            if (stack.is(Items.FIRE_CHARGE)) {
                this.firePanic();
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }

                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }

            int eggType = this.chocolateType(stack);
            if (eggType >= 0) {
                if (!this.level().isClientSide) {
                    this.timeUntilNextEgg = 30 + this.random.nextInt(30);
                    this.nextEggType = eggType;
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                }

                for (int i = 0; i < 6; i++) {
                    this.level()
                            .addParticle(
                                    ParticleTypes.HAPPY_VILLAGER,
                                    this.getX()
                                            + (this.random.nextDouble() - 0.5) * this.getBbWidth(),
                                    this.getY()
                                            + 0.5
                                            + this.random.nextDouble() * this.getBbHeight(),
                                    this.getZ()
                                            + (this.random.nextDouble() - 0.5) * this.getBbWidth(),
                                    0.0,
                                    0.0,
                                    0.0);
                }

                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
        }

        return super.mobInteract(player, hand);
    }

    protected void spawnSprintParticle() {
        this.level()
                .addParticle(
                        ParticleTypes.SMOKE,
                        this.getX(),
                        this.getY() + 0.5,
                        this.getZ(),
                        0.0,
                        0.0,
                        0.0);
    }

    public void aiStep() {
        super.aiStep();
        this.oFlap = this.wingRotation;
        this.oFlapSpeed = this.destPos;
        this.destPos =
                Mth.clamp(this.destPos + (this.onGround() ? -1.0F : 4.0F) * 0.3F, 0.0F, 1.0F);
        if (!this.onGround() && this.wingRotDelta < 1.0F) {
            this.wingRotDelta = 1.0F;
        }

        this.wingRotDelta *= 0.9F;
        Vec3 movement = this.getDeltaMovement();
        if (!this.onGround() && movement.y < 0.0) {
            this.setDeltaMovement(movement.multiply(1.0, 0.6, 1.0));
        }

        this.wingRotation = this.wingRotation + this.wingRotDelta * 2.0F;
        if (!this.level().isClientSide && !this.isBaby() && --this.timeUntilNextEgg <= 0) {
            boolean forced = this.nextEggType != -1;
            int eggType = forced ? this.nextEggType : this.random.nextInt(CHOCOLATE_EGGS.size());
            this.nextEggType = -1;
            this.playSound(
                    SoundEvents.CHICKEN_EGG,
                    1.0F,
                    (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            this.spawnAtLocation(new ItemStack((ItemLike) CHOCOLATE_EGGS.get(eggType).get()));
            if (this.eggComboAmount <= 0 && !forced && this.random.nextInt(100) == 0) {
                this.eggComboAmount = 30 + this.random.nextInt(30);
                this.hurt(this.level().damageSources().generic(), 0.0F);
            }

            if (this.eggComboAmount-- > 0) {
                this.timeUntilNextEgg = 1;
            } else {
                this.timeUntilNextEgg = this.random.nextInt(6000) + 10000;
            }

            if (this.eggComboAmount == 0 && this.explodeWhenDone) {
                this.explodeIntoDrops();
            }
        }
    }

    public boolean causeFallDamage(float distance, float damageMultiplier, DamageSource source) {
        return false;
    }

    public boolean isFood(ItemStack stack) {
        return stack.is((Item) CCItems.WAFER_STICK.get());
    }

    @Nullable
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return (AgeableMob) ((EntityType) CCEntityTypes.EASTER_CHICKEN.get()).create(level);
    }

    protected SoundEvent getAmbientSound() {
        return SoundEvents.CHICKEN_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.CHICKEN_HURT;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.CHICKEN_DEATH;
    }

    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.CHICKEN_STEP, 0.15F, 1.0F);
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("EggLayTime", this.timeUntilNextEgg);
        tag.putInt("NextEggType", this.nextEggType);
        tag.putInt("EggComboAmount", this.eggComboAmount);
        tag.putBoolean("ExplodeWhenDone", this.explodeWhenDone);
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.timeUntilNextEgg = tag.getInt("EggLayTime");
        this.nextEggType = tag.contains("NextEggType") ? tag.getInt("NextEggType") : -1;
        this.eggComboAmount = tag.getInt("EggComboAmount");
        this.explodeWhenDone = tag.getBoolean("ExplodeWhenDone");
    }

    public static Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    public static boolean canSpawn(
            EntityType<? extends EasterChickenEntity> type,
            ServerLevelAccessor level,
            MobSpawnType reason,
            BlockPos pos,
            RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        return level.getRawBrightness(pos, 0) > 8
                && (below.is((Block) CCBlocks.CANDY_GRASS_BLOCK.get())
                        || below.is((Block) CCBlocks.DARK_CANDY_GRASS_BLOCK.get())
                        || below.is((Block) CCBlocks.CHOCOLATE_COVERED_WHITE_BROWNIE.get()));
    }

    private void firePanic() {
        if (!this.level().isClientSide) {
            this.timeUntilNextEgg = 20 + this.random.nextInt(50);
            this.explodeWhenDone = true;
            this.setSprinting(true);
            this.eggComboAmount = 25 + this.random.nextInt(20);
            this.playSound(SoundEvents.TNT_PRIMED, 1.0F, 1.0F);
        }
    }

    private void explodeIntoDrops() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            this.discard();
        } else {
            serverLevel.sendParticles(
                    ParticleTypes.EXPLOSION,
                    this.getX(),
                    this.getY() + 0.5,
                    this.getZ(),
                    1,
                    0.0,
                    0.0,
                    0.0,
                    0.0);
            this.playSound(SoundEvents.GENERIC_EXPLODE, 1.0F, 1.0F);

            for (int featherIndex = 0; featherIndex < 3 + this.random.nextInt(6); featherIndex++) {
                this.spawnAtLocation(Items.FEATHER);
            }

            for (int i = 0; i < 3 + this.random.nextInt(4); i++) {
                this.spawnAtLocation(
                        (ItemLike)
                                CHOCOLATE_EGGS
                                        .get(this.random.nextInt(CHOCOLATE_EGGS.size()))
                                        .get());
            }

            this.discard();
        }
    }

    private int chocolateType(ItemStack stack) {
        if (stack.is((Item) CCItems.MILK_CHOCOLATE_BAR.get())) {
            return 0;
        } else if (stack.is((Item) CCItems.WHITE_CHOCOLATE_BAR.get())) {
            return 1;
        } else {
            return stack.is((Item) CCItems.DARK_CHOCOLATE_BAR.get()) ? 2 : -1;
        }
    }
}
