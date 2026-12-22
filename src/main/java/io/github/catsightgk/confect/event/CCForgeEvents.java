package io.github.catsightgk.confect.event;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.registry.CCFluids;
import io.github.catsightgk.confect.registry.CCItems;
import io.github.catsightgk.confect.util.EmblemHelper;
import io.github.catsightgk.confect.world.dungeon.DungeonResetManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(modid = Confect.MODID, bus = Bus.FORGE)
public final class CCForgeEvents {
    private static final String CRANBERRY_EMBLEM_DAY = "confect.cranberry_emblem_day";

    private CCForgeEvents() {}

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent event) {
        if (event.phase == Phase.END) {
            DungeonResetManager.tickServer();
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent event) {
        if (event.phase == Phase.END) {
            Player player = event.player;
            applyThickFluidDrag(player);
            if (!player.level().isClientSide) {
                if (player.getItemBySlot(EquipmentSlot.HEAD).is(CCItems.WATER_MASK.get())) {
                    player.setAirSupply(player.getMaxAirSupply());
                }

                if (player.isInWater()
                        && player.tickCount % 600 == 0
                        && has(player, CCItems.WATER_EMBLEM.get())) {
                    player.heal(1.0F);
                }

                if (isDawn(player) && has(player, CCItems.CRANBERRY_EMBLEM.get())) {
                    healAtDawn(player);
                }
            }
        }
    }

    private static void applyThickFluidDrag(Player player) {
        double drag =
                player.getFluidTypeHeight(CCFluids.LIQUID_CANDY_TYPE.get()) > 0.0
                        ? 0.72
                        : (player.getFluidTypeHeight(CCFluids.LIQUID_CHOCOLATE_TYPE.get()) > 0.0
                                ? 0.82
                                : 1.0);
        if (!(drag >= 1.0)) {
            Vec3 movement = player.getDeltaMovement();
            player.setDeltaMovement(movement.x * drag, movement.y * 0.92, movement.z * drag);
        }
    }

    private static void healAtDawn(Player player) {
        long dayTime = player.level().getDayTime();
        long day = dayTime / 24000L;
        CompoundTag data = player.getPersistentData();
        if (data.getLong("confect.cranberry_emblem_day") != day) {
            data.putLong("confect.cranberry_emblem_day", day);
            player.heal(200.0F);
            player.displayClientMessage(
                    Component.translatable("message.confect.cranberry_emblem"), true);
        }
    }

    private static boolean isDawn(Player player) {
        return player.level().getDayTime() % 24000L <= 20L;
    }

    private static boolean has(Player player, Item item) {
        return EmblemHelper.has(player, item);
    }
}
