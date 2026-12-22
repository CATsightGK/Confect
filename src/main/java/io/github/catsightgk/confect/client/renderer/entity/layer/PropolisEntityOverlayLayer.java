package io.github.catsightgk.confect.client.renderer.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.catsightgk.confect.client.renderer.PropolisRenderTypes;
import io.github.catsightgk.confect.entity.PropolisSurfaceCarrier;
import io.github.catsightgk.confect.mixin.client.VillagerModelAccessor;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;

public final class PropolisEntityOverlayLayer<T extends LivingEntity, M extends EntityModel<T>>
        extends RenderLayer<T, M> {
    public PropolisEntityOverlayLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    public void render(
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            T entity,
            float limbSwing,
            float limbSwingAmount,
            float partialTick,
            float ageInTicks,
            float netHeadYaw,
            float headPitch) {
        if (entity instanceof PropolisSurfaceCarrier carrier
                && carrier.confect$hasPropolisSurface()
                && !entity.isInvisible()) {
            EntityModel<T> model = this.getParentModel();
            ModelPart villagerHat = null;
            ModelPart villagerHatRim = null;
            boolean hatVisible = false;
            boolean hatRimVisible = false;
            if (model instanceof VillagerModel<?> villagerModel) {
                VillagerModelAccessor accessor = (VillagerModelAccessor) villagerModel;
                villagerHat = accessor.confect$getHat();
                villagerHatRim = accessor.confect$getHatRim();
                hatVisible = villagerHat.visible;
                hatRimVisible = villagerHatRim.visible;
                villagerHat.visible = false;
                villagerHatRim.visible = false;
            }

            try {
                VertexConsumer consumer = buffer.getBuffer(PropolisRenderTypes.ENTITY_GLINT);
                model.renderToBuffer(
                        poseStack,
                        consumer,
                        15728880,
                        LivingEntityRenderer.getOverlayCoords(entity, 0.0F),
                        1.0F,
                        1.0F,
                        1.0F,
                        1.0F);
            } finally {
                if (villagerHat != null) {
                    villagerHat.visible = hatVisible;
                    villagerHatRim.visible = hatRimVisible;
                }
            }
        }
    }
}
