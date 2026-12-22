package io.github.catsightgk.confect.inventory;

import io.github.catsightgk.confect.item.EmblemItem;
import io.github.catsightgk.confect.util.EmblemHelper;
import java.util.function.Predicate;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class EmblemBasketContainer implements Container {
    public static final String TAG_NAME = "ConfectEmblemBasket";
    private final Player player;
    private final Predicate<ItemStack> emblemPredicate;
    private final NonNullList<ItemStack> items;

    public EmblemBasketContainer(Player player, Predicate<ItemStack> emblemPredicate) {
        this.player = player;
        this.emblemPredicate = emblemPredicate;
        this.items = NonNullList.withSize(EmblemItem.getRegisteredCount(), ItemStack.EMPTY);
        this.load();
    }

    public int getVisibleSlots() {
        return Math.min(this.items.size(), this.getOccupiedSlots() + 1);
    }

    public boolean isSlotVisible(int slot) {
        return slot >= 0 && slot < this.getVisibleSlots();
    }

    public boolean hasEmblem(Item item) {
        for (ItemStack stack : this.items) {
            if (stack.is(item)) {
                return true;
            }
        }

        return false;
    }

    public boolean canPlaceEmblem(int slot, ItemStack stack) {
        if (this.isSlotVisible(slot) && !stack.isEmpty() && this.emblemPredicate.test(stack)) {
            Item item = stack.getItem();

            for (int i = 0; i < this.items.size(); i++) {
                if (i != slot && this.items.get(i).is(item)) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private int getOccupiedSlots() {
        int occupied = 0;

        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                occupied++;
            }
        }

        return occupied;
    }

    private void load() {
        for (int i = 0; i < this.items.size(); i++) {
            this.items.set(i, ItemStack.EMPTY);
        }

        if (this.player.getPersistentData().contains("ConfectEmblemBasket", 9)) {
            ListTag list = this.player.getPersistentData().getList("ConfectEmblemBasket", 10);
            int nextSlot = 0;

            for (int i = 0; i < list.size(); i++) {
                CompoundTag entry = list.getCompound(i);
                ItemStack stack = ItemStack.of(entry);
                if (!stack.isEmpty()
                        && this.emblemPredicate.test(stack)
                        && !this.hasEmblem(stack.getItem())
                        && nextSlot < this.items.size()) {
                    stack.setCount(1);
                    this.items.set(nextSlot++, stack);
                }
            }
        }
    }

    private void save() {
        ListTag list = new ListTag();

        for (int i = 0; i < this.items.size(); i++) {
            ItemStack stack = this.items.get(i);
            if (!stack.isEmpty()) {
                CompoundTag entry = new CompoundTag();
                entry.putByte("Slot", (byte) i);
                stack.save(entry);
                list.add(entry);
            }
        }

        this.player.getPersistentData().put("ConfectEmblemBasket", list);
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(this.items, slot, amount);
        if (!result.isEmpty()) {
            this.compact();
            this.setChanged();
        }

        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack result = ContainerHelper.takeItem(this.items, slot);
        this.compact();
        this.setChanged();
        return result;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (!stack.isEmpty()) {
            stack = stack.copy();
            stack.setCount(1);
        }

        this.items.set(slot, stack);
        this.setChanged();
    }

    @Override
    public void setChanged() {
        this.save();
        EmblemHelper.invalidate(this.player);
    }

    @Override
    public boolean stillValid(Player player) {
        return this.player == player;
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < this.items.size(); i++) {
            this.items.set(i, ItemStack.EMPTY);
        }

        this.setChanged();
    }

    private void compact() {
        int writeIndex = 0;

        for (int readIndex = 0; readIndex < this.items.size(); readIndex++) {
            ItemStack stack = this.items.get(readIndex);
            if (!stack.isEmpty()) {
                if (writeIndex != readIndex) {
                    this.items.set(writeIndex, stack);
                    this.items.set(readIndex, ItemStack.EMPTY);
                }

                writeIndex++;
            }
        }
    }
}
