package io.github.catsightgk.confect.client.gui.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.block.CandyWorkbenchBlock;
import io.github.catsightgk.confect.menu.CandyWorkbenchMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class CandyWorkbenchScreen extends AbstractContainerScreen<CandyWorkbenchMenu> {
    public CandyWorkbenchScreen(CandyWorkbenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        CandyWorkbenchBlock.CandyWorkbenchTheme theme = this.menu.theme();
        if (theme.guiTextureName() != null) {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            ResourceLocation texture =
                    ResourceLocation.fromNamespaceAndPath(
                            Confect.MODID,
                            "textures/gui/container/" + theme.guiTextureName() + ".png");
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
        } else {
            int x = this.leftPos;
            int y = this.topPos;
            int base = withAlpha(theme.baseColor(), 255);
            int light = withAlpha(theme.lightColor(), 255);
            int dark = withAlpha(theme.darkColor(), 255);
            int slotFill = withAlpha(blend(theme.baseColor(), theme.lightColor(), 0.35F), 255);
            graphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, dark);
            graphics.fill(x + 2, y + 2, x + this.imageWidth - 2, y + this.imageHeight - 2, base);
            graphics.fill(
                    x + 5,
                    y + 5,
                    x + this.imageWidth - 5,
                    y + this.imageHeight - 5,
                    tint(theme.baseColor(), 0.88F));
            graphics.fill(
                    x + 7, y + 7, x + this.imageWidth - 7, y + 17, tint(theme.lightColor(), 0.95F));
            graphics.fill(
                    x + 7,
                    y + 81,
                    x + this.imageWidth - 7,
                    y + this.imageHeight - 7,
                    tint(theme.lightColor(), 0.82F));
            drawSlot(graphics, x + 29, y + 16, light, dark, slotFill);
            drawSlot(graphics, x + 47, y + 16, light, dark, slotFill);
            drawSlot(graphics, x + 65, y + 16, light, dark, slotFill);
            drawSlot(graphics, x + 29, y + 34, light, dark, slotFill);
            drawSlot(graphics, x + 47, y + 34, light, dark, slotFill);
            drawSlot(graphics, x + 65, y + 34, light, dark, slotFill);
            drawSlot(graphics, x + 29, y + 52, light, dark, slotFill);
            drawSlot(graphics, x + 47, y + 52, light, dark, slotFill);
            drawSlot(graphics, x + 65, y + 52, light, dark, slotFill);
            drawArrow(graphics, x + 88, y + 35, light, dark);
            drawSlot(graphics, x + 123, y + 34, light, dark, slotFill);

            for (int row = 0; row < 3; row++) {
                for (int column = 0; column < 9; column++) {
                    drawSlot(
                            graphics,
                            x + 7 + column * 18,
                            y + 83 + row * 18,
                            light,
                            dark,
                            slotFill);
                }
            }

            for (int column = 0; column < 9; column++) {
                drawSlot(graphics, x + 7 + column * 18, y + 141, light, dark, slotFill);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int labelColor =
                this.menu.theme().guiTextureName() == null
                        ? 4210752
                        : this.menu.theme().darkColor();
        graphics.drawString(
                this.font, this.title, this.titleLabelX, this.titleLabelY, labelColor, false);
        graphics.drawString(
                this.font,
                this.playerInventoryTitle,
                this.inventoryLabelX,
                this.inventoryLabelY,
                labelColor,
                false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    private static void drawSlot(
            GuiGraphics graphics, int x, int y, int light, int dark, int fill) {
        graphics.fill(x, y, x + 18, y + 18, dark);
        graphics.fill(x + 1, y + 1, x + 18, y + 2, -1442840576);
        graphics.fill(x + 1, y + 1, x + 2, y + 18, -1442840576);
        graphics.fill(x + 2, y + 2, x + 17, y + 17, fill);
        graphics.fill(x + 2, y + 2, x + 17, y + 3, light);
        graphics.fill(x + 2, y + 2, x + 3, y + 17, light);
    }

    private static void drawArrow(GuiGraphics graphics, int x, int y, int light, int dark) {
        graphics.fill(x, y + 6, x + 22, y + 11, dark);
        graphics.fill(x + 16, y + 2, x + 20, y + 15, dark);
        graphics.fill(x + 20, y + 5, x + 24, y + 12, dark);
        graphics.fill(x + 1, y + 7, x + 20, y + 10, light);
        graphics.fill(x + 17, y + 4, x + 19, y + 13, light);
        graphics.fill(x + 20, y + 7, x + 22, y + 10, light);
    }

    private static int withAlpha(int rgb, int alpha) {
        return (alpha & 0xFF) << 24 | rgb & 16777215;
    }

    private static int tint(int rgb, float factor) {
        int red = Math.min(255, Math.round((rgb >> 16 & 0xFF) * factor));
        int green = Math.min(255, Math.round((rgb >> 8 & 0xFF) * factor));
        int blue = Math.min(255, Math.round((rgb & 0xFF) * factor));
        return 0xFF000000 | red << 16 | green << 8 | blue;
    }

    private static int blend(int first, int second, float secondWeight) {
        float firstWeight = 1.0F - secondWeight;
        int red =
                Math.round(
                        (first >> 16 & 0xFF) * firstWeight + (second >> 16 & 0xFF) * secondWeight);
        int green =
                Math.round((first >> 8 & 0xFF) * firstWeight + (second >> 8 & 0xFF) * secondWeight);
        int blue = Math.round((first & 0xFF) * firstWeight + (second & 0xFF) * secondWeight);
        return red << 16 | green << 8 | blue;
    }
}
