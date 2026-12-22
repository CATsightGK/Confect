package io.github.catsightgk.confect.client.renderer.entity;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.model.NougatGolemModel;
import io.github.catsightgk.confect.entity.NougatGolemEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class NougatGolemRenderer
        extends MobRenderer<NougatGolemEntity, NougatGolemModel<NougatGolemEntity>> {
    private static final ResourceLocation BODY_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/entity/nougatgolem2.png");
    private static final ResourceLocation HEAD_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/nougatgolem.png");

    public NougatGolemRenderer(Context context) {
        super(context, new NougatGolemModel<>(context.bakeLayer(NougatGolemModel.LAYER)), 0.8F);
    }

    public ResourceLocation getTextureLocation(NougatGolemEntity entity) {
        return entity.isTop() ? HEAD_TEXTURE : BODY_TEXTURE;
    }
}
