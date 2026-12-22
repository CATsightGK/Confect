package io.github.catsightgk.confect.client.renderer.entity;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.model.BeetleModel;
import io.github.catsightgk.confect.entity.BasicCandySpiderEntity;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class BasicCandySpiderRenderer
        extends MobRenderer<BasicCandySpiderEntity, BeetleModel<BasicCandySpiderEntity>> {
    public BasicCandySpiderRenderer(Context context) {
        super(context, new BeetleModel<>(context.bakeLayer(BeetleModel.LAYER)), 0.5F);
    }

    public ResourceLocation getTextureLocation(BasicCandySpiderEntity entity) {
        String texture = "beetle.png";
        if (entity.getType() == CCEntityTypes.BOSS_BEETLE.get()) {
            texture = "bossbeetle.png";
        }

        return ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/" + texture);
    }
}
