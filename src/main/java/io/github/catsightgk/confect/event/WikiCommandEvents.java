package io.github.catsightgk.confect.event;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(modid = Confect.MODID, bus = Bus.FORGE)
public final class WikiCommandEvents {
    private WikiCommandEvents() {}

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher()
                .register(
                        Commands.literal("candywiki")
                                .executes(
                                        context ->
                                                giveWiki(
                                                        (context.getSource())
                                                                .getPlayerOrException())));
    }

    private static int giveWiki(ServerPlayer player) {
        ItemStack wiki = new ItemStack(CCItems.WIKI.get());
        if (player.getInventory().contains(wiki)) {
            player.displayClientMessage(Component.translatable("chat.confect.wiki_fail"), true);
            return 0;
        } else if (!player.getInventory().add(wiki)) {
            player.displayClientMessage(Component.translatable("chat.confect.wiki_room"), true);
            return 0;
        } else {
            player.displayClientMessage(Component.translatable("chat.confect.wiki_ok"), true);
            return 1;
        }
    }
}
