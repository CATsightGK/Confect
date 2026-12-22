package io.github.catsightgk.confect.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.model.WaffleSheepModel;
import io.github.catsightgk.confect.entity.WaffleSheepEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

public class WaffleSheepRenderer
        extends MobRenderer<WaffleSheepEntity, WaffleSheepModel<WaffleSheepEntity>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/sheepcandy0.png");
    private static final ResourceLocation HURT_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/sheepcandy1.png");
    private static final ResourceLocation FUR_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/sheepcandy.png");

    public WaffleSheepRenderer(Context context) {
        super(context, new WaffleSheepModel<>(context.bakeLayer(WaffleSheepModel.LAYER)), 0.7F);
        this.addLayer(new WaffleSheepRenderer.FurLayer(this, context));
    }

    public ResourceLocation getTextureLocation(WaffleSheepEntity entity) {
        return entity.hurtTime > 0 ? HURT_TEXTURE : TEXTURE;
    }

    private static final class FurLayer
            extends RenderLayer<WaffleSheepEntity, WaffleSheepModel<WaffleSheepEntity>> {
        private final WaffleSheepModel<WaffleSheepEntity> model;

        private FurLayer(WaffleSheepRenderer renderer, Context context) {
            super(renderer);
            this.model = new WaffleSheepModel<>(context.bakeLayer(WaffleSheepModel.FUR_LAYER));
        }

        public void render(
                PoseStack poseStack,
                MultiBufferSource buffer,
                int packedLight,
                WaffleSheepEntity sheep,
                float limbSwing,
                float limbSwingAmount,
                float partialTick,
                float ageInTicks,
                float netHeadYaw,
                float headPitch) {
            if (!sheep.isInvisible()) {
                this.getParentModel().copyPropertiesTo(this.model);
                this.model.prepareMobModel(sheep, limbSwing, limbSwingAmount, partialTick);
                this.model.setupAnim(
                        sheep, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                VertexConsumer consumer =
                        buffer.getBuffer(
                                RenderType.entityCutoutNoCull(WaffleSheepRenderer.FUR_TEXTURE));
                this.model.renderToBuffer(
                        poseStack,
                        consumer,
                        packedLight,
                        LivingEntityRenderer.getOverlayCoords(sheep, 0.0F),
                        1.0F,
                        1.0F,
                        1.0F,
                        1.0F);
            }
        }
    }
}
