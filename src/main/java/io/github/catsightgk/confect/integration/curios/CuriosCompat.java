package io.github.catsightgk.confect.integration.curios;

import io.github.catsightgk.confect.item.EmblemItem;
import io.github.catsightgk.confect.menu.EmblemBasketMenu;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;

public final class CuriosCompat {
    private static final String CURIOS_MODID = "curios";
    private static final String EMBLEM_SLOT = "confect_emblem";
    private static final UUID SLOT_MODIFIER_UUID =
            UUID.fromString("ef1d6260-10ad-42d1-a81c-85a7ea629061");
    private static final Map<UUID, Integer> syncedEmblemSlots = new HashMap<>();
    private static Method getCuriosInventory;
    private static Method findFirstCurio;
    private static Method getStacksHandler;
    private static Method addTransientSlotModifier;
    private static Method removeSlotModifier;
    private static Method getStacks;
    private static boolean lookedUp;

    private CuriosCompat() {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded("curios");
    }

    public static boolean isEquipped(LivingEntity entity, Item item) {
        if (isLoaded() && entity != null && item != null) {
            try {
                ensureLookedUp();
                if (getCuriosInventory != null && findFirstCurio != null) {
                    if (getCuriosInventory.invoke(null, entity)
                            instanceof LazyOptional<?> optional) {
                        Optional<?> handler = optional.resolve();
                        return handler.isEmpty()
                                ? false
                                : findFirstCurio.invoke(handler.get(), item)
                                                instanceof Optional<?> curio
                                        && curio.isPresent();
                    } else {
                        return false;
                    }
                } else {
                    return false;
                }
            } catch (LinkageError | ReflectiveOperationException unavailableCurios) {
                return false;
            }
        } else {
            return false;
        }
    }

    public static void syncEmblemSlots(Player player) {
        if (isLoaded() && player != null) {
            try {
                ensureLookedUp();
                if (getCuriosInventory == null
                        || getStacksHandler == null
                        || addTransientSlotModifier == null
                        || removeSlotModifier == null
                        || getStacks == null) {
                    return;
                }

                if (!(getCuriosInventory.invoke(null, player)
                        instanceof LazyOptional<?> optional)) {
                    return;
                }

                Optional<?> handler = optional.resolve();
                if (handler.isEmpty()) {
                    return;
                }

                Object inventory = handler.get();
                int currentSlots = normalizeCuriosEmblems(player, inventory);
                int maxSlots = EmblemItem.getRegisteredCount();
                int targetSlots = Math.min(maxSlots, currentSlots + 1);
                int modifierAmount = Math.max(0, targetSlots - 1);
                int previousAmount = syncedEmblemSlots.getOrDefault(player.getUUID(), -1);
                if (modifierAmount == previousAmount) {
                    return;
                }

                removeSlotModifier.invoke(inventory, "confect_emblem", SLOT_MODIFIER_UUID);
                if (modifierAmount > 0) {
                    addTransientSlotModifier.invoke(
                            inventory,
                            "confect_emblem",
                            SLOT_MODIFIER_UUID,
                            "Confect emblem basket slots",
                            (double) modifierAmount,
                            Operation.ADDITION);
                }

                syncedEmblemSlots.put(player.getUUID(), modifierAmount);
            } catch (LinkageError | ReflectiveOperationException unavailableCurios) {
            }
        }
    }

    public static void clearPlayerCache(Player player) {
        if (player != null) {
            syncedEmblemSlots.remove(player.getUUID());
        }
    }

    private static int normalizeCuriosEmblems(Player player, Object inventory)
            throws ReflectiveOperationException {
        if (!(getStacksHandler.invoke(inventory, "confect_emblem") instanceof Optional<?> optional
                && !optional.isEmpty())) {
            return 0;
        } else if (!(getStacks.invoke(optional.get()) instanceof IItemHandler itemHandler)) {
            return 0;
        } else {
            HashSet<Item> seen = new HashSet<>();
            ArrayList<ItemStack> unique = new ArrayList<>();
            ArrayList<ItemStack> duplicates = new ArrayList<>();
            ArrayList<Integer> duplicateSlots = new ArrayList<>();
            boolean needsCompaction = false;

            for (int modifiable = 0; modifiable < itemHandler.getSlots(); modifiable++) {
                ItemStack stack = itemHandler.getStackInSlot(modifiable);
                if (!stack.isEmpty() && EmblemBasketMenu.isEmblem(stack)) {
                    if (seen.add(stack.getItem())) {
                        if (modifiable != unique.size()) {
                            needsCompaction = true;
                        }

                        ItemStack copy = stack.copy();
                        copy.setCount(1);
                        unique.add(copy);
                    } else {
                        ItemStack copy = stack.copy();
                        copy.setCount(1);
                        duplicates.add(copy);
                        duplicateSlots.add(modifiable);
                        needsCompaction = true;
                    }
                }
            }

            if (needsCompaction && itemHandler instanceof IItemHandlerModifiable modifiablex) {
                for (int slot = 0; slot < itemHandler.getSlots(); slot++) {
                    modifiablex.setStackInSlot(slot, ItemStack.EMPTY);
                }

                for (int slot = 0; slot < unique.size(); slot++) {
                    modifiablex.setStackInSlot(slot, (ItemStack) unique.get(slot));
                }
            } else if (!duplicateSlots.isEmpty()) {
                duplicates.clear();

                for (int index = duplicateSlots.size() - 1; index >= 0; index--) {
                    int slot = (Integer) duplicateSlots.get(index);
                    ItemStack extracted =
                            itemHandler.extractItem(
                                    slot, itemHandler.getStackInSlot(slot).getCount(), false);
                    if (!extracted.isEmpty()) {
                        extracted.setCount(1);
                        duplicates.add(extracted);
                    }
                }
            }

            for (ItemStack duplicate : duplicates) {
                player.getInventory().placeItemBackInInventory(duplicate);
            }

            return unique.size();
        }
    }

    private static void ensureLookedUp() throws ReflectiveOperationException {
        if (!lookedUp) {
            lookedUp = true;
            Class<?> api = Class.forName("top.theillusivec4.curios.api.CuriosApi");
            Class<?> handler =
                    Class.forName(
                            "top.theillusivec4.curios.api.type.capability.ICuriosItemHandler");
            Class<?> stacksHandler =
                    Class.forName(
                            "top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler");
            getCuriosInventory = api.getMethod("getCuriosInventory", LivingEntity.class);
            findFirstCurio = handler.getMethod("findFirstCurio", Item.class);
            getStacksHandler = handler.getMethod("getStacksHandler", String.class);
            addTransientSlotModifier =
                    handler.getMethod(
                            "addTransientSlotModifier",
                            String.class,
                            UUID.class,
                            String.class,
                            double.class,
                            Operation.class);
            removeSlotModifier = handler.getMethod("removeSlotModifier", String.class, UUID.class);
            getStacks = stacksHandler.getMethod("getStacks");
        }
    }
}
