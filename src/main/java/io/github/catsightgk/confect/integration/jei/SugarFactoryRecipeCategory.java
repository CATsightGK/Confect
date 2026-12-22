package io.github.catsightgk.confect.integration.jei;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.registry.CCBlocks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableAnimated.StartDirection;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class SugarFactoryRecipeCategory implements IRecipeCategory<SugarFactoryJeiRecipe> {
    private static final ResourceLocation SUGAR_FACTORY_GUI =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/gui/jei_sugar_factory.png");
    private static final ResourceLocation ADVANCED_SUGAR_FACTORY_GUI =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/gui/jei_advanced_sugar_factory.png");
    private static final int CROP_X = 0;
    private static final int CROP_Y = 0;
    private static final int CROP_WIDTH = 174;
    private static final int CROP_HEIGHT = 30;
    private static final int ROW_GAP = 4;
    private static final int ADVANCED_ROW_Y = 34;
    private static final int INPUT_SLOT_X = 7;
    private static final int OUTPUT_SLOT_X = 151;
    private static final int SLOT_Y = 7;
    private static final int PROGRESS_X = 27;
    private static final int PROGRESS_Y = 9;
    private final IDrawable icon;
    private final IDrawableStatic sugarFactoryBackground;
    private final IDrawableStatic advancedSugarFactoryBackground;
    private final IDrawableAnimated sugarFactoryProgress;
    private final IDrawableAnimated advancedSugarFactoryProgress;

    public SugarFactoryRecipeCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemLike(CCBlocks.SUGAR_FACTORY.get());
        this.sugarFactoryBackground = guiHelper.createDrawable(SUGAR_FACTORY_GUI, 0, 0, 174, 30);
        this.advancedSugarFactoryBackground =
                guiHelper.createDrawable(ADVANCED_SUGAR_FACTORY_GUI, 0, 0, 174, 30);
        IDrawableStatic sugarProgress = guiHelper.createDrawable(SUGAR_FACTORY_GUI, 1, 32, 120, 12);
        IDrawableStatic advancedProgress =
                guiHelper.createDrawable(ADVANCED_SUGAR_FACTORY_GUI, 1, 32, 120, 12);
        this.sugarFactoryProgress =
                guiHelper.createAnimatedDrawable(sugarProgress, 240, StartDirection.LEFT, false);
        this.advancedSugarFactoryProgress =
                guiHelper.createAnimatedDrawable(advancedProgress, 120, StartDirection.LEFT, false);
    }

    public RecipeType<SugarFactoryJeiRecipe> getRecipeType() {
        return ConfectJeiPlugin.SUGAR_FACTORY;
    }

    public Component getTitle() {
        return Component.translatable("container.confect.sugar_factory");
    }

    public int getWidth() {
        return 174;
    }

    public int getHeight() {
        return 64;
    }

    @Nullable
    public IDrawable getIcon() {
        return this.icon;
    }

    public void setRecipe(
            IRecipeLayoutBuilder builder, SugarFactoryJeiRecipe recipe, IFocusGroup focuses) {
        if (recipe.normalFactory()) {
            builder.addInputSlot(7, 7).addItemStacks(recipe.inputs());
            builder.addOutputSlot(151, 7).addItemStack(recipe.output());
        }

        if (recipe.advancedFactory()) {
            builder.addInputSlot(7, 41).addItemStacks(recipe.inputs());
            builder.addOutputSlot(151, 41).addItemStack(recipe.output());
        }
    }

    public void draw(
            SugarFactoryJeiRecipe recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY) {
        if (recipe.normalFactory()) {
            this.sugarFactoryBackground.draw(guiGraphics, 0, 0);
            this.sugarFactoryProgress.draw(guiGraphics, 27, 9);
        }

        if (recipe.advancedFactory()) {
            this.advancedSugarFactoryBackground.draw(guiGraphics, 0, 34);
            this.advancedSugarFactoryProgress.draw(guiGraphics, 27, 43);
        }
    }

    @Nullable
    public ResourceLocation getRegistryName(SugarFactoryJeiRecipe recipe) {
        return recipe.id();
    }
}
