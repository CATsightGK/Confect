package io.github.catsightgk.confect.registry;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.block.AcidMintFlowerBlock;
import io.github.catsightgk.confect.block.AlchemyTableBlock;
import io.github.catsightgk.confect.block.CCPlantBlock;
import io.github.catsightgk.confect.block.CandyBedBlock;
import io.github.catsightgk.confect.block.CandyCropBlock;
import io.github.catsightgk.confect.block.CandyFarmlandBlock;
import io.github.catsightgk.confect.block.CandyLiquidBlock;
import io.github.catsightgk.confect.block.CandyLiquidBlock.Kind;
import io.github.catsightgk.confect.block.CandyPortalBlock;
import io.github.catsightgk.confect.block.CandyStandingSignBlock;
import io.github.catsightgk.confect.block.CandyWallSignBlock;
import io.github.catsightgk.confect.block.CandyWaterlilyBlock;
import io.github.catsightgk.confect.block.CandyWebBlock;
import io.github.catsightgk.confect.block.CandyWorkbenchBlock;
import io.github.catsightgk.confect.block.CandyWorkbenchBlock.CandyWorkbenchTheme;
import io.github.catsightgk.confect.block.CherryBlock;
import io.github.catsightgk.confect.block.CherryLeavesBlock;
import io.github.catsightgk.confect.block.ChewingGumBlock;
import io.github.catsightgk.confect.block.ChewingGumPuddleBlock;
import io.github.catsightgk.confect.block.CottonCandyJukeboxBlock;
import io.github.catsightgk.confect.block.DragonEggBlock;
import io.github.catsightgk.confect.block.DungeonLockBlock;
import io.github.catsightgk.confect.block.DungeonTeleporterBlock;
import io.github.catsightgk.confect.block.FragileGrenadineBlock;
import io.github.catsightgk.confect.block.GelatoScoopBlock;
import io.github.catsightgk.confect.block.JellyBlock;
import io.github.catsightgk.confect.block.LazyParticleTorchBlock;
import io.github.catsightgk.confect.block.LazyParticleTorchBlock.Wall;
import io.github.catsightgk.confect.block.LegacyLeavesBlock;
import io.github.catsightgk.confect.block.LegacyLogBlock;
import io.github.catsightgk.confect.block.LegacyMetadataBlock;
import io.github.catsightgk.confect.block.LegacyMetadataBlock.Plant;
import io.github.catsightgk.confect.block.LegacySaplingBlock;
import io.github.catsightgk.confect.block.LegacyTypeBlock;
import io.github.catsightgk.confect.block.LicoriceFurnaceBlock;
import io.github.catsightgk.confect.block.LollipopBlock;
import io.github.catsightgk.confect.block.LollipopPlantBlock;
import io.github.catsightgk.confect.block.MarshmallowChestBlock;
import io.github.catsightgk.confect.block.MarshmallowChestBlock.Theme;
import io.github.catsightgk.confect.block.MarshmallowRopeBlock;
import io.github.catsightgk.confect.block.MilkCauldronBlock;
import io.github.catsightgk.confect.block.MintPlantBlock;
import io.github.catsightgk.confect.block.NougatHeadBlock;
import io.github.catsightgk.confect.block.PlaceableJellyFoodBlock;
import io.github.catsightgk.confect.block.PorousBiscuitSliceBlock;
import io.github.catsightgk.confect.block.PuddingBlock;
import io.github.catsightgk.confect.block.SameBlockCullBlock;
import io.github.catsightgk.confect.block.SameBlockCullRotatedPillarBlock;
import io.github.catsightgk.confect.block.SeaweedBlock;
import io.github.catsightgk.confect.block.SpikesBlock;
import io.github.catsightgk.confect.block.StaticWaterBlock;
import io.github.catsightgk.confect.block.StrawberryJellyBlock;
import io.github.catsightgk.confect.block.SugarBlock;
import io.github.catsightgk.confect.block.SugarFactoryBlock;
import io.github.catsightgk.confect.block.SweetscapeChocolateBarBlock;
import io.github.catsightgk.confect.block.WaferChocolateSaplingBlock;
import io.github.catsightgk.confect.block.WaferStickBlock;
import io.github.catsightgk.confect.block.WaffleConeBlock;
import java.util.function.Supplier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.GlassBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.OffsetType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CCBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Confect.MODID);
    public static final RegistryObject<Block> PUDDING =
            register(
                    "pudding",
                    () -> new PuddingBlock(wool(MapColor.COLOR_PINK).strength(0.6F).randomTicks()));
    public static final RegistryObject<Block> STRAWBERRY_FILLED_PUDDING_BLOCK =
            register(
                    "strawberry_filled_pudding_block",
                    () -> new Block(wool(MapColor.COLOR_PINK).strength(0.6F)));
    public static final RegistryObject<Block> FLOUR =
            register("flour", () -> new Block(wool(MapColor.SAND).strength(0.6F)));
    public static final RegistryObject<Block> MARSHMALLOW_PLANKS =
            register(
                    "marshmallow_planks",
                    () -> new LegacyMetadataBlock(wood(MapColor.COLOR_PINK).strength(3.0F, 5.0F)));
    public static final RegistryObject<Block> MARSHMALLOW_LOG =
            register(
                    "marshmallow_log",
                    () -> new LegacyLogBlock(wood(MapColor.COLOR_PINK).strength(2.0F)));
    public static final RegistryObject<Block> CANDY_SAPLING =
            register("candy_sapling", () -> new LegacySaplingBlock(plant()));
    public static final RegistryObject<Block> CANDY_FARMLAND =
            register(
                    "candy_farmland",
                    () -> new CandyFarmlandBlock(earth(MapColor.SAND).strength(0.6F)));
    public static final RegistryObject<Block> LICORICE_ORE =
            register("licorice_ore", () -> new Block(stone().requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> MARSHMALLOW_FENCE =
            register(
                    "marshmallow_fence",
                    () -> new FenceBlock(wood(MapColor.COLOR_PINK).strength(3.0F, 5.0F)));
    public static final RegistryObject<Block> MARSHMALLOW_FENCE_DARK =
            register(
                    "marshmallow_fence_dark",
                    () -> new FenceBlock(wood(MapColor.COLOR_BROWN).strength(3.0F, 5.0F)));
    public static final RegistryObject<Block> MARSHMALLOW_FENCE_LIGHT =
            register(
                    "marshmallow_fence_light",
                    () -> new FenceBlock(wood(MapColor.TERRACOTTA_WHITE).strength(3.0F, 5.0F)));
    public static final RegistryObject<Block> MARSHMALLOW_FENCE_GATE =
            register(
                    "marshmallow_fence_gate",
                    () ->
                            new FenceGateBlock(
                                    wood(MapColor.COLOR_PINK).strength(3.0F, 5.0F),
                                    CCWoodTypes.MARSHMALLOW));
    public static final RegistryObject<Block> MARSHMALLOW_FENCE_GATE_DARK =
            register(
                    "marshmallow_fence_gate_dark",
                    () ->
                            new FenceGateBlock(
                                    wood(MapColor.COLOR_BROWN).strength(3.0F, 5.0F),
                                    CCWoodTypes.MARSHMALLOW_DARK));
    public static final RegistryObject<Block> MARSHMALLOW_FENCE_GATE_LIGHT =
            register(
                    "marshmallow_fence_gate_light",
                    () ->
                            new FenceGateBlock(
                                    wood(MapColor.TERRACOTTA_WHITE).strength(3.0F, 5.0F),
                                    CCWoodTypes.MARSHMALLOW_LIGHT));
    public static final RegistryObject<Block> LICORICE_BRICK =
            register("licorice_brick", () -> new Block(stone().strength(3.0F, 5.0F)));
    public static final RegistryObject<Block> LICORICE_BRICK_STAIRS =
            register(
                    "licorice_brick_stairs",
                    () -> stairs(Blocks.STONE.defaultBlockState(), stone().strength(3.0F, 5.0F)));
    public static final RegistryObject<Block> LICORICE_BRICK_SLAB =
            register("licorice_brick_slab", () -> new SlabBlock(stone().strength(3.0F, 5.0F)));
    public static final RegistryObject<Block> LICORICE_BLOCK =
            register(
                    "licorice_block",
                    () -> new Block(metal(MapColor.COLOR_BLACK).strength(5.0F, 10.0F)));
    public static final RegistryObject<Block> POROUS_BISCUIT_SLICE =
            register(
                    "porous_biscuit_slice",
                    () ->
                            new PorousBiscuitSliceBlock(
                                    cookieBlockProperties().strength(0.5F).noOcclusion()));
    public static final RegistryObject<Block> COOKIE_BLOCK =
            register("cookie_block", () -> new Block(cookieBlockProperties()));
    public static final RegistryObject<Block> COOKIE_BLOCK_STAIRS =
            register(
                    "cookie_block_stairs",
                    () -> stairs(COOKIE_BLOCK.get().defaultBlockState(), cookieBlockProperties()));
    public static final RegistryObject<Block> COOKIE_BLOCK_SLAB =
            register("cookie_block_slab", () -> new SlabBlock(cookieBlockProperties()));
    public static final RegistryObject<Block> CANDY_CANE_BLOCK =
            register(
                    "candy_cane_block",
                    () -> new RotatedPillarBlock(wood(MapColor.COLOR_RED).strength(1.0F, 2.0F)));
    public static final RegistryObject<Block> CANDY_CANE_FENCE =
            register(
                    "candy_cane_fence",
                    () -> new FenceBlock(wood(MapColor.COLOR_RED).strength(1.0F, 2.0F)));
    public static final RegistryObject<Block> CANDY_CANE_WALL =
            register(
                    "candy_cane_wall",
                    () -> new WallBlock(wood(MapColor.COLOR_RED).strength(1.0F, 2.0F)));
    public static final RegistryObject<Block> CANDY_CANE_STAIRS =
            register(
                    "candy_cane_stairs",
                    () ->
                            stairs(
                                    Blocks.OAK_PLANKS.defaultBlockState(),
                                    wood(MapColor.COLOR_RED).strength(1.0F, 2.0F)));
    public static final RegistryObject<Block> CANDY_CANE_SLAB =
            register(
                    "candy_cane_slab",
                    () -> new SlabBlock(wood(MapColor.COLOR_RED).strength(1.0F, 2.0F)));
    public static final RegistryObject<Block> JELLY_ORE =
            register("jelly_ore", () -> new Block(stone().requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> STRAWBERRY_JELLY_BLOCK =
            registerNoItem(
                    "strawberry_jelly_block",
                    () ->
                            new StrawberryJellyBlock(
                                    Properties.copy(Blocks.SLIME_BLOCK)
                                            .mapColor(MapColor.COLOR_PINK)
                                            .strength(0.3F)
                                            .sound(SoundType.SLIME_BLOCK)
                                            .noOcclusion(),
                                    () -> CCItems.STRAWBERRY_JELLY.get(),
                                    () -> CCItems.STRAWBERRY_JELLY_SLICE.get(),
                                    () -> CCParticleTypes.STRAWBERRY_JELLY_FRAGMENT.get(),
                                    true));
    public static final RegistryObject<Block> CARAMEL_JELLY_BLOCK =
            registerNoItem(
                    "caramel_jelly_block",
                    () ->
                            new StrawberryJellyBlock(
                                    Properties.copy(Blocks.SLIME_BLOCK)
                                            .mapColor(MapColor.COLOR_ORANGE)
                                            .strength(0.3F)
                                            .sound(SoundType.SLIME_BLOCK)
                                            .noOcclusion(),
                                    () -> CCItems.CARAMEL_JELLY.get(),
                                    () -> CCItems.CARAMEL_JELLY_SLICE.get(),
                                    () -> CCParticleTypes.CARAMEL_JELLY_FRAGMENT.get()));
    public static final RegistryObject<Block> ROYAL_RATIONS_BLOCK =
            registerNoItem(
                    "royal_rations_block",
                    () ->
                            new StrawberryJellyBlock(
                                    Properties.copy(Blocks.SLIME_BLOCK)
                                            .mapColor(MapColor.METAL)
                                            .strength(0.3F)
                                            .sound(SoundType.SLIME_BLOCK)
                                            .noOcclusion(),
                                    () -> CCItems.ROYAL_RATIONS.get(),
                                    () -> CCItems.ROYAL_RATIONS_SLICE.get(),
                                    () -> CCParticleTypes.ROYAL_RATIONS_FRAGMENT.get()));
    public static final RegistryObject<Block> LEMON_JELLY_FOOD =
            registerNoItem(
                    "lemon_jelly_food",
                    () ->
                            new PlaceableJellyFoodBlock(
                                    Properties.copy(Blocks.SLIME_BLOCK)
                                            .mapColor(MapColor.COLOR_YELLOW)
                                            .strength(0.3F)
                                            .sound(SoundType.SLIME_BLOCK)
                                            .noOcclusion(),
                                    () -> CCItems.LEMON_JELLY_SLICE.get(),
                                    () -> CCParticleTypes.LEMON_JELLY_FRAGMENT.get()));
    public static final RegistryObject<Block> RASPBERRY_JELLY_FOOD =
            registerNoItem(
                    "raspberry_jelly_food",
                    () ->
                            new PlaceableJellyFoodBlock(
                                    Properties.copy(Blocks.SLIME_BLOCK)
                                            .mapColor(MapColor.COLOR_RED)
                                            .strength(0.3F)
                                            .sound(SoundType.SLIME_BLOCK)
                                            .noOcclusion(),
                                    () -> CCItems.RASPBERRY_JELLY_SLICE.get(),
                                    () -> CCParticleTypes.RASPBERRY_JELLY_FRAGMENT.get()));
    public static final RegistryObject<Block> MINT_JELLY_FOOD =
            registerNoItem(
                    "mint_jelly_food",
                    () ->
                            new PlaceableJellyFoodBlock(
                                    Properties.copy(Blocks.SLIME_BLOCK)
                                            .mapColor(MapColor.COLOR_LIGHT_GREEN)
                                            .strength(0.3F)
                                            .sound(SoundType.SLIME_BLOCK)
                                            .noOcclusion(),
                                    () -> CCItems.MINT_JELLY_SLICE.get(),
                                    () -> CCParticleTypes.MINT_JELLY_FRAGMENT.get()));
    public static final RegistryObject<Block> TRAMPOJELLY =
            register("trampojelly", () -> new JellyBlock(2.0, jelly()));
    public static final RegistryObject<Block> RED_TRAMPOJELLY =
            register("red_trampojelly", () -> new JellyBlock(4.0, jelly()));
    public static final RegistryObject<Block> JELLY_SHOCK_ABSORBER =
            register("jelly_shock_absorber", () -> new JellyBlock(-1.0, jelly()));
    public static final RegistryObject<Block> LOLLIPOP_BLOCK =
            register("lollipop_block", () -> new LollipopBlock(cropPlant().strength(0.0F, 0.0F)));
    public static final RegistryObject<Block> LOLLIPOP_PLANT =
            register("lollipop_plant", () -> new LollipopPlantBlock(cropPlant().randomTicks()));
    public static final RegistryObject<Block> CARAMEL_BLOCK =
            register(
                    "caramel_block",
                    () -> new Block(metal(MapColor.COLOR_ORANGE).strength(2.0F, 2000.0F)));
    public static final RegistryObject<Block> SUGAR_FACTORY =
            register(
                    "sugar_factory",
                    () -> new SugarFactoryBlock(false, metal(MapColor.METAL).strength(2.0F, 5.0F)));
    public static final RegistryObject<Block> LICORICE_FURNACE =
            register(
                    "licorice_furnace",
                    () -> new LicoriceFurnaceBlock(false, stone().strength(5.0F, 10.0F)));
    public static final RegistryObject<Block> LICORICE_FURNACE_ON =
            registerNoItem(
                    "licorice_furnace_on",
                    () ->
                            new LicoriceFurnaceBlock(
                                    true, stone().strength(5.0F, 10.0F).lightLevel(state -> 14)));
    public static final RegistryObject<CandyPortalBlock> CANDY_PORTAL =
            registerNoItem(
                    "candy_portal",
                    () ->
                            new CandyPortalBlock(
                                    Properties.of()
                                            .mapColor(MapColor.COLOR_PURPLE)
                                            .strength(-1.0F, 3600000.0F)
                                            .lightLevel(state -> 12)
                                            .sound(SoundType.GLASS)
                                            .noCollission()
                                            .noOcclusion()));
    public static final RegistryObject<CandyPortalBlock> LIQUID_CANDY_PORTAL =
            registerNoItem(
                    "liquid_candy_portal",
                    () ->
                            new CandyPortalBlock(
                                    Properties.of()
                                            .mapColor(MapColor.COLOR_PINK)
                                            .strength(-1.0F, 3600000.0F)
                                            .lightLevel(state -> 13)
                                            .sound(SoundType.GLASS)
                                            .noCollission()
                                            .noOcclusion(),
                                    1.0F,
                                    0.45F,
                                    0.78F));
    public static final RegistryObject<Block> SUGAR_BLOCK =
            register(
                    "sugar_block",
                    () ->
                            new SugarBlock(
                                    Properties.copy(Blocks.SAND)
                                            .mapColor(MapColor.SAND)
                                            .strength(0.3F)));
    public static final RegistryObject<Block> SUGAR_BLOCK_STAIRS =
            register(
                    "sugar_block_stairs",
                    () -> stairs(SUGAR_BLOCK.get().defaultBlockState(), sugarBlockProperties()));
    public static final RegistryObject<Block> SUGAR_BLOCK_SLAB =
            register("sugar_block_slab", () -> new SlabBlock(sugarBlockProperties()));
    public static final RegistryObject<Block> SUGAR_BLOCK_WALL =
            register("sugar_block_wall", () -> new WallBlock(sugarBlockProperties()));
    public static final RegistryObject<Block> SUGAR_BRICK =
            register("sugar_brick", () -> new Block(sugarBlockProperties()));
    public static final RegistryObject<Block> SUGAR_BRICK_STAIRS =
            register(
                    "sugar_brick_stairs",
                    () -> stairs(SUGAR_BRICK.get().defaultBlockState(), sugarBlockProperties()));
    public static final RegistryObject<Block> SUGAR_BRICK_SLAB =
            register("sugar_brick_slab", () -> new SlabBlock(sugarBlockProperties()));
    public static final RegistryObject<Block> SUGAR_BRICK_WALL =
            register("sugar_brick_wall", () -> new WallBlock(sugarBlockProperties()));
    public static final RegistryObject<Block> CHOCOLATE_STONE =
            register(
                    "chocolate_stone",
                    () -> new Block(stone().mapColor(MapColor.DIRT).strength(1.5F, 10.0F)));
    public static final RegistryObject<Block> CHOCOLATE_COBBLESTONE =
            register(
                    "chocolate_cobblestone",
                    () -> new Block(stone().mapColor(MapColor.COLOR_BROWN).strength(2.0F, 10.0F)));
    public static final RegistryObject<Block> CHOCOLATE_COBBLESTONE_WALL =
            register(
                    "chocolate_cobblestone_wall",
                    () ->
                            new WallBlock(
                                    stone().mapColor(MapColor.COLOR_BROWN).strength(2.0F, 10.0F)));
    public static final RegistryObject<Block> DRAGIBUS_CROPS =
            registerNoItem(
                    "dragibus_crops",
                    () -> new CandyCropBlock(() -> CCItems.DRAGIBUS.get(), cropPlant()));
    public static final RegistryObject<Block> ROPE_LICORICE =
            register("rope_licorice", () -> new SeaweedBlock(true, plant()));
    public static final RegistryObject<Block> MINT =
            register("mint", () -> new MintPlantBlock(plant().offsetType(OffsetType.NONE)));
    public static final RegistryObject<Block> MARSHMALLOW_WORKBENCH =
            register(
                    "marshmallow_workbench",
                    () ->
                            new CandyWorkbenchBlock(
                                    CandyWorkbenchTheme.MARSHMALLOW,
                                    wood(MapColor.COLOR_PINK).strength(2.5F)));
    public static final RegistryObject<Block> MARSHMALLOW_WORKBENCH_LIGHT =
            register(
                    "marshmallow_workbench_light",
                    () ->
                            new CandyWorkbenchBlock(
                                    CandyWorkbenchTheme.MARSHMALLOW_LIGHT,
                                    wood(MapColor.TERRACOTTA_WHITE).strength(2.5F)));
    public static final RegistryObject<Block> MARSHMALLOW_WORKBENCH_DARK =
            register(
                    "marshmallow_workbench_dark",
                    () ->
                            new CandyWorkbenchBlock(
                                    CandyWorkbenchTheme.MARSHMALLOW_DARK,
                                    wood(MapColor.COLOR_BROWN).strength(2.5F)));
    public static final RegistryObject<Block> MARSHMALLOW_LADDER =
            register(
                    "marshmallow_ladder",
                    () -> new LadderBlock(wood(MapColor.COLOR_PINK).strength(2.5F).noOcclusion()));
    public static final RegistryObject<Block> MARSHMALLOW_ROPE =
            register(
                    "marshmallow_rope",
                    () ->
                            new MarshmallowRopeBlock(
                                    Properties.copy(Blocks.OAK_PLANKS)
                                            .mapColor(MapColor.COLOR_PINK)
                                            .sound(SoundType.WOOL)
                                            .noOcclusion()));
    public static final RegistryObject<Block> MARSHMALLOW_DOOR =
            register(
                    "marshmallow_door",
                    () -> new DoorBlock(oakDoor(MapColor.COLOR_PINK), BlockSetType.OAK));
    public static final RegistryObject<Block> MARSHMALLOW_DOOR_DARK =
            register(
                    "marshmallow_door_dark",
                    () -> new DoorBlock(oakDoor(MapColor.COLOR_BROWN), BlockSetType.OAK));
    public static final RegistryObject<Block> MARSHMALLOW_DOOR_LIGHT =
            register(
                    "marshmallow_door_light",
                    () -> new DoorBlock(oakDoor(MapColor.TERRACOTTA_WHITE), BlockSetType.OAK));
    public static final RegistryObject<Block> MINT_DOOR =
            register(
                    "mint_door",
                    () -> new DoorBlock(oakDoor(MapColor.COLOR_LIGHT_GREEN), BlockSetType.OAK));
    public static final RegistryObject<Block> MILK_CHOCOLATE_DOOR =
            register(
                    "milk_chocolate_door",
                    () -> new DoorBlock(oakDoor(MapColor.COLOR_BROWN), BlockSetType.OAK));
    public static final RegistryObject<Block> WHITE_CHOCOLATE_DOOR =
            register(
                    "white_chocolate_door",
                    () -> new DoorBlock(oakDoor(MapColor.SAND), BlockSetType.OAK));
    public static final RegistryObject<Block> DARK_CHOCOLATE_DOOR =
            register(
                    "dark_chocolate_door",
                    () -> new DoorBlock(oakDoor(MapColor.TERRACOTTA_BROWN), BlockSetType.OAK));
    public static final RegistryObject<Block> MILK_CHOCOLATE_TRAPDOOR =
            register(
                    "milk_chocolate_trapdoor",
                    () -> new TrapDoorBlock(oakTrapdoor(MapColor.COLOR_BROWN), BlockSetType.OAK));
    public static final RegistryObject<Block> WHITE_CHOCOLATE_TRAPDOOR =
            register(
                    "white_chocolate_trapdoor",
                    () -> new TrapDoorBlock(oakTrapdoor(MapColor.SAND), BlockSetType.OAK));
    public static final RegistryObject<Block> DARK_CHOCOLATE_TRAPDOOR =
            register(
                    "dark_chocolate_trapdoor",
                    () ->
                            new TrapDoorBlock(
                                    oakTrapdoor(MapColor.TERRACOTTA_BROWN), BlockSetType.OAK));
    public static final RegistryObject<Block> FRAISE_TAGADA_FLOWER =
            register("fraise_tagada_flower", () -> new Plant(plant()));
    public static final RegistryObject<Block> MARSHMALLOW_CHEST =
            register(
                    "marshmallow_chest",
                    () ->
                            new MarshmallowChestBlock(
                                    Theme.NORMAL,
                                    wood(MapColor.COLOR_PINK).strength(2.5F).noOcclusion()));
    public static final RegistryObject<Block> MARSHMALLOW_CHEST_DARK =
            register(
                    "marshmallow_chest_dark",
                    () ->
                            new MarshmallowChestBlock(
                                    Theme.DARK,
                                    wood(MapColor.COLOR_BROWN).strength(2.5F).noOcclusion()));
    public static final RegistryObject<Block> MARSHMALLOW_CHEST_LIGHT =
            register(
                    "marshmallow_chest_light",
                    () ->
                            new MarshmallowChestBlock(
                                    Theme.LIGHT,
                                    wood(MapColor.TERRACOTTA_WHITE).strength(2.5F).noOcclusion()));
    public static final RegistryObject<Block> HONEY_ORE =
            register(
                    "honey_ore",
                    () -> new Block(stone().strength(3.0F, 5.0F).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> HONEY_TORCH =
            register(
                    "honey_torch",
                    () ->
                            new LazyParticleTorchBlock(
                                    Properties.copy(Blocks.TORCH).lightLevel(state -> 15),
                                    CCParticleTypes.LIQUID_CANDY_FLAME));
    public static final RegistryObject<Block> HONEY_WALL_TORCH =
            registerNoItem(
                    "honey_wall_torch",
                    () ->
                            new Wall(
                                    Properties.copy(Blocks.WALL_TORCH).lightLevel(state -> 15),
                                    CCParticleTypes.LIQUID_CANDY_FLAME));
    public static final RegistryObject<Block> HONEYCOMB_BLOCK =
            register(
                    "honeycomb_block",
                    () -> new Block(stone().mapColor(MapColor.COLOR_YELLOW).strength(2.0F)));
    public static final RegistryObject<Block> MARSHMALLOW_LANTERN =
            register(
                    "marshmallow_lantern",
                    () ->
                            new LanternBlock(
                                    Properties.copy(Blocks.LANTERN)
                                            .mapColor(MapColor.COLOR_PINK)
                                            .lightLevel(state -> 15)));
    public static final RegistryObject<Block> HONEY_LAMP =
            register(
                    "honey_lamp",
                    () ->
                            new Block(
                                    metal(MapColor.COLOR_YELLOW)
                                            .strength(1.0F)
                                            .sound(SoundType.GLASS)
                                            .lightLevel(state -> 15)));
    public static final RegistryObject<Block> HONEY_LANTERN =
            register(
                    "honey_lantern",
                    () ->
                            new LanternBlock(
                                    Properties.copy(Blocks.LANTERN)
                                            .mapColor(MapColor.COLOR_YELLOW)
                                            .lightLevel(state -> 15)));
    public static final RegistryObject<Block> CARAMEL_LAMP =
            register(
                    "caramel_lamp",
                    () ->
                            new LanternBlock(
                                    Properties.copy(Blocks.LANTERN)
                                            .mapColor(MapColor.COLOR_ORANGE)
                                            .lightLevel(state -> 15)));
    public static final RegistryObject<Block> MILK_CAULDRON =
            registerNoItem(
                    "milk_cauldron",
                    () ->
                            new MilkCauldronBlock(
                                    Properties.copy(Blocks.CAULDRON)
                                            .mapColor(MapColor.SNOW)
                                            .noOcclusion()));
    public static final RegistryObject<Block> PEZ_ORE =
            register(
                    "pez_ore",
                    () -> new Block(stone().strength(3.0F, 5.0F).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> PEZ_BLOCK =
            register("pez_block", () -> new Block(metal(MapColor.COLOR_RED).strength(5.0F, 10.0F)));
    public static final RegistryObject<LiquidBlock> CARAMEL =
            registerNoItem(
                    "caramel",
                    () ->
                            new CandyLiquidBlock(
                                    CCFluids.SOURCE_CARAMEL,
                                    liquid(MapColor.COLOR_ORANGE),
                                    Kind.CARAMEL));
    public static final RegistryObject<LiquidBlock> GRENADINE =
            registerNoItem(
                    "grenadine",
                    () ->
                            new CandyLiquidBlock(
                                    CCFluids.SOURCE_GRENADINE,
                                    liquid(MapColor.COLOR_RED),
                                    Kind.GRENADINE));
    public static final RegistryObject<Block> STATIC_WATER =
            registerNoItem(
                    "static_water",
                    () -> new StaticWaterBlock(Properties.copy(Blocks.WATER).noLootTable()));
    public static final RegistryObject<Block> JAW_BREAKER_BLOCK =
            register("jaw_breaker_block", () -> new Block(stone().strength(-1.0F, 6000000.0F)));
    public static final RegistryObject<Block> PURPLE_TRAMPOJELLY =
            register(
                    "purple_trampojelly",
                    () -> new JellyBlock(2.1, jelly().lightLevel(state -> 13)));
    public static final RegistryObject<Block> RASPBERRY_COTTON_CANDY_BLOCK =
            register(
                    "raspberry_cotton_candy_block",
                    () -> new Block(wool(MapColor.COLOR_PINK).strength(0.6F)));
    public static final RegistryObject<Block> JAW_BREAKER_LIGHT =
            register(
                    "jaw_breaker_light",
                    () -> new Block(stone().strength(-1.0F, 6000000.0F).lightLevel(state -> 11)));
    public static final RegistryObject<Block> CRANBERRY_SPIKES =
            register("cranberry_spikes", () -> new SpikesBlock(2, true, spikes()));
    public static final RegistryObject<Block> RASPBERRY_COTTON_CANDY_STAIRS =
            register(
                    "raspberry_cotton_candy_stairs",
                    () ->
                            stairs(
                                    Blocks.WHITE_WOOL.defaultBlockState(),
                                    wool(MapColor.COLOR_PINK).strength(0.6F)));
    public static final RegistryObject<Block> RASPBERRY_COTTON_CANDY_SLAB =
            register(
                    "raspberry_cotton_candy_slab",
                    () -> new SlabBlock(wool(MapColor.COLOR_PINK).strength(3.0F, 5.0F)));
    public static final RegistryObject<Block> COTTON_CANDY_BED_BLOCK =
            register(
                    "cotton_candy_bed_block",
                    () -> new CandyBedBlock(DyeColor.PINK, Blocks.PINK_BED));
    public static final RegistryObject<Block> MINT_BED_BLOCK =
            register("mint_bed_block", () -> new CandyBedBlock(DyeColor.CYAN, Blocks.CYAN_BED));
    public static final RegistryObject<Block> BANANA_SEAWEED_BED_BLOCK =
            register(
                    "banana_seaweed_bed_block",
                    () -> new CandyBedBlock(DyeColor.YELLOW, Blocks.YELLOW_BED));
    public static final RegistryObject<Block> CHEWING_GUM_BED_BLOCK =
            register(
                    "chewing_gum_bed_block",
                    () -> new CandyBedBlock(DyeColor.PURPLE, Blocks.PURPLE_BED));
    public static final RegistryObject<Block> MINT_BLOCK =
            register(
                    "mint_block",
                    () ->
                            new Block(
                                    wool(MapColor.COLOR_LIGHT_GREEN)
                                            .strength(1.0F)
                                            .sound(SoundType.GRASS)));
    public static final RegistryObject<Block> RASPBERRY_BLOCK =
            register(
                    "raspberry_block",
                    () ->
                            new Block(
                                    wool(MapColor.COLOR_RED)
                                            .strength(1.0F)
                                            .sound(SoundType.GRASS)));
    public static final RegistryObject<Block> JELLY_SENTRY_KEY_HOLE =
            register(
                    "jelly_sentry_key_hole",
                    () ->
                            new DungeonLockBlock(
                                    io.github.catsightgk.confect.block.DungeonLockBlock.Kind
                                            .JELLY_SENTRY,
                                    stone().strength(-1.0F, 6000000.0F)));
    public static final RegistryObject<Block> JELLY_BOSS_KEY_HOLE =
            register(
                    "jelly_boss_key_hole",
                    () ->
                            new DungeonLockBlock(
                                    io.github.catsightgk.confect.block.DungeonLockBlock.Kind
                                            .JELLY_BOSS,
                                    stone().strength(-1.0F, 6000000.0F)));
    public static final RegistryObject<Block> SUGAR_SPIKES =
            register("sugar_spikes", () -> new SpikesBlock(4, spikes()));
    public static final RegistryObject<Block> BLOCK_TELEPORTER =
            registerNoItem(
                    "block_teleporter",
                    () ->
                            new DungeonTeleporterBlock(
                                    stone().strength(3.0F, 2000.0F)
                                            .lightLevel(state -> 15)
                                            .noOcclusion()));
    public static final RegistryObject<Block> COTTON_CANDY_WEB =
            register(
                    "cotton_candy_web",
                    () ->
                            new CandyWebBlock(
                                    Properties.copy(Blocks.COBWEB).mapColor(MapColor.COLOR_PINK)));
    public static final RegistryObject<Block> CHERRY_BLOCK =
            registerNoItem(
                    "cherry_block",
                    () -> new CherryBlock(wood(MapColor.COLOR_RED).strength(0.2F).noOcclusion()));
    public static final RegistryObject<Block> BANANA_SEAWEED =
            register("banana_seaweed", () -> new SeaweedBlock(false, plant()));
    public static final RegistryObject<Block> NOUGAT_ORE =
            register(
                    "nougat_ore",
                    () -> new Block(stone().strength(3.0F, 5.0F).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> ADVANCED_SUGAR_FACTORY =
            register(
                    "advanced_sugar_factory",
                    () -> new SugarFactoryBlock(true, metal(MapColor.METAL).strength(2.0F, 5.0F)));
    public static final RegistryObject<Block> ACID_MINT_FLOWER =
            register("acid_mint_flower", () -> new AcidMintFlowerBlock(plant()));
    public static final RegistryObject<Block> NOUGAT_BLOCK =
            register("nougat_block", () -> new Block(metal(MapColor.COLOR_BROWN).strength(1.0F)));
    public static final RegistryObject<Block> NOUGAT_BLOCK_STAIRS =
            register(
                    "nougat_block_stairs",
                    () ->
                            stairs(
                                    NOUGAT_BLOCK.get().defaultBlockState(),
                                    metal(MapColor.COLOR_BROWN).strength(1.0F)));
    public static final RegistryObject<Block> NOUGAT_BLOCK_SLAB =
            register(
                    "nougat_block_slab",
                    () -> new SlabBlock(metal(MapColor.COLOR_BROWN).strength(1.0F)));
    public static final RegistryObject<Block> CHISELED_NOUGAT_BLOCK =
            register(
                    "chiseled_nougat_block",
                    () -> new Block(metal(MapColor.COLOR_BROWN).strength(1.0F)));
    public static final RegistryObject<Block> SQUARE_PATTERN_NOUGAT_BLOCK =
            register(
                    "square_pattern_nougat_block",
                    () -> new Block(metal(MapColor.COLOR_BROWN).strength(1.0F)));
    public static final RegistryObject<Block> NOUGAT_HEAD =
            register(
                    "nougat_head",
                    () -> new NougatHeadBlock(metal(MapColor.COLOR_BROWN).strength(1.0F)));
    public static final RegistryObject<Block> BANANA_BLOCK =
            register(
                    "banana_block",
                    () ->
                            new Block(
                                    wool(MapColor.COLOR_YELLOW)
                                            .strength(1.0F)
                                            .sound(SoundType.GRASS)));
    public static final RegistryObject<Block> CHEWING_GUM_BLOCK =
            register(
                    "chewing_gum_block",
                    () ->
                            new ChewingGumBlock(
                                    jelly().mapColor(MapColor.COLOR_PINK)
                                            .strength(1.0F)
                                            .noOcclusion()));
    public static final RegistryObject<Block> CHEWING_GUM_PUDDLE =
            register(
                    "chewing_gum_puddle",
                    () ->
                            new ChewingGumPuddleBlock(
                                    jelly().mapColor(MapColor.COLOR_PINK)
                                            .strength(1.0F)
                                            .noCollission()
                                            .noOcclusion()));
    public static final RegistryObject<Block> ALCHEMY_TABLE =
            register(
                    "alchemy_table",
                    () ->
                            new AlchemyTableBlock(
                                    stone().mapColor(MapColor.COLOR_BROWN)
                                            .strength(1.0F)
                                            .sound(SoundType.METAL)
                                            .noOcclusion()));
    public static final RegistryObject<Block> MARSHMALLOW_FLOWER_BLOCK =
            register(
                    "marshmallow_flower_block",
                    () -> new CandyWaterlilyBlock(true, lilyPad(MapColor.COLOR_PINK)));
    public static final RegistryObject<Block> GRENADINE_BLOCK =
            register(
                    "grenadine_block",
                    () -> new GlassBlock(glass(MapColor.COLOR_RED).strength(1.0F)));
    public static final RegistryObject<Block> FRAGILE_GRENADINE_BLOCK =
            registerNoItem(
                    "fragile_grenadine_block",
                    () ->
                            new FragileGrenadineBlock(
                                    glass(MapColor.COLOR_RED)
                                            .strength(0.25F)
                                            .randomTicks()
                                            .noLootTable()));
    public static final RegistryObject<Block> ICE_CREAM =
            register(
                    "ice_cream",
                    () ->
                            new LegacyTypeBlock(
                                    Properties.copy(Blocks.SNOW_BLOCK)
                                            .mapColor(MapColor.SNOW)
                                            .strength(1.0F),
                                    3));
    public static final RegistryObject<Block> DRAGON_EGG_BLOCK =
            register(
                    "dragon_egg_block",
                    () ->
                            new DragonEggBlock(
                                    stone().mapColor(MapColor.COLOR_BLUE)
                                            .strength(3.0F, 15.0F)
                                            .noOcclusion()));
    public static final RegistryObject<Block> BEETLE_EGG_BLOCK =
            register(
                    "beetle_egg_block",
                    () ->
                            new DragonEggBlock(
                                    stone().mapColor(MapColor.COLOR_PURPLE)
                                            .strength(3.0F, 15.0F)
                                            .noOcclusion()));
    public static final RegistryObject<Block> SUGAR_ESSENCE_FLOWER =
            register("sugar_essence_flower", () -> new Plant(plant()));
    public static final RegistryObject<Block> MARSHMALLOW_PLANKS_DARK =
            register(
                    "marshmallow_planks_dark",
                    () -> new Block(wood(MapColor.COLOR_BROWN).strength(3.0F, 5.0F)));
    public static final RegistryObject<Block> MARSHMALLOW_PLANKS_LIGHT =
            register(
                    "marshmallow_planks_light",
                    () -> new Block(wood(MapColor.TERRACOTTA_WHITE).strength(3.0F, 5.0F)));
    public static final RegistryObject<Block> MARSHMALLOW_LOG_DARK =
            register(
                    "marshmallow_log_dark",
                    () -> new LegacyLogBlock(wood(MapColor.COLOR_BROWN).strength(2.0F)));
    public static final RegistryObject<Block> MARSHMALLOW_LOG_LIGHT =
            register(
                    "marshmallow_log_light",
                    () -> new LegacyLogBlock(wood(MapColor.TERRACOTTA_WHITE).strength(2.0F)));
    public static final RegistryObject<CandyStandingSignBlock> MARSHMALLOW_SIGN =
            registerNoItem(
                    "marshmallow_sign",
                    () ->
                            new CandyStandingSignBlock(
                                    Properties.copy(Blocks.OAK_SIGN).mapColor(MapColor.COLOR_PINK),
                                    CCWoodTypes.MARSHMALLOW));
    public static final RegistryObject<CandyWallSignBlock> MARSHMALLOW_WALL_SIGN =
            registerNoItem(
                    "marshmallow_wall_sign",
                    () ->
                            new CandyWallSignBlock(
                                    Properties.copy(Blocks.OAK_WALL_SIGN)
                                            .mapColor(MapColor.COLOR_PINK)
                                            .dropsLike(MARSHMALLOW_SIGN.get()),
                                    CCWoodTypes.MARSHMALLOW));
    public static final RegistryObject<CandyStandingSignBlock> MARSHMALLOW_SIGN_LIGHT =
            registerNoItem(
                    "marshmallow_sign_light",
                    () ->
                            new CandyStandingSignBlock(
                                    Properties.copy(Blocks.OAK_SIGN)
                                            .mapColor(MapColor.TERRACOTTA_WHITE),
                                    CCWoodTypes.MARSHMALLOW_LIGHT));
    public static final RegistryObject<CandyWallSignBlock> MARSHMALLOW_WALL_SIGN_LIGHT =
            registerNoItem(
                    "marshmallow_wall_sign_light",
                    () ->
                            new CandyWallSignBlock(
                                    Properties.copy(Blocks.OAK_WALL_SIGN)
                                            .mapColor(MapColor.TERRACOTTA_WHITE)
                                            .dropsLike(MARSHMALLOW_SIGN_LIGHT.get()),
                                    CCWoodTypes.MARSHMALLOW_LIGHT));
    public static final RegistryObject<CandyStandingSignBlock> MARSHMALLOW_SIGN_DARK =
            registerNoItem(
                    "marshmallow_sign_dark",
                    () ->
                            new CandyStandingSignBlock(
                                    Properties.copy(Blocks.OAK_SIGN).mapColor(MapColor.COLOR_BROWN),
                                    CCWoodTypes.MARSHMALLOW_DARK));
    public static final RegistryObject<CandyWallSignBlock> MARSHMALLOW_WALL_SIGN_DARK =
            registerNoItem(
                    "marshmallow_wall_sign_dark",
                    () ->
                            new CandyWallSignBlock(
                                    Properties.copy(Blocks.OAK_WALL_SIGN)
                                            .mapColor(MapColor.COLOR_BROWN)
                                            .dropsLike(MARSHMALLOW_SIGN_DARK.get()),
                                    CCWoodTypes.MARSHMALLOW_DARK));
    public static final RegistryObject<CandyStandingSignBlock> MILK_CHOCOLATE_SIGN =
            registerNoItem(
                    "milk_chocolate_sign",
                    () ->
                            new CandyStandingSignBlock(
                                    Properties.copy(Blocks.OAK_SIGN).mapColor(MapColor.COLOR_BROWN),
                                    CCWoodTypes.MILK_CHOCOLATE));
    public static final RegistryObject<CandyWallSignBlock> MILK_CHOCOLATE_WALL_SIGN =
            registerNoItem(
                    "milk_chocolate_wall_sign",
                    () ->
                            new CandyWallSignBlock(
                                    Properties.copy(Blocks.OAK_WALL_SIGN)
                                            .mapColor(MapColor.COLOR_BROWN)
                                            .dropsLike(MILK_CHOCOLATE_SIGN.get()),
                                    CCWoodTypes.MILK_CHOCOLATE));
    public static final RegistryObject<CandyStandingSignBlock> WHITE_CHOCOLATE_SIGN =
            registerNoItem(
                    "white_chocolate_sign",
                    () ->
                            new CandyStandingSignBlock(
                                    Properties.copy(Blocks.OAK_SIGN).mapColor(MapColor.SAND),
                                    CCWoodTypes.WHITE_CHOCOLATE));
    public static final RegistryObject<CandyWallSignBlock> WHITE_CHOCOLATE_WALL_SIGN =
            registerNoItem(
                    "white_chocolate_wall_sign",
                    () ->
                            new CandyWallSignBlock(
                                    Properties.copy(Blocks.OAK_WALL_SIGN)
                                            .mapColor(MapColor.SAND)
                                            .dropsLike(WHITE_CHOCOLATE_SIGN.get()),
                                    CCWoodTypes.WHITE_CHOCOLATE));
    public static final RegistryObject<CandyStandingSignBlock> DARK_CHOCOLATE_SIGN =
            registerNoItem(
                    "dark_chocolate_sign",
                    () ->
                            new CandyStandingSignBlock(
                                    Properties.copy(Blocks.OAK_SIGN)
                                            .mapColor(MapColor.TERRACOTTA_BROWN),
                                    CCWoodTypes.DARK_CHOCOLATE));
    public static final RegistryObject<CandyWallSignBlock> DARK_CHOCOLATE_WALL_SIGN =
            registerNoItem(
                    "dark_chocolate_wall_sign",
                    () ->
                            new CandyWallSignBlock(
                                    Properties.copy(Blocks.OAK_WALL_SIGN)
                                            .mapColor(MapColor.TERRACOTTA_BROWN)
                                            .dropsLike(DARK_CHOCOLATE_SIGN.get()),
                                    CCWoodTypes.DARK_CHOCOLATE));
    public static final RegistryObject<Block> CANDY_LEAVES =
            register("candy_leaves", () -> new LegacyLeavesBlock(leaves(MapColor.COLOR_BROWN)));
    public static final RegistryObject<Block> CANDY_LEAVES_DARK =
            register(
                    "candy_leaves_dark", () -> new LegacyLeavesBlock(leaves(MapColor.COLOR_BROWN)));
    public static final RegistryObject<Block> CANDY_LEAVES_LIGHT =
            register(
                    "candy_leaves_light",
                    () -> new LegacyLeavesBlock(leaves(MapColor.TERRACOTTA_WHITE)));
    public static final RegistryObject<Block> CANDY_LEAVES_CHERRY =
            register(
                    "candy_leaves_cherry",
                    () -> new CherryLeavesBlock(leaves(MapColor.COLOR_RED).randomTicks()));
    public static final RegistryObject<Block> CANDY_LEAVES_ENCHANT =
            register(
                    "candy_leaves_enchant",
                    () -> new LegacyLeavesBlock(leaves(MapColor.COLOR_PURPLE)));
    public static final RegistryObject<Block> CREAM_LEAVES =
            register(
                    "cream_leaves", () -> new LegacyLeavesBlock(leaves(MapColor.TERRACOTTA_WHITE)));
    public static final RegistryObject<Block> PINK_CREAM_LEAVES =
            register("pink_cream_leaves", () -> new LegacyLeavesBlock(leaves(MapColor.COLOR_PINK)));
    public static final RegistryObject<Block> MATCHA_CREAM_LEAVES =
            register(
                    "matcha_cream_leaves",
                    () -> new LegacyLeavesBlock(leaves(MapColor.COLOR_LIGHT_GREEN)));
    public static final RegistryObject<Block> CANDY_SAPLING_DARK =
            register("candy_sapling_dark", () -> new LegacySaplingBlock(plant()));
    public static final RegistryObject<Block> CANDY_SAPLING_LIGHT =
            register("candy_sapling_light", () -> new LegacySaplingBlock(plant()));
    public static final RegistryObject<Block> CANDY_SAPLING_CHERRY =
            register("candy_sapling_cherry", () -> new LegacySaplingBlock(plant()));
    public static final RegistryObject<Block> SWEET_GRASS_PINK =
            register("sweet_grass_pink", () -> new Plant(plant()));
    public static final RegistryObject<Block> SWEET_GRASS_PALE =
            register("sweet_grass_pale", () -> new Plant(plant()));
    public static final RegistryObject<Block> SWEET_GRASS_YELLOW =
            register("sweet_grass_yellow", () -> new Plant(plant()));
    public static final RegistryObject<Block> SWEET_GRASS_RED =
            register("sweet_grass_red", () -> new Plant(plant()));
    public static final RegistryObject<Block> COFFEE_CREAM_FERN =
            register("coffee_cream_fern", () -> new Plant(plant()));
    public static final RegistryObject<Block> MATCHA_CREAM_GRASS =
            register("matcha_cream_grass", () -> new Plant(plant()));
    public static final RegistryObject<Block> SAKURA_CREAM_GRASS =
            register("sakura_cream_grass", () -> new Plant(plant()));
    public static final RegistryObject<Block> MARSHMALLOW_STAIRS =
            register(
                    "marshmallow_stairs",
                    () ->
                            stairs(
                                    Blocks.OAK_PLANKS.defaultBlockState(),
                                    wood(MapColor.COLOR_PINK).strength(3.0F, 5.0F)));
    public static final RegistryObject<Block> DARK_MARSHMALLOW_STAIRS =
            register(
                    "dark_marshmallow_stairs",
                    () ->
                            stairs(
                                    Blocks.OAK_PLANKS.defaultBlockState(),
                                    wood(MapColor.COLOR_BROWN).strength(3.0F, 5.0F)));
    public static final RegistryObject<Block> LIGHT_MARSHMALLOW_STAIRS =
            register(
                    "light_marshmallow_stairs",
                    () ->
                            stairs(
                                    Blocks.OAK_PLANKS.defaultBlockState(),
                                    wood(MapColor.TERRACOTTA_WHITE).strength(3.0F, 5.0F)));
    public static final RegistryObject<Block> MARSHMALLOW_SLAB =
            register(
                    "marshmallow_slab",
                    () -> new SlabBlock(wood(MapColor.COLOR_PINK).strength(3.0F, 5.0F)));
    public static final RegistryObject<Block> DARK_MARSHMALLOW_SLAB =
            register(
                    "dark_marshmallow_slab",
                    () -> new SlabBlock(wood(MapColor.COLOR_BROWN).strength(3.0F, 5.0F)));
    public static final RegistryObject<Block> LIGHT_MARSHMALLOW_SLAB =
            register(
                    "light_marshmallow_slab",
                    () -> new SlabBlock(wood(MapColor.TERRACOTTA_WHITE).strength(3.0F, 5.0F)));
    public static final RegistryObject<Block> MARSHMALLOW_TRAPDOOR =
            register(
                    "marshmallow_trapdoor",
                    () -> new TrapDoorBlock(oakTrapdoor(MapColor.COLOR_PINK), BlockSetType.OAK));
    public static final RegistryObject<Block> MARSHMALLOW_TRAPDOOR_DARK =
            register(
                    "marshmallow_trapdoor_dark",
                    () -> new TrapDoorBlock(oakTrapdoor(MapColor.COLOR_BROWN), BlockSetType.OAK));
    public static final RegistryObject<Block> MARSHMALLOW_TRAPDOOR_LIGHT =
            register(
                    "marshmallow_trapdoor_light",
                    () ->
                            new TrapDoorBlock(
                                    oakTrapdoor(MapColor.TERRACOTTA_WHITE), BlockSetType.OAK));
    public static final RegistryObject<Block> YELLOW_TRAMPOJELLY =
            register(
                    "yellow_trampojelly",
                    () -> new JellyBlock(1.0, jelly().mapColor(MapColor.COLOR_YELLOW)));
    public static final RegistryObject<Block> CARAMEL_BRICK =
            register(
                    "caramel_brick",
                    () -> new Block(metal(MapColor.COLOR_ORANGE).strength(2.0F, 2000.0F)));
    public static final RegistryObject<Block> CARAMEL_BRICK_STAIRS =
            register(
                    "caramel_brick_stairs",
                    () ->
                            stairs(
                                    Blocks.IRON_BLOCK.defaultBlockState(),
                                    metal(MapColor.COLOR_ORANGE).strength(2.0F, 2000.0F)));
    public static final RegistryObject<Block> CARAMEL_BRICK_SLAB =
            register(
                    "caramel_brick_slab",
                    () -> new SlabBlock(metal(MapColor.COLOR_ORANGE).strength(2.0F, 2000.0F)));
    public static final RegistryObject<Block> CHOCOLATE_STONE_STAIRS =
            register(
                    "chocolate_stone_stairs",
                    () ->
                            stairs(
                                    Blocks.STONE.defaultBlockState(),
                                    stone().mapColor(MapColor.DIRT).strength(1.5F, 10.0F)));
    public static final RegistryObject<Block> CHOCOLATE_STONE_SLAB =
            register(
                    "chocolate_stone_slab",
                    () -> new SlabBlock(stone().mapColor(MapColor.DIRT).strength(1.5F, 10.0F)));
    public static final RegistryObject<Block> CHOCOLATE_COBBLESTONE_STAIRS =
            register(
                    "chocolate_cobblestone_stairs",
                    () ->
                            stairs(
                                    Blocks.COBBLESTONE.defaultBlockState(),
                                    stone().mapColor(MapColor.COLOR_BROWN).strength(2.0F, 10.0F)));
    public static final RegistryObject<Block> CHOCOLATE_COBBLESTONE_SLAB =
            register(
                    "chocolate_cobblestone_slab",
                    () ->
                            new SlabBlock(
                                    stone().mapColor(MapColor.COLOR_BROWN).strength(2.0F, 10.0F)));
    public static final RegistryObject<Block> MARSHMALLOW_SLICE =
            register(
                    "marshmallow_slice",
                    () -> new CandyWaterlilyBlock(false, lilyPad(MapColor.COLOR_PINK)));
    public static final RegistryObject<Block> COTTON_CANDY_JUKEBOX =
            register(
                    "cotton_candy_jukebox",
                    () ->
                            new CottonCandyJukeboxBlock(
                                    wood(MapColor.COLOR_PINK).strength(2.0F, 6.0F)));
    public static final RegistryObject<Block> SUGUARD_SENTRY_KEY_HOLE =
            register(
                    "suguard_sentry_key_hole",
                    () ->
                            new DungeonLockBlock(
                                    io.github.catsightgk.confect.block.DungeonLockBlock.Kind
                                            .SUGUARD_SENTRY,
                                    stone().strength(-1.0F, 6000000.0F)));
    public static final RegistryObject<Block> SUGUARD_BOSS_KEY_HOLE =
            register(
                    "suguard_boss_key_hole",
                    () ->
                            new DungeonLockBlock(
                                    io.github.catsightgk.confect.block.DungeonLockBlock.Kind
                                            .SUGUARD_BOSS,
                                    stone().strength(-1.0F, 6000000.0F)));
    public static final RegistryObject<Block> CARAMEL_GLASS =
            register(
                    "caramel_glass",
                    () -> new GlassBlock(glass(MapColor.COLOR_ORANGE).strength(0.3F)));
    public static final RegistryObject<Block> CARAMEL_GLASS_ROUND =
            register(
                    "caramel_glass_round",
                    () -> new GlassBlock(glass(MapColor.COLOR_ORANGE).strength(0.5F)));
    public static final RegistryObject<Block> CARAMEL_GLASS_DIAMOND =
            register(
                    "caramel_glass_diamond",
                    () -> new GlassBlock(glass(MapColor.COLOR_ORANGE).strength(0.7F)));
    public static final RegistryObject<Block> CARAMEL_PANE =
            register(
                    "caramel_pane",
                    () -> new IronBarsBlock(glass(MapColor.COLOR_ORANGE).strength(0.3F)));
    public static final RegistryObject<Block> CARAMEL_PANE_ROUND =
            register(
                    "caramel_pane_round",
                    () -> new IronBarsBlock(glass(MapColor.COLOR_ORANGE).strength(0.5F)));
    public static final RegistryObject<Block> CARAMEL_PANE_DIAMOND =
            register(
                    "caramel_pane_diamond",
                    () -> new IronBarsBlock(glass(MapColor.COLOR_ORANGE).strength(0.7F)));
    public static final RegistryObject<Block> DARK_CARAMEL_GLASS =
            register(
                    "dark_caramel_glass",
                    () -> new GlassBlock(glass(MapColor.COLOR_BROWN).strength(0.3F)));
    public static final RegistryObject<Block> DARK_CARAMEL_GLASS_ROUND =
            register(
                    "dark_caramel_glass_round",
                    () -> new GlassBlock(glass(MapColor.COLOR_BROWN).strength(0.5F)));
    public static final RegistryObject<Block> DARK_CARAMEL_GLASS_DIAMOND =
            register(
                    "dark_caramel_glass_diamond",
                    () -> new GlassBlock(glass(MapColor.COLOR_BROWN).strength(0.7F)));
    public static final RegistryObject<Block> DARK_CARAMEL_PANE =
            register(
                    "dark_caramel_pane",
                    () -> new IronBarsBlock(glass(MapColor.COLOR_BROWN).strength(0.3F)));
    public static final RegistryObject<Block> DARK_CARAMEL_PANE_ROUND =
            register(
                    "dark_caramel_pane_round",
                    () -> new IronBarsBlock(glass(MapColor.COLOR_BROWN).strength(0.5F)));
    public static final RegistryObject<Block> DARK_CARAMEL_PANE_DIAMOND =
            register(
                    "dark_caramel_pane_diamond",
                    () -> new IronBarsBlock(glass(MapColor.COLOR_BROWN).strength(0.7F)));
    public static final RegistryObject<Block> HONEY_GLASS =
            register(
                    "honey_glass",
                    () -> new GlassBlock(glass(MapColor.COLOR_YELLOW).strength(0.3F)));
    public static final RegistryObject<Block> HONEY_GLASS_ROUND =
            register(
                    "honey_glass_round",
                    () -> new GlassBlock(glass(MapColor.COLOR_YELLOW).strength(0.5F)));
    public static final RegistryObject<Block> HONEY_GLASS_DIAMOND =
            register(
                    "honey_glass_diamond",
                    () -> new GlassBlock(glass(MapColor.COLOR_YELLOW).strength(0.7F)));
    public static final RegistryObject<Block> HONEY_PANE =
            register(
                    "honey_pane",
                    () -> new IronBarsBlock(glass(MapColor.COLOR_YELLOW).strength(0.3F)));
    public static final RegistryObject<Block> HONEY_PANE_ROUND =
            register(
                    "honey_pane_round",
                    () -> new IronBarsBlock(glass(MapColor.COLOR_YELLOW).strength(0.5F)));
    public static final RegistryObject<Block> HONEY_PANE_DIAMOND =
            register(
                    "honey_pane_diamond",
                    () -> new IronBarsBlock(glass(MapColor.COLOR_YELLOW).strength(0.7F)));

    public static final RegistryObject<Block> STRAWBERRY_ICE_CREAM =
            register(
                    "strawberry_ice_cream",
                    () ->
                            new Block(
                                    Properties.copy(Blocks.SAND)
                                            .mapColor(MapColor.COLOR_RED)
                                            .strength(1.0F)));
    public static final RegistryObject<Block> MINT_ICE_CREAM =
            register(
                    "mint_ice_cream",
                    () ->
                            new Block(
                                    Properties.copy(Blocks.SAND)
                                            .mapColor(MapColor.COLOR_LIGHT_GREEN)
                                            .strength(1.0F)));
    public static final RegistryObject<Block> BLUEBERRY_ICE_CREAM =
            register(
                    "blueberry_ice_cream",
                    () ->
                            new Block(
                                    Properties.copy(Blocks.SAND)
                                            .mapColor(MapColor.COLOR_BLUE)
                                            .strength(1.0F)));
    public static final RegistryObject<Block> CHOCOLATE_ICE_CREAM =
            register(
                    "chocolate_ice_cream",
                    () ->
                            new Block(
                                    Properties.copy(Blocks.SAND)
                                            .mapColor(MapColor.COLOR_BROWN)
                                            .strength(1.0F)));
    public static final RegistryObject<Block> BANANA_ICE_CREAM =
            register(
                    "banana_ice_cream",
                    () ->
                            new Block(
                                    Properties.copy(Blocks.SAND)
                                            .mapColor(MapColor.COLOR_YELLOW)
                                            .strength(1.0F)));
    public static final RegistryObject<Block> GELATO_SCOOP_STRAWBERRY =
            register(
                    "gelato_scoop_strawberry",
                    () ->
                            new GelatoScoopBlock(
                                    Properties.copy(Blocks.SNOW_BLOCK)
                                            .mapColor(MapColor.COLOR_PINK)
                                            .strength(0.7F)
                                            .noOcclusion()));
    public static final RegistryObject<Block> GELATO_SCOOP_RASPBERRY =
            register(
                    "gelato_scoop_raspberry",
                    () ->
                            new GelatoScoopBlock(
                                    Properties.copy(Blocks.SNOW_BLOCK)
                                            .mapColor(MapColor.COLOR_RED)
                                            .strength(0.7F)
                                            .noOcclusion()));
    public static final RegistryObject<Block> GELATO_SCOOP_CHOCOLATE =
            register(
                    "gelato_scoop_chocolate",
                    () ->
                            new GelatoScoopBlock(
                                    Properties.copy(Blocks.SNOW_BLOCK)
                                            .mapColor(MapColor.COLOR_BROWN)
                                            .strength(0.7F)
                                            .noOcclusion()));
    public static final RegistryObject<Block> GELATO_SCOOP_MATCHA =
            register(
                    "gelato_scoop_matcha",
                    () ->
                            new GelatoScoopBlock(
                                    Properties.copy(Blocks.SNOW_BLOCK)
                                            .mapColor(MapColor.COLOR_LIGHT_GREEN)
                                            .strength(0.7F)
                                            .noOcclusion()));
    public static final RegistryObject<Block> STRAWBERRY_ICE_CREAM_STAIRS =
            register(
                    "strawberry_ice_cream_stairs",
                    () ->
                            stairs(
                                    Blocks.SNOW_BLOCK.defaultBlockState(),
                                    Properties.copy(Blocks.SNOW_BLOCK)
                                            .mapColor(MapColor.COLOR_RED)
                                            .strength(1.0F)));
    public static final RegistryObject<Block> MINT_ICE_CREAM_STAIRS =
            register(
                    "mint_ice_cream_stairs",
                    () ->
                            stairs(
                                    Blocks.SNOW_BLOCK.defaultBlockState(),
                                    Properties.copy(Blocks.SNOW_BLOCK)
                                            .mapColor(MapColor.COLOR_LIGHT_GREEN)
                                            .strength(1.0F)));
    public static final RegistryObject<Block> BLUEBERRY_ICE_CREAM_STAIRS =
            register(
                    "blueberry_ice_cream_stairs",
                    () ->
                            stairs(
                                    Blocks.SNOW_BLOCK.defaultBlockState(),
                                    Properties.copy(Blocks.SNOW_BLOCK)
                                            .mapColor(MapColor.COLOR_BLUE)
                                            .strength(1.0F)));
    public static final RegistryObject<Block> CHOCOLATE_ICE_CREAM_STAIRS =
            register(
                    "chocolate_ice_cream_stairs",
                    () ->
                            stairs(
                                    Blocks.SNOW_BLOCK.defaultBlockState(),
                                    Properties.copy(Blocks.SNOW_BLOCK)
                                            .mapColor(MapColor.COLOR_BROWN)
                                            .strength(1.0F)));
    public static final RegistryObject<Block> BANANA_ICE_CREAM_STAIRS =
            register(
                    "banana_ice_cream_stairs",
                    () ->
                            stairs(
                                    Blocks.SNOW_BLOCK.defaultBlockState(),
                                    Properties.copy(Blocks.SNOW_BLOCK)
                                            .mapColor(MapColor.COLOR_YELLOW)
                                            .strength(1.0F)));
    public static final RegistryObject<Block> ICE_CREAM_STAIRS =
            register(
                    "ice_cream_stairs",
                    () ->
                            stairs(
                                    Blocks.SNOW_BLOCK.defaultBlockState(),
                                    Properties.copy(Blocks.SNOW_BLOCK).strength(1.0F)));
    public static final RegistryObject<Block> STRAWBERRY_ICE_CREAM_SLAB =
            register(
                    "strawberry_ice_cream_slab",
                    () ->
                            new SlabBlock(
                                    Properties.copy(Blocks.SNOW_BLOCK)
                                            .mapColor(MapColor.COLOR_RED)
                                            .strength(1.0F)));
    public static final RegistryObject<Block> MINT_ICE_CREAM_SLAB =
            register(
                    "mint_ice_cream_slab",
                    () ->
                            new SlabBlock(
                                    Properties.copy(Blocks.SNOW_BLOCK)
                                            .mapColor(MapColor.COLOR_LIGHT_GREEN)
                                            .strength(1.0F)));
    public static final RegistryObject<Block> BLUEBERRY_ICE_CREAM_SLAB =
            register(
                    "blueberry_ice_cream_slab",
                    () ->
                            new SlabBlock(
                                    Properties.copy(Blocks.SNOW_BLOCK)
                                            .mapColor(MapColor.COLOR_BLUE)
                                            .strength(1.0F)));
    public static final RegistryObject<Block> CHOCOLATE_ICE_CREAM_SLAB =
            register(
                    "chocolate_ice_cream_slab",
                    () ->
                            new SlabBlock(
                                    Properties.copy(Blocks.SNOW_BLOCK)
                                            .mapColor(MapColor.COLOR_BROWN)
                                            .strength(1.0F)));
    public static final RegistryObject<Block> BANANA_ICE_CREAM_SLAB =
            register(
                    "banana_ice_cream_slab",
                    () ->
                            new SlabBlock(
                                    Properties.copy(Blocks.SNOW_BLOCK)
                                            .mapColor(MapColor.COLOR_YELLOW)
                                            .strength(1.0F)));
    public static final RegistryObject<Block> ICE_CREAM_SLAB =
            register(
                    "ice_cream_slab",
                    () -> new SlabBlock(Properties.copy(Blocks.SNOW_BLOCK).strength(1.0F)));
    public static final RegistryObject<Block> WAFER_STICK_BLOCK =
            register(
                    "wafer_stick_block",
                    () ->
                            new WaferStickBlock(
                                    wood(MapColor.TERRACOTTA_ORANGE).strength(0.9F).noOcclusion()));
    public static final RegistryObject<Block> WAFFLE_WAFER =
            register("waffle_wafer", () -> new Block(cookieBlockProperties().strength(0.9F)));
    public static final RegistryObject<Block> WAFFLE_CONE =
            register(
                    "waffle_cone",
                    () ->
                            new WaffleConeBlock(
                                    cookieBlockProperties().strength(0.6F).noOcclusion(), true));
    public static final RegistryObject<Block> WAFFLE_WAFER_TOP =
            register(
                    "waffle_wafer_top",
                    () ->
                            new WaffleConeBlock(
                                    cookieBlockProperties().strength(0.6F).noOcclusion(), false));
    public static final RegistryObject<Block> WAFER_CHOCOLATE_SAPLING =
            register(
                    "wafer_chocolate_sapling",
                    () ->
                            new WaferChocolateSaplingBlock(
                                    Properties.copy(Blocks.OAK_SAPLING).randomTicks()));
    public static final RegistryObject<Block> MILK_CHOCOLATE_LEAVES =
            register(
                    "milk_chocolate_leaves",
                    () -> new Block(sweetscapeLeaves(MapColor.COLOR_BROWN)));
    public static final RegistryObject<Block> WHITE_CHOCOLATE_LEAVES =
            register("white_chocolate_leaves", () -> new Block(sweetscapeLeaves(MapColor.SAND)));
    public static final RegistryObject<Block> DARK_CHOCOLATE_LEAVES =
            register(
                    "dark_chocolate_leaves",
                    () -> new Block(sweetscapeLeaves(MapColor.TERRACOTTA_BROWN)));
    public static final RegistryObject<Block> MILK_CHOCOLATE_BAR_BLOCK =
            register(
                    "milk_chocolate_bar_block",
                    () ->
                            new SweetscapeChocolateBarBlock(
                                    cake(MapColor.COLOR_BROWN)
                                            .strength(0.7F)
                                            .sound(SoundType.STONE)
                                            .noOcclusion()));
    public static final RegistryObject<Block> WHITE_CHOCOLATE_BAR_BLOCK =
            register(
                    "white_chocolate_bar_block",
                    () ->
                            new SweetscapeChocolateBarBlock(
                                    cake(MapColor.SAND)
                                            .strength(0.7F)
                                            .sound(SoundType.STONE)
                                            .noOcclusion()));
    public static final RegistryObject<Block> DARK_CHOCOLATE_BAR_BLOCK =
            register(
                    "dark_chocolate_bar_block",
                    () ->
                            new SweetscapeChocolateBarBlock(
                                    cake(MapColor.TERRACOTTA_BROWN)
                                            .strength(0.7F)
                                            .sound(SoundType.STONE)
                                            .noOcclusion()));
    public static final RegistryObject<Block> MILK_CHOCOLATE_MUSHROOM =
            register(
                    "milk_chocolate_mushroom",
                    () -> new CCPlantBlock(candyPlant(MapColor.COLOR_BROWN).sound(SoundType.WOOD)));
    public static final RegistryObject<Block> WHITE_CHOCOLATE_MUSHROOM =
            register(
                    "white_chocolate_mushroom",
                    () -> new CCPlantBlock(candyPlant(MapColor.SAND).sound(SoundType.WOOD)));
    public static final RegistryObject<Block> DARK_CHOCOLATE_MUSHROOM =
            register(
                    "dark_chocolate_mushroom",
                    () ->
                            new CCPlantBlock(
                                    candyPlant(MapColor.TERRACOTTA_BROWN).sound(SoundType.WOOD)));
    public static final RegistryObject<Block> MILK_CHOCOLATE_BLOCK =
            register("milk_chocolate_block", () -> new Block(chocolate(MapColor.COLOR_BROWN)));
    public static final RegistryObject<Block> WHITE_CHOCOLATE_BLOCK =
            register("white_chocolate_block", () -> new Block(chocolate(MapColor.SAND)));
    public static final RegistryObject<Block> DARK_CHOCOLATE_BLOCK =
            register("dark_chocolate_block", () -> new Block(chocolate(MapColor.TERRACOTTA_BROWN)));
    public static final RegistryObject<Block> MILK_CHOCOLATE_BRICK =
            register("milk_chocolate_brick", () -> new Block(chocolate(MapColor.COLOR_BROWN)));
    public static final RegistryObject<Block> WHITE_CHOCOLATE_BRICK =
            register("white_chocolate_brick", () -> new Block(chocolate(MapColor.SAND)));
    public static final RegistryObject<Block> DARK_CHOCOLATE_BRICK =
            register("dark_chocolate_brick", () -> new Block(chocolate(MapColor.TERRACOTTA_BROWN)));
    public static final RegistryObject<Block> MILK_CHOCOLATE_BRICK_STAIRS =
            register(
                    "milk_chocolate_brick_stairs",
                    () ->
                            stairs(
                                    MILK_CHOCOLATE_BRICK.get().defaultBlockState(),
                                    chocolate(MapColor.COLOR_BROWN)));
    public static final RegistryObject<Block> MILK_CHOCOLATE_BRICK_SLAB =
            register(
                    "milk_chocolate_brick_slab",
                    () -> new SlabBlock(chocolate(MapColor.COLOR_BROWN)));
    public static final RegistryObject<Block> MILK_CHOCOLATE_BRICK_WALL =
            register(
                    "milk_chocolate_brick_wall",
                    () -> new WallBlock(chocolate(MapColor.COLOR_BROWN)));
    public static final RegistryObject<Block> WHITE_CHOCOLATE_BRICK_STAIRS =
            register(
                    "white_chocolate_brick_stairs",
                    () ->
                            stairs(
                                    WHITE_CHOCOLATE_BRICK.get().defaultBlockState(),
                                    chocolate(MapColor.SAND)));
    public static final RegistryObject<Block> WHITE_CHOCOLATE_BRICK_SLAB =
            register("white_chocolate_brick_slab", () -> new SlabBlock(chocolate(MapColor.SAND)));
    public static final RegistryObject<Block> WHITE_CHOCOLATE_BRICK_WALL =
            register("white_chocolate_brick_wall", () -> new WallBlock(chocolate(MapColor.SAND)));
    public static final RegistryObject<Block> DARK_CHOCOLATE_BRICK_STAIRS =
            register(
                    "dark_chocolate_brick_stairs",
                    () ->
                            stairs(
                                    DARK_CHOCOLATE_BRICK.get().defaultBlockState(),
                                    chocolate(MapColor.TERRACOTTA_BROWN)));
    public static final RegistryObject<Block> DARK_CHOCOLATE_BRICK_SLAB =
            register(
                    "dark_chocolate_brick_slab",
                    () -> new SlabBlock(chocolate(MapColor.TERRACOTTA_BROWN)));
    public static final RegistryObject<Block> DARK_CHOCOLATE_BRICK_WALL =
            register(
                    "dark_chocolate_brick_wall",
                    () -> new WallBlock(chocolate(MapColor.TERRACOTTA_BROWN)));
    public static final RegistryObject<Block> MILK_CHOCOLATE_WORKBENCH =
            register(
                    "milk_chocolate_workbench",
                    () ->
                            new CandyWorkbenchBlock(
                                    CandyWorkbenchTheme.MILK_CHOCOLATE,
                                    wood(MapColor.COLOR_BROWN).strength(0.9F)));
    public static final RegistryObject<Block> WHITE_CHOCOLATE_WORKBENCH =
            register(
                    "white_chocolate_workbench",
                    () ->
                            new CandyWorkbenchBlock(
                                    CandyWorkbenchTheme.WHITE_CHOCOLATE,
                                    wood(MapColor.SAND).strength(0.9F)));
    public static final RegistryObject<Block> DARK_CHOCOLATE_WORKBENCH =
            register(
                    "dark_chocolate_workbench",
                    () ->
                            new CandyWorkbenchBlock(
                                    CandyWorkbenchTheme.DARK_CHOCOLATE,
                                    wood(MapColor.TERRACOTTA_BROWN).strength(0.9F)));
    public static final RegistryObject<Block> COTTON_CANDY_SAPLING =
            register("cotton_candy_sapling", () -> new CCPlantBlock(plant()));
    public static final RegistryObject<Block> COTTON_CANDY_BLOCK =
            register(
                    "cotton_candy_block",
                    () -> new Block(sweetscapeLeaves(MapColor.COLOR_PINK).sound(SoundType.WOOL)));
    public static final RegistryObject<Block> COTTON_CANDY_STAIRS =
            register(
                    "cotton_candy_stairs",
                    () ->
                            stairs(
                                    Blocks.WHITE_WOOL.defaultBlockState(),
                                    sweetscapeLeaves(MapColor.COLOR_PINK).sound(SoundType.WOOL)));
    public static final RegistryObject<Block> COTTON_CANDY_SLAB =
            register(
                    "cotton_candy_slab",
                    () ->
                            new SlabBlock(
                                    sweetscapeLeaves(MapColor.COLOR_PINK).sound(SoundType.WOOL)));
    public static final RegistryObject<Block> COTTON_CANDY_PLANT =
            register(
                    "cotton_candy_plant",
                    () -> new CCPlantBlock(candyPlant(MapColor.COLOR_PINK).sound(SoundType.WOOL)));
    public static final RegistryObject<Block> COTTON_CANDY_BUSH =
            register(
                    "cotton_candy_bush",
                    () -> new CCPlantBlock(candyPlant(MapColor.COLOR_PINK).sound(SoundType.WOOL)));
    public static final RegistryObject<Block> WHITE_HARD_CANDY_BLOCK =
            register(
                    "white_hard_candy_block",
                    () -> new RotatedPillarBlock(hardCandy(MapColor.TERRACOTTA_WHITE)));
    public static final RegistryObject<Block> RED_HARD_CANDY_BLOCK =
            register(
                    "red_hard_candy_block",
                    () -> new RotatedPillarBlock(hardCandy(MapColor.COLOR_RED)));
    public static final RegistryObject<Block> GREEN_HARD_CANDY_BLOCK =
            register(
                    "green_hard_candy_block",
                    () -> new RotatedPillarBlock(hardCandy(MapColor.COLOR_GREEN)));
    public static final RegistryObject<Block> YELLOW_HARD_CANDY_BLOCK =
            register(
                    "yellow_hard_candy_block",
                    () -> new RotatedPillarBlock(hardCandy(MapColor.COLOR_YELLOW)));
    public static final RegistryObject<Block> ORANGE_HARD_CANDY_BLOCK =
            register(
                    "orange_hard_candy_block",
                    () -> new RotatedPillarBlock(hardCandy(MapColor.COLOR_ORANGE)));
    public static final RegistryObject<Block> LIGHT_BLUE_HARD_CANDY_BLOCK =
            register(
                    "light_blue_hard_candy_block",
                    () -> new RotatedPillarBlock(hardCandy(MapColor.COLOR_LIGHT_BLUE)));
    public static final RegistryObject<Block> PINK_HARD_CANDY_BLOCK =
            register(
                    "pink_hard_candy_block",
                    () -> new RotatedPillarBlock(hardCandy(MapColor.COLOR_PINK)));
    public static final RegistryObject<Block> PURPLE_HARD_CANDY_BLOCK =
            register(
                    "purple_hard_candy_block",
                    () -> new RotatedPillarBlock(hardCandy(MapColor.COLOR_PURPLE)));
    public static final RegistryObject<Block> WHITE_RED_HARD_CANDY_BLOCK =
            register(
                    "white_red_hard_candy_block",
                    () -> new RotatedPillarBlock(hardCandy(MapColor.COLOR_RED)));
    public static final RegistryObject<Block> WHITE_GREEN_HARD_CANDY_BLOCK =
            register(
                    "white_green_hard_candy_block",
                    () -> new RotatedPillarBlock(hardCandy(MapColor.COLOR_GREEN)));
    public static final RegistryObject<Block> WHITE_YELLOW_HARD_CANDY_BLOCK =
            register(
                    "white_yellow_hard_candy_block",
                    () -> new RotatedPillarBlock(hardCandy(MapColor.COLOR_YELLOW)));
    public static final RegistryObject<Block> WHITE_ORANGE_HARD_CANDY_BLOCK =
            register(
                    "white_orange_hard_candy_block",
                    () -> new RotatedPillarBlock(hardCandy(MapColor.COLOR_ORANGE)));
    public static final RegistryObject<Block> WHITE_LIGHT_BLUE_HARD_CANDY_BLOCK =
            register(
                    "white_light_blue_hard_candy_block",
                    () -> new RotatedPillarBlock(hardCandy(MapColor.COLOR_LIGHT_BLUE)));
    public static final RegistryObject<Block> WHITE_PINK_HARD_CANDY_BLOCK =
            register(
                    "white_pink_hard_candy_block",
                    () -> new RotatedPillarBlock(hardCandy(MapColor.COLOR_PINK)));
    public static final RegistryObject<Block> WHITE_PURPLE_HARD_CANDY_BLOCK =
            register(
                    "white_purple_hard_candy_block",
                    () -> new RotatedPillarBlock(hardCandy(MapColor.COLOR_PURPLE)));
    public static final RegistryObject<Block> RED_GREEN_HARD_CANDY_BLOCK =
            register(
                    "red_green_hard_candy_block",
                    () -> new RotatedPillarBlock(hardCandy(MapColor.COLOR_RED)));
    public static final RegistryObject<Block> WHITE_HARD_CANDY_WORKBENCH =
            register(
                    "white_hard_candy_workbench",
                    () ->
                            new CandyWorkbenchBlock(
                                    CandyWorkbenchTheme.WHITE_HARD_CANDY,
                                    hardCandy(MapColor.TERRACOTTA_WHITE)));
    public static final RegistryObject<Block> RED_HARD_CANDY_WORKBENCH =
            register(
                    "red_hard_candy_workbench",
                    () ->
                            new CandyWorkbenchBlock(
                                    CandyWorkbenchTheme.RED_HARD_CANDY,
                                    hardCandy(MapColor.COLOR_RED)));
    public static final RegistryObject<Block> GREEN_HARD_CANDY_WORKBENCH =
            register(
                    "green_hard_candy_workbench",
                    () ->
                            new CandyWorkbenchBlock(
                                    CandyWorkbenchTheme.GREEN_HARD_CANDY,
                                    hardCandy(MapColor.COLOR_GREEN)));
    public static final RegistryObject<Block> WHITE_RED_HARD_CANDY_WORKBENCH =
            register(
                    "white_red_hard_candy_workbench",
                    () ->
                            new CandyWorkbenchBlock(
                                    CandyWorkbenchTheme.WHITE_RED_HARD_CANDY,
                                    hardCandy(MapColor.COLOR_RED)));
    public static final RegistryObject<Block> WHITE_GREEN_HARD_CANDY_WORKBENCH =
            register(
                    "white_green_hard_candy_workbench",
                    () ->
                            new CandyWorkbenchBlock(
                                    CandyWorkbenchTheme.WHITE_GREEN_HARD_CANDY,
                                    hardCandy(MapColor.COLOR_GREEN)));
    public static final RegistryObject<Block> RED_GREEN_HARD_CANDY_WORKBENCH =
            register(
                    "red_green_hard_candy_workbench",
                    () ->
                            new CandyWorkbenchBlock(
                                    CandyWorkbenchTheme.RED_GREEN_HARD_CANDY,
                                    hardCandy(MapColor.COLOR_RED)));
    public static final RegistryObject<Block> CRYSTALLIZED_SUGAR =
            register(
                    "crystallized_sugar",
                    () -> new Block(stone(MapColor.TERRACOTTA_WHITE).strength(1.5F)));
    public static final RegistryObject<Block> PINK_CRYSTALLIZED_SUGAR =
            register(
                    "pink_crystallized_sugar",
                    () -> new Block(stone(MapColor.COLOR_PINK).strength(1.5F)));
    public static final RegistryObject<Block> SMOOTH_PINK_SUGAR =
            register("smooth_pink_sugar", () -> new Block(deepslatePinkProperties()));
    public static final RegistryObject<Block> SMOOTH_PINK_SUGAR_STAIRS =
            register(
                    "smooth_pink_sugar_stairs",
                    () ->
                            stairs(
                                    SMOOTH_PINK_SUGAR.get().defaultBlockState(),
                                    deepslatePinkProperties()));
    public static final RegistryObject<Block> SMOOTH_PINK_SUGAR_SLAB =
            register("smooth_pink_sugar_slab", () -> new SlabBlock(deepslatePinkProperties()));
    public static final RegistryObject<Block> PINK_SUGAR_BRICK =
            register("pink_sugar_brick", () -> new Block(deepslatePinkProperties()));
    public static final RegistryObject<Block> PINK_SUGAR_BRICK_STAIRS =
            register(
                    "pink_sugar_brick_stairs",
                    () ->
                            stairs(
                                    PINK_SUGAR_BRICK.get().defaultBlockState(),
                                    deepslatePinkProperties()));
    public static final RegistryObject<Block> PINK_SUGAR_BRICK_SLAB =
            register("pink_sugar_brick_slab", () -> new SlabBlock(deepslatePinkProperties()));
    public static final RegistryObject<Block> SUGAR_SAND =
            register(
                    "sugar_sand",
                    () ->
                            new FallingBlock(
                                    Properties.copy(Blocks.SAND)
                                            .mapColor(MapColor.SAND)
                                            .strength(0.5F)));
    public static final RegistryObject<Block> CANDY_GRASS_BLOCK =
            register(
                    "candy_grass_block", () -> new Block(earth(MapColor.COLOR_PINK).randomTicks()));
    public static final RegistryObject<Block> CHOCOLATE_COVERED_WHITE_BROWNIE =
            register(
                    "chocolate_covered_white_brownie",
                    () -> new Block(earth(MapColor.SAND).randomTicks()));
    public static final RegistryObject<Block> DARK_CANDY_GRASS_BLOCK =
            register(
                    "dark_candy_grass_block",
                    () -> new Block(earth(MapColor.TERRACOTTA_BROWN).randomTicks()));
    public static final RegistryObject<Block> CRYSTALLIZED_SUGAR_COOKIE_ORE =
            register(
                    "crystallized_sugar_cookie_ore",
                    () ->
                            new Block(
                                    stone(MapColor.TERRACOTTA_WHITE)
                                            .strength(1.5F)
                                            .requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> COOKIE_ORE =
            register(
                    "cookie_ore",
                    () ->
                            new Block(
                                    stone(MapColor.STONE)
                                            .strength(1.5F)
                                            .requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> TELEPORTER_ORE =
            register(
                    "teleporter_ore",
                    () ->
                            new Block(
                                    stone(MapColor.TERRACOTTA_WHITE)
                                            .strength(1.5F)
                                            .requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> RED_GUMMY_BLOCK =
            register("red_gummy_block", () -> new JellyBlock(0.0, gummy(MapColor.COLOR_RED)));
    public static final RegistryObject<Block> ORANGE_GUMMY_BLOCK =
            register("orange_gummy_block", () -> new JellyBlock(0.0, gummy(MapColor.COLOR_ORANGE)));
    public static final RegistryObject<Block> YELLOW_GUMMY_BLOCK =
            register("yellow_gummy_block", () -> new JellyBlock(0.0, gummy(MapColor.COLOR_YELLOW)));
    public static final RegistryObject<Block> WHITE_GUMMY_BLOCK =
            register("white_gummy_block", () -> new JellyBlock(0.0, gummy(MapColor.SAND)));
    public static final RegistryObject<Block> GREEN_GUMMY_BLOCK =
            register(
                    "green_gummy_block",
                    () -> new JellyBlock(0.0, gummy(MapColor.COLOR_LIGHT_GREEN)));
    public static final RegistryObject<Block> RED_HARDENED_GUMMY_BLOCK =
            register(
                    "red_hardened_gummy_block",
                    () -> new SameBlockCullBlock(gummy(MapColor.COLOR_RED).noOcclusion()));
    public static final RegistryObject<Block> ORANGE_HARDENED_GUMMY_BLOCK =
            register(
                    "orange_hardened_gummy_block",
                    () -> new SameBlockCullBlock(gummy(MapColor.COLOR_ORANGE).noOcclusion()));
    public static final RegistryObject<Block> YELLOW_HARDENED_GUMMY_BLOCK =
            register(
                    "yellow_hardened_gummy_block",
                    () -> new SameBlockCullBlock(gummy(MapColor.COLOR_YELLOW).noOcclusion()));
    public static final RegistryObject<Block> WHITE_HARDENED_GUMMY_BLOCK =
            register(
                    "white_hardened_gummy_block",
                    () -> new SameBlockCullBlock(gummy(MapColor.SAND).noOcclusion()));
    public static final RegistryObject<Block> GREEN_HARDENED_GUMMY_BLOCK =
            register(
                    "green_hardened_gummy_block",
                    () -> new SameBlockCullBlock(gummy(MapColor.COLOR_LIGHT_GREEN).noOcclusion()));
    public static final RegistryObject<Block> RED_GUMMY_WORM_BLOCK =
            register(
                    "red_gummy_worm_block",
                    () -> new SameBlockCullRotatedPillarBlock(gummy(MapColor.COLOR_RED)));
    public static final RegistryObject<Block> ORANGE_GUMMY_WORM_BLOCK =
            register(
                    "orange_gummy_worm_block",
                    () -> new SameBlockCullRotatedPillarBlock(gummy(MapColor.COLOR_ORANGE)));
    public static final RegistryObject<Block> YELLOW_GUMMY_WORM_BLOCK =
            register(
                    "yellow_gummy_worm_block",
                    () -> new SameBlockCullRotatedPillarBlock(gummy(MapColor.COLOR_YELLOW)));
    public static final RegistryObject<Block> WHITE_GUMMY_WORM_BLOCK =
            register(
                    "white_gummy_worm_block",
                    () -> new SameBlockCullRotatedPillarBlock(gummy(MapColor.SAND)));
    public static final RegistryObject<Block> GREEN_GUMMY_WORM_BLOCK =
            register(
                    "green_gummy_worm_block",
                    () -> new SameBlockCullRotatedPillarBlock(gummy(MapColor.COLOR_LIGHT_GREEN)));
    public static final RegistryObject<Block> RED_GUMMY_WORKBENCH =
            register(
                    "red_gummy_workbench",
                    () ->
                            new CandyWorkbenchBlock(
                                    CandyWorkbenchTheme.RED_GUMMY, gummy(MapColor.COLOR_RED)));
    public static final RegistryObject<Block> ORANGE_GUMMY_WORKBENCH =
            register(
                    "orange_gummy_workbench",
                    () ->
                            new CandyWorkbenchBlock(
                                    CandyWorkbenchTheme.ORANGE_GUMMY,
                                    gummy(MapColor.COLOR_ORANGE)));
    public static final RegistryObject<Block> YELLOW_GUMMY_WORKBENCH =
            register(
                    "yellow_gummy_workbench",
                    () ->
                            new CandyWorkbenchBlock(
                                    CandyWorkbenchTheme.YELLOW_GUMMY,
                                    gummy(MapColor.COLOR_YELLOW)));
    public static final RegistryObject<Block> WHITE_GUMMY_WORKBENCH =
            register(
                    "white_gummy_workbench",
                    () ->
                            new CandyWorkbenchBlock(
                                    CandyWorkbenchTheme.WHITE_GUMMY, gummy(MapColor.SAND)));
    public static final RegistryObject<Block> GREEN_GUMMY_WORKBENCH =
            register(
                    "green_gummy_workbench",
                    () ->
                            new CandyWorkbenchBlock(
                                    CandyWorkbenchTheme.GREEN_GUMMY,
                                    gummy(MapColor.COLOR_LIGHT_GREEN)));
    public static final RegistryObject<LiquidBlock> LIQUID_CHOCOLATE =
            registerNoItem(
                    "liquid_chocolate",
                    () ->
                            new CandyLiquidBlock(
                                    CCFluids.SOURCE_LIQUID_CHOCOLATE,
                                    Properties.copy(Blocks.WATER)
                                            .mapColor(MapColor.COLOR_BROWN)
                                            .noLootTable(),
                                    Kind.LIQUID_CHOCOLATE));
    public static final RegistryObject<LiquidBlock> LIQUID_CANDY =
            registerNoItem(
                    "liquid_candy",
                    () ->
                            new CandyLiquidBlock(
                                    CCFluids.SOURCE_LIQUID_CANDY,
                                    Properties.copy(Blocks.WATER)
                                            .mapColor(MapColor.COLOR_PINK)
                                            .lightLevel(state -> 12)
                                            .noLootTable(),
                                    Kind.LIQUID_CANDY));

    private CCBlocks() {}

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }

    private static <T extends Block> RegistryObject<T> register(String name, Supplier<T> supplier) {
        RegistryObject<T> block = BLOCKS.register(name, supplier);
        CCItems.registerBlockItem(name, block);
        return block;
    }

    private static <T extends Block> RegistryObject<T> registerNoItem(
            String name, Supplier<T> supplier) {
        return BLOCKS.register(name, supplier);
    }

    private static Properties earth(MapColor color) {
        return Properties.copy(Blocks.DIRT).mapColor(color).strength(0.6F);
    }

    private static Properties wood(MapColor color) {
        return Properties.copy(Blocks.OAK_PLANKS).mapColor(color);
    }

    private static Properties oakDoor(MapColor color) {
        return Properties.copy(Blocks.OAK_DOOR).mapColor(color);
    }

    private static Properties oakTrapdoor(MapColor color) {
        return Properties.copy(Blocks.OAK_TRAPDOOR).mapColor(color);
    }

    private static Properties stone() {
        return Properties.copy(Blocks.STONE);
    }

    private static Properties metal(MapColor color) {
        return Properties.copy(Blocks.IRON_BLOCK).mapColor(color);
    }

    private static Properties wool(MapColor color) {
        return Properties.copy(Blocks.WHITE_WOOL).mapColor(color);
    }

    private static Properties leaves(MapColor color) {
        return Properties.copy(Blocks.OAK_LEAVES).mapColor(color).noOcclusion();
    }

    private static Properties plant() {
        return Properties.copy(Blocks.GRASS).noCollission().noOcclusion();
    }

    private static Properties spikes() {
        return plant().offsetType(OffsetType.NONE);
    }

    private static Properties cropPlant() {
        return Properties.copy(Blocks.WHEAT).noCollission().noOcclusion();
    }

    private static Properties lilyPad(MapColor color) {
        return Properties.copy(Blocks.LILY_PAD).mapColor(color).noOcclusion();
    }

    private static Properties jelly() {
        return Properties.copy(Blocks.SLIME_BLOCK)
                .mapColor(MapColor.COLOR_PURPLE)
                .strength(3.0F, 2000.0F)
                .sound(CCSoundTypes.JELLY)
                .noOcclusion();
    }

    private static Properties glass(MapColor color) {
        return Properties.copy(Blocks.GLASS).mapColor(color).noOcclusion();
    }

    private static Properties liquid(MapColor color) {
        return Properties.copy(Blocks.WATER).mapColor(color).noLootTable();
    }

    private static Properties candyPlant(MapColor color) {
        return Properties.copy(Blocks.DEAD_BUSH).mapColor(color).noCollission().noOcclusion();
    }

    private static Properties sweetscapeLeaves(MapColor color) {
        return Properties.copy(Blocks.OAK_LEAVES).mapColor(color).randomTicks().noOcclusion();
    }

    private static Properties cake(MapColor color) {
        return Properties.copy(Blocks.CAKE).mapColor(color);
    }

    private static Properties chocolate(MapColor color) {
        return Properties.copy(Blocks.STONE).mapColor(color).strength(0.7F).sound(SoundType.STONE);
    }

    private static Properties hardCandy(MapColor color) {
        return Properties.copy(Blocks.STONE).mapColor(color).strength(1.2F).sound(SoundType.STONE);
    }

    private static Properties sugarBlockProperties() {
        return Properties.copy(Blocks.SAND).mapColor(MapColor.SAND).strength(0.3F);
    }

    private static Properties cookieBlockProperties() {
        return Properties.copy(Blocks.OAK_PLANKS)
                .mapColor(MapColor.TERRACOTTA_ORANGE)
                .sound(CCSoundTypes.COOKIE);
    }

    private static Properties stone(MapColor color) {
        return Properties.copy(Blocks.STONE).mapColor(color);
    }

    private static Properties deepslatePinkProperties() {
        return Properties.copy(Blocks.DEEPSLATE).mapColor(MapColor.COLOR_PINK);
    }

    private static Properties gummy(MapColor color) {
        return Properties.copy(Blocks.SLIME_BLOCK)
                .mapColor(color)
                .strength(0.4F)
                .friction(0.6F)
                .noOcclusion();
    }

    private static StairBlock stairs(BlockState baseState, Properties properties) {
        return new StairBlock(baseState, properties);
    }
}
