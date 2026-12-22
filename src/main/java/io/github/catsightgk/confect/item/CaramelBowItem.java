package io.github.catsightgk.confect.item;

import io.github.catsightgk.confect.entity.projectile.HoneyArrowEntity;
import io.github.catsightgk.confect.registry.CCItems;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class CaramelBowItem extends BowItem {
    private static final Predicate<ItemStack> HONEY_ARROWS =
            stack -> stack.is(CCItems.HONEY_ARROW.get());

    public CaramelBowItem(Properties properties) {
        super(properties);
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return HONEY_ARROWS;
    }

    @Override
    public Predicate<ItemStack> getSupportedHeldProjectiles() {
        return HONEY_ARROWS;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        int usedTicks = this.getUseDuration(stack) - timeLeft;
        int fasterTimeLeft = this.getUseDuration(stack) - usedTicks * 2;
        super.releaseUsing(stack, level, entity, Math.max(0, fasterTimeLeft));
    }

    @Override
    public AbstractArrow customArrow(AbstractArrow arrow) {
        if (arrow instanceof HoneyArrowEntity) {
            return arrow;
        } else {
            return arrow.getOwner() instanceof LivingEntity living
                    ? new HoneyArrowEntity(arrow.level(), living)
                    : new HoneyArrowEntity(arrow.level(), arrow.getX(), arrow.getY(), arrow.getZ());
        }
    }
}
