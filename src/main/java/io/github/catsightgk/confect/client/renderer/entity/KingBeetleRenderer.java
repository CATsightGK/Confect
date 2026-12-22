package io.github.catsightgk.confect.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.model.BeetleModel;
import io.github.catsightgk.confect.entity.BasicCandyZombieEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class KingBeetleRenderer
        extends MobRenderer<BasicCandyZombieEntity, BeetleModel<BasicCandyZombieEntity>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/tamedbeetle.png");

    public KingBeetleRenderer(Context context) {
        super(context, new BeetleModel<>(context.bakeLayer(BeetleModel.LAYER)), 1.6F);
    }

    public ResourceLocation getTextureLocation(BasicCandyZombieEntity entity) {
        return TEXTURE;
    }

    protected void scale(
            BasicCandyZombieEntity entity, PoseStack poseStack, float partialTickTime) {
        super.scale(entity, poseStack, partialTickTime);
        poseStack.scale(3.0F, 3.0F, 3.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(270.0F));
    }
}
