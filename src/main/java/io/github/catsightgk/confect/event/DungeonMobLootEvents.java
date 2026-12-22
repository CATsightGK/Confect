package io.github.catsightgk.confect.event;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent.FinalizeSpawn;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(modid = Confect.MODID, bus = Bus.FORGE)
public final class DungeonMobLootEvents {
    private static final String NO_SPAWNER_LOOT_TAG = "confect.no_spawner_loot";

    private DungeonMobLootEvents() {}

    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawn event) {
        if (event.getSpawnType() == MobSpawnType.SPAWNER
                && isSmallJelly(event.getEntity().getType())) {
            event.getEntity().getPersistentData().putBoolean("confect.no_spawner_loot", true);
        }
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (event.getEntity().getPersistentData().getBoolean("confect.no_spawner_loot")
                && isSmallJelly(event.getEntity().getType())) {
            event.getDrops().clear();
        }
    }

    @SubscribeEvent
    public static void onLivingExperienceDrop(LivingExperienceDropEvent event) {
        if (event.getEntity().getPersistentData().getBoolean("confect.no_spawner_loot")
                && isSmallJelly(event.getEntity().getType())) {
            event.setDroppedExperience(0);
        }
    }

    private static boolean isSmallJelly(EntityType<?> type) {
        return type == CCEntityTypes.YELLOW_JELLY.get()
                || type == CCEntityTypes.RED_JELLY.get()
                || type == CCEntityTypes.TORNADO_JELLY.get();
    }
}
