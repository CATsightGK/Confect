package io.github.catsightgk.confect.client.renderer.entity;

import io.github.catsightgk.confect.Confect;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Creeper;

public class CandyCreeperRenderer extends CreeperRenderer {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/entity/candy_creeper.png");

    public CandyCreeperRenderer(Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(Creeper entity) {
        return TEXTURE;
    }
}
