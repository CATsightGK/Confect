package io.github.catsightgk.confect.client.renderer.entity;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.model.GummyBearModel;
import io.github.catsightgk.confect.entity.GummyBearEntity;
import io.github.catsightgk.confect.entity.SweetscapeGummyColor;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class GummyBearRenderer
        extends MobRenderer<GummyBearEntity, GummyBearModel<GummyBearEntity>> {
    private static final Map<SweetscapeGummyColor, ResourceLocation> TEXTURES =
            Util.make(
                    Maps.newEnumMap(SweetscapeGummyColor.class),
                    map -> {
                        map.put(SweetscapeGummyColor.RED, texture("red_gummy_bear"));
                        map.put(SweetscapeGummyColor.ORANGE, texture("orange_gummy_bear"));
                        map.put(SweetscapeGummyColor.YELLOW, texture("yellow_gummy_bear"));
                        map.put(SweetscapeGummyColor.WHITE, texture("white_gummy_bear"));
                        map.put(SweetscapeGummyColor.GREEN, texture("green_gummy_bear"));
                    });

    public GummyBearRenderer(Context context) {
        super(context, new GummyBearModel<>(context.bakeLayer(GummyBearModel.LAYER)), 0.7F);
    }

    protected void scale(GummyBearEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(1.2F, 1.2F, 1.2F);
    }

    public ResourceLocation getTextureLocation(GummyBearEntity entity) {
        return TEXTURES.getOrDefault(entity.getColor(), TEXTURES.get(SweetscapeGummyColor.RED));
    }

    @Nullable
    protected RenderType getRenderType(
            GummyBearEntity entity, boolean bodyVisible, boolean translucent, boolean glowing) {
        ResourceLocation texture = this.getTextureLocation(entity);
        if (translucent) {
            return RenderType.itemEntityTranslucentCull(texture);
        } else {
            return bodyVisible ? RenderType.entityTranslucent(texture) : null;
        }
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(
                Confect.MODID, "textures/entity/gummy_bear/" + name + ".png");
    }
}
