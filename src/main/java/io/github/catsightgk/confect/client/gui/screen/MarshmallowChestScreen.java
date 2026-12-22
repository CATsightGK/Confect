package io.github.catsightgk.confect.client.gui.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.menu.MarshmallowChestMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class MarshmallowChestScreen extends AbstractContainerScreen<MarshmallowChestMenu> {
    public MarshmallowChestScreen(MarshmallowChestMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = menu.rows() == 6 ? 220 : 166;
        this.inventoryLabelY = 18 + menu.rows() * 18;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        ResourceLocation texture =
                ResourceLocation.fromNamespaceAndPath(
                        Confect.MODID,
                        "textures/gui/container/"
                                + this.menu.theme().textureName()
                                + (this.menu.rows() == 6 ? "_large" : "")
                                + ".png");
        graphics.blit(
                texture,
                this.leftPos,
                this.topPos,
                0.0F,
                0.0F,
                this.imageWidth,
                this.imageHeight,
                this.imageWidth,
                this.imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(
                this.font, this.title, this.titleLabelX, this.titleLabelY, 5321790, false);
        graphics.drawString(
                this.font,
                this.playerInventoryTitle,
                this.inventoryLabelX,
                this.inventoryLabelY,
                5321790,
                false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
