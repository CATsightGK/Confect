package io.github.catsightgk.confect.client.gui.screen;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.menu.EmblemBasketMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class EmblemBasketScreen extends AbstractContainerScreen<EmblemBasketMenu> {
    private static final ResourceLocation BACKGROUND =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/gui/container/emblem_basket.png");
    private static final ResourceLocation MARSHMALLOW_SLOT =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/gui/marshmallow_slot.png");
    private static final ResourceLocation EMPTY_EMBLEM_SLOT =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/slot/confect_emblem.png");

    public EmblemBasketScreen(EmblemBasketMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = menu.getImageHeight();
        this.inventoryLabelY = menu.getInventoryStartY() - 11;
        this.titleLabelY = 7;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = this.leftPos;
        int top = this.topPos;
        graphics.blit(
                BACKGROUND,
                left,
                top,
                0.0F,
                0.0F,
                this.imageWidth,
                this.imageHeight,
                this.imageWidth,
                this.imageHeight);
        int visibleEmblems = this.menu.getVisibleEmblemSlots();

        for (int slotIndex = 0; slotIndex < this.menu.slots.size(); slotIndex++) {
            Slot slot = this.menu.getSlot(slotIndex);
            if (slotIndex >= this.menu.getEmblemSlotCount() || slotIndex < visibleEmblems) {
                drawSlot(graphics, left + slot.x - 1, top + slot.y - 1);
                if (slotIndex < this.menu.getEmblemSlotCount() && !slot.hasItem()) {
                    graphics.blit(
                            EMPTY_EMBLEM_SLOT,
                            left + slot.x,
                            top + slot.y,
                            0.0F,
                            0.0F,
                            16,
                            16,
                            16,
                            16);
                }
            }
        }
    }

    private static void drawSlot(GuiGraphics graphics, int x, int y) {
        graphics.blit(MARSHMALLOW_SLOT, x, y, 0.0F, 0.0F, 18, 18, 18, 18);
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
