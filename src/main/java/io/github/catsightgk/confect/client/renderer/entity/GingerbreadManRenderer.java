package io.github.catsightgk.confect.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.model.GingerbreadManModel;
import io.github.catsightgk.confect.client.renderer.entity.layer.GingerbreadHeldItemLayer;
import io.github.catsightgk.confect.entity.GingerbreadManEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class GingerbreadManRenderer
        extends MobRenderer<GingerbreadManEntity, GingerbreadManModel<GingerbreadManEntity>> {
    private static final ResourceLocation[] TEXTURES =
            new ResourceLocation[] {
                ResourceLocation.fromNamespaceAndPath(
                        Confect.MODID, "textures/entity/gingerbread0.png"),
                ResourceLocation.fromNamespaceAndPath(
                        Confect.MODID, "textures/entity/gingerbread1.png"),
                ResourceLocation.fromNamespaceAndPath(
                        Confect.MODID, "textures/entity/gingerbread2.png"),
                ResourceLocation.fromNamespaceAndPath(
                        Confect.MODID, "textures/entity/gingerbread3.png")
            };

    public GingerbreadManRenderer(Context context) {
        super(
                context,
                new GingerbreadManModel<>(context.bakeLayer(GingerbreadManModel.LAYER)),
                0.25F);
        this.addLayer(new GingerbreadHeldItemLayer(this, context.getItemInHandRenderer()));
    }

    protected void scale(GingerbreadManEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(0.5F, 0.5F, 0.5F);
    }

    public ResourceLocation getTextureLocation(GingerbreadManEntity entity) {
        return TEXTURES[Math.max(0, Math.min(TEXTURES.length - 1, entity.getSkinVariant()))];
    }
}
