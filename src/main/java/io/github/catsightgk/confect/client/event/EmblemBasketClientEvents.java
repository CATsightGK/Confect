package io.github.catsightgk.confect.client.event;

import io.github.catsightgk.confect.client.gui.widget.EmblemBasketButton;
import io.github.catsightgk.confect.integration.curios.CuriosCompat;
import io.github.catsightgk.confect.network.CCTasteNetwork;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraftforge.client.event.ScreenEvent.Init.Post;

public final class EmblemBasketClientEvents {
    private EmblemBasketClientEvents() {}

    public static void onScreenInit(Post event) {
        if (!CuriosCompat.isLoaded()) {
            if (event.getScreen() instanceof InventoryScreen screen) {
                event.addListener(
                        new EmblemBasketButton(
                                () -> screen.getGuiLeft() + 126,
                                () -> screen.getGuiTop() + 61,
                                button -> CCTasteNetwork.openEmblemBasket()));
            } else if (event.getScreen() instanceof CreativeModeInventoryScreen screen) {
                event.addListener(
                        new EmblemBasketButton(
                                () -> screen.getGuiLeft() + 199,
                                () -> screen.getGuiTop() + 4,
                                button -> CCTasteNetwork.openEmblemBasket()));
            }
        }
    }
}
