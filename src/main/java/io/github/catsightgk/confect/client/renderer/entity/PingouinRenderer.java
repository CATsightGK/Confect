package io.github.catsightgk.confect.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.model.PingouinModel;
import io.github.catsightgk.confect.entity.PingouinEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class PingouinRenderer extends MobRenderer<PingouinEntity, PingouinModel<PingouinEntity>> {
    private static final ResourceLocation[] TEXTURES =
            new ResourceLocation[] {
                ResourceLocation.fromNamespaceAndPath(
                        Confect.MODID, "textures/entity/pingouin0.png"),
                ResourceLocation.fromNamespaceAndPath(
                        Confect.MODID, "textures/entity/pingouin1.png"),
                ResourceLocation.fromNamespaceAndPath(
                        Confect.MODID, "textures/entity/pingouin2.png"),
                ResourceLocation.fromNamespaceAndPath(
                        Confect.MODID, "textures/entity/pingouin3.png"),
                ResourceLocation.fromNamespaceAndPath(
                        Confect.MODID, "textures/entity/pingouin4.png")
            };

    public PingouinRenderer(Context context) {
        super(context, new PingouinModel<>(context.bakeLayer(PingouinModel.LAYER)), 0.28F);
    }

    public void render(
            PingouinEntity entity,
            float entityYaw,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.14F : 0.28F;
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    protected void scale(PingouinEntity entity, PoseStack poseStack, float partialTickTime) {
        if (entity.isBaby()) {
            poseStack.scale(0.5F, 0.5F, 0.5F);
        }
    }

    public ResourceLocation getTextureLocation(PingouinEntity entity) {
        return TEXTURES[Math.max(0, Math.min(TEXTURES.length - 1, entity.getColor()))];
    }
}
