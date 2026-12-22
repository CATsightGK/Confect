package io.github.catsightgk.confect.network;

import io.github.catsightgk.confect.integration.curios.CuriosCompat;
import io.github.catsightgk.confect.menu.EmblemBasketMenu;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.network.NetworkEvent.Context;
import net.minecraftforge.network.NetworkHooks;

public record OpenEmblemBasketPacket() {
    public static void encode(OpenEmblemBasketPacket packet, FriendlyByteBuf buffer) {}

    public static OpenEmblemBasketPacket decode(FriendlyByteBuf buffer) {
        return new OpenEmblemBasketPacket();
    }

    public static void handle(OpenEmblemBasketPacket packet, Supplier<Context> contextSupplier) {
        Context context = contextSupplier.get();
        context.enqueueWork(
                () -> {
                    ServerPlayer player = context.getSender();
                    if (player != null && !CuriosCompat.isLoaded()) {
                        NetworkHooks.openScreen(
                                player,
                                new MenuProvider() {
                                    @Override
                                    public Component getDisplayName() {
                                        return Component.translatable(
                                                "container.confect.emblem_basket");
                                    }

                                    @Override
                                    public AbstractContainerMenu createMenu(
                                            int id, Inventory inventory, Player playerx) {
                                        return new EmblemBasketMenu(id, inventory);
                                    }
                                });
                    }
                });
        context.setPacketHandled(true);
    }
}
