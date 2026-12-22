package io.github.catsightgk.confect.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.model.GummyBunnyModel;
import io.github.catsightgk.confect.client.model.GummyBunnyOuterModel;
import io.github.catsightgk.confect.entity.GummyBunnyEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class GummyBunnyRenderer
        extends MobRenderer<GummyBunnyEntity, GummyBunnyModel<GummyBunnyEntity>> {
    private static final ResourceLocation FACE =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/bunny.png");
    private static final ResourceLocation FUR =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/whitebunny.png");

    private static boolean usesClassicTextures() {
        return Minecraft.getInstance()
                .getResourcePackRepository()
                .getSelectedIds()
                .contains("confect:classic_textures");
    }

    public GummyBunnyRenderer(Context context) {
        super(context, new GummyBunnyModel<>(context.bakeLayer(GummyBunnyModel.LAYER)), 0.3F);
        this.addLayer(new GummyBunnyRenderer.FurLayer(this, context));
        this.addLayer(new GummyBunnyRenderer.GummyShellLayer(this, context));
    }

    @Override
    protected void scale(GummyBunnyEntity entity, PoseStack poseStack, float partialTickTime) {
        if (entity.isBaby()) {
            poseStack.scale(0.7F, 0.7F, 0.7F);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(GummyBunnyEntity entity) {
        return FACE;
    }

    @Override
    @Nullable
    protected RenderType getRenderType(
            GummyBunnyEntity entity, boolean bodyVisible, boolean translucent, boolean glowing) {
        if (!usesClassicTextures() || entity.isSwampGummyVariant()) {
            return glowing ? RenderType.outline(this.getTextureLocation(entity)) : null;
        } else if (!bodyVisible && !translucent) {
            return glowing ? RenderType.outline(this.getTextureLocation(entity)) : null;
        } else {
            return RenderType.entityTranslucent(this.getTextureLocation(entity));
        }
    }

    private static final class FurLayer
            extends RenderLayer<GummyBunnyEntity, GummyBunnyModel<GummyBunnyEntity>> {
        private final GummyBunnyModel<GummyBunnyEntity> model;

        private FurLayer(GummyBunnyRenderer renderer, Context context) {
            super(renderer);
            this.model = new GummyBunnyModel<>(context.bakeLayer(GummyBunnyModel.LAYER));
        }

        @Override
        public void render(
                PoseStack poseStack,
                MultiBufferSource buffer,
                int packedLight,
                GummyBunnyEntity bunny,
                float limbSwing,
                float limbSwingAmount,
                float partialTick,
                float ageInTicks,
                float netHeadYaw,
                float headPitch) {
            if (!bunny.isInvisible() && usesClassicTextures() && !bunny.isSwampGummyVariant()) {
                this.getParentModel().copyPropertiesTo(this.model);
                this.model.prepareMobModel(bunny, limbSwing, limbSwingAmount, partialTick);
                this.model.setupAnim(
                        bunny, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                VertexConsumer consumer =
                        buffer.getBuffer(RenderType.entityTranslucent(GummyBunnyRenderer.FUR));
                this.model.renderToBuffer(
                        poseStack,
                        consumer,
                        packedLight,
                        LivingEntityRenderer.getOverlayCoords(bunny, 0.0F),
                        (float) bunny.getRed() / 255.0F,
                        (float) bunny.getGreen() / 255.0F,
                        (float) bunny.getBlue() / 255.0F,
                        0.58F);
            }
        }
    }

    private static final class GummyShellLayer
            extends RenderLayer<GummyBunnyEntity, GummyBunnyModel<GummyBunnyEntity>> {
        private final GummyBunnyModel<GummyBunnyEntity> bodyModel;
        private final GummyBunnyOuterModel<GummyBunnyEntity> shellModel;

        private GummyShellLayer(GummyBunnyRenderer renderer, Context context) {
            super(renderer);
            this.bodyModel = new GummyBunnyModel<>(context.bakeLayer(GummyBunnyModel.LAYER));
            this.shellModel =
                    new GummyBunnyOuterModel<>(context.bakeLayer(GummyBunnyOuterModel.LAYER));
        }

        @Override
        public void render(
                PoseStack poseStack,
                MultiBufferSource buffer,
                int packedLight,
                GummyBunnyEntity bunny,
                float limbSwing,
                float limbSwingAmount,
                float partialTick,
                float ageInTicks,
                float netHeadYaw,
                float headPitch) {
            boolean classic = usesClassicTextures();
            if (!bunny.isInvisible() && (!classic || bunny.isSwampGummyVariant())) {
                float red = (float) bunny.getRed() / 255.0F;
                float green = (float) bunny.getGreen() / 255.0F;
                float blue = (float) bunny.getBlue() / 255.0F;
                int overlay = LivingEntityRenderer.getOverlayCoords(bunny, 0.0F);
                this.getParentModel().copyPropertiesTo(this.bodyModel);
                this.bodyModel.prepareMobModel(bunny, limbSwing, limbSwingAmount, partialTick);
                this.bodyModel.setupAnim(
                        bunny, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                if (classic) {
                    this.bodyModel.renderToBuffer(
                            poseStack,
                            buffer.getBuffer(RenderType.entityTranslucent(FACE)),
                            packedLight,
                            overlay,
                            red,
                            green,
                            blue,
                            1.0F);
                } else {
                    this.bodyModel.renderToBuffer(
                            poseStack,
                            buffer.getBuffer(RenderType.entityCutoutNoCull(FUR)),
                            packedLight,
                            overlay,
                            red,
                            green,
                            blue,
                            1.0F);
                    this.bodyModel.renderToBuffer(
                            poseStack,
                            buffer.getBuffer(RenderType.entityCutoutNoCull(FACE)),
                            packedLight,
                            overlay,
                            red,
                            green,
                            blue,
                            1.0F);
                }
                this.shellModel.prepareMobModel(bunny, limbSwing, limbSwingAmount, partialTick);
                this.shellModel.setupAnim(
                        bunny, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                this.shellModel.renderToBuffer(
                        poseStack,
                        buffer.getBuffer(RenderType.entityTranslucent(GummyBunnyRenderer.FUR)),
                        packedLight,
                        overlay,
                        red,
                        green,
                        blue,
                        0.6F);
            }
        }
    }
}
