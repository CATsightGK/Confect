package io.github.catsightgk.confect.item;

import io.github.catsightgk.confect.entity.CandyCreeperEntity;
import io.github.catsightgk.confect.entity.CandyWolfEntity;
import io.github.catsightgk.confect.registry.CCCriteriaTriggers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemStack;

public class LollipopItem extends Item {
    private static final float WOLF_HEAL_AMOUNT = 8.0F;
    private static final int CREEPER_STALL_TICKS = 160;

    public LollipopItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(
            ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target instanceof CandyWolfEntity wolf && wolf.getHealth() < wolf.getMaxHealth()) {
            if (!player.level().isClientSide) {
                wolf.heal(8.0F);
                consumeOne(stack, player);
                playUseEffects(player, wolf);
                if (player instanceof ServerPlayer serverPlayer) {
                    CCCriteriaTriggers.HEAL_CANDY_WOLF.trigger(serverPlayer);
                }
            }

            return InteractionResult.sidedSuccess(player.level().isClientSide);
        } else if (target instanceof CandyCreeperEntity creeper) {
            if (!player.level().isClientSide) {
                creeper.stallWithLollipop(160);
                consumeOne(stack, player);
                playUseEffects(player, creeper);
                if (player instanceof ServerPlayer serverPlayer) {
                    CCCriteriaTriggers.STALL_CANDY_CREEPER.trigger(serverPlayer);
                }
            }

            return InteractionResult.sidedSuccess(player.level().isClientSide);
        } else {
            return super.interactLivingEntity(stack, player, target, hand);
        }
    }

    private static void consumeOne(ItemStack stack, Player player) {
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
    }

    private static void playUseEffects(Player player, LivingEntity target) {
        target.level()
                .playSound(
                        null,
                        target.blockPosition(),
                        SoundEvents.GENERIC_EAT,
                        SoundSource.NEUTRAL,
                        0.7F,
                        1.1F);
        if (target.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.HEART,
                    target.getX(),
                    target.getY() + target.getBbHeight() + 0.2,
                    target.getZ(),
                    6,
                    target.getBbWidth() * 0.35,
                    0.25,
                    target.getBbWidth() * 0.35,
                    0.02);
        }
    }
}
