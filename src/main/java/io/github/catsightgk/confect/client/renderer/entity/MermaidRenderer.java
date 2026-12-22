package io.github.catsightgk.confect.client.renderer.entity;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.model.MermaidModel;
import io.github.catsightgk.confect.client.renderer.entity.layer.MermaidHeldItemLayer;
import io.github.catsightgk.confect.entity.BasicCandyZombieEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MermaidRenderer
        extends MobRenderer<BasicCandyZombieEntity, MermaidModel<BasicCandyZombieEntity>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/mermaid.png");

    public MermaidRenderer(Context context) {
        super(context, new MermaidModel<>(context.bakeLayer(MermaidModel.LAYER)), 0.5F);
        this.addLayer(new MermaidHeldItemLayer(this, context.getItemInHandRenderer()));
    }

    public ResourceLocation getTextureLocation(BasicCandyZombieEntity entity) {
        return TEXTURE;
    }
}
