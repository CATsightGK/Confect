package io.github.catsightgk.confect.client.renderer.entity.layer;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.entity.CottonCandySpiderEntity;
import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class CottonCandySpiderEyesLayer
        extends EyesLayer<CottonCandySpiderEntity, SpiderModel<CottonCandySpiderEntity>> {
    private static final RenderType PINK_GLOWING_EYES =
            RenderType.eyes(
                    ResourceLocation.fromNamespaceAndPath(
                            Confect.MODID, "textures/entity/cottonspider_eyes.png"));

    public CottonCandySpiderEyesLayer(
            RenderLayerParent<CottonCandySpiderEntity, SpiderModel<CottonCandySpiderEntity>>
                    parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return PINK_GLOWING_EYES;
    }
}
