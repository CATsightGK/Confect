package io.github.catsightgk.confect.client.gui.screen;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.menu.LicoriceFurnaceMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class LicoriceFurnaceScreen extends AbstractContainerScreen<LicoriceFurnaceMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/gui/gui_sugarfurnace.png");

    public LicoriceFurnaceScreen(LicoriceFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        int lit = this.menu.getLitProgress();
        if (lit > 0) {
            graphics.blit(
                    TEXTURE,
                    this.leftPos + 56,
                    this.topPos + 36 + 12 - lit,
                    176,
                    12 - lit,
                    14,
                    lit + 1);
        }

        int burn = this.menu.getBurnProgress();
        graphics.blit(TEXTURE, this.leftPos + 79, this.topPos + 34, 176, 14, burn + 1, 16);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawCenteredString(this.font, this.title, this.imageWidth / 2, 6, 10526880);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
