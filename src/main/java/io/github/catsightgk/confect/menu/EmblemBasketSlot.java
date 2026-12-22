package io.github.catsightgk.confect.menu;

import io.github.catsightgk.confect.inventory.EmblemBasketContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class EmblemBasketSlot extends Slot {
    private final EmblemBasketContainer basket;

    public EmblemBasketSlot(EmblemBasketContainer basket, int index, int x, int y) {
        super(basket, index, x, y);
        this.basket = basket;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return this.basket.canPlaceEmblem(this.getSlotIndex(), stack);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean isActive() {
        return this.basket.isSlotVisible(this.getSlotIndex());
    }
}
