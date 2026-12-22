package io.github.catsightgk.confect.menu;

import io.github.catsightgk.confect.block.CandyWorkbenchBlock;
import io.github.catsightgk.confect.registry.CCMenus;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;

public class CandyWorkbenchMenu extends CraftingMenu {
    private final ContainerLevelAccess access;
    private final CandyWorkbenchBlock.CandyWorkbenchTheme theme;

    public CandyWorkbenchMenu(
            int id,
            Inventory inventory,
            ContainerLevelAccess access,
            CandyWorkbenchBlock.CandyWorkbenchTheme theme) {
        super(id, inventory, access);
        this.access = access;
        this.theme = theme;
    }

    public CandyWorkbenchBlock.CandyWorkbenchTheme theme() {
        return this.theme;
    }

    public int themeId() {
        return this.theme.id();
    }

    @Override
    public MenuType<?> getType() {
        return CCMenus.CANDY_WORKBENCH.get();
    }

    @Override
    public boolean stillValid(Player player) {
        return this.access.evaluate(
                (level, pos) ->
                        isCandyWorkbench(level.getBlockState(pos).getBlock())
                                && player.distanceToSqr(
                                                pos.getX() + 0.5,
                                                pos.getY() + 0.5,
                                                pos.getZ() + 0.5)
                                        <= 64.0,
                true);
    }

    private static boolean isCandyWorkbench(Block block) {
        return block instanceof CandyWorkbenchBlock;
    }
}
