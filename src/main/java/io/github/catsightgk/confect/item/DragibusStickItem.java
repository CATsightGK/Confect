package io.github.catsightgk.confect.item;

import io.github.catsightgk.confect.entity.CandyPigEntity;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class DragibusStickItem extends Item {
    private static final int BOOST_DAMAGE = 7;

    public DragibusStickItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getVehicle() instanceof CandyPigEntity pig
                && stack.getMaxDamage() - stack.getDamageValue() >= 7
                && pig.boost()) {
            player.awardStat(Stats.ITEM_USED.get(this));
            if (!level.isClientSide) {
                stack.hurtAndBreak(
                        7, player, brokenPlayer -> brokenPlayer.broadcastBreakEvent(hand));
            }

            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        } else {
            return InteractionResultHolder.pass(stack);
        }
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return false;
    }
}
