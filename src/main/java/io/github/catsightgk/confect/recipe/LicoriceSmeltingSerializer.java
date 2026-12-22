package io.github.catsightgk.confect.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.ForgeRegistries;

public class LicoriceSmeltingSerializer implements RecipeSerializer<LicoriceSmeltingRecipe> {
    public LicoriceSmeltingRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
        String group = GsonHelper.getAsString(json, "group", "");
        CookingBookCategory category =
                CookingBookCategory.CODEC.byName(
                        GsonHelper.getAsString(json, "category", null), CookingBookCategory.MISC);
        Ingredient ingredient =
                Ingredient.fromJson(
                        (JsonElement)
                                (GsonHelper.isArrayNode(json, "ingredient")
                                        ? GsonHelper.getAsJsonArray(json, "ingredient")
                                        : GsonHelper.getAsJsonObject(json, "ingredient")));
        JsonObject resultJson = GsonHelper.getAsJsonObject(json, "result");
        int resultCount = GsonHelper.getAsInt(resultJson, "count", 1);
        if (resultCount >= 1 && resultCount <= 64) {
            ItemStack result = new ItemStack(itemFromJson(resultJson), resultCount);
            float experience = GsonHelper.getAsFloat(json, "experience", 0.0F);
            int cookingTime = GsonHelper.getAsInt(json, "cookingtime", 200);
            return new LicoriceSmeltingRecipe(
                    recipeId, group, category, ingredient, result, experience, cookingTime);
        } else {
            throw new JsonSyntaxException("Licorice furnace result count must be between 1 and 64");
        }
    }

    public LicoriceSmeltingRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
        String group = buffer.readUtf();
        CookingBookCategory category = buffer.readEnum(CookingBookCategory.class);
        Ingredient ingredient = Ingredient.fromNetwork(buffer);
        ItemStack result = buffer.readItem();
        float experience = buffer.readFloat();
        int cookingTime = buffer.readVarInt();
        return new LicoriceSmeltingRecipe(
                recipeId, group, category, ingredient, result, experience, cookingTime);
    }

    public void toNetwork(FriendlyByteBuf buffer, LicoriceSmeltingRecipe recipe) {
        buffer.writeUtf(recipe.getGroup());
        buffer.writeEnum(recipe.category());
        recipe.getIngredients().get(0).toNetwork(buffer);
        buffer.writeItem(recipe.resultForNetwork());
        buffer.writeFloat(recipe.getExperience());
        buffer.writeVarInt(recipe.getCookingTime());
    }

    private static Item itemFromJson(JsonObject json) {
        String itemName = GsonHelper.getAsString(json, "item");
        Item item = ForgeRegistries.ITEMS.getValue(ResourceLocation.parse(itemName));
        if (item == null) {
            throw new JsonSyntaxException("Unknown item '" + itemName + "'");
        } else {
            return item;
        }
    }
}
