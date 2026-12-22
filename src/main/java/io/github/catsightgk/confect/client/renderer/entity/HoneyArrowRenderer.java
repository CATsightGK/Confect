package io.github.catsightgk.confect.client.renderer.entity;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.entity.projectile.HoneyArrowEntity;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class HoneyArrowRenderer extends ArrowRenderer<HoneyArrowEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/candyarrow.png");

    public HoneyArrowRenderer(Context context) {
        super(context);
    }

    public ResourceLocation getTextureLocation(HoneyArrowEntity entity) {
        return TEXTURE;
    }
}
