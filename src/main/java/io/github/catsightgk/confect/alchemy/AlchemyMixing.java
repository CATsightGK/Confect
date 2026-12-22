package io.github.catsightgk.confect.alchemy;

import io.github.catsightgk.confect.block.entity.AlchemyLiquidKind;
import io.github.catsightgk.confect.item.SugarPillItem;
import io.github.catsightgk.confect.recipe.AlchemyMixingRecipe;
import io.github.catsightgk.confect.registry.CCItems;
import io.github.catsightgk.confect.registry.CCRecipeTypes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public final class AlchemyMixing {
    public static final int INPUT_SLOTS = 4;
    private static final int MINUTE = 1200;
    private static final int COLOR_RED = 14238017;
    private static final int COLOR_YELLOW = 14861901;
    private static final int COLOR_GRAY = 9342606;
    private static final int COLOR_PURPLE = 9062343;
    private static final int COLOR_GREEN = 6534482;
    private static final int COLOR_BLUE = 5010649;
    private static final int COLOR_BROWN = 8214069;
    private static final int COLOR_ORANGE = 14322481;
    private static final int COLOR_CYAN = 5947329;
    private static final int COLOR_MAGENTA = 13914070;
    private static final int COLOR_BLACK = 2960685;
    private static final int COLOR_DARK_BLUE = 2969502;
    private static final int COLOR_GRAY_BLUE = 8096424;
    private static final Map<Item, AlchemyMixing.IngredientEffect> RECIPES = new LinkedHashMap<>();

    private AlchemyMixing() {}

    public static boolean isValidIngredient(ItemStack stack) {
        return !stack.isEmpty() && RECIPES.containsKey(stack.getItem());
    }

    public static boolean isValidIngredient(Level level, ItemStack stack) {
        return isValidIngredient(level, stack, AlchemyLiquidKind.GRENADINE);
    }

    public static boolean isValidIngredient(
            Level level, ItemStack stack, AlchemyLiquidKind liquid) {
        return liquid == AlchemyLiquidKind.GRENADINE && isValidIngredient(stack)
                ? true
                : level != null
                        && level
                                .getRecipeManager()
                                .<SimpleContainer, AlchemyMixingRecipe>getAllRecipesFor(
                                        CCRecipeTypes.ALCHEMY_MIXING_TYPE.get())
                                .stream()
                                .anyMatch(
                                        recipe ->
                                                recipe.matchesLiquid(liquid)
                                                        && recipe.accepts(stack));
    }

    public static List<ItemStack> getDisplayIngredientStacks() {
        return RECIPES.keySet().stream().map(ItemStack::new).toList();
    }

    public static ItemStack craft(List<ItemStack> inputs) {
        if (inputs.size() != 4) {
            return ItemStack.EMPTY;
        } else {
            Map<Item, Integer> counts = new LinkedHashMap<>();
            List<Integer> colors = new ArrayList<>();

            for (ItemStack stack : inputs) {
                if (!isValidIngredient(stack)) {
                    return ItemStack.EMPTY;
                }

                Item item = stack.getItem();
                counts.merge(item, 1, Integer::sum);
                colors.add(RECIPES.get(item).color());
            }

            List<MobEffectInstance> effects = new ArrayList<>();

            for (Entry<Item, Integer> entry : counts.entrySet()) {
                AlchemyMixing.IngredientEffect recipe = RECIPES.get(entry.getKey());
                AlchemyMixing.EffectStrength strength = effectStrength(entry.getValue());
                effects.add(
                        new MobEffectInstance(
                                recipe.effect(),
                                strength.durationTicks(),
                                strength.amplifier(),
                                false,
                                true,
                                true));
            }

            ItemStack pill = new ItemStack(CCItems.SUGAR_PILL.get());
            SugarPillItem.setData(pill, effects, normalizeColors(colors));
            return pill;
        }
    }

    public static ItemStack craft(Level level, List<ItemStack> inputs) {
        return craft(level, inputs, AlchemyLiquidKind.GRENADINE);
    }

    public static ItemStack craft(Level level, List<ItemStack> inputs, AlchemyLiquidKind liquid) {
        Optional<AlchemyMixingRecipe> recipe = findRecipe(level, inputs, liquid);
        if (recipe.isPresent()) {
            return recipe.get().assemble(container(inputs), level.registryAccess());
        } else {
            return liquid == AlchemyLiquidKind.GRENADINE ? craft(inputs) : ItemStack.EMPTY;
        }
    }

    public static int mixingTime(Level level, List<ItemStack> inputs, boolean withSugar) {
        return mixingTime(level, inputs, AlchemyLiquidKind.GRENADINE, withSugar);
    }

    public static int mixingTime(
            Level level, List<ItemStack> inputs, AlchemyLiquidKind liquid, boolean withSugar) {
        Optional<AlchemyMixingRecipe> recipe = findRecipe(level, inputs, liquid);
        if (recipe.isPresent()) {
            return recipe.get().mixingTime(withSugar);
        } else {
            return withSugar ? 200 : 400;
        }
    }

    private static Optional<AlchemyMixingRecipe> findRecipe(
            Level level, List<ItemStack> inputs, AlchemyLiquidKind liquid) {
        if (level != null && liquid != AlchemyLiquidKind.NONE) {
            SimpleContainer container = container(inputs);
            return level
                    .getRecipeManager()
                    .<SimpleContainer, AlchemyMixingRecipe>getAllRecipesFor(
                            CCRecipeTypes.ALCHEMY_MIXING_TYPE.get())
                    .stream()
                    .filter(
                            recipe ->
                                    recipe.matchesLiquid(liquid)
                                            && recipe.matches(container, level))
                    .findFirst();
        } else {
            return Optional.empty();
        }
    }

    private static SimpleContainer container(List<ItemStack> inputs) {
        SimpleContainer container = new SimpleContainer(4);

        for (int i = 0; i < Math.min(4, inputs.size()); i++) {
            container.setItem(i, inputs.get(i).copyWithCount(1));
        }

        return container;
    }

    public static int[] normalizeColors(List<Integer> colors) {
        int[] result = new int[4];
        Arrays.fill(result, 16777215);

        for (int i = 0; i < Math.min(4, colors.size()); i++) {
            result[i] = colors.get(i);
        }

        return result;
    }

    private static AlchemyMixing.EffectStrength effectStrength(int count) {
        return switch (count) {
            case 1 -> new AlchemyMixing.EffectStrength(0, 1200);
            case 2 -> new AlchemyMixing.EffectStrength(0, 2400);
            case 3 -> new AlchemyMixing.EffectStrength(1, 2400);
            case 4 -> new AlchemyMixing.EffectStrength(1, 3600);
            default -> new AlchemyMixing.EffectStrength(0, 1200);
        };
    }

    private static void register(Item item, int color, MobEffect effect) {
        RECIPES.put(item, new AlchemyMixing.IngredientEffect(color, effect));
    }

    static {
        register(CCItems.RASPBERRY_COTTON_CANDY.get(), 14238017, MobEffects.SATURATION);
        register(CCItems.HONEY_SHARD.get(), 14861901, MobEffects.DIG_SPEED);
        register(CCItems.SUGAR_CRYSTAL.get(), 9342606, MobEffects.INVISIBILITY);
        register(CCItems.NOUGAT_POWDER.get(), 9062343, MobEffects.GLOWING);
        register(CCItems.LOLLIPOP_SEEDS.get(), 9342606, MobEffects.WEAKNESS);
        register(CCItems.WAFFLE_NUGGET.get(), 6534482, MobEffects.HUNGER);
        register(Items.SUGAR, 6534482, MobEffects.HUNGER);
        register(CCItems.WAFFLE.get(), 5010649, MobEffects.ABSORPTION);
        register(CCItems.GUMMY.get(), 9062343, MobEffects.JUMP);
        register(CCItems.CARAMEL_BUCKET.get(), 14238017, MobEffects.DAMAGE_BOOST);
        register(CCItems.CRANBERRY_FISH.get(), 8214069, MobEffects.HARM);
        register(CCItems.CANDIED_CHERRY.get(), 14238017, MobEffects.HEAL);
        register(CCItems.LOLLIPOP.get(), 14238017, MobEffects.HEAL);
        register(CCItems.CHEWING_GUM.get(), 8214069, MobEffects.DIG_SLOWDOWN);
        register(CCItems.PEZ_DUST.get(), 14322481, MobEffects.FIRE_RESISTANCE);
        register(CCItems.PEZ.get(), 8214069, MobEffects.DAMAGE_RESISTANCE);
        register(CCItems.HONEYCOMB.get(), 5947329, MobEffects.MOVEMENT_SPEED);
        register(CCItems.MARSHMALLOW_FLOWER.get(), 5947329, MobEffects.MOVEMENT_SPEED);
        register(CCItems.DRAGIBUS.get(), 13914070, MobEffects.REGENERATION);
        register(CCItems.CANDY_CANE.get(), 13914070, MobEffects.REGENERATION);
        register(Items.COOKIE, 2960685, MobEffects.BLINDNESS);
        register(CCItems.LICORICE.get(), 2969502, MobEffects.NIGHT_VISION);
        register(CCItems.GUMMY_BALL.get(), 8096424, MobEffects.MOVEMENT_SLOWDOWN);
    }

    private record EffectStrength(int amplifier, int durationTicks) {}

    private record IngredientEffect(int color, MobEffect effect) {}
}
