package io.github.catsightgk.confect.client.gui.widget;

import io.github.catsightgk.confect.Confect;
import java.util.function.IntSupplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class EmblemBasketButton extends Button {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/gui/emblem_basket_button.png");
    private final IntSupplier xSupplier;
    private final IntSupplier ySupplier;

    public EmblemBasketButton(IntSupplier xSupplier, IntSupplier ySupplier, OnPress onPress) {
        super(
                xSupplier.getAsInt(),
                ySupplier.getAsInt(),
                20,
                18,
                Component.translatable("button.confect.emblem_basket"),
                onPress,
                DEFAULT_NARRATION);
        this.xSupplier = xSupplier;
        this.ySupplier = ySupplier;
        this.setTooltip(Tooltip.create(Component.translatable("button.confect.emblem_basket")));
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.setX(this.xSupplier.getAsInt());
        this.setY(this.ySupplier.getAsInt());
        graphics.blit(TEXTURE, this.getX() + 2, this.getY() + 1, 0.0F, 0.0F, 16, 16, 16, 16);
    }
}
