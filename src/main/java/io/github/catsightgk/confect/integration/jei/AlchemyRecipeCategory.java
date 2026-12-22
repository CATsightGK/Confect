package io.github.catsightgk.confect.integration.jei;

import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

public class AlchemyRecipeCategory implements IRecipeCategory<AlchemyJeiRecipe> {
    private static final int WIDTH = 176;
    private static final Component DESCRIPTION_LINE_1 =
            Component.translatable("jei.confect.alchemy_table.description.line1");
    private static final Component DESCRIPTION_LINE_2 =
            Component.translatable("jei.confect.alchemy_table.description.line2");
    private final IDrawable icon;
    private final IDrawableAnimated arrow;

    public AlchemyRecipeCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemLike(CCBlocks.ALCHEMY_TABLE.get());
        this.arrow = guiHelper.createAnimatedRecipeArrow(200);
    }

    public RecipeType<AlchemyJeiRecipe> getRecipeType() {
        return ConfectJeiPlugin.ALCHEMY_TABLE;
    }

    public Component getTitle() {
        return Component.translatable("container.confect.alchemy_table");
    }

    public int getWidth() {
        return 176;
    }

    public int getHeight() {
        return 72;
    }

    @Nullable
    public IDrawable getIcon() {
        return this.icon;
    }

    public void setRecipe(
            IRecipeLayoutBuilder builder, AlchemyJeiRecipe recipe, IFocusGroup focuses) {
        if (recipe.infoPage()) {
            builder.addInputSlot(8, 26)
                    .setStandardSlotBackground()
                    .addItemStack(new ItemStack(CCBlocks.ALCHEMY_TABLE.get()));
        } else {
            builder.addInputSlot(4, 30)
                    .setStandardSlotBackground()
                    .addItemStack(new ItemStack(CCItems.GRENADINE_BUCKET.get()));
            builder.addInputSlot(32, 18)
                    .setStandardSlotBackground()
                    .addItemStack(recipe.inputs().get(0));
            builder.addInputSlot(54, 18)
                    .setStandardSlotBackground()
                    .addItemStack(recipe.inputs().get(1));
            builder.addInputSlot(32, 42)
                    .setStandardSlotBackground()
                    .addItemStack(recipe.inputs().get(2));
            builder.addInputSlot(54, 42)
                    .setStandardSlotBackground()
                    .addItemStack(recipe.inputs().get(3));
            builder.addInputSlot(82, 30)
                    .setStandardSlotBackground()
                    .addItemStack(new ItemStack(Items.SUGAR));
            builder.addOutputSlot(140, 30).setOutputSlotBackground().addItemStack(recipe.output());
        }
    }

    public void draw(
            AlchemyJeiRecipe recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY) {
        if (recipe.infoPage()) {
            Font font = Minecraft.getInstance().font;
            guiGraphics.drawWordWrap(font, DESCRIPTION_LINE_1, 34, 18, 136, 4860474);
            guiGraphics.drawWordWrap(font, DESCRIPTION_LINE_2, 34, 42, 136, 4860474);
        } else {
            this.arrow.draw(guiGraphics, 112, 30);
        }
    }

    @Nullable
    public ResourceLocation getRegistryName(AlchemyJeiRecipe recipe) {
        return recipe.id();
    }
}
