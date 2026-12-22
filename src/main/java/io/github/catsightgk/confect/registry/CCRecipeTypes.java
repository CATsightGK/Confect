package io.github.catsightgk.confect.registry;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.recipe.AlchemyMixingRecipe;
import io.github.catsightgk.confect.recipe.AlchemyMixingSerializer;
import io.github.catsightgk.confect.recipe.LicoriceFuelRecipe;
import io.github.catsightgk.confect.recipe.LicoriceFuelRecipeSerializer;
import io.github.catsightgk.confect.recipe.LicoriceSmeltingRecipe;
import io.github.catsightgk.confect.recipe.LicoriceSmeltingSerializer;
import io.github.catsightgk.confect.recipe.SugarFactoryRecipe;
import io.github.catsightgk.confect.recipe.SugarFactoryRecipeSerializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class CCRecipeTypes {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, Confect.MODID);
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, Confect.MODID);
    public static final RegistryObject<RecipeType<LicoriceSmeltingRecipe>> LICORICE_SMELTING_TYPE =
            RECIPE_TYPES.register(
                    "licorice_smelting",
                    () ->
                            new RecipeType<LicoriceSmeltingRecipe>() {
                                @Override
                                public String toString() {
                                    return "confect:licorice_smelting";
                                }
                            });
    public static final RegistryObject<RecipeType<AlchemyMixingRecipe>> ALCHEMY_MIXING_TYPE =
            RECIPE_TYPES.register(
                    "alchemy_mixing",
                    () ->
                            new RecipeType<AlchemyMixingRecipe>() {
                                @Override
                                public String toString() {
                                    return "confect:alchemy_mixing";
                                }
                            });
    public static final RegistryObject<RecipeType<LicoriceFuelRecipe>> LICORICE_FUEL_TYPE =
            RECIPE_TYPES.register(
                    "licorice_fuel",
                    () ->
                            new RecipeType<LicoriceFuelRecipe>() {
                                @Override
                                public String toString() {
                                    return "confect:licorice_fuel";
                                }
                            });
    public static final RegistryObject<RecipeType<SugarFactoryRecipe>> SUGAR_FACTORY_TYPE =
            RECIPE_TYPES.register(
                    "sugar_factory",
                    () ->
                            new RecipeType<SugarFactoryRecipe>() {
                                @Override
                                public String toString() {
                                    return "confect:sugar_factory";
                                }
                            });
    public static final RegistryObject<RecipeSerializer<LicoriceSmeltingRecipe>>
            LICORICE_SMELTING_SERIALIZER =
                    RECIPE_SERIALIZERS.register(
                            "licorice_smelting", LicoriceSmeltingSerializer::new);
    public static final RegistryObject<RecipeSerializer<AlchemyMixingRecipe>>
            ALCHEMY_MIXING_SERIALIZER =
                    RECIPE_SERIALIZERS.register("alchemy_mixing", AlchemyMixingSerializer::new);
    public static final RegistryObject<RecipeSerializer<LicoriceFuelRecipe>>
            LICORICE_FUEL_SERIALIZER =
                    RECIPE_SERIALIZERS.register("licorice_fuel", LicoriceFuelRecipeSerializer::new);
    public static final RegistryObject<RecipeSerializer<SugarFactoryRecipe>>
            SUGAR_FACTORY_SERIALIZER =
                    RECIPE_SERIALIZERS.register("sugar_factory", SugarFactoryRecipeSerializer::new);

    private CCRecipeTypes() {}

    public static void register(IEventBus eventBus) {
        RECIPE_TYPES.register(eventBus);
        RECIPE_SERIALIZERS.register(eventBus);
    }
}
