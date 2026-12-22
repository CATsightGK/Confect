package io.github.catsightgk.confect.client.renderer.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.catsightgk.confect.entity.CandyStuckProjectileCarrier;
import io.github.catsightgk.confect.entity.projectile.HoneyArrowEntity;
import io.github.catsightgk.confect.entity.projectile.HoneyBoltEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.StuckInBodyLayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;

public class CandyProjectileStuckLayer
        extends StuckInBodyLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private final EntityRenderDispatcher dispatcher;
    private int honeyArrowsToRender;
    private int renderedItems;

    public CandyProjectileStuckLayer(
            EntityRenderDispatcher dispatcher,
            LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
        this.dispatcher = dispatcher;
    }

    protected int numStuck(AbstractClientPlayer player) {
        CandyStuckProjectileCarrier carrier = (CandyStuckProjectileCarrier) player;
        this.honeyArrowsToRender = carrier.confect$getHoneyArrowCount();
        this.renderedItems = 0;
        return this.honeyArrowsToRender + carrier.confect$getHoneyBoltCount();
    }

    @Override
    protected void renderStuckItem(
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            Entity target,
            float x,
            float y,
            float z,
            float partialTick) {
        AbstractArrow projectile;
        if (this.renderedItems++ < this.honeyArrowsToRender) {
            projectile =
                    new HoneyArrowEntity(
                            target.level(), target.getX(), target.getY(), target.getZ());
        } else {
            projectile =
                    new HoneyBoltEntity(
                            target.level(), target.getX(), target.getY(), target.getZ());
        }

        float horizontal = Mth.sqrt(x * x + z * z);
        projectile.setYRot((float) (Math.atan2(x, z) * 180.0F / (float) Math.PI));
        projectile.setXRot((float) (Math.atan2(y, horizontal) * 180.0F / (float) Math.PI));
        projectile.yRotO = projectile.getYRot();
        projectile.xRotO = projectile.getXRot();
        this.dispatcher.render(
                projectile, 0.0, 0.0, 0.0, 0.0F, partialTick, poseStack, buffer, packedLight);
    }
}
