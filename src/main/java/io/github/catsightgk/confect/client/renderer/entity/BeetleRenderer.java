package io.github.catsightgk.confect.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.model.BeetleModel;
import io.github.catsightgk.confect.entity.BasicCandySpiderEntity;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class BeetleRenderer
        extends MobRenderer<BasicCandySpiderEntity, BeetleModel<BasicCandySpiderEntity>> {
    private static final ResourceLocation BEETLE = texture("beetle.png");
    private static final ResourceLocation ANGRY = texture("angrybeetle.png");
    private static final ResourceLocation BOSS = texture("bossbeetle.png");
    private static final ResourceLocation BOSS_SLEEPING = texture("bossbeetle2.png");

    public BeetleRenderer(Context context) {
        super(context, new BeetleModel<>(context.bakeLayer(BeetleModel.LAYER)), 0.5F);
    }

    public ResourceLocation getTextureLocation(BasicCandySpiderEntity entity) {
        if (entity.getType() == CCEntityTypes.BOSS_BEETLE.get()) {
            return entity.isBossAwake() ? BOSS : BOSS_SLEEPING;
        } else {
            return entity.isAngry() ? ANGRY : BEETLE;
        }
    }

    protected void scale(
            BasicCandySpiderEntity entity, PoseStack poseStack, float partialTickTime) {
        super.scale(entity, poseStack, partialTickTime);
        if (entity.getType() == CCEntityTypes.BOSS_BEETLE.get()) {
            poseStack.scale(2.0F, 2.0F, 2.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(270.0F));
        } else {
            if (entity.isChildBeetle()) {
                poseStack.scale(0.5F, 0.5F, 0.5F);
            }

            poseStack.mulPose(Axis.YP.rotationDegrees(270.0F));
        }
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/" + name);
    }
}
