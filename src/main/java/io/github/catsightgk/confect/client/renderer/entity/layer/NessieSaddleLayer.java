package io.github.catsightgk.confect.client.renderer.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.model.NessieModel;
import io.github.catsightgk.confect.entity.NessieEntity;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class NessieSaddleLayer extends RenderLayer<NessieEntity, NessieModel<NessieEntity>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/entity/nessiesaddle.png");
    private final NessieModel<NessieEntity> model;

    public NessieSaddleLayer(
            RenderLayerParent<NessieEntity, NessieModel<NessieEntity>> renderer,
            EntityModelSet modelSet) {
        super(renderer);
        this.model = new NessieModel<>(modelSet.bakeLayer(NessieModel.LAYER));
    }

    public void render(
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            NessieEntity entity,
            float limbSwing,
            float limbSwingAmount,
            float partialTick,
            float ageInTicks,
            float netHeadYaw,
            float headPitch) {
        if (entity.isNessieSaddled()) {
            this.getParentModel().copyPropertiesTo(this.model);
            this.model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
            this.model.setupAnim(
                    entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            this.model.renderToBuffer(
                    poseStack,
                    buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)),
                    packedLight,
                    OverlayTexture.NO_OVERLAY,
                    1.0F,
                    1.0F,
                    1.0F,
                    1.0F);
        }
    }
}
