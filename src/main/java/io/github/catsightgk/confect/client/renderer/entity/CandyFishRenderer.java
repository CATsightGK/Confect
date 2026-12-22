package io.github.catsightgk.confect.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.model.CandyFishModel;
import io.github.catsightgk.confect.entity.CandyFishEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class CandyFishRenderer
        extends MobRenderer<CandyFishEntity, CandyFishModel<CandyFishEntity>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/fish.png");

    public CandyFishRenderer(Context context) {
        super(context, new CandyFishModel<>(context.bakeLayer(CandyFishModel.LAYER)), 0.18F);
    }

    protected void setupRotations(
            CandyFishEntity entity,
            PoseStack poseStack,
            float ageInTicks,
            float rotationYaw,
            float partialTick) {
        super.setupRotations(entity, poseStack, ageInTicks, rotationYaw, partialTick);
        if (!entity.isInWater()) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
            poseStack.translate(-0.0625F, 0.4F, 0.0F);
        }
    }

    public ResourceLocation getTextureLocation(CandyFishEntity entity) {
        return TEXTURE;
    }

    @Nullable
    protected RenderType getRenderType(
            CandyFishEntity entity, boolean bodyVisible, boolean translucent, boolean glowing) {
        if (!bodyVisible && !translucent) {
            return glowing ? RenderType.outline(this.getTextureLocation(entity)) : null;
        } else {
            return RenderType.entityTranslucent(this.getTextureLocation(entity));
        }
    }
}
