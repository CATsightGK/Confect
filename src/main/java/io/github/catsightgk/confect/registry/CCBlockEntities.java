package io.github.catsightgk.confect.registry;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.block.entity.AlchemyTableBlockEntity;
import io.github.catsightgk.confect.block.entity.CandySignBlockEntity;
import io.github.catsightgk.confect.block.entity.DragonEggBlockEntity;
import io.github.catsightgk.confect.block.entity.LicoriceFurnaceBlockEntity;
import io.github.catsightgk.confect.block.entity.MarshmallowChestBlockEntity;
import io.github.catsightgk.confect.block.entity.SugarFactoryBlockEntity;
import java.util.Set;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CCBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Confect.MODID);
    public static final RegistryObject<BlockEntityType<SugarFactoryBlockEntity>> SUGAR_FACTORY =
            BLOCK_ENTITY_TYPES.register(
                    "sugar_factory",
                    () ->
                            new BlockEntityType<>(
                                    SugarFactoryBlockEntity::new,
                                    Set.of(
                                            CCBlocks.SUGAR_FACTORY.get(),
                                            CCBlocks.ADVANCED_SUGAR_FACTORY.get()),
                                    null));
    public static final RegistryObject<BlockEntityType<LicoriceFurnaceBlockEntity>>
            LICORICE_FURNACE =
                    BLOCK_ENTITY_TYPES.register(
                            "licorice_furnace",
                            () ->
                                    new BlockEntityType<>(
                                            LicoriceFurnaceBlockEntity::new,
                                            Set.of(
                                                    CCBlocks.LICORICE_FURNACE.get(),
                                                    CCBlocks.LICORICE_FURNACE_ON.get()),
                                            null));
    public static final RegistryObject<BlockEntityType<AlchemyTableBlockEntity>> ALCHEMY_TABLE =
            BLOCK_ENTITY_TYPES.register(
                    "alchemy_table",
                    () ->
                            new BlockEntityType<>(
                                    AlchemyTableBlockEntity::new,
                                    Set.of(CCBlocks.ALCHEMY_TABLE.get()),
                                    null));
    public static final RegistryObject<BlockEntityType<DragonEggBlockEntity>> DRAGON_EGG =
            BLOCK_ENTITY_TYPES.register(
                    "dragon_egg",
                    () ->
                            new BlockEntityType<>(
                                    DragonEggBlockEntity::new,
                                    Set.of(
                                            CCBlocks.DRAGON_EGG_BLOCK.get(),
                                            CCBlocks.BEETLE_EGG_BLOCK.get()),
                                    null));
    public static final RegistryObject<BlockEntityType<MarshmallowChestBlockEntity>>
            MARSHMALLOW_CHEST =
                    BLOCK_ENTITY_TYPES.register(
                            "marshmallow_chest",
                            () ->
                                    new BlockEntityType<>(
                                            MarshmallowChestBlockEntity::new,
                                            Set.of(
                                                    CCBlocks.MARSHMALLOW_CHEST.get(),
                                                    CCBlocks.MARSHMALLOW_CHEST_DARK.get(),
                                                    CCBlocks.MARSHMALLOW_CHEST_LIGHT.get()),
                                            null));
    public static final RegistryObject<BlockEntityType<SignBlockEntity>> CANDY_SIGN =
            BLOCK_ENTITY_TYPES.register(
                    "candy_sign",
                    () ->
                            new BlockEntityType<>(
                                    CandySignBlockEntity::new,
                                    Set.of(
                                            CCBlocks.MARSHMALLOW_SIGN.get(),
                                            CCBlocks.MARSHMALLOW_WALL_SIGN.get(),
                                            CCBlocks.MARSHMALLOW_SIGN_LIGHT.get(),
                                            CCBlocks.MARSHMALLOW_WALL_SIGN_LIGHT.get(),
                                            CCBlocks.MARSHMALLOW_SIGN_DARK.get(),
                                            CCBlocks.MARSHMALLOW_WALL_SIGN_DARK.get(),
                                            CCBlocks.MILK_CHOCOLATE_SIGN.get(),
                                            CCBlocks.MILK_CHOCOLATE_WALL_SIGN.get(),
                                            CCBlocks.WHITE_CHOCOLATE_SIGN.get(),
                                            CCBlocks.WHITE_CHOCOLATE_WALL_SIGN.get(),
                                            CCBlocks.DARK_CHOCOLATE_SIGN.get(),
                                            CCBlocks.DARK_CHOCOLATE_WALL_SIGN.get()),
                                    null));

    private CCBlockEntities() {}

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITY_TYPES.register(eventBus);
    }
}
