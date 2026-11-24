package com.valentin4311.glazeflan.registry;

import com.valentin4311.glazeflan.entity.YellowJellyEntity;
import com.valentin4311.glazeflan.entity.RedJellyEntity;
import com.valentin4311.glazeflan.entity.TornadoJellyEntity;
import com.valentin4311.glazeflan.entity.PezJellyEntity;
import com.valentin4311.glazeflan.entity.KingSlimeEntity;
import com.valentin4311.glazeflan.entity.JellyQueenEntity;
import com.valentin4311.glazeflan.entity.BasicCandySlimeEntity;
import com.valentin4311.glazeflan.entity.BasicCandySpiderEntity;
import com.valentin4311.glazeflan.entity.BasicCandyZombieEntity;
import com.valentin4311.glazeflan.entity.CandyCreeperEntity;
import com.valentin4311.glazeflan.entity.CandyFishEntity;
import com.valentin4311.glazeflan.entity.CandyPigEntity;
import com.valentin4311.glazeflan.entity.CandyWolfEntity;
import com.valentin4311.glazeflan.entity.CaramelBeeEntity;
import com.valentin4311.glazeflan.entity.CottonCandySheepEntity;
import com.valentin4311.glazeflan.entity.CottonCandySpiderEntity;
import com.valentin4311.glazeflan.entity.DynamiteEntity;
import com.valentin4311.glazeflan.entity.EasterChickenEntity;
import com.valentin4311.glazeflan.entity.GingerbreadManEntity;
import com.valentin4311.glazeflan.entity.GlueDynamiteEntity;
import com.valentin4311.glazeflan.entity.GummyBallEntity;
import com.valentin4311.glazeflan.entity.GummyBearEntity;
import com.valentin4311.glazeflan.entity.GummyBunnyEntity;
import com.valentin4311.glazeflan.entity.GummyMouseEntity;
import com.valentin4311.glazeflan.entity.HoneyArrowEntity;
import com.valentin4311.glazeflan.entity.HoneyBoltEntity;
import com.valentin4311.glazeflan.entity.HostileCandyHumanoidEntity;
import com.valentin4311.glazeflan.entity.NessieEntity;
import com.valentin4311.glazeflan.entity.NougatGolemEntity;
import com.valentin4311.glazeflan.entity.PingouinEntity;
import com.valentin4311.glazeflan.entity.ThrownForkBlockEntity;
import com.valentin4311.glazeflan.entity.ThrownForkEntity;
import com.valentin4311.glazeflan.entity.WaffleSheepEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.EntityType.EntityFactory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CCEntityTypes {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "glazeflan");
    public static final RegistryObject<EntityType<HoneyArrowEntity>> HONEY_ARROW = ENTITY_TYPES.register(
        "honey_arrow",
        () -> Builder.<HoneyArrowEntity>of(HoneyArrowEntity::new, MobCategory.MISC)
                .sized(0.5F, 0.5F)
                .clientTrackingRange(4)
                .updateInterval(20)
                .build("glazeflan:honey_arrow")
    );
    public static final RegistryObject<EntityType<HoneyBoltEntity>> HONEY_BOLT = ENTITY_TYPES.register(
        "honey_bolt",
        () -> Builder.<HoneyBoltEntity>of(HoneyBoltEntity::new, MobCategory.MISC)
                .sized(0.5F, 0.5F)
                .clientTrackingRange(4)
                .updateInterval(20)
                .build("glazeflan:honey_bolt")
    );
    public static final RegistryObject<EntityType<DynamiteEntity>> DYNAMITE = ENTITY_TYPES.register(
        "dynamite",
        () -> Builder.<DynamiteEntity>of(DynamiteEntity::new, MobCategory.MISC)
                .sized(0.25F, 0.25F)
                .clientTrackingRange(4)
                .updateInterval(10)
                .build("glazeflan:dynamite")
    );
    public static final RegistryObject<EntityType<GlueDynamiteEntity>> GLUE_DYNAMITE = ENTITY_TYPES.register(
        "glue_dynamite",
        () -> Builder.<GlueDynamiteEntity>of(GlueDynamiteEntity::new, MobCategory.MISC)
                .sized(0.25F, 0.25F)
                .clientTrackingRange(4)
                .updateInterval(10)
                .build("glazeflan:glue_dynamite")
    );
    public static final RegistryObject<EntityType<GummyBallEntity>> GUMMY_BALL = ENTITY_TYPES.register(
        "gummy_ball",
        () -> Builder.<GummyBallEntity>of(GummyBallEntity::new, MobCategory.MISC)
                .sized(0.25F, 0.25F)
                .clientTrackingRange(8)
                .updateInterval(10)
                .build("glazeflan:gummy_ball")
    );
    public static final RegistryObject<EntityType<ThrownForkEntity>> THROWN_FORK = ENTITY_TYPES.register(
        "thrown_fork",
        () -> Builder.<ThrownForkEntity>of(ThrownForkEntity::new, MobCategory.MISC)
                .sized(0.5F, 0.5F)
                .clientTrackingRange(4)
                .updateInterval(20)
                .build("glazeflan:thrown_fork")
    );
    public static final RegistryObject<EntityType<ThrownForkBlockEntity>> THROWN_FORK_BLOCK = ENTITY_TYPES.register(
        "thrown_fork_block",
        () -> Builder.<ThrownForkBlockEntity>of(ThrownForkBlockEntity::new, MobCategory.MISC)
                .sized(0.65F, 0.65F)
                .clientTrackingRange(8)
                .updateInterval(2)
                .build("glazeflan:thrown_fork_block")
    );
    public static final RegistryObject<EntityType<CandyPigEntity>> CANDY_PIG = ENTITY_TYPES.register(
        "candy_pig", () -> Builder.of(CandyPigEntity::new, MobCategory.CREATURE).sized(0.9F, 0.9F).clientTrackingRange(10).build("glazeflan:candy_pig")
    );
    public static final RegistryObject<EntityType<WaffleSheepEntity>> WAFFLE_SHEEP = ENTITY_TYPES.register(
        "waffle_sheep",
        () -> Builder.of(WaffleSheepEntity::new, MobCategory.CREATURE).sized(0.9F, 1.3F).clientTrackingRange(10).build("glazeflan:waffle_sheep")
    );
    public static final RegistryObject<EntityType<CandyCreeperEntity>> CANDY_CREEPER = ENTITY_TYPES.register(
        "candy_creeper",
        () -> Builder.of(CandyCreeperEntity::new, MobCategory.MONSTER).sized(0.6F, 1.7F).clientTrackingRange(8).build("glazeflan:candy_creeper")
    );
    public static final RegistryObject<EntityType<CottonCandySpiderEntity>> COTTON_CANDY_SPIDER = ENTITY_TYPES.register(
        "cotton_candy_spider",
        () -> Builder.of(CottonCandySpiderEntity::new, MobCategory.MONSTER).sized(1.4F, 0.9F).clientTrackingRange(8).build("glazeflan:cotton_candy_spider")
    );
    public static final RegistryObject<EntityType<CandyWolfEntity>> CANDY_WOLF = ENTITY_TYPES.register(
        "candy_wolf", () -> Builder.of(CandyWolfEntity::new, MobCategory.CREATURE).sized(0.6F, 0.85F).clientTrackingRange(10).build("glazeflan:candy_wolf")
    );
    public static final RegistryObject<EntityType<GummyBunnyEntity>> GUMMY_BUNNY = ENTITY_TYPES.register(
        "gummy_bunny",
        () -> Builder.of(GummyBunnyEntity::new, MobCategory.CREATURE).sized(0.5F, 0.4F).clientTrackingRange(10).build("glazeflan:gummy_bunny")
    );
    public static final RegistryObject<EntityType<CottonCandySheepEntity>> COTTON_CANDY_SHEEP = ENTITY_TYPES.register(
        "cotton_candy_sheep",
        () -> Builder.of(CottonCandySheepEntity::new, MobCategory.CREATURE).sized(0.9F, 1.3F).clientTrackingRange(10).build("glazeflan:cotton_candy_sheep")
    );
    public static final RegistryObject<EntityType<EasterChickenEntity>> EASTER_CHICKEN = ENTITY_TYPES.register(
        "easter_chicken",
        () -> Builder.of(EasterChickenEntity::new, MobCategory.CREATURE).sized(0.4F, 0.7F).clientTrackingRange(10).build("glazeflan:easter_chicken")
    );
    public static final RegistryObject<EntityType<GummyMouseEntity>> GUMMY_MOUSE = ENTITY_TYPES.register(
        "gummy_mouse",
        () -> Builder.of(GummyMouseEntity::new, MobCategory.CREATURE).sized(0.35F, 0.2F).clientTrackingRange(10).build("glazeflan:gummy_mouse")
    );
    public static final RegistryObject<EntityType<GummyBearEntity>> GUMMY_BEAR = ENTITY_TYPES.register(
        "gummy_bear", () -> Builder.of(GummyBearEntity::new, MobCategory.CREATURE).sized(1.4F, 1.4F).clientTrackingRange(10).build("glazeflan:gummy_bear")
    );
    public static final RegistryObject<EntityType<BasicCandyZombieEntity>> SUGUARD = hostileHumanoid("suguard", 0.5F, 0.9F);
    public static final RegistryObject<EntityType<BasicCandyZombieEntity>> MAGE_SUGUARD = ENTITY_TYPES.register(
        "mage_suguard",
        () -> Builder.<BasicCandyZombieEntity>of(HostileCandyHumanoidEntity::new, MobCategory.MONSTER)
                .sized(0.5F, 0.9F)
                .clientTrackingRange(8)
                .fireImmune()
                .build("glazeflan:mage_suguard")
    );
    public static final RegistryObject<EntityType<CaramelBeeEntity>> CARAMEL_BEE = ENTITY_TYPES.register(
        "caramel_bee",
        () -> Builder.of(CaramelBeeEntity::new, MobCategory.MONSTER)
                .sized(0.8F, 1.0F)
                .clientTrackingRange(8)
                .updateInterval(1)
                .setShouldReceiveVelocityUpdates(true)
                .build("glazeflan:caramel_bee")
    );
    public static final RegistryObject<EntityType<GingerbreadManEntity>> GINGERBREAD_MAN = ENTITY_TYPES.register(
        "gingerbread_man",
        () -> Builder.of(GingerbreadManEntity::new, MobCategory.CREATURE).sized(0.3F, 0.9F).clientTrackingRange(10).build("glazeflan:gingerbread_man")
    );
    public static final RegistryObject<EntityType<CandyFishEntity>> CANDY_FISH = ENTITY_TYPES.register(
        "candy_fish",
        () -> Builder.of(CandyFishEntity::new, MobCategory.WATER_AMBIENT).sized(0.95F, 0.95F).clientTrackingRange(8).build("glazeflan:candy_fish")
    );
    public static final RegistryObject<EntityType<PingouinEntity>> PINGOUIN = ENTITY_TYPES.register(
        "pingouin", () -> Builder.of(PingouinEntity::new, MobCategory.CREATURE).sized(0.6F, 1.0F).clientTrackingRange(10).build("glazeflan:pingouin")
    );
    public static final RegistryObject<EntityType<BasicCandySpiderEntity>> BEETLE = basicSpider("beetle", 1.0F, 0.8F);
    public static final RegistryObject<EntityType<NessieEntity>> NESSIE = ENTITY_TYPES.register(
        "nessie", () -> Builder.of(NessieEntity::new, MobCategory.WATER_CREATURE).sized(1.2F, 1.6F).clientTrackingRange(10).build("glazeflan:nessie")
    );
    public static final RegistryObject<EntityType<BasicCandyZombieEntity>> DRAGON = passiveLegacyGolem("dragon", 3.0F, 2.2F);
    public static final RegistryObject<EntityType<BasicCandyZombieEntity>> KING_BEETLE = passiveLegacyGolem("king_beetle", 3.0F, 2.0F);
    public static final RegistryObject<EntityType<BasicCandyZombieEntity>> MERMAID = hostileHumanoid("mermaid", 0.95F, 1.0F);
    public static final RegistryObject<EntityType<NougatGolemEntity>> NOUGAT_GOLEM = ENTITY_TYPES.register(
        "nougat_golem",
        () -> Builder.of(NougatGolemEntity::new, MobCategory.CREATURE).sized(1.0F, 1.0F).clientTrackingRange(10).build("glazeflan:nougat_golem")
    );
    public static final RegistryObject<EntityType<BasicCandySlimeEntity>> YELLOW_JELLY = basicSlime("yellow_jelly", YellowJellyEntity::new, 0.8F, 0.8F);
    public static final RegistryObject<EntityType<BasicCandySlimeEntity>> RED_JELLY = basicSlime("red_jelly", RedJellyEntity::new, 0.8F, 0.8F);
    public static final RegistryObject<EntityType<BasicCandySlimeEntity>> TORNADO_JELLY = basicSlime("tornado_jelly", TornadoJellyEntity::new, 0.8F, 0.8F);
    public static final RegistryObject<EntityType<BasicCandySlimeEntity>> PEZ_JELLY = basicSlime("pez_jelly", PezJellyEntity::new, 1.2F, 1.2F);
    public static final RegistryObject<EntityType<BasicCandySlimeEntity>> KING_SLIME = basicSlime("king_slime", KingSlimeEntity::new, 2.4F, 2.4F);
    public static final RegistryObject<EntityType<BasicCandySlimeEntity>> JELLY_QUEEN = basicSlime("jelly_queen", JellyQueenEntity::new, 2.2F, 2.2F);
    public static final RegistryObject<EntityType<BasicCandyZombieEntity>> BOSS_SUGUARD = hostileHumanoid("boss_suguard", 0.8F, 1.5F);
    public static final RegistryObject<EntityType<BasicCandySpiderEntity>> BOSS_BEETLE = ENTITY_TYPES.register(
        "boss_beetle",
        () -> Builder.of(BasicCandySpiderEntity::new, MobCategory.MONSTER)
                .sized(2.0F, 1.6F)
                .clientTrackingRange(8)
                .fireImmune()
                .build("glazeflan:boss_beetle")
    );

    private CCEntityTypes() {
    }

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }

    private static RegistryObject<EntityType<BasicCandyZombieEntity>> hostileHumanoid(String name, float width, float height) {
        return registerBasic(name, HostileCandyHumanoidEntity::new, MobCategory.MONSTER, width, height);
    }

    private static RegistryObject<EntityType<BasicCandyZombieEntity>> passiveLegacyGolem(String name, float width, float height) {
        return registerBasic(name, BasicCandyZombieEntity::new, MobCategory.CREATURE, width, height);
    }

    private static RegistryObject<EntityType<BasicCandySpiderEntity>> basicSpider(String name, float width, float height) {
        return registerBasic(name, BasicCandySpiderEntity::new, MobCategory.MONSTER, width, height);
    }

    private static RegistryObject<EntityType<BasicCandySlimeEntity>> basicSlime(String name, EntityFactory<BasicCandySlimeEntity> factory, float width, float height) {
        return registerBasic(name, factory, MobCategory.MONSTER, width, height);
    }

    private static <T extends Entity> RegistryObject<EntityType<T>> registerBasic(
        String name, EntityFactory<T> factory, MobCategory category, float width, float height
    ) {
        return ENTITY_TYPES.register(name, () -> Builder.of(factory, category).sized(width, height).clientTrackingRange(8).build("glazeflan:" + name));
    }
}
