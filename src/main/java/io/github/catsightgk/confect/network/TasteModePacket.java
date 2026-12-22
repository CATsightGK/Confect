package io.github.catsightgk.confect.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent.Context;

public record TasteModePacket(boolean enabled) {
    public static void encode(TasteModePacket packet, FriendlyByteBuf buffer) {
        buffer.writeBoolean(packet.enabled);
    }

    public static TasteModePacket decode(FriendlyByteBuf buffer) {
        return new TasteModePacket(buffer.readBoolean());
    }

    public static void handle(TasteModePacket packet, Supplier<Context> contextSupplier) {
        Context context = contextSupplier.get();
        context.enqueueWork(
                () -> {
                    if (context.getSender() != null) {
                        context.getSender()
                                .getPersistentData()
                                .putBoolean("confect.taste_mode", packet.enabled);
                    }
                });
        context.setPacketHandled(true);
    }
}
