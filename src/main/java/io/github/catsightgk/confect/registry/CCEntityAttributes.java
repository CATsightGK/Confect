package io.github.catsightgk.confect.registry;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.entity.BasicCandyZombieEntity;
import io.github.catsightgk.confect.entity.CandyFishEntity;
import io.github.catsightgk.confect.entity.CaramelBeeEntity;
import io.github.catsightgk.confect.entity.CottonCandySheepEntity;
import io.github.catsightgk.confect.entity.EasterChickenEntity;
import io.github.catsightgk.confect.entity.GummyBearEntity;
import io.github.catsightgk.confect.entity.GummyBunnyEntity;
import io.github.catsightgk.confect.entity.GummyMouseEntity;
import io.github.catsightgk.confect.entity.NessieEntity;
import io.github.catsightgk.confect.entity.NougatGolemEntity;
import io.github.catsightgk.confect.entity.PingouinEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.npc.Villager;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(modid = Confect.MODID, bus = Bus.MOD)
public final class CCEntityAttributes {
    private CCEntityAttributes() {}

    @SubscribeEvent
    public static void register(EntityAttributeCreationEvent event) {
        event.put(CCEntityTypes.CANDY_PIG.get(), Pig.createAttributes().build());
        event.put(
                CCEntityTypes.WAFFLE_SHEEP.get(),
                Mob.createMobAttributes()
                        .add(Attributes.MAX_HEALTH, 10.0)
                        .add(Attributes.MOVEMENT_SPEED, 0.23F)
                        .build());
        event.put(
                CCEntityTypes.CANDY_WOLF.get(),
                Wolf.createAttributes()
                        .add(Attributes.MAX_HEALTH, 10.0)
                        .add(Attributes.ATTACK_DAMAGE, 2.0)
                        .build());
        event.put(CCEntityTypes.GUMMY_BUNNY.get(), GummyBunnyEntity.createAttributes().build());
        event.put(
                CCEntityTypes.COTTON_CANDY_SHEEP.get(),
                CottonCandySheepEntity.createAttributes().build());
        event.put(
                CCEntityTypes.EASTER_CHICKEN.get(), EasterChickenEntity.createAttributes().build());
        event.put(CCEntityTypes.GUMMY_MOUSE.get(), GummyMouseEntity.createAttributes().build());
        event.put(CCEntityTypes.GUMMY_BEAR.get(), GummyBearEntity.createAttributes().build());
        event.put(CCEntityTypes.CANDY_FISH.get(), CandyFishEntity.createAttributes().build());
        event.put(CCEntityTypes.PINGOUIN.get(), PingouinEntity.createAttributes().build());
        event.put(
                CCEntityTypes.CANDY_CREEPER.get(),
                Creeper.createAttributes()
                        .add(Attributes.MAX_HEALTH, 5.0)
                        .add(Attributes.MOVEMENT_SPEED, 0.3)
                        .build());
        event.put(
                CCEntityTypes.COTTON_CANDY_SPIDER.get(),
                Spider.createAttributes()
                        .add(Attributes.MAX_HEALTH, 24.0)
                        .add(Attributes.MOVEMENT_SPEED, 0.3)
                        .build());
        event.put(
                CCEntityTypes.GINGERBREAD_MAN.get(),
                Villager.createAttributes()
                        .add(Attributes.MAX_HEALTH, 20.0)
                        .add(Attributes.MOVEMENT_SPEED, 0.33)
                        .build());
        AttributeSupplier suguard = BasicCandyZombieEntity.createAttributes().build();
        event.put(CCEntityTypes.SUGUARD.get(), suguard);
        AttributeSupplier mageSuguard =
                BasicCandyZombieEntity.createAttributes()
                        .add(Attributes.ATTACK_DAMAGE, 4.0)
                        .build();
        event.put(CCEntityTypes.MAGE_SUGUARD.get(), mageSuguard);
        AttributeSupplier mermaid =
                Monster.createMonsterAttributes()
                        .add(Attributes.MAX_HEALTH, 30.0)
                        .add(Attributes.MOVEMENT_SPEED, 0.0)
                        .build();
        event.put(CCEntityTypes.MERMAID.get(), mermaid);
        event.put(CCEntityTypes.NESSIE.get(), NessieEntity.createAttributes().build());
        event.put(
                CCEntityTypes.DRAGON.get(),
                Monster.createMonsterAttributes()
                        .add(Attributes.MAX_HEALTH, 80.0)
                        .add(Attributes.MOVEMENT_SPEED, 0.4)
                        .add(Attributes.ATTACK_DAMAGE, 6.0)
                        .build());
        event.put(
                CCEntityTypes.KING_BEETLE.get(),
                Monster.createMonsterAttributes()
                        .add(Attributes.MAX_HEALTH, 80.0)
                        .add(Attributes.MOVEMENT_SPEED, 0.3)
                        .add(Attributes.ATTACK_DAMAGE, 8.0)
                        .build());
        AttributeSupplier slime =
                Mob.createMobAttributes()
                        .add(Attributes.MAX_HEALTH, 16.0)
                        .add(Attributes.MOVEMENT_SPEED, 0.35)
                        .add(Attributes.FOLLOW_RANGE, 16.0)
                        .add(Attributes.ATTACK_DAMAGE, 4.0)
                        .build();
        putSlime(event, slime);
        event.put(CCEntityTypes.CARAMEL_BEE.get(), CaramelBeeEntity.createAttributes().build());
        event.put(
                CCEntityTypes.BEETLE.get(),
                Monster.createMonsterAttributes()
                        .add(Attributes.MAX_HEALTH, 25.0)
                        .add(Attributes.MOVEMENT_SPEED, 1.2)
                        .add(Attributes.ATTACK_DAMAGE, 3.0)
                        .build());
        event.put(
                CCEntityTypes.BOSS_BEETLE.get(),
                Monster.createMonsterAttributes()
                        .add(Attributes.MAX_HEALTH, 300.0)
                        .add(Attributes.MOVEMENT_SPEED, 0.35)
                        .add(Attributes.ATTACK_DAMAGE, 10.0)
                        .build());
        event.put(
                CCEntityTypes.BOSS_SUGUARD.get(),
                Monster.createMonsterAttributes()
                        .add(Attributes.MAX_HEALTH, 400.0)
                        .add(Attributes.MOVEMENT_SPEED, 0.35)
                        .add(Attributes.ATTACK_DAMAGE, 12.0)
                        .build());
        event.put(
                CCEntityTypes.JELLY_QUEEN.get(),
                Mob.createMobAttributes()
                        .add(Attributes.MAX_HEALTH, 300.0)
                        .add(Attributes.MOVEMENT_SPEED, 0.7)
                        .add(Attributes.FOLLOW_RANGE, 32.0)
                        .add(Attributes.ATTACK_DAMAGE, 8.0)
                        .build());
        event.put(
                CCEntityTypes.KING_SLIME.get(),
                Mob.createMobAttributes()
                        .add(Attributes.MAX_HEALTH, 800.0)
                        .add(Attributes.MOVEMENT_SPEED, 0.35)
                        .add(Attributes.FOLLOW_RANGE, 32.0)
                        .add(Attributes.ATTACK_DAMAGE, 12.0)
                        .build());
        event.put(CCEntityTypes.NOUGAT_GOLEM.get(), NougatGolemEntity.createAttributes().build());
    }

    private static void putSlime(EntityAttributeCreationEvent event, AttributeSupplier attributes) {
        event.put(CCEntityTypes.YELLOW_JELLY.get(), attributes);
        event.put(CCEntityTypes.RED_JELLY.get(), attributes);
        event.put(CCEntityTypes.TORNADO_JELLY.get(), attributes);
        event.put(CCEntityTypes.PEZ_JELLY.get(), attributes);
    }
}
