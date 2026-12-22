package io.github.catsightgk.confect.registry;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.extension.ConfectFluidClientExtensions;
import java.util.function.Consumer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.FluidType.Properties;
import net.minecraftforge.fluids.ForgeFlowingFluid.Flowing;
import net.minecraftforge.fluids.ForgeFlowingFluid.Source;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.ForgeRegistries.Keys;
import net.minecraftforge.registries.RegistryObject;

public final class CCFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(Keys.FLUID_TYPES, Confect.MODID);
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(ForgeRegistries.FLUIDS, Confect.MODID);
    public static final RegistryObject<FluidType> GRENADINE_TYPE =
            FLUID_TYPES.register(
                    "grenadine",
                    () ->
                            new FluidType(
                                    Properties.create()
                                            .descriptionId("fluid.confect.grenadine")
                                            .canSwim(true)
                                            .density(1000)
                                            .viscosity(1000)
                                            .rarity(Rarity.COMMON)
                                            .sound(
                                                    SoundActions.BUCKET_FILL,
                                                    SoundEvents.BUCKET_FILL)
                                            .sound(
                                                    SoundActions.BUCKET_EMPTY,
                                                    SoundEvents.BUCKET_EMPTY)) {
                                @Override
                                public void initializeClient(
                                        Consumer<IClientFluidTypeExtensions> consumer) {
                                    ConfectFluidClientExtensions.initializeGrenadine(consumer);
                                }
                            });
    public static final RegistryObject<Source> SOURCE_GRENADINE =
            FLUIDS.register("grenadine", () -> new Source(grenadineProperties()));
    public static final RegistryObject<Flowing> FLOWING_GRENADINE =
            FLUIDS.register("flowing_grenadine", () -> new Flowing(grenadineProperties()));
    public static final RegistryObject<FluidType> CARAMEL_TYPE =
            FLUID_TYPES.register(
                    "caramel",
                    () ->
                            new FluidType(
                                    Properties.create()
                                            .descriptionId("fluid.confect.caramel")
                                            .canSwim(true)
                                            .density(1000)
                                            .viscosity(1000)
                                            .rarity(Rarity.COMMON)
                                            .sound(
                                                    SoundActions.BUCKET_FILL,
                                                    SoundEvents.BUCKET_FILL)
                                            .sound(
                                                    SoundActions.BUCKET_EMPTY,
                                                    SoundEvents.BUCKET_EMPTY)) {
                                @Override
                                public void initializeClient(
                                        Consumer<IClientFluidTypeExtensions> consumer) {
                                    ConfectFluidClientExtensions.initializeCaramel(consumer);
                                }
                            });
    public static final RegistryObject<Source> SOURCE_CARAMEL =
            FLUIDS.register("caramel", () -> new Source(caramelProperties()));
    public static final RegistryObject<Flowing> FLOWING_CARAMEL =
            FLUIDS.register("flowing_caramel", () -> new Flowing(caramelProperties()));
    public static final RegistryObject<FluidType> LIQUID_CHOCOLATE_TYPE =
            FLUID_TYPES.register(
                    "liquid_chocolate",
                    () ->
                            new FluidType(
                                    Properties.create()
                                            .descriptionId("fluid.confect.liquid_chocolate")
                                            .canSwim(true)
                                            .density(1030)
                                            .viscosity(1000)
                                            .temperature(315)
                                            .rarity(Rarity.COMMON)
                                            .sound(
                                                    SoundActions.BUCKET_FILL,
                                                    SoundEvents.BUCKET_FILL)
                                            .sound(
                                                    SoundActions.BUCKET_EMPTY,
                                                    SoundEvents.BUCKET_EMPTY)) {
                                @Override
                                public void initializeClient(
                                        Consumer<IClientFluidTypeExtensions> consumer) {
                                    ConfectFluidClientExtensions.initializeChocolate(consumer);
                                }
                            });
    public static final RegistryObject<Source> SOURCE_LIQUID_CHOCOLATE =
            FLUIDS.register("liquid_chocolate", () -> new Source(liquidChocolateProperties()));
    public static final RegistryObject<Flowing> FLOWING_LIQUID_CHOCOLATE =
            FLUIDS.register(
                    "flowing_liquid_chocolate", () -> new Flowing(liquidChocolateProperties()));
    public static final RegistryObject<FluidType> LIQUID_CANDY_TYPE =
            FLUID_TYPES.register(
                    "liquid_candy",
                    () ->
                            new FluidType(
                                    Properties.create()
                                            .descriptionId("fluid.confect.liquid_candy")
                                            .canSwim(true)
                                            .density(2000)
                                            .viscosity(3000)
                                            .temperature(1000)
                                            .lightLevel(12)
                                            .rarity(Rarity.COMMON)
                                            .sound(
                                                    SoundActions.BUCKET_FILL,
                                                    SoundEvents.BUCKET_FILL)
                                            .sound(
                                                    SoundActions.BUCKET_EMPTY,
                                                    SoundEvents.BUCKET_EMPTY)) {
                                @Override
                                public void initializeClient(
                                        Consumer<IClientFluidTypeExtensions> consumer) {
                                    ConfectFluidClientExtensions.initializeCandy(consumer);
                                }
                            });
    public static final RegistryObject<Source> SOURCE_LIQUID_CANDY =
            FLUIDS.register("liquid_candy", () -> new Source(liquidCandyProperties()));
    public static final RegistryObject<Flowing> FLOWING_LIQUID_CANDY =
            FLUIDS.register("flowing_liquid_candy", () -> new Flowing(liquidCandyProperties()));

    private CCFluids() {}

    public static void register(IEventBus eventBus) {
        FLUID_TYPES.register(eventBus);
        FLUIDS.register(eventBus);
    }

    private static net.minecraftforge.fluids.ForgeFlowingFluid.Properties grenadineProperties() {
        return new net.minecraftforge.fluids.ForgeFlowingFluid.Properties(
                        GRENADINE_TYPE, SOURCE_GRENADINE, FLOWING_GRENADINE)
                .bucket(CCItems.GRENADINE_BUCKET)
                .block(CCBlocks.GRENADINE)
                .slopeFindDistance(4)
                .levelDecreasePerBlock(1)
                .tickRate(5)
                .explosionResistance(100.0F);
    }

    private static net.minecraftforge.fluids.ForgeFlowingFluid.Properties caramelProperties() {
        return new net.minecraftforge.fluids.ForgeFlowingFluid.Properties(
                        CARAMEL_TYPE, SOURCE_CARAMEL, FLOWING_CARAMEL)
                .bucket(CCItems.CARAMEL_BUCKET)
                .block(CCBlocks.CARAMEL)
                .slopeFindDistance(4)
                .levelDecreasePerBlock(1)
                .tickRate(5)
                .explosionResistance(100.0F);
    }

    private static net.minecraftforge.fluids.ForgeFlowingFluid.Properties
            liquidChocolateProperties() {
        return new net.minecraftforge.fluids.ForgeFlowingFluid.Properties(
                        LIQUID_CHOCOLATE_TYPE, SOURCE_LIQUID_CHOCOLATE, FLOWING_LIQUID_CHOCOLATE)
                .bucket(CCItems.LIQUID_CHOCOLATE_BUCKET)
                .block(CCBlocks.LIQUID_CHOCOLATE)
                .slopeFindDistance(4)
                .levelDecreasePerBlock(1)
                .tickRate(5)
                .explosionResistance(100.0F);
    }

    private static net.minecraftforge.fluids.ForgeFlowingFluid.Properties liquidCandyProperties() {
        return new net.minecraftforge.fluids.ForgeFlowingFluid.Properties(
                        LIQUID_CANDY_TYPE, SOURCE_LIQUID_CANDY, FLOWING_LIQUID_CANDY)
                .bucket(CCItems.LIQUID_CANDY_BUCKET)
                .block(CCBlocks.LIQUID_CANDY)
                .slopeFindDistance(4)
                .levelDecreasePerBlock(1)
                .tickRate(30)
                .explosionResistance(100.0F);
    }
}
