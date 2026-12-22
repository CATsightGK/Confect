package io.github.catsightgk.confect.network;

import io.github.catsightgk.confect.Confect;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class CCTasteNetwork {
    private static final String PROTOCOL = "1";
    public static final String TASTE_MODE_TAG = "confect.taste_mode";
    private static final SimpleChannel CHANNEL =
            NetworkRegistry.newSimpleChannel(
                    ResourceLocation.fromNamespaceAndPath(Confect.MODID, "taste"),
                    () -> PROTOCOL,
                    PROTOCOL::equals,
                    PROTOCOL::equals);

    private CCTasteNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(TasteModePacket.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder(TasteModePacket::encode)
                .decoder(TasteModePacket::decode)
                .consumerMainThread(TasteModePacket::handle)
                .add();
        CHANNEL.messageBuilder(OpenEmblemBasketPacket.class, 1, NetworkDirection.PLAY_TO_SERVER)
                .encoder(OpenEmblemBasketPacket::encode)
                .decoder(OpenEmblemBasketPacket::decode)
                .consumerMainThread(OpenEmblemBasketPacket::handle)
                .add();
    }

    public static void setTasteMode(boolean enabled) {
        CHANNEL.sendToServer(new TasteModePacket(enabled));
    }

    public static void openEmblemBasket() {
        CHANNEL.sendToServer(new OpenEmblemBasketPacket());
    }
}
