package io.github.catsightgk.confect.menu;

import io.github.catsightgk.confect.inventory.EmblemBasketContainer;
import io.github.catsightgk.confect.item.EmblemItem;
import io.github.catsightgk.confect.registry.CCMenus;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class EmblemBasketMenu extends AbstractContainerMenu {
    public static final int IMAGE_WIDTH = 176;
    public static final int MAX_EMBLEM_COLUMNS = 8;
    public static final int EMBLEM_START_Y = 20;
    private final EmblemBasketContainer basket;
    private final int emblemSlotCount;
    private final int inventoryStartY;

    public EmblemBasketMenu(int id, Inventory inventory) {
        super(CCMenus.EMBLEM_BASKET.get(), id);
        this.basket = new EmblemBasketContainer(inventory.player, EmblemBasketMenu::isEmblem);
        this.emblemSlotCount = this.basket.getContainerSize();
        int columns = Math.min(8, this.emblemSlotCount);
        int emblemRows = (this.emblemSlotCount + 8 - 1) / 8;
        int startX = (176 - columns * 18) / 2;
        this.inventoryStartY = 20 + emblemRows * 18 + 14;

        for (int slot = 0; slot < this.emblemSlotCount; slot++) {
            int row = slot / 8;
            int column = slot % 8;
            this.addSlot(
                    new EmblemBasketSlot(this.basket, slot, startX + column * 18, 20 + row * 18));
        }

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(
                        new Slot(
                                inventory,
                                column + row * 9 + 9,
                                8 + column * 18,
                                this.inventoryStartY + row * 18));
            }
        }

        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(inventory, column, 8 + column * 18, this.inventoryStartY + 58));
        }
    }

    public static boolean isEmblem(ItemStack stack) {
        return stack.getItem() instanceof EmblemItem;
    }

    public int getVisibleEmblemSlots() {
        return this.basket.getVisibleSlots();
    }

    public int getEmblemSlotCount() {
        return this.emblemSlotCount;
    }

    public int getInventoryStartY() {
        return this.inventoryStartY;
    }

    public int getImageHeight() {
        return this.inventoryStartY + 83;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copied = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copied = stack.copy();
            if (index < this.emblemSlotCount) {
                if (!this.moveItemStackTo(stack, this.emblemSlotCount, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!isEmblem(stack)) {
                    return ItemStack.EMPTY;
                }

                if (!this.moveItemStackTo(stack, 0, this.basket.getVisibleSlots(), false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (stack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (stack.getCount() == copied.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, stack);
        }

        return copied;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.basket.stillValid(player);
    }
}
