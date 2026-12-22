package io.github.catsightgk.confect.entity;

import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCCriteriaTriggers;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public class CandyWolfEntity extends Wolf {
    private static final EntityDataAccessor<Boolean> FUR_READY =
            SynchedEntityData.defineId(CandyWolfEntity.class, EntityDataSerializers.BOOLEAN);
    private static final String FUR_TIME_TAG = "Caramel";
    private static final int NORMAL_CARAMEL_TIME = 19200;
    private static final int LEAVES_CARAMEL_TIME_MIN = 3600;
    private static final int LEAVES_CARAMEL_TIME_RANGE = 1200;
    private static final int LEAVES_CHECK_INTERVAL = 10;
    private int furTime;
    private int leavesCheckCooldown;
    private boolean cachedUnderCaramelLeaves;

    public CandyWolfEntity(EntityType<? extends CandyWolfEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(FUR_READY, true);
    }

    public int getFurTime() {
        return this.level().isClientSide ? (this.entityData.get(FUR_READY) ? 0 : 1) : this.furTime;
    }

    public void setFurTime(int time) {
        this.furTime = Math.max(time, 0);
        boolean ready = this.furTime <= 0;
        if (this.entityData.get(FUR_READY) != ready) {
            this.entityData.set(FUR_READY, ready);
        }
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return this.isTamingFood(stack);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            if (this.isTame() && this.furTime > 0) {
                if (this.leavesCheckCooldown > 0) {
                    this.leavesCheckCooldown--;
                } else {
                    this.cachedUnderCaramelLeaves = this.isUnderCaramelLeaves();
                    this.leavesCheckCooldown = 9;
                }

                this.setFurTime(this.furTime - (this.cachedUnderCaramelLeaves ? 5 : 1));
            }
        } else {
            if (this.isTame() && this.getFurTime() <= 0 && this.random.nextInt(30) == 0) {
                for (int i = 0; i < 2; i++) {
                    this.level()
                            .addParticle(
                                    ParticleTypes.ENTITY_EFFECT,
                                    this.getRandomX(0.5),
                                    this.getRandomY(),
                                    this.getRandomZ(0.5),
                                    0.8,
                                    0.3,
                                    0.0);
                }
            }
        }
    }

    private boolean isUnderCaramelLeaves() {
        BlockPos base = this.blockPosition();

        for (int y = 1; y <= 4; y++) {
            Block block = this.level().getBlockState(base.above(y)).getBlock();
            if (block == CCBlocks.CANDY_LEAVES_DARK.get()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.isTame()) {
            if (stack.getItem() instanceof DyeItem dyeItem
                    && dyeItem.getDyeColor() != this.getCollarColor()) {
                this.setCollarColor(dyeItem.getDyeColor());
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }

                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }

            if (stack.is(Items.BUCKET) && this.getFurTime() <= 0) {
                if (!this.level().isClientSide) {
                    ItemStack filled = new ItemStack(CCItems.CARAMEL_BUCKET.get());
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                        if (stack.isEmpty()) {
                            player.setItemInHand(hand, filled);
                        } else if (!player.getInventory().add(filled)) {
                            player.drop(filled, false);
                        }
                    } else if (!player.getInventory().add(filled)) {
                        player.drop(filled, false);
                    }

                    this.resetCaramelTimer();
                }

                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
        } else if (this.isTamingFood(stack) && !this.isAngry()) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }

            if (!this.level().isClientSide) {
                if (this.random.nextInt(3) == 0) {
                    this.tame(player);
                    this.setOrderedToSit(true);
                    this.navigation.stop();
                    this.setTarget(null);
                    this.setHealth(this.getMaxHealth());
                    this.resetCaramelTimer();
                    if (player instanceof ServerPlayer serverPlayer) {
                        CCCriteriaTriggers.TAME_CANDY_WOLF.trigger(serverPlayer);
                    }

                    this.level().broadcastEntityEvent(this, (byte) 7);
                } else {
                    this.level().broadcastEntityEvent(this, (byte) 6);
                }
            }

            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        return super.mobInteract(player, hand);
    }

    @Nullable
    @Override
    public Wolf getBreedOffspring(ServerLevel level, AgeableMob partner) {
        CandyWolfEntity child = CCEntityTypes.CANDY_WOLF.get().create(level);
        if (child != null
                && partner instanceof TamableAnimal tamable
                && this.isTame()
                && tamable.isTame()) {
            child.setOwnerUUID(this.getOwnerUUID());
            child.setTame(true);
            child.resetCaramelTimer();
        }

        return child;
    }

    @Override
    public void setTame(boolean tame) {
        super.setTame(tame);
        if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(tame ? 15.0 : 10.0);
        }

        if (tame && this.getHealth() > 15.0F) {
            this.setHealth(15.0F);
        }
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        return this.isTame() && target instanceof Sheep
                ? false
                : super.wantsToAttack(target, owner);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!CandyTargeting.canAttackEntity(target)) {
            this.setTarget(null);
            return false;
        } else {
            double damage = this.level().getDifficulty() == Difficulty.HARD ? 3.0 : 2.0;
            if (this.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
                this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(damage);
            }

            return super.doHurtTarget(target);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setFurTime(tag.getInt("Caramel"));
        this.setTame(this.isTame());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Caramel", this.getFurTime());
    }

    private boolean isTamingFood(ItemStack stack) {
        return stack.is(CCItems.CANDY_CANE.get())
                || stack.is(CCItems.MILK_BROWNIE.get())
                || stack.is(CCItems.WHITE_BROWNIE.get())
                || stack.is(CCItems.DARK_BROWNIE.get());
    }

    private void resetCaramelTimer() {
        this.cachedUnderCaramelLeaves = this.isUnderCaramelLeaves();
        this.leavesCheckCooldown = 9;
        if (this.cachedUnderCaramelLeaves) {
            this.setFurTime(3600 + this.random.nextInt(1201));
        } else {
            this.setFurTime(19200);
        }
    }
}
