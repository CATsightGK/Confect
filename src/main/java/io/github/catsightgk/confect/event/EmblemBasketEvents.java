package io.github.catsightgk.confect.event;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.integration.curios.CuriosCompat;
import io.github.catsightgk.confect.util.EmblemHelper;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.Clone;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(modid = Confect.MODID, bus = Bus.FORGE)
public final class EmblemBasketEvents {
    private EmblemBasketEvents() {}

    @SubscribeEvent
    public static void onPlayerClone(Clone event) {
        if (event.getOriginal().getPersistentData().contains("ConfectEmblemBasket")) {
            event.getEntity()
                    .getPersistentData()
                    .put(
                            "ConfectEmblemBasket",
                            event.getOriginal()
                                    .getPersistentData()
                                    .get("ConfectEmblemBasket")
                                    .copy());
        }

        EmblemHelper.invalidate(event.getEntity());
        CuriosCompat.clearPlayerCache(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerLoggedOutEvent event) {
        EmblemHelper.invalidate(event.getEntity());
        CuriosCompat.clearPlayerCache(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent event) {
        if (event.phase == Phase.END && !event.player.level().isClientSide) {
            CuriosCompat.syncEmblemSlots(event.player);
        }
    }
}
