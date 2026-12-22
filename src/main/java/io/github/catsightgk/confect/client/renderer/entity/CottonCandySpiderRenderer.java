package io.github.catsightgk.confect.client.renderer.entity;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.renderer.entity.layer.CottonCandySpiderEyesLayer;
import io.github.catsightgk.confect.entity.CottonCandySpiderEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.layers.SpiderEyesLayer;
import net.minecraft.resources.ResourceLocation;

public class CottonCandySpiderRenderer extends SpiderRenderer<CottonCandySpiderEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/entity/cottonspider.png");

    public CottonCandySpiderRenderer(Context context) {
        super(context);
        this.layers.removeIf(SpiderEyesLayer.class::isInstance);
        this.addLayer(new CottonCandySpiderEyesLayer(this));
    }

    public ResourceLocation getTextureLocation(CottonCandySpiderEntity entity) {
        return TEXTURE;
    }
}
