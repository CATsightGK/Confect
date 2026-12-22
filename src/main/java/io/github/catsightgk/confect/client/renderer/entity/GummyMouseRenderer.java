package io.github.catsightgk.confect.client.renderer.entity;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.model.GummyMouseModel;
import io.github.catsightgk.confect.client.model.GummyMouseOuterModel;
import io.github.catsightgk.confect.entity.GummyMouseEntity;
import io.github.catsightgk.confect.entity.SweetscapeGummyColor;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class GummyMouseRenderer
        extends MobRenderer<GummyMouseEntity, GummyMouseModel<GummyMouseEntity>> {
    private static final Map<SweetscapeGummyColor, ResourceLocation> TEXTURES =
            Util.make(
                    Maps.newEnumMap(SweetscapeGummyColor.class),
                    map -> {
                        map.put(SweetscapeGummyColor.RED, texture("red_gummy_mouse"));
                        map.put(SweetscapeGummyColor.ORANGE, texture("orange_gummy_mouse"));
                        map.put(SweetscapeGummyColor.YELLOW, texture("yellow_gummy_mouse"));
                        map.put(SweetscapeGummyColor.WHITE, texture("white_gummy_mouse"));
                        map.put(SweetscapeGummyColor.GREEN, texture("green_gummy_mouse"));
                    });

    public GummyMouseRenderer(Context context) {
        super(context, new GummyMouseModel<>(context.bakeLayer(GummyMouseModel.LAYER)), 0.25F);
        this.addLayer(new GummyMouseRenderer.GummyShellLayer(this, context));
    }

    public ResourceLocation getTextureLocation(GummyMouseEntity entity) {
        return TEXTURES.getOrDefault(entity.getColor(), TEXTURES.get(SweetscapeGummyColor.RED));
    }

    @Nullable
    protected RenderType getRenderType(
            GummyMouseEntity entity, boolean bodyVisible, boolean translucent, boolean glowing) {
        ResourceLocation texture = this.getTextureLocation(entity);
        if (translucent) {
            return RenderType.itemEntityTranslucentCull(texture);
        } else {
            return bodyVisible ? RenderType.entityTranslucent(texture) : null;
        }
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(
                Confect.MODID, "textures/entity/gummy_mouse/" + name + ".png");
    }

    private static final class GummyShellLayer
            extends RenderLayer<GummyMouseEntity, GummyMouseModel<GummyMouseEntity>> {
        private final GummyMouseOuterModel<GummyMouseEntity> model;

        private GummyShellLayer(GummyMouseRenderer renderer, Context context) {
            super(renderer);
            this.model = new GummyMouseOuterModel<>(context.bakeLayer(GummyMouseOuterModel.LAYER));
        }

        public void render(
                PoseStack poseStack,
                MultiBufferSource buffer,
                int packedLight,
                GummyMouseEntity mouse,
                float limbSwing,
                float limbSwingAmount,
                float partialTick,
                float ageInTicks,
                float netHeadYaw,
                float headPitch) {
            if (!mouse.isInvisible()) {
                this.model.prepareMobModel(mouse, limbSwing, limbSwingAmount, partialTick);
                this.model.setupAnim(
                        mouse, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                VertexConsumer consumer =
                        buffer.getBuffer(
                                RenderType.entityTranslucent(this.getTextureLocation(mouse)));
                this.model.renderToBuffer(
                        poseStack,
                        consumer,
                        packedLight,
                        LivingEntityRenderer.getOverlayCoords(mouse, 0.0F),
                        1.0F,
                        1.0F,
                        1.0F,
                        0.6F);
            }
        }
    }
}
