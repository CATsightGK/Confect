package io.github.catsightgk.confect.menu;

import io.github.catsightgk.confect.block.entity.LicoriceFurnaceBlockEntity;
import io.github.catsightgk.confect.registry.CCMenus;
import io.github.catsightgk.confect.registry.CCRecipeTypes;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class LicoriceFurnaceMenu extends AbstractFurnaceMenu {
    private final Level level;

    public LicoriceFurnaceMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(3), new SimpleContainerData(4));
    }

    public LicoriceFurnaceMenu(
            int id, Inventory inventory, Container container, ContainerData data) {
        super(
                CCMenus.LICORICE_FURNACE.get(),
                CCRecipeTypes.LICORICE_SMELTING_TYPE.get(),
                RecipeBookType.FURNACE,
                id,
                inventory,
                container,
                data);
        this.level = inventory.player.level();
    }

    @Override
    protected boolean isFuel(ItemStack stack) {
        return LicoriceFurnaceBlockEntity.isLicoriceFuel(this.level, stack);
    }
}
