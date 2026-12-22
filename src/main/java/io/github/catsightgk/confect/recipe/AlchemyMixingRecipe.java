package io.github.catsightgk.confect.recipe;

import io.github.catsightgk.confect.block.entity.AlchemyLiquidKind;
import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCRecipeTypes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public final class AlchemyMixingRecipe implements Recipe<SimpleContainer> {
    public static final int REQUIRED_INPUTS = 4;
    private final ResourceLocation id;
    private final List<AlchemyMixingRecipe.IngredientAmount> ingredients;
    private final AlchemyLiquidKind liquid;
    private final ItemStack result;
    private final int mixingTime;
    private final int sugarMixingTime;

    public AlchemyMixingRecipe(
            ResourceLocation id,
            List<AlchemyMixingRecipe.IngredientAmount> ingredients,
            AlchemyLiquidKind liquid,
            ItemStack result,
            int mixingTime,
            int sugarMixingTime) {
        this.id = id;
        this.ingredients = List.copyOf(ingredients);
        this.liquid = liquid;
        this.result = result.copy();
        this.mixingTime = mixingTime;
        this.sugarMixingTime = sugarMixingTime;
    }

    public boolean matches(SimpleContainer container, Level level) {
        List<ItemStack> inputs = new ArrayList<>(4);

        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);
            if (!stack.isEmpty()) {
                inputs.add(stack);
            }
        }

        if (inputs.size() == 4 && this.totalIngredientCount() == 4) {
            List<Ingredient> expanded = new ArrayList<>(4);

            for (AlchemyMixingRecipe.IngredientAmount entry : this.ingredients) {
                for (int i = 0; i < entry.count(); i++) {
                    expanded.add(entry.ingredient());
                }
            }

            return matchesUnordered(inputs, expanded, 0, new boolean[expanded.size()]);
        } else {
            return false;
        }
    }

    private static boolean matchesUnordered(
            List<ItemStack> inputs, List<Ingredient> ingredients, int inputIndex, boolean[] used) {
        if (inputIndex >= inputs.size()) {
            return true;
        } else {
            ItemStack input = inputs.get(inputIndex);

            for (int i = 0; i < ingredients.size(); i++) {
                if (!used[i] && ingredients.get(i).test(input)) {
                    used[i] = true;
                    if (matchesUnordered(inputs, ingredients, inputIndex + 1, used)) {
                        return true;
                    }

                    used[i] = false;
                }
            }

            return false;
        }
    }

    public boolean accepts(ItemStack stack) {
        return !stack.isEmpty()
                && this.ingredients.stream().anyMatch(entry -> entry.ingredient().test(stack));
    }

    public boolean matchesLiquid(AlchemyLiquidKind liquid) {
        return this.liquid == liquid;
    }

    public AlchemyLiquidKind liquid() {
        return this.liquid;
    }

    public int mixingTime(boolean withSugar) {
        return withSugar ? this.sugarMixingTime : this.mixingTime;
    }

    public List<AlchemyMixingRecipe.IngredientAmount> ingredientAmounts() {
        return this.ingredients;
    }

    public ItemStack resultForNetwork() {
        return this.result.copy();
    }

    public int normalMixingTime() {
        return this.mixingTime;
    }

    public int sugarMixingTime() {
        return this.sugarMixingTime;
    }

    private int totalIngredientCount() {
        return this.ingredients.stream()
                .mapToInt(AlchemyMixingRecipe.IngredientAmount::count)
                .sum();
    }

    public ItemStack assemble(SimpleContainer container, RegistryAccess registryAccess) {
        return this.result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 4;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return this.result.copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> result = NonNullList.create();

        for (AlchemyMixingRecipe.IngredientAmount entry : this.ingredients) {
            for (int i = 0; i < entry.count(); i++) {
                result.add(entry.ingredient());
            }
        }

        return result;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(CCBlocks.ALCHEMY_TABLE.get());
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return CCRecipeTypes.ALCHEMY_MIXING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return CCRecipeTypes.ALCHEMY_MIXING_TYPE.get();
    }

    public record IngredientAmount(Ingredient ingredient, int count) {}
}
