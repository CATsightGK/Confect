package io.github.catsightgk.confect.alchemy;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.common.brewing.IBrewingRecipe;

public final class CloyingBrewingRecipe implements IBrewingRecipe {
    private final Potion inputPotion;
    private final Item ingredient;
    private final Potion outputPotion;

    public CloyingBrewingRecipe(Potion inputPotion, Item ingredient, Potion outputPotion) {
        this.inputPotion = inputPotion;
        this.ingredient = ingredient;
        this.outputPotion = outputPotion;
    }

    @Override
    public boolean isInput(ItemStack stack) {
        return isPotionContainer(stack) && PotionUtils.getPotion(stack) == this.inputPotion;
    }

    @Override
    public boolean isIngredient(ItemStack stack) {
        return stack.is(this.ingredient);
    }

    @Override
    public ItemStack getOutput(ItemStack input, ItemStack ingredientStack) {
        if (this.isInput(input) && this.isIngredient(ingredientStack)) {
            ItemStack output = input.copy();
            output.setCount(1);
            return PotionUtils.setPotion(output, this.outputPotion);
        } else {
            return ItemStack.EMPTY;
        }
    }

    private static boolean isPotionContainer(ItemStack stack) {
        return stack.is(Items.POTION)
                || stack.is(Items.SPLASH_POTION)
                || stack.is(Items.LINGERING_POTION);
    }
}
