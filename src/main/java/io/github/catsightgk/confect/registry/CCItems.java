package io.github.catsightgk.confect.registry;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.item.CCArmorItem;
import io.github.catsightgk.confect.item.CCArmorMaterials;
import io.github.catsightgk.confect.item.CCItemTiers;
import io.github.catsightgk.confect.item.CandiedCherryItem;
import io.github.catsightgk.confect.item.CaramelBowItem;
import io.github.catsightgk.confect.item.CaramelCrossbowItem;
import io.github.catsightgk.confect.item.DragibusSeedFoodItem;
import io.github.catsightgk.confect.item.DragibusStickItem;
import io.github.catsightgk.confect.item.DynamiteItem;
import io.github.catsightgk.confect.item.EmblemItem;
import io.github.catsightgk.confect.item.ForkItem;
import io.github.catsightgk.confect.item.GummyBallItem;
import io.github.catsightgk.confect.item.HoneyArrowItem;
import io.github.catsightgk.confect.item.HoneyBoltItem;
import io.github.catsightgk.confect.item.JellyDungeonKeyItem;
import io.github.catsightgk.confect.item.JellyWandItem;
import io.github.catsightgk.confect.item.JumpWandItem;
import io.github.catsightgk.confect.item.LollipopItem;
import io.github.catsightgk.confect.item.MagicCandyItem;
import io.github.catsightgk.confect.item.NougatPowderItem;
import io.github.catsightgk.confect.item.PlaceableJellyFoodItem;
import io.github.catsightgk.confect.item.RawGummyItem;
import io.github.catsightgk.confect.item.StrawberryJellyItem;
import io.github.catsightgk.confect.item.SugarPillItem;
import io.github.catsightgk.confect.item.WikiItem;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BedItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.PlaceOnWaterBlockItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CCItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Confect.MODID);
    public static final List<RegistryObject<Item>> BLOCK_ITEMS = new ArrayList<>();
    public static final List<RegistryObject<Item>> PORT_ITEMS = new ArrayList<>();
    public static final List<RegistryObject<Item>> SIMPLE_ITEMS = new ArrayList<>();
    public static final List<RegistryObject<Item>> TOOL_ITEMS = new ArrayList<>();
    private static final Tier CHOCOLATE =
            new ForgeTier(
                    2,
                    750,
                    7.0F,
                    2.5F,
                    25,
                    BlockTags.create(
                            ResourceLocation.fromNamespaceAndPath(
                                    Confect.MODID, "needs_chocolate_tool")),
                    () ->
                            Ingredient.of(
                                    BuiltInRegistries.ITEM.get(
                                            ResourceLocation.fromNamespaceAndPath(
                                                    Confect.MODID, "milk_chocolate_bar")),
                                    BuiltInRegistries.ITEM.get(
                                            ResourceLocation.fromNamespaceAndPath(
                                                    Confect.MODID, "white_chocolate_bar")),
                                    BuiltInRegistries.ITEM.get(
                                            ResourceLocation.fromNamespaceAndPath(
                                                    Confect.MODID, "dark_chocolate_bar")),
                                    BuiltInRegistries.ITEM.get(
                                            ResourceLocation.fromNamespaceAndPath(
                                                    Confect.MODID, "ruby_chocolate_bar"))));
    private static final Tier COTTON_CANDY_TIER =
            new ForgeTier(
                    1,
                    5,
                    15.0F,
                    5.0F,
                    65,
                    BlockTags.create(
                            ResourceLocation.fromNamespaceAndPath(
                                    Confect.MODID, "needs_cotton_candy_tool")),
                    () ->
                            Ingredient.of(
                                    BuiltInRegistries.ITEM.get(
                                            ResourceLocation.fromNamespaceAndPath(
                                                    Confect.MODID, "cotton_candy"))));
    public static final RegistryObject<Item> CANDY_CORN = registerFood("candy_corn", 4, 0.6F);
    public static final RegistryObject<Item> HONEY_SHARD = registerPortItem("honey_shard");
    public static final RegistryObject<Item> NOUGAT_POWDER =
            registerPortItem(
                    "nougat_powder", () -> new NougatPowderItem(foodProperties(3, 0.6F, true)));
    public static final RegistryObject<Item> PEZ =
            registerPortItem(
                    "pez",
                    () ->
                            new Item(
                                    new Properties()
                                            .food(
                                                    new Builder()
                                                            .nutrition(10)
                                                            .saturationMod(0.6F)
                                                            .alwaysEat()
                                                            .effect(
                                                                    () ->
                                                                            new MobEffectInstance(
                                                                                    MobEffects
                                                                                            .DAMAGE_RESISTANCE,
                                                                                    60,
                                                                                    0),
                                                                    0.9F)
                                                            .build())));
    public static final RegistryObject<Item> PEZ_DUST = registerPortItem("pez_dust");
    public static final RegistryObject<Item> LICORICE = registerFood("licorice", 6, 0.6F, true);
    public static final RegistryObject<Item> HONEYCOMB = registerPortItem("honeycomb");
    public static final RegistryObject<Item> CHOCOLATE_COIN =
            registerFood("chocolate_coin", 2, 0.6F);
    public static final RegistryObject<Item> CRANBERRY_SCALE = registerPortItem("cranberry_scale");
    public static final RegistryObject<Item> SUGAR_CRYSTAL =
            registerPortItem(
                    "pure_rock_candy", () -> new Item(new Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> WAFFLE_NUGGET =
            registerFood("waffle_nugget", 1, 0.6F, true);
    public static final RegistryObject<Item> MARSHMALLOW_STICK =
            registerPortItem("marshmallow_stick");
    public static final RegistryObject<Item> LOLLIPOP =
            registerPortItem("lollipop", () -> new LollipopItem(foodProperties(1, 0.6F)));
    public static final RegistryObject<Item> LOLLIPOP_SEEDS =
            registerSeedItem("lollipop_seeds", () -> CCBlocks.LOLLIPOP_PLANT.get());
    public static final RegistryObject<Item> DRAGIBUS =
            registerPortItem(
                    "dragibus", () -> new DragibusSeedFoodItem(CCBlocks.DRAGIBUS_CROPS.get()));
    public static final RegistryObject<Item> MARSHMALLOW_FLOWER =
            registerPortItem("marshmallow_flower");
    public static final RegistryObject<Item> CHOCOLATE_ICE_CREAM_SCOOP =
            registerFood("chocolate_ice_cream_scoop", 2, 0.6F);
    public static final RegistryObject<Item> MATCHA_ICE_CREAM_SCOOP =
            registerFood("matcha_ice_cream_scoop", 2, 0.6F);
    public static final RegistryObject<Item> STRAWBERRY_ICE_CREAM_SCOOP =
            registerFood("strawberry_ice_cream_scoop", 2, 0.6F);
    public static final RegistryObject<Item> BLUEBERRY_ICE_CREAM_SCOOP =
            registerFood("blueberry_ice_cream_scoop", 2, 0.6F);
    public static final RegistryObject<Item> MILK_ICE_CREAM_SCOOP =
            registerFood("milk_ice_cream_scoop", 2, 0.6F);
    public static final RegistryObject<Item> MINT_ICE_CREAM_SCOOP =
            registerFood("mint_ice_cream_scoop", 2, 0.6F);
    public static final RegistryObject<Item> VANILLA_ICE_CREAM_SCOOP =
            registerFood("vanilla_ice_cream_scoop", 2, 0.6F);
    public static final RegistryObject<Item> CANDIED_CHERRY =
            registerPortItem(
                    "candied_cherry", () -> new CandiedCherryItem(foodProperties(3, 0.6F, true)));
    public static final RegistryObject<Item> CANDY_CANE = registerFood("candy_cane", 4, 0.6F, true);
    public static final RegistryObject<Item> WHITE_GREEN_CANDY_CANE =
            registerFood("white_green_candy_cane", 4, 0.6F, true);
    public static final RegistryObject<Item> RED_GREEN_CANDY_CANE =
            registerFood("red_green_candy_cane", 4, 0.6F, true);
    public static final RegistryObject<Item> CHEWING_GUM = registerFood("chewing_gum", 1, 0.1F);
    public static final RegistryObject<Item> RASPBERRY_COTTON_CANDY =
            registerPortItem(
                    "raspberry_cotton_candy",
                    () ->
                            new Item(
                                    new Properties()
                                            .food(
                                                    new Builder()
                                                            .nutrition(3)
                                                            .saturationMod(0.6F)
                                                            .alwaysEat()
                                                            .effect(
                                                                    () ->
                                                                            new MobEffectInstance(
                                                                                    MobEffects
                                                                                            .DIG_SPEED,
                                                                                    30,
                                                                                    0),
                                                                    0.9F)
                                                            .build())));
    public static final RegistryObject<Item> CRANBERRY_FISH =
            registerPortItem(
                    "cranberry_fish",
                    () ->
                            new Item(
                                    new Properties()
                                            .food(
                                                    new Builder()
                                                            .nutrition(2)
                                                            .saturationMod(0.6F)
                                                            .alwaysEat()
                                                            .effect(
                                                                    () ->
                                                                            new MobEffectInstance(
                                                                                    MobEffects
                                                                                            .WATER_BREATHING,
                                                                                    30,
                                                                                    0),
                                                                    0.9F)
                                                            .build())));
    public static final RegistryObject<Item> CRANBERRY_FISH_COOKED =
            registerPortItem(
                    "cranberry_fish_cooked",
                    () ->
                            new Item(
                                    new Properties()
                                            .food(
                                                    new Builder()
                                                            .nutrition(6)
                                                            .saturationMod(0.6F)
                                                            .alwaysEat()
                                                            .effect(
                                                                    () ->
                                                                            new MobEffectInstance(
                                                                                    MobEffects
                                                                                            .WATER_BREATHING,
                                                                                    60,
                                                                                    0),
                                                                    0.9F)
                                                            .build())));
    public static final RegistryObject<Item> DRAGIBUS_STICK =
            registerToolItem(
                    "dragibus_stick",
                    () -> new DragibusStickItem(new Properties().stacksTo(1).durability(25)));
    public static final RegistryObject<Item> GUMMY =
            registerPortItem("gummy", () -> new RawGummyItem(foodProperties(4, 0.6F)));
    public static final RegistryObject<Item> HOT_GUMMY =
            registerPortItem(
                    "hot_gummy",
                    () ->
                            new Item(
                                    new Properties()
                                            .food(
                                                    new Builder()
                                                            .nutrition(7)
                                                            .saturationMod(0.6F)
                                                            .effect(
                                                                    () ->
                                                                            new MobEffectInstance(
                                                                                    MobEffects.JUMP,
                                                                                    60,
                                                                                    1),
                                                                    0.9F)
                                                            .build())));
    public static final RegistryObject<Item> ALCHEMY_MIXER_BLADE =
            registerToolItem("alchemy_mixer_blade", () -> new Item(new Properties()));
    public static final RegistryObject<Item> SUGAR_PILL =
            registerPortItem(
                    "sugar_pill",
                    () ->
                            new SugarPillItem(
                                    new Properties()
                                            .food(
                                                    new Builder()
                                                            .nutrition(0)
                                                            .saturationMod(0.0F)
                                                            .alwaysEat()
                                                            .build())));
    public static final RegistryObject<Item> WAFFLE = registerFood("waffle", 10, 0.6F, true);
    public static final RegistryObject<Item> HONEY_ARROW =
            registerToolItem("honey_arrow", () -> new HoneyArrowItem(new Properties()));
    public static final RegistryObject<Item> HONEY_BOLT =
            registerToolItem("honey_bolt", () -> new HoneyBoltItem(new Properties()));
    public static final RegistryObject<Item> CARAMEL_BOW =
            registerToolItem(
                    "caramel_bow", () -> new CaramelBowItem(new Properties().durability(384)));
    public static final RegistryObject<Item> CARAMEL_CROSSBOW =
            registerToolItem(
                    "caramel_crossbow",
                    () -> new CaramelCrossbowItem(new Properties().durability(465)));
    public static final RegistryObject<Item> FORK =
            registerToolItem(
                    "fork",
                    () ->
                            new ForkItem(
                                    CCItemTiers.MARSHMALLOW,
                                    4.5F,
                                    -2.9F,
                                    new Properties().durability(326)));
    public static final RegistryObject<Item> LICORICE_SPEAR =
            registerToolItem(
                    "licorice_spear",
                    () -> new SwordItem(CCItemTiers.LICORICE, 2, -2.2F, new Properties()));
    public static final RegistryObject<Item> GUMMY_BALL =
            registerPortItem("gummy_ball", () -> new GummyBallItem(new Properties().stacksTo(16)));
    public static final RegistryObject<Item> LEMON_JELLY_BALL =
            registerPortItem("lemon_jelly_ball");
    public static final RegistryObject<Item> RASPBERRY_JELLY_BALL =
            registerPortItem("raspberry_jelly_ball");
    public static final RegistryObject<Item> MINT_JELLY_BALL = registerPortItem("mint_jelly_ball");
    public static final RegistryObject<Item> PEZ_JELLY_BALL = registerPortItem("pez_jelly_ball");
    public static final RegistryObject<Item> CARAMEL_KING_JELLY_BALL =
            registerPortItem("caramel_king_jelly_ball");
    public static final RegistryObject<Item> STRAWBERRY_QUEEN_JELLY_BALL =
            registerPortItem("strawberry_queen_jelly_ball");
    public static final RegistryObject<Item> LEMON_JELLY_SLICE =
            registerPortItem(
                    "lemon_jelly_slice",
                    () ->
                            new PlaceableJellyFoodItem(
                                    CCBlocks.LEMON_JELLY_FOOD.get(), foodProperties(7, 0.4F)));
    public static final RegistryObject<Item> RASPBERRY_JELLY_SLICE =
            registerPortItem(
                    "raspberry_jelly_slice",
                    () ->
                            new PlaceableJellyFoodItem(
                                    CCBlocks.RASPBERRY_JELLY_FOOD.get(), foodProperties(7, 0.4F)));
    public static final RegistryObject<Item> MINT_JELLY_SLICE =
            registerPortItem(
                    "mint_jelly_slice",
                    () ->
                            new PlaceableJellyFoodItem(
                                    CCBlocks.MINT_JELLY_FOOD.get(), foodProperties(7, 0.4F)));
    public static final RegistryObject<Item> CARAMEL_JELLY =
            registerPortItem(
                    "caramel_jelly",
                    () ->
                            new StrawberryJellyItem(
                                    CCBlocks.CARAMEL_JELLY_BLOCK.get(), new Properties()));
    public static final RegistryObject<Item> STRAWBERRY_JELLY =
            registerPortItem(
                    "strawberry_jelly",
                    () ->
                            new StrawberryJellyItem(
                                    CCBlocks.STRAWBERRY_JELLY_BLOCK.get(), new Properties()));
    public static final RegistryObject<Item> CARAMEL_JELLY_SLICE =
            registerFood("caramel_jelly_slice", 12, 0.6F);
    public static final RegistryObject<Item> STRAWBERRY_JELLY_SLICE =
            registerFood("strawberry_jelly_slice", 12, 0.6F);
    public static final RegistryObject<Item> ROYAL_RATIONS =
            registerPortItem(
                    "royal_rations",
                    () ->
                            new StrawberryJellyItem(
                                    CCBlocks.ROYAL_RATIONS_BLOCK.get(), new Properties()));
    public static final RegistryObject<Item> ROYAL_RATIONS_SLICE =
            registerFood("royal_rations_slice", 20, 0.5F);
    public static final RegistryObject<Item> DYNAMITE =
            registerPortItem("dynamite", () -> new DynamiteItem(new Properties(), false));
    public static final RegistryObject<Item> GLUE_DYNAMITE =
            registerPortItem("glue_dynamite", () -> new DynamiteItem(new Properties(), true));
    public static final RegistryObject<Item> JELLY_WAND =
            registerToolItem("jelly_wand", () -> new JellyWandItem(new Properties().stacksTo(1)));
    public static final RegistryObject<Item> JUMP_WAND =
            registerToolItem("jump_wand", () -> new JumpWandItem(new Properties().stacksTo(1)));
    public static final RegistryObject<Item> WIKI =
            registerPortItem("wiki", () -> new WikiItem(new Properties().stacksTo(1)));
    public static final RegistryObject<Item> MARSHMALLOW_SIGN =
            registerSignItem(
                    "marshmallow_sign",
                    () -> CCBlocks.MARSHMALLOW_SIGN.get(),
                    () -> CCBlocks.MARSHMALLOW_WALL_SIGN.get());
    public static final RegistryObject<Item> MARSHMALLOW_SIGN_LIGHT =
            registerSignItem(
                    "marshmallow_sign_light",
                    () -> CCBlocks.MARSHMALLOW_SIGN_LIGHT.get(),
                    () -> CCBlocks.MARSHMALLOW_WALL_SIGN_LIGHT.get());
    public static final RegistryObject<Item> MARSHMALLOW_SIGN_DARK =
            registerSignItem(
                    "marshmallow_sign_dark",
                    () -> CCBlocks.MARSHMALLOW_SIGN_DARK.get(),
                    () -> CCBlocks.MARSHMALLOW_WALL_SIGN_DARK.get());
    public static final RegistryObject<Item> MILK_CHOCOLATE_SIGN =
            registerSignItem(
                    "milk_chocolate_sign",
                    () -> CCBlocks.MILK_CHOCOLATE_SIGN.get(),
                    () -> CCBlocks.MILK_CHOCOLATE_WALL_SIGN.get());
    public static final RegistryObject<Item> WHITE_CHOCOLATE_SIGN =
            registerSignItem(
                    "white_chocolate_sign",
                    () -> CCBlocks.WHITE_CHOCOLATE_SIGN.get(),
                    () -> CCBlocks.WHITE_CHOCOLATE_WALL_SIGN.get());
    public static final RegistryObject<Item> DARK_CHOCOLATE_SIGN =
            registerSignItem(
                    "dark_chocolate_sign",
                    () -> CCBlocks.DARK_CHOCOLATE_SIGN.get(),
                    () -> CCBlocks.DARK_CHOCOLATE_WALL_SIGN.get());
    public static final RegistryObject<Item> BEETLE_KEY = registerPortItem("beetle_key");
    public static final RegistryObject<Item> JELLY_KEY =
            registerPortItem(
                    "jelly_key", () -> new JellyDungeonKeyItem(new Properties().stacksTo(1)));
    public static final RegistryObject<Item> JELLY_SENTRY_KEY =
            registerPortItem("jelly_sentry_key");
    public static final RegistryObject<Item> JELLY_BOSS_KEY = registerPortItem("jelly_boss_key");
    public static final RegistryObject<Item> SUGUARD_SENTRY_KEY =
            registerPortItem("suguard_sentry_key");
    public static final RegistryObject<Item> SUGUARD_BOSS_KEY =
            registerPortItem("suguard_boss_key");
    public static final RegistryObject<Item> SUGUARD_KEY =
            registerPortItem(
                    "suguard_key",
                    () -> new JellyDungeonKeyItem(new Properties().stacksTo(1), true));
    public static final RegistryObject<Item> SKY_KEY = registerPortItem("sky_key");
    public static final RegistryObject<Item> CHEWING_GUM_EMBLEM =
            registerEmblem("chewing_gum_emblem", "tooltip.confect.chewing_gum_emblem");
    public static final RegistryObject<Item> CRANBERRY_EMBLEM =
            registerEmblem("cranberry_emblem", "tooltip.confect.cranberry_emblem");
    public static final RegistryObject<Item> GINGERBREAD_EMBLEM =
            registerEmblem("gingerbread_emblem", "tooltip.confect.gingerbread_emblem");
    public static final RegistryObject<Item> HONEY_EMBLEM =
            registerEmblem("honey_emblem", "tooltip.confect.honey_emblem");
    public static final RegistryObject<Item> JELLY_EMBLEM =
            registerEmblem("jelly_emblem", "tooltip.confect.jelly_emblem");
    public static final RegistryObject<Item> SKY_EMBLEM =
            registerEmblem("sky_emblem", "tooltip.confect.sky_emblem");
    public static final RegistryObject<Item> SUGUARD_EMBLEM =
            registerEmblem("suguard_emblem", "tooltip.confect.suguard_emblem");
    public static final RegistryObject<Item> WATER_EMBLEM =
            registerEmblem("water_emblem", "tooltip.confect.water_emblem");
    public static final RegistryObject<Item> JELLY_CROWN =
            registerPortItem(
                    "jelly_crown",
                    () ->
                            new CCArmorItem(
                                    CCArmorMaterials.JELLY,
                                    Type.HELMET,
                                    new Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> WATER_MASK =
            registerPortItem(
                    "water_mask",
                    () ->
                            new CCArmorItem(
                                    CCArmorMaterials.MASK,
                                    Type.HELMET,
                                    new Properties().stacksTo(1)));
    public static final RegistryObject<Item> RECORD_1 =
            registerRecord("record_1", CCSoundEvents.RECORD_CD_1, 6330);
    public static final RegistryObject<Item> RECORD_2 =
            registerRecord("record_2", CCSoundEvents.RECORD_CD_2, 1961);
    public static final RegistryObject<Item> RECORD_3 =
            registerRecord("record_3", CCSoundEvents.RECORD_CD_3, 2259);
    public static final RegistryObject<Item> RECORD_4 =
            registerRecord("record_4", CCSoundEvents.RECORD_CD_4, 5911);
    public static final RegistryObject<Item> CARAMEL_BUCKET =
            registerPortItem(
                    "caramel_bucket",
                    () ->
                            new BucketItem(
                                    CCFluids.SOURCE_CARAMEL,
                                    new Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final RegistryObject<Item> GRENADINE_BUCKET =
            registerPortItem(
                    "grenadine_bucket",
                    () ->
                            new BucketItem(
                                    CCFluids.SOURCE_GRENADINE,
                                    new Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    private static final CCItems.ToolSet MARSHMALLOW_TOOLS =
            registerToolSet("marshmallow", CCItemTiers.MARSHMALLOW);
    private static final CCItems.ToolSet LICORICE_TOOLS =
            registerToolSet("licorice", CCItemTiers.LICORICE);
    private static final CCItems.ToolSet HONEY_TOOLS = registerToolSet("honey", CCItemTiers.HONEY);
    private static final CCItems.ToolSet PEZ_TOOLS = registerToolSet("pez", CCItemTiers.PEZ);
    public static final RegistryObject<Item> MARSHMALLOW_SWORD = MARSHMALLOW_TOOLS.sword;
    public static final RegistryObject<Item> MARSHMALLOW_SHOVEL = MARSHMALLOW_TOOLS.shovel;
    public static final RegistryObject<Item> MARSHMALLOW_PICKAXE = MARSHMALLOW_TOOLS.pickaxe;
    public static final RegistryObject<Item> MARSHMALLOW_AXE = MARSHMALLOW_TOOLS.axe;
    public static final RegistryObject<Item> MARSHMALLOW_HOE = MARSHMALLOW_TOOLS.hoe;
    public static final RegistryObject<Item> LICORICE_SWORD = LICORICE_TOOLS.sword;
    public static final RegistryObject<Item> LICORICE_SHOVEL = LICORICE_TOOLS.shovel;
    public static final RegistryObject<Item> LICORICE_PICKAXE = LICORICE_TOOLS.pickaxe;
    public static final RegistryObject<Item> LICORICE_AXE = LICORICE_TOOLS.axe;
    public static final RegistryObject<Item> LICORICE_HOE = LICORICE_TOOLS.hoe;
    public static final RegistryObject<Item> HONEY_SWORD = HONEY_TOOLS.sword;
    public static final RegistryObject<Item> HONEY_SHOVEL = HONEY_TOOLS.shovel;
    public static final RegistryObject<Item> HONEY_PICKAXE = HONEY_TOOLS.pickaxe;
    public static final RegistryObject<Item> HONEY_AXE = HONEY_TOOLS.axe;
    public static final RegistryObject<Item> HONEY_HOE = HONEY_TOOLS.hoe;
    public static final RegistryObject<Item> PEZ_SWORD = PEZ_TOOLS.sword;
    public static final RegistryObject<Item> PEZ_SHOVEL = PEZ_TOOLS.shovel;
    public static final RegistryObject<Item> PEZ_PICKAXE = PEZ_TOOLS.pickaxe;
    public static final RegistryObject<Item> PEZ_AXE = PEZ_TOOLS.axe;
    public static final RegistryObject<Item> PEZ_HOE = PEZ_TOOLS.hoe;
    public static final RegistryObject<Item> HONEY_HELMET =
            registerArmor("honey_helmet", CCArmorMaterials.HONEY, Type.HELMET);
    public static final RegistryObject<Item> HONEY_PLATE =
            registerArmor("honey_plate", CCArmorMaterials.HONEY, Type.CHESTPLATE);
    public static final RegistryObject<Item> HONEY_LEGGINGS =
            registerArmor("honey_leggings", CCArmorMaterials.HONEY, Type.LEGGINGS);
    public static final RegistryObject<Item> HONEY_BOOTS =
            registerArmor("honey_boots", CCArmorMaterials.HONEY, Type.BOOTS);
    public static final RegistryObject<Item> LICORICE_HELMET =
            registerArmor("licorice_helmet", CCArmorMaterials.LICORICE, Type.HELMET);
    public static final RegistryObject<Item> LICORICE_PLATE =
            registerArmor("licorice_plate", CCArmorMaterials.LICORICE, Type.CHESTPLATE);
    public static final RegistryObject<Item> LICORICE_LEGGINGS =
            registerArmor("licorice_leggings", CCArmorMaterials.LICORICE, Type.LEGGINGS);
    public static final RegistryObject<Item> LICORICE_BOOTS =
            registerArmor("licorice_boots", CCArmorMaterials.LICORICE, Type.BOOTS);
    public static final RegistryObject<Item> PEZ_HELMET =
            registerArmor("pez_helmet", CCArmorMaterials.PEZ, Type.HELMET);
    public static final RegistryObject<Item> PEZ_PLATE =
            registerArmor("pez_plate", CCArmorMaterials.PEZ, Type.CHESTPLATE);
    public static final RegistryObject<Item> PEZ_LEGGINGS =
            registerArmor("pez_leggings", CCArmorMaterials.PEZ, Type.LEGGINGS);
    public static final RegistryObject<Item> PEZ_BOOTS =
            registerArmor("pez_boots", CCArmorMaterials.PEZ, Type.BOOTS);
    public static final RegistryObject<Item> JELLY_BOOTS =
            registerArmor("jelly_boots", CCArmorMaterials.JELLY, Type.BOOTS);
    public static final RegistryObject<Item> CANDY_PIG_SPAWN_EGG =
            registerSpawnEgg("candy_pig_spawn_egg", CCEntityTypes.CANDY_PIG, 15844291, 16471895);
    public static final RegistryObject<Item> WAFFLE_SHEEP_SPAWN_EGG =
            registerSpawnEgg(
                    "waffle_sheep_spawn_egg", CCEntityTypes.WAFFLE_SHEEP, 15844291, 16760832);
    public static final RegistryObject<Item> CANDY_CREEPER_SPAWN_EGG =
            registerSpawnEgg(
                    "candy_creeper_spawn_egg", CCEntityTypes.CANDY_CREEPER, 15844291, 7829367);
    public static final RegistryObject<Item> COTTON_CANDY_SPIDER_SPAWN_EGG =
            registerSpawnEgg(
                    "cotton_candy_spider_spawn_egg",
                    CCEntityTypes.COTTON_CANDY_SPIDER,
                    15844291,
                    10485760);
    public static final RegistryObject<Item> SUGUARD_SPAWN_EGG =
            registerSpawnEgg("suguard_spawn_egg", CCEntityTypes.SUGUARD, 15844291, 9306242);
    public static final RegistryObject<Item> MAGE_SUGUARD_SPAWN_EGG =
            registerSpawnEgg(
                    "mage_suguard_spawn_egg", CCEntityTypes.MAGE_SUGUARD, 15844291, 15416576);
    public static final RegistryObject<Item> CANDY_WOLF_SPAWN_EGG =
            registerSpawnEgg("candy_wolf_spawn_egg", CCEntityTypes.CANDY_WOLF, 15844291, 14540253);
    public static final RegistryObject<Item> GUMMY_BUNNY_SPAWN_EGG =
            registerSpawnEgg(
                    "gummy_bunny_spawn_egg", CCEntityTypes.GUMMY_BUNNY, 15844291, 15662899);
    public static final RegistryObject<Item> COTTON_CANDY_SHEEP_SPAWN_EGG =
            registerSpawnEgg(
                    "cotton_candy_sheep_spawn_egg",
                    CCEntityTypes.COTTON_CANDY_SHEEP,
                    16724991,
                    16764159);
    public static final RegistryObject<Item> EASTER_CHICKEN_SPAWN_EGG =
            registerSpawnEgg(
                    "easter_chicken_spawn_egg", CCEntityTypes.EASTER_CHICKEN, 10053137, 7816209);
    public static final RegistryObject<Item> GUMMY_MOUSE_SPAWN_EGG =
            registerSpawnEgg("gummy_mouse_spawn_egg", CCEntityTypes.GUMMY_MOUSE, 65280, 3390259);
    public static final RegistryObject<Item> GUMMY_BEAR_SPAWN_EGG =
            registerSpawnEgg("gummy_bear_spawn_egg", CCEntityTypes.GUMMY_BEAR, 65280, 3390259);
    public static final RegistryObject<Item> CARAMEL_BEE_SPAWN_EGG =
            registerSpawnEgg(
                    "caramel_bee_spawn_egg", CCEntityTypes.CARAMEL_BEE, 15844291, 16678657);
    public static final RegistryObject<Item> GINGERBREAD_MAN_SPAWN_EGG =
            registerSpawnEgg(
                    "gingerbread_man_spawn_egg", CCEntityTypes.GINGERBREAD_MAN, 15844291, 6371339);
    public static final RegistryObject<Item> CANDY_FISH_SPAWN_EGG =
            registerSpawnEgg("candy_fish_spawn_egg", CCEntityTypes.CANDY_FISH, 15844291, 3801567);
    public static final RegistryObject<Item> PINGOUIN_SPAWN_EGG =
            registerSpawnEgg("pingouin_spawn_egg", CCEntityTypes.PINGOUIN, 15844291, 16777215);
    public static final RegistryObject<Item> BEETLE_SPAWN_EGG =
            registerSpawnEgg("beetle_spawn_egg", CCEntityTypes.BEETLE, 15844291, 2424934);
    public static final RegistryObject<Item> NESSIE_SPAWN_EGG =
            registerSpawnEgg("nessie_spawn_egg", CCEntityTypes.NESSIE, 15844291, 11133683);
    public static final RegistryObject<Item> DRAGON_SPAWN_EGG =
            registerSpawnEgg("dragon_spawn_egg", CCEntityTypes.DRAGON, 9290820, 10808831);
    public static final RegistryObject<Item> KING_BEETLE_SPAWN_EGG =
            registerSpawnEgg("king_beetle_spawn_egg", CCEntityTypes.KING_BEETLE, 9290820, 10813619);
    public static final RegistryObject<Item> MERMAID_SPAWN_EGG =
            registerSpawnEgg("mermaid_spawn_egg", CCEntityTypes.MERMAID, 5592405, 8225456);
    public static final RegistryObject<Item> NOUGAT_GOLEM_SPAWN_EGG =
            registerSpawnEgg(
                    "nougat_golem_spawn_egg", CCEntityTypes.NOUGAT_GOLEM, 14205324, 8411960);
    public static final RegistryObject<Item> YELLOW_JELLY_SPAWN_EGG =
            registerSpawnEgg(
                    "yellow_jelly_spawn_egg", CCEntityTypes.YELLOW_JELLY, 5592405, 16776960);
    public static final RegistryObject<Item> RED_JELLY_SPAWN_EGG =
            registerSpawnEgg("red_jelly_spawn_egg", CCEntityTypes.RED_JELLY, 5592405, 16711680);
    public static final RegistryObject<Item> TORNADO_JELLY_SPAWN_EGG =
            registerSpawnEgg(
                    "tornado_jelly_spawn_egg", CCEntityTypes.TORNADO_JELLY, 5592405, 65535);
    public static final RegistryObject<Item> PEZ_JELLY_SPAWN_EGG =
            registerSpawnEgg("pez_jelly_spawn_egg", CCEntityTypes.PEZ_JELLY, 9529087, 16777215);
    public static final RegistryObject<Item> KING_SLIME_SPAWN_EGG =
            registerSpawnEgg("king_slime_spawn_egg", CCEntityTypes.KING_SLIME, 11679800, 14908689);
    public static final RegistryObject<Item> JELLY_QUEEN_SPAWN_EGG =
            registerSpawnEgg(
                    "jelly_queen_spawn_egg", CCEntityTypes.JELLY_QUEEN, 16741235, 13566191);
    public static final RegistryObject<Item> BOSS_SUGUARD_SPAWN_EGG =
            registerSpawnEgg(
                    "boss_suguard_spawn_egg", CCEntityTypes.BOSS_SUGUARD, 16741235, 14671839);
    public static final RegistryObject<Item> BOSS_BEETLE_SPAWN_EGG =
            registerSpawnEgg("boss_beetle_spawn_egg", CCEntityTypes.BOSS_BEETLE, 16741235, 1842204);
    public static final RegistryObject<Item> BUTTER = registerSweetscapeFood("butter", 1, 1.0F);
    public static final RegistryObject<Item> COTTON_CANDY =
            registerSweetscapeFood("cotton_candy", 4, 0.5F);
    public static final RegistryObject<Item> WAFER_STICK =
            registerSweetscapeFood("wafer_stick", 5, 0.6F);
    public static final RegistryObject<Item> ROCK_CANDY =
            registerSweetscapeFood("rock_candy", 4, 0.2F);
    public static final RegistryObject<Item> WHITE_HARD_CANDY =
            registerSweetscapeFood("white_hard_candy", 2, 0.6F);
    public static final RegistryObject<Item> RED_HARD_CANDY =
            registerSweetscapeFood("red_hard_candy", 2, 0.6F);
    public static final RegistryObject<Item> GREEN_HARD_CANDY =
            registerSweetscapeFood("green_hard_candy", 2, 0.6F);
    public static final RegistryObject<Item> YELLOW_HARD_CANDY =
            registerSweetscapeFood("yellow_hard_candy", 2, 0.6F);
    public static final RegistryObject<Item> ORANGE_HARD_CANDY =
            registerSweetscapeFood("orange_hard_candy", 2, 0.6F);
    public static final RegistryObject<Item> LIGHT_BLUE_HARD_CANDY =
            registerSweetscapeFood("light_blue_hard_candy", 2, 0.6F);
    public static final RegistryObject<Item> PINK_HARD_CANDY =
            registerSweetscapeFood("pink_hard_candy", 2, 0.6F);
    public static final RegistryObject<Item> PURPLE_HARD_CANDY =
            registerSweetscapeFood("purple_hard_candy", 2, 0.6F);
    public static final RegistryObject<Item> WHITE_RED_HARD_CANDY =
            registerSweetscapeFood("white_red_hard_candy", 2, 0.6F);
    public static final RegistryObject<Item> WHITE_GREEN_HARD_CANDY =
            registerSweetscapeFood("white_green_hard_candy", 2, 0.6F);
    public static final RegistryObject<Item> WHITE_YELLOW_HARD_CANDY =
            registerSweetscapeFood("white_yellow_hard_candy", 2, 0.6F);
    public static final RegistryObject<Item> WHITE_ORANGE_HARD_CANDY =
            registerSweetscapeFood("white_orange_hard_candy", 2, 0.6F);
    public static final RegistryObject<Item> WHITE_LIGHT_BLUE_HARD_CANDY =
            registerSweetscapeFood("white_light_blue_hard_candy", 2, 0.6F);
    public static final RegistryObject<Item> WHITE_PINK_HARD_CANDY =
            registerSweetscapeFood("white_pink_hard_candy", 2, 0.6F);
    public static final RegistryObject<Item> WHITE_PURPLE_HARD_CANDY =
            registerSweetscapeFood("white_purple_hard_candy", 2, 0.6F);
    public static final RegistryObject<Item> RED_GREEN_HARD_CANDY =
            registerSweetscapeFood("red_green_hard_candy", 2, 0.6F);
    public static final RegistryObject<Item> MILK_BROWNIE =
            registerSweetscapeFood("milk_brownie", 4, 0.5F);
    public static final RegistryObject<Item> WHITE_BROWNIE =
            registerSweetscapeFood("white_brownie", 4, 0.5F);
    public static final RegistryObject<Item> DARK_BROWNIE =
            registerSweetscapeFood("dark_brownie", 4, 0.5F);
    public static final RegistryObject<Item> MILK_CHOCOLATE_BAR =
            registerSweetscapeFood("milk_chocolate_bar", 6, 0.6F);
    public static final RegistryObject<Item> WHITE_CHOCOLATE_BAR =
            registerSweetscapeFood("white_chocolate_bar", 6, 0.6F);
    public static final RegistryObject<Item> DARK_CHOCOLATE_BAR =
            registerSweetscapeFood("dark_chocolate_bar", 6, 0.6F);
    public static final RegistryObject<Item> RUBY_CHOCOLATE_BAR =
            registerSweetscapeFood("ruby_chocolate_bar", 6, 0.6F);
    public static final RegistryObject<Item> MILK_CHOCOLATE_EGG =
            registerSweetscapeFood("milk_chocolate_egg", 7, 0.8F);
    public static final RegistryObject<Item> WHITE_CHOCOLATE_EGG =
            registerSweetscapeFood("white_chocolate_egg", 7, 0.8F);
    public static final RegistryObject<Item> DARK_CHOCOLATE_EGG =
            registerSweetscapeFood("dark_chocolate_egg", 7, 0.8F);
    public static final RegistryObject<Item> RED_GUMMY =
            registerSweetscapeFood("red_gummy", 4, 0.6F);
    public static final RegistryObject<Item> ORANGE_GUMMY =
            registerSweetscapeFood("orange_gummy", 4, 0.6F);
    public static final RegistryObject<Item> YELLOW_GUMMY =
            registerSweetscapeFood("yellow_gummy", 4, 0.6F);
    public static final RegistryObject<Item> WHITE_GUMMY =
            registerSweetscapeFood("white_gummy", 4, 0.6F);
    public static final RegistryObject<Item> GREEN_GUMMY =
            registerSweetscapeFood("green_gummy", 4, 0.6F);
    public static final RegistryObject<Item> RED_GUMMY_WORM =
            registerSweetscapeFood("red_gummy_worm", 6, 1.0F);
    public static final RegistryObject<Item> ORANGE_GUMMY_WORM =
            registerSweetscapeFood("orange_gummy_worm", 6, 1.0F);
    public static final RegistryObject<Item> YELLOW_GUMMY_WORM =
            registerSweetscapeFood("yellow_gummy_worm", 6, 1.0F);
    public static final RegistryObject<Item> WHITE_GUMMY_WORM =
            registerSweetscapeFood("white_gummy_worm", 6, 1.0F);
    public static final RegistryObject<Item> GREEN_GUMMY_WORM =
            registerSweetscapeFood("green_gummy_worm", 6, 1.0F);
    public static final RegistryObject<Item> HOT_GUMMY_WORM =
            registerSweetscapeFood("hot_gummy_worm", 7, 1.1F);
    public static final RegistryObject<Item> TELEPORTER =
            registerSweetscapeSimple(
                    "teleporter", () -> new MagicCandyItem(foodProperties(1, 1.0F, true)));
    public static final RegistryObject<Item> MILK_CHOCOLATE_AXE =
            registerSweetscapeTool(
                    "milk_chocolate_axe",
                    () -> new AxeItem(CHOCOLATE, 5.5F, -3.0F, foodProperties(6, 0.6F)));
    public static final RegistryObject<Item> MILK_CHOCOLATE_PICKAXE =
            registerSweetscapeTool(
                    "milk_chocolate_pickaxe",
                    () -> new PickaxeItem(CHOCOLATE, 1, -2.8F, foodProperties(6, 0.6F)));
    public static final RegistryObject<Item> MILK_CHOCOLATE_SHOVEL =
            registerSweetscapeTool(
                    "milk_chocolate_shovel",
                    () -> new ShovelItem(CHOCOLATE, 1.5F, -3.0F, foodProperties(6, 0.6F)));
    public static final RegistryObject<Item> MILK_CHOCOLATE_SWORD =
            registerSweetscapeTool(
                    "milk_chocolate_sword",
                    () -> new SwordItem(CHOCOLATE, 3, -2.4F, foodProperties(6, 0.6F)));
    public static final RegistryObject<Item> MILK_CHOCOLATE_HOE =
            registerSweetscapeTool(
                    "milk_chocolate_hoe",
                    () -> new HoeItem(CHOCOLATE, -2, -1.0F, foodProperties(6, 0.6F)));
    public static final RegistryObject<Item> WHITE_CHOCOLATE_AXE =
            registerSweetscapeTool(
                    "white_chocolate_axe",
                    () -> new AxeItem(CHOCOLATE, 5.5F, -3.0F, foodProperties(6, 0.6F)));
    public static final RegistryObject<Item> WHITE_CHOCOLATE_PICKAXE =
            registerSweetscapeTool(
                    "white_chocolate_pickaxe",
                    () -> new PickaxeItem(CHOCOLATE, 1, -2.8F, foodProperties(6, 0.6F)));
    public static final RegistryObject<Item> WHITE_CHOCOLATE_SHOVEL =
            registerSweetscapeTool(
                    "white_chocolate_shovel",
                    () -> new ShovelItem(CHOCOLATE, 1.5F, -3.0F, foodProperties(6, 0.6F)));
    public static final RegistryObject<Item> WHITE_CHOCOLATE_SWORD =
            registerSweetscapeTool(
                    "white_chocolate_sword",
                    () -> new SwordItem(CHOCOLATE, 3, -2.4F, foodProperties(6, 0.6F)));
    public static final RegistryObject<Item> WHITE_CHOCOLATE_HOE =
            registerSweetscapeTool(
                    "white_chocolate_hoe",
                    () -> new HoeItem(CHOCOLATE, -2, -1.0F, foodProperties(6, 0.6F)));
    public static final RegistryObject<Item> DARK_CHOCOLATE_AXE =
            registerSweetscapeTool(
                    "dark_chocolate_axe",
                    () -> new AxeItem(CHOCOLATE, 5.5F, -3.0F, foodProperties(6, 0.6F)));
    public static final RegistryObject<Item> DARK_CHOCOLATE_PICKAXE =
            registerSweetscapeTool(
                    "dark_chocolate_pickaxe",
                    () -> new PickaxeItem(CHOCOLATE, 1, -2.8F, foodProperties(6, 0.6F)));
    public static final RegistryObject<Item> DARK_CHOCOLATE_SHOVEL =
            registerSweetscapeTool(
                    "dark_chocolate_shovel",
                    () -> new ShovelItem(CHOCOLATE, 1.5F, -3.0F, foodProperties(6, 0.6F)));
    public static final RegistryObject<Item> DARK_CHOCOLATE_SWORD =
            registerSweetscapeTool(
                    "dark_chocolate_sword",
                    () -> new SwordItem(CHOCOLATE, 3, -2.4F, foodProperties(6, 0.6F)));
    public static final RegistryObject<Item> DARK_CHOCOLATE_HOE =
            registerSweetscapeTool(
                    "dark_chocolate_hoe",
                    () -> new HoeItem(CHOCOLATE, -2, -1.0F, foodProperties(6, 0.6F)));
    public static final RegistryObject<Item> COTTON_CANDY_AXE =
            registerSweetscapeTool(
                    "cotton_candy_axe",
                    () -> new AxeItem(COTTON_CANDY_TIER, 5.0F, -3.0F, foodProperties(1, 0.6F)));
    public static final RegistryObject<Item> COTTON_CANDY_PICKAXE =
            registerSweetscapeTool(
                    "cotton_candy_pickaxe",
                    () -> new PickaxeItem(COTTON_CANDY_TIER, 1, -2.8F, foodProperties(1, 0.6F)));
    public static final RegistryObject<Item> COTTON_CANDY_SHOVEL =
            registerSweetscapeTool(
                    "cotton_candy_shovel",
                    () -> new ShovelItem(COTTON_CANDY_TIER, 1.5F, -3.0F, foodProperties(1, 0.6F)));
    public static final RegistryObject<Item> COTTON_CANDY_SWORD =
            registerSweetscapeTool(
                    "cotton_candy_sword",
                    () -> new SwordItem(COTTON_CANDY_TIER, 3, -2.4F, foodProperties(1, 0.6F)));
    public static final RegistryObject<Item> COTTON_CANDY_HOE =
            registerSweetscapeTool(
                    "cotton_candy_hoe",
                    () -> new HoeItem(COTTON_CANDY_TIER, -2, -1.0F, foodProperties(1, 0.6F)));
    public static final RegistryObject<Item> LIQUID_CHOCOLATE_BUCKET =
            registerSweetscapeSimple(
                    "liquid_chocolate_bucket",
                    () ->
                            new BucketItem(
                                    CCFluids.SOURCE_LIQUID_CHOCOLATE,
                                    new Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final RegistryObject<Item> LIQUID_CANDY_BUCKET =
            registerSweetscapeSimple(
                    "liquid_candy_bucket",
                    () ->
                            new BucketItem(
                                    CCFluids.SOURCE_LIQUID_CANDY,
                                    new Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    private CCItems() {}

    public static <T extends Block> RegistryObject<Item> registerBlockItem(
            String name, RegistryObject<T> block) {
        RegistryObject<Item> item = ITEMS.register(name, () -> createBlockItem(name, block.get()));
        BLOCK_ITEMS.add(item);
        return item;
    }

    private static Item createBlockItem(String name, Block block) {
        Properties properties = new Properties();

        return (Item)
                (switch (name) {
                    case "marshmallow_door",
                                    "marshmallow_door_dark",
                                    "marshmallow_door_light",
                                    "mint_door",
                                    "milk_chocolate_door",
                                    "white_chocolate_door",
                                    "dark_chocolate_door" ->
                            new DoubleHighBlockItem(block, properties);
                    case "cotton_candy_bed_block",
                                    "mint_bed_block",
                                    "banana_seaweed_bed_block",
                                    "chewing_gum_bed_block" ->
                            new BedItem(block, properties.stacksTo(1));
                    case "honey_torch" ->
                            new StandingAndWallBlockItem(
                                    block,
                                    CCBlocks.HONEY_WALL_TORCH.get(),
                                    properties,
                                    Direction.DOWN);
                    case "marshmallow_slice", "marshmallow_flower_block" ->
                            new PlaceOnWaterBlockItem(block, properties);
                    default -> new BlockItem(block, properties);
                });
    }

    private static RegistryObject<Item> registerPortItem(String name) {
        RegistryObject<Item> item = ITEMS.register(name, () -> new Item(new Properties()));
        PORT_ITEMS.add(item);
        return item;
    }

    private static RegistryObject<Item> registerPortItem(
            String name, Supplier<? extends Item> itemSupplier) {
        RegistryObject<Item> item = ITEMS.register(name, itemSupplier);
        PORT_ITEMS.add(item);
        return item;
    }

    private static RegistryObject<Item> registerToolItem(
            String name, Supplier<? extends Item> itemSupplier) {
        RegistryObject<Item> item = ITEMS.register(name, itemSupplier);
        TOOL_ITEMS.add(item);
        return item;
    }

    private static RegistryObject<Item> registerSweetscapeFood(
            String name, int nutrition, float saturation) {
        return registerSweetscapeFood(name, nutrition, saturation, false);
    }

    private static RegistryObject<Item> registerSweetscapeFood(
            String name, int nutrition, float saturation, boolean alwaysEat) {
        RegistryObject<Item> item =
                ITEMS.register(
                        name, () -> new Item(foodProperties(nutrition, saturation, alwaysEat)));
        SIMPLE_ITEMS.add(item);
        return item;
    }

    private static RegistryObject<Item> registerSweetscapeSimple(
            String name, Supplier<? extends Item> itemSupplier) {
        RegistryObject<Item> item = ITEMS.register(name, itemSupplier);
        SIMPLE_ITEMS.add(item);
        return item;
    }

    private static RegistryObject<Item> registerSweetscapeTool(
            String name, Supplier<? extends Item> itemSupplier) {
        RegistryObject<Item> item = ITEMS.register(name, itemSupplier);
        TOOL_ITEMS.add(item);
        return item;
    }

    private static RegistryObject<Item> registerFood(String name, int nutrition, float saturation) {
        return registerFood(name, nutrition, saturation, false);
    }

    private static RegistryObject<Item> registerFood(
            String name, int nutrition, float saturation, boolean alwaysEat) {
        return registerPortItem(
                name, () -> new Item(foodProperties(nutrition, saturation, alwaysEat)));
    }

    private static RegistryObject<Item> registerEmblem(String name, String descriptionKey) {
        return registerPortItem(name, () -> new EmblemItem(descriptionKey, new Properties()));
    }

    private static Properties foodProperties(int nutrition, float saturation) {
        return foodProperties(nutrition, saturation, false);
    }

    private static Properties foodProperties(int nutrition, float saturation, boolean alwaysEat) {
        Builder builder = new Builder().nutrition(nutrition).saturationMod(saturation);
        if (alwaysEat) {
            builder.alwaysEat();
        }

        return new Properties().food(builder.build());
    }

    private static RegistryObject<Item> registerRecord(
            String name, RegistryObject<SoundEvent> sound, int lengthInTicks) {
        return registerPortItem(
                name,
                () ->
                        new RecordItem(
                                1,
                                sound,
                                new Properties().stacksTo(1).rarity(Rarity.RARE),
                                lengthInTicks));
    }

    private static <T extends Mob> RegistryObject<Item> registerSpawnEgg(
            String name,
            RegistryObject<EntityType<T>> entityType,
            int backgroundColor,
            int highlightColor) {
        return registerPortItem(
                name,
                () ->
                        new ForgeSpawnEggItem(
                                entityType, backgroundColor, highlightColor, new Properties()));
    }

    private static RegistryObject<Item> registerSeedItem(
            String name, Supplier<? extends Block> block) {
        RegistryObject<Item> item =
                ITEMS.register(name, () -> new ItemNameBlockItem(block.get(), new Properties()));
        PORT_ITEMS.add(item);
        return item;
    }

    private static RegistryObject<Item> registerSignItem(
            String name, Supplier<? extends Block> standing, Supplier<? extends Block> wall) {
        RegistryObject<Item> item =
                ITEMS.register(
                        name,
                        () ->
                                new SignItem(
                                        new Properties().stacksTo(16), standing.get(), wall.get()));
        BLOCK_ITEMS.add(item);
        return item;
    }

    private static CCItems.ToolSet registerToolSet(String prefix, Tier tier) {
        return new CCItems.ToolSet(
                registerToolItem(
                        prefix + "_sword", () -> new SwordItem(tier, 3, -2.4F, new Properties())),
                registerToolItem(
                        prefix + "_shovel",
                        () -> new ShovelItem(tier, 1.5F, -3.0F, new Properties())),
                registerToolItem(
                        prefix + "_pickaxe",
                        () -> new PickaxeItem(tier, 1, -2.8F, new Properties())),
                registerToolItem(
                        prefix + "_axe", () -> new AxeItem(tier, 5.0F, -3.1F, new Properties())),
                registerToolItem(
                        prefix + "_hoe", () -> new HoeItem(tier, -2, -1.0F, new Properties())));
    }

    private static RegistryObject<Item> registerArmor(
            String name, CCArmorMaterials material, Type type) {
        return registerToolItem(name, () -> new CCArmorItem(material, type, new Properties()));
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    private record ToolSet(
            RegistryObject<Item> sword,
            RegistryObject<Item> shovel,
            RegistryObject<Item> pickaxe,
            RegistryObject<Item> axe,
            RegistryObject<Item> hoe) {}
}
