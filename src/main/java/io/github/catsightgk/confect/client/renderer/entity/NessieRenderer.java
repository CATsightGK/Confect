package io.github.catsightgk.confect.client.renderer.entity;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.model.NessieModel;
import io.github.catsightgk.confect.client.renderer.entity.layer.NessieSaddleLayer;
import io.github.catsightgk.confect.entity.NessieEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class NessieRenderer extends MobRenderer<NessieEntity, NessieModel<NessieEntity>> {
    private static final ResourceLocation[] TEXTURES =
            new ResourceLocation[] {
                ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/nessie0.png"),
                ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/nessie1.png"),
                ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/nessie2.png"),
                ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/nessie3.png"),
                ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/nessie4.png"),
                ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/nessie5.png"),
                ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/nessie6.png")
            };

    public NessieRenderer(Context context) {
        super(context, new NessieModel<>(context.bakeLayer(NessieModel.LAYER)), 0.5F);
        this.addLayer(new NessieSaddleLayer(this, context.getModelSet()));
    }

    public ResourceLocation getTextureLocation(NessieEntity entity) {
        int variant = Math.max(0, Math.min(TEXTURES.length - 1, entity.getLegacyVariant()));
        return TEXTURES[variant];
    }
}
