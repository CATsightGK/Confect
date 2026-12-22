package io.github.catsightgk.confect.effect;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.registry.CCItemTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

public final class CloyingSweetFoodHelper {
    private static final ItemStack SUGAR = new ItemStack(Items.SUGAR);

    private CloyingSweetFoodHelper() {}

    public static boolean isSweetFood(ItemStack stack, Level level) {
        if (!stack.isEmpty() && stack.isEdible()) {
            if (stack.is(CCItemTags.SWEET_FOODS)) {
                return true;
            } else {
                ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
                if (itemId != null && Confect.MODID.equals(itemId.getNamespace())) {
                    return true;
                } else {
                    for (Recipe<?> recipe : level.getRecipeManager().getRecipes()) {
                        ItemStack result = recipe.getResultItem(level.registryAccess());
                        if (result.is(stack.getItem())) {
                            for (Ingredient ingredient : recipe.getIngredients()) {
                                if (ingredient.test(SUGAR)) {
                                    return true;
                                }
                            }
                        }
                    }

                    return false;
                }
            }
        } else {
            return false;
        }
    }
}
