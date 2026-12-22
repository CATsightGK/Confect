package io.github.catsightgk.confect.item;

import io.github.catsightgk.confect.entity.projectile.GummyBallEntity;
import io.github.catsightgk.confect.registry.CCItems;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class JellyWandItem extends Item {
    private static final String USES_TAG = "ConfectJellyWandUses";
    private static final String TAP_CHARGE_TAG = "ConfectJellyWandTapCharge";
    private static final int MAX_USES = 99;
    private static final int RECHARGE_USES = 11;
    private static final int TAP_CHARGES = 5;
    private static final int SNIPE_MODE_TICKS = 15;
    private static final int RED_JELLY_CHARGE_TICKS = 30;

    public JellyWandItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if ((player.isShiftKeyDown() || getUses(stack) <= 0) && tryRecharge(player, stack)) {
            level.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundSource.PLAYERS,
                    0.7F,
                    1.4F);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        } else if (getUses(stack) <= 0) {
            return InteractionResultHolder.fail(stack);
        } else {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        int usedTicks = this.getUseDuration(stack) - timeLeft;
        if (getUses(stack) > 0) {
            if (usedTicks < 15) {
                if (entity instanceof Player player) {
                    this.addTapCharge(stack, level, player);
                }
            } else {
                this.fireRedJellyShot(stack, level, entity, usedTicks);
            }
        }
    }

    private void addTapCharge(ItemStack stack, Level level, Player player) {
        int charge = Math.min(5, getTapCharge(stack) + 1);
        setTapCharge(stack, charge);
        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.NOTE_BLOCK_HAT.value(),
                SoundSource.PLAYERS,
                0.45F,
                0.9F + charge * 0.12F);
        if (charge >= 5) {
            setTapCharge(stack, 0);
            this.fireScatterShot(stack, level, player);
        }
    }

    private void fireScatterShot(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide) {
            int count = 3 + level.getRandom().nextInt(4);

            for (int i = 0; i < count; i++) {
                GummyBallEntity ball = new GummyBallEntity(level, entity, 1);
                ball.setVisualVariant(randomScatterVisual(level));
                ball.setBonusDamage(4.0F);
                float yawOffset = (level.getRandom().nextFloat() - 0.5F) * 9.0F;
                float pitchOffset = (level.getRandom().nextFloat() - 0.5F) * 7.0F;
                double yaw = Math.toRadians(entity.getYRot() + yawOffset);
                double forwardX = -Math.sin(yaw);
                double forwardZ = Math.cos(yaw);
                double sideX = Math.cos(Math.toRadians(entity.getYRot()));
                double sideZ = Math.sin(Math.toRadians(entity.getYRot()));
                double side = (level.getRandom().nextDouble() - 0.5) * 0.12;
                double vertical = (level.getRandom().nextDouble() - 0.5) * 0.08;
                ball.setPos(
                        entity.getX() + forwardX * 0.72 + sideX * side,
                        entity.getEyeY() - 0.18 + vertical,
                        entity.getZ() + forwardZ * 0.72 + sideZ * side);
                ball.shootFromRotation(
                        entity,
                        entity.getXRot() + pitchOffset,
                        entity.getYRot() + yawOffset,
                        0.0F,
                        1.9F,
                        2.15F);
                level.addFreshEntity(ball);
            }
        }

        level.playSound(
                null,
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                SoundEvents.ARROW_SHOOT,
                SoundSource.PLAYERS,
                0.8F,
                0.85F + level.getRandom().nextFloat() * 0.25F);
        consumeUse(stack, entity);
        if (entity instanceof Player player) {
            player.awardStat(Stats.ITEM_USED.get(this));
        }
    }

    private void fireRedJellyShot(
            ItemStack stack, Level level, LivingEntity entity, int usedTicks) {
        setTapCharge(stack, 0);
        if (!level.isClientSide) {
            float charge = Mth.clamp((usedTicks - 15) / 15.0F, 0.0F, 1.0F);
            GummyBallEntity ball = new GummyBallEntity(level, entity, 4);
            ball.setVisualVariant(0);
            ball.setBonusDamage(10.0F + charge * 8.0F);
            ball.shootFromRotation(
                    entity, entity.getXRot(), entity.getYRot(), 0.0F, 2.1F + charge * 0.25F, 0.5F);
            level.addFreshEntity(ball);
        }

        level.playSound(
                null,
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                SoundEvents.SLIME_SQUISH,
                SoundSource.PLAYERS,
                0.9F,
                0.75F + level.getRandom().nextFloat() * 0.2F);
        consumeUse(stack, entity);
        if (entity instanceof Player player) {
            player.awardStat(Stats.ITEM_USED.get(this));
        }
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getUses(stack) < 99;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getUses(stack) / 99.0F);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb(0.88F, 0.65F, 1.0F);
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return repairCandidate.is(CCItems.GUMMY_BALL.get());
    }

    @Override
    public void appendHoverText(
            ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(
                Component.translatable("tooltip.confect.jelly_wand.controls")
                        .withStyle(ChatFormatting.GRAY));
        tooltip.add(
                Component.translatable("tooltip.confect.wand_uses", getUses(stack), 99)
                        .withStyle(ChatFormatting.GRAY));
    }

    public static int getUses(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains("ConfectJellyWandUses")
                ? Mth.clamp(tag.getInt("ConfectJellyWandUses"), 0, 99)
                : 99;
    }

    public static int getTapCharge(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null ? Mth.clamp(tag.getInt("ConfectJellyWandTapCharge"), 0, 5) : 0;
    }

    public static float getTapChargeProgress(ItemStack stack) {
        return getTapCharge(stack) / 5.0F;
    }

    public static float getAimProgress(Player player) {
        ItemStack stack = player.getUseItem();
        if (player.isUsingItem() && stack.is(CCItems.JELLY_WAND.get())) {
            int usedTicks = stack.getUseDuration() - player.getUseItemRemainingTicks();
            return usedTicks > 0 ? Mth.clamp(usedTicks / 30.0F, 0.0F, 1.0F) : 0.0F;
        } else {
            return 0.0F;
        }
    }

    public static boolean isAiming(Player player) {
        return getAimProgress(player) >= 0.5F;
    }

    public static boolean isChargingTap(ItemStack stack) {
        return stack.is(CCItems.JELLY_WAND.get()) && getTapCharge(stack) > 0;
    }

    private static int randomJellyBallVisual(Level level) {
        return switch (level.getRandom().nextInt(6)) {
            case 0 -> 101;
            case 1 -> 102;
            case 2 -> 103;
            case 3 -> 104;
            case 4 -> 105;
            default -> 106;
        };
    }

    private static int randomScatterVisual(Level level) {
        return level.getRandom().nextInt(12) == 0 ? 0 : randomJellyBallVisual(level);
    }

    private static void setUses(ItemStack stack, int uses) {
        stack.getOrCreateTag().putInt("ConfectJellyWandUses", Mth.clamp(uses, 0, 99));
    }

    private static void setTapCharge(ItemStack stack, int charge) {
        CompoundTag tag = stack.getOrCreateTag();
        if (charge <= 0) {
            tag.remove("ConfectJellyWandTapCharge");
        } else {
            tag.putInt("ConfectJellyWandTapCharge", Mth.clamp(charge, 0, 5));
        }
    }

    private static void consumeUse(ItemStack stack, LivingEntity entity) {
        if (!(entity instanceof Player player
                && (player.getAbilities().instabuild || player.isSpectator()))) {
            setUses(stack, getUses(stack) - 1);
        }
    }

    private static boolean tryRecharge(Player player, ItemStack wand) {
        if (getUses(wand) >= 99) {
            return false;
        } else {
            if (!player.getAbilities().instabuild) {
                ItemStack gummy = findGummyBall(player);
                if (gummy.isEmpty()) {
                    return false;
                }

                gummy.shrink(1);
            }

            setUses(wand, getUses(wand) + 11);
            return true;
        }
    }

    private static ItemStack findGummyBall(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(CCItems.GUMMY_BALL.get())) {
                return stack;
            }
        }

        ItemStack offhand = player.getOffhandItem();
        return offhand.is(CCItems.GUMMY_BALL.get()) ? offhand : ItemStack.EMPTY;
    }
}
