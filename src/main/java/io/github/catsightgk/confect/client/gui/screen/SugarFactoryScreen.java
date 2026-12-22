package io.github.catsightgk.confect.client.gui.screen;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.menu.SugarFactoryMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class SugarFactoryScreen extends AbstractContainerScreen<SugarFactoryMenu> {
    private static final ResourceLocation SUGAR_FACTORY =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/gui/gui_sugar.png");
    private static final ResourceLocation ADVANCED_SUGAR_FACTORY =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/gui/gui_advancedsugar.png");

    public SugarFactoryScreen(SugarFactoryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.titleLabelY = 28;
        this.inventoryLabelY = 85;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        ResourceLocation texture = this.menu.isAdvanced() ? ADVANCED_SUGAR_FACTORY : SUGAR_FACTORY;
        int x = this.leftPos + 1;
        int y = this.topPos + 26;
        graphics.blit(texture, x, y, 0, 0, 174, 114);
        graphics.blit(texture, x + 27, y + 9, 0, 114, this.menu.getProgressScaled(120), 12);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawCenteredString(this.font, this.title, this.imageWidth / 2, 8, 16777215);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
