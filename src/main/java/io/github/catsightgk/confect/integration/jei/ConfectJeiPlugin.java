package io.github.catsightgk.confect.integration.jei;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.registry.CCBlocks;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public class ConfectJeiPlugin implements IModPlugin {
    public static final RecipeType<SugarFactoryJeiRecipe> SUGAR_FACTORY =
            RecipeType.create(Confect.MODID, "sugar_factory", SugarFactoryJeiRecipe.class);
    public static final RecipeType<AlchemyJeiRecipe> ALCHEMY_TABLE =
            RecipeType.create(Confect.MODID, "alchemy_table", AlchemyJeiRecipe.class);

    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(Confect.MODID, "jei_plugin");
    }

    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new IRecipeCategory[] {
                    new SugarFactoryRecipeCategory(guiHelper), new AlchemyRecipeCategory(guiHelper)
                });
    }

    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(SUGAR_FACTORY, SugarFactoryJeiRecipe.createRecipes());
        registration.addRecipes(ALCHEMY_TABLE, AlchemyJeiRecipe.createRecipes());
    }

    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(
                CCBlocks.SUGAR_FACTORY.get(), new RecipeType[] {SUGAR_FACTORY});
        registration.addRecipeCatalyst(
                CCBlocks.ADVANCED_SUGAR_FACTORY.get(), new RecipeType[] {SUGAR_FACTORY});
        registration.addRecipeCatalyst(
                CCBlocks.ALCHEMY_TABLE.get(), new RecipeType[] {ALCHEMY_TABLE});
    }
}
