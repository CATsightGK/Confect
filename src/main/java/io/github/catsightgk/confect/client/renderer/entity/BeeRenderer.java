package io.github.catsightgk.confect.client.renderer.entity;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.model.BeeModel;
import io.github.catsightgk.confect.entity.CaramelBeeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class BeeRenderer extends MobRenderer<CaramelBeeEntity, BeeModel<CaramelBeeEntity>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/bee.png");

    public BeeRenderer(Context context) {
        super(context, new BeeModel<>(context.bakeLayer(BeeModel.LAYER)), 0.22F);
    }

    public ResourceLocation getTextureLocation(CaramelBeeEntity entity) {
        return TEXTURE;
    }
}
