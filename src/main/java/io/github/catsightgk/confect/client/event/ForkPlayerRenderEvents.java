package io.github.catsightgk.confect.client.event;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.animation.ForkClientAnimations;
import io.github.catsightgk.confect.client.renderer.item.ForkItemRenderer;
import io.github.catsightgk.confect.item.ForkItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent.Post;
import net.minecraftforge.client.event.RenderPlayerEvent.Pre;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(modid = Confect.MODID, bus = Bus.FORGE, value = Dist.CLIENT)
public final class ForkPlayerRenderEvents {
    private static final ThreadLocal<ForkPlayerRenderEvents.RotationBackup> ROTATION_BACKUP =
            new ThreadLocal<>();

    private ForkPlayerRenderEvents() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderPlayerPre(Pre event) {
        Player player = event.getEntity();
        ForkItemRenderer.beginPlayerRender(player);
        ItemStack stack =
                player.getMainHandItem().getItem() instanceof ForkItem
                        ? player.getMainHandItem()
                        : player.getOffhandItem();
        float bobDegrees = ForkClientAnimations.getArmBobDegrees(stack, event.getPartialTick());
        if (bobDegrees != 0.0F) {
            ROTATION_BACKUP.set(
                    new ForkPlayerRenderEvents.RotationBackup(player.getXRot(), player.xRotO));
            player.setXRot(player.getXRot() + bobDegrees);
            player.xRotO += bobDegrees;
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderPlayerPost(Post event) {
        ForkPlayerRenderEvents.RotationBackup backup = ROTATION_BACKUP.get();
        if (backup != null) {
            event.getEntity().setXRot(backup.current);
            event.getEntity().xRotO = backup.previous;
            ROTATION_BACKUP.remove();
        }

        ForkItemRenderer.endPlayerRender();
    }

    private record RotationBackup(float current, float previous) {}
}
