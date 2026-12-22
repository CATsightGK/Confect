package io.github.catsightgk.confect.client.gui.widget;

import io.github.catsightgk.confect.Confect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class WikiPageButton extends Button {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/gui/wiki_page_buttons.png");
    private static final int SIZE = 20;
    private static final int TEXTURE_WIDTH = 40;
    private static final int TEXTURE_HEIGHT = 60;
    private final boolean forward;

    public WikiPageButton(int x, int y, boolean forward, OnPress onPress) {
        super(
                x,
                y,
                20,
                20,
                Component.translatable(
                        forward ? "button.confect.wiki.next" : "button.confect.wiki.previous"),
                onPress,
                DEFAULT_NARRATION);
        this.forward = forward;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int textureX = this.forward ? 20 : 0;
        int textureY = !this.active ? 40 : (this.isHoveredOrFocused() ? 20 : 0);
        graphics.blit(TEXTURE, this.getX(), this.getY(), textureX, textureY, 20, 20, 40, 60);
    }
}
