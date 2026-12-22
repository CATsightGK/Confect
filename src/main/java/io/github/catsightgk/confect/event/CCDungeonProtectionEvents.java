package io.github.catsightgk.confect.event;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.block.DungeonTeleporterBlock;
import io.github.catsightgk.confect.world.CCDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraftforge.event.entity.EntityTeleportEvent.EnderPearl;
import net.minecraftforge.event.entity.EntityTeleportEvent.SpreadPlayersCommand;
import net.minecraftforge.event.entity.EntityTeleportEvent.TeleportCommand;
import net.minecraftforge.event.level.BlockEvent.BreakEvent;
import net.minecraftforge.event.level.BlockEvent.EntityPlaceEvent;
import net.minecraftforge.event.level.ExplosionEvent.Detonate;
import net.minecraftforge.event.level.PistonEvent.Pre;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(modid = Confect.MODID, bus = Bus.FORGE)
public final class CCDungeonProtectionEvents {
    private CCDungeonProtectionEvents() {}

    @SubscribeEvent
    public static void onBlockBreak(BreakEvent event) {
        if (hasDungeonPortalAbove(event.getLevel(), event.getPos())
                || isProtectedDungeonInteraction(event.getLevel(), event.getPlayer())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onExplosionDetonate(Detonate event) {
        if (CCDimensions.isDungeon(event.getLevel())) {
            event.getAffectedBlocks().clear();
        } else {
            event.getAffectedBlocks().removeIf(pos -> hasDungeonPortalAbove(event.getLevel(), pos));
        }
    }

    @SubscribeEvent
    public static void onTeleportCommand(TeleportCommand event) {
        if (isProtectedDungeonTeleport(event.getEntity())) {
            event.setCanceled(true);
            ((ServerPlayer) event.getEntity())
                    .displayClientMessage(
                            Component.translatable("message.confect.dungeon.teleport_blocked"),
                            true);
        }
    }

    @SubscribeEvent
    public static void onSpreadPlayersCommand(SpreadPlayersCommand event) {
        if (isProtectedDungeonTeleport(event.getEntity())) {
            event.setCanceled(true);
            ((ServerPlayer) event.getEntity())
                    .displayClientMessage(
                            Component.translatable("message.confect.dungeon.teleport_blocked"),
                            true);
        }
    }

    @SubscribeEvent
    public static void onEnderPearlTeleport(EnderPearl event) {
        ServerPlayer player = event.getPlayer();
        if (CCDimensions.isDungeon(player.level())) {
            event.setCanceled(true);
            player.displayClientMessage(
                    Component.translatable("message.confect.dungeon.ender_pearl_unwell"), true);
            player.level()
                    .playSound(
                            null,
                            event.getPearlEntity().blockPosition(),
                            SoundEvents.GLASS_BREAK,
                            SoundSource.PLAYERS,
                            0.7F,
                            1.35F);
        }
    }

    @SubscribeEvent
    public static void onPistonMove(Pre event) {
        PistonStructureResolver resolver = event.getStructureHelper();
        if (resolver != null
                && resolver.resolve()
                && (resolver.getToPush().stream()
                                .anyMatch(pos -> hasDungeonPortalAbove(event.getLevel(), pos))
                        || resolver.getToDestroy().stream()
                                .anyMatch(pos -> hasDungeonPortalAbove(event.getLevel(), pos)))) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onBlockPlace(EntityPlaceEvent event) {
        if (event.getEntity() instanceof Player player
                && isProtectedDungeonInteraction(event.getLevel(), player)) {
            event.setCanceled(true);
        }
    }

    private static boolean hasDungeonPortalAbove(LevelAccessor level, BlockPos pos) {
        return DungeonTeleporterBlock.isProtectedSupport(level, pos);
    }

    private static boolean isProtectedDungeonTeleport(Entity entity) {
        return entity instanceof ServerPlayer player
                && !player.isCreative()
                && !player.isSpectator()
                && CCDimensions.isDungeon(player.level());
    }

    static boolean isProtectedDungeonInteraction(LevelAccessor level, Player player) {
        if (player == null || player.getAbilities().instabuild) {
            return false;
        } else {
            return level instanceof Level actualLevel ? CCDimensions.isDungeon(actualLevel) : false;
        }
    }
}
