package io.github.catsightgk.confect.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.entity.CaramelBeeEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class BeeModel<T extends CaramelBeeEntity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(
                    ResourceLocation.fromNamespaceAndPath(Confect.MODID, "caramel_bee"), "main");
    private final ModelPart stinger;
    private final ModelPart tail;
    private final ModelPart body;
    private final ModelPart abdomen;
    private final ModelPart head;
    private final ModelPart wingRight;
    private final ModelPart wingLeft;
    private final ModelPart legRight;
    private final ModelPart legLeft;
    private final ModelPart antennaBack;
    private final ModelPart antennaFront;

    public BeeModel(ModelPart root) {
        super(RenderType::entityTranslucent);
        this.stinger = root.getChild("stinger");
        this.tail = root.getChild("tail");
        this.body = root.getChild("body");
        this.abdomen = root.getChild("abdomen");
        this.head = root.getChild("head");
        this.wingRight = root.getChild("wing_right");
        this.wingLeft = root.getChild("wing_left");
        this.legRight = this.body.getChild("leg_right");
        this.legLeft = this.body.getChild("leg_left");
        this.antennaBack = root.getChild("antenna_back");
        this.antennaFront = root.getChild("antenna_front");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(
                "stinger",
                CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offset(-0.5F, 19.0F, 7.0F));
        root.addOrReplaceChild(
                "tail",
                CubeListBuilder.create().texOffs(12, 22).addBox(0.0F, 0.0F, 0.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(-1.0F, 18.5F, 5.2F));
        PartDefinition body =
                root.addOrReplaceChild(
                        "body",
                        CubeListBuilder.create()
                                .texOffs(0, 0)
                                .addBox(0.0F, 0.0F, 0.0F, 4.0F, 4.0F, 8.0F),
                        PartPose.offset(-2.0F, 17.5F, -3.0F));
        root.addOrReplaceChild(
                "abdomen",
                CubeListBuilder.create().texOffs(15, 12).addBox(0.0F, 0.0F, 0.0F, 3.0F, 3.0F, 1.0F),
                PartPose.offset(-1.5F, 18.0F, 4.6F));
        root.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                        .texOffs(0, 12)
                        .addBox(-2.5F, -3.5F, -4.0F, 5.0F, 5.0F, 5.0F),
                PartPose.offset(0.0F, 19.5F, -3.0F));
        root.addOrReplaceChild(
                "wing_right",
                CubeListBuilder.create().texOffs(24, 6).addBox(0.0F, 0.0F, 0.0F, 0.0F, 6.0F, 5.0F),
                PartPose.offsetAndRotation(1.4F, 18.0F, -1.5F, 0.0F, 0.0F, -1.570796F));
        root.addOrReplaceChild(
                "wing_left",
                CubeListBuilder.create().texOffs(24, 0).addBox(0.0F, 1.0F, 0.0F, 0.0F, 6.0F, 5.0F),
                PartPose.offsetAndRotation(-0.4F, 18.0F, -1.5F, 0.0F, 0.0F, 1.570796F));
        body.addOrReplaceChild(
                "leg_right",
                CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(-0.7F, 3.0F, 2.0F));
        body.addOrReplaceChild(
                "leg_left",
                CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(3.3F, 3.0F, 2.0F));
        root.addOrReplaceChild(
                "antenna_back",
                CubeListBuilder.create()
                        .texOffs(0, 26)
                        .addBox(-1.0F, -7.0F, -2.0F, 6.0F, 4.0F, 0.0F),
                PartPose.offset(-2.0F, 19.5F, -1.0F));
        root.addOrReplaceChild(
                "antenna_front",
                CubeListBuilder.create()
                        .texOffs(0, 22)
                        .addBox(-1.0F, -7.0F, -4.0F, 6.0F, 4.0F, 0.0F),
                PartPose.offset(-2.0F, 19.5F, -1.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(
            T entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch) {
        boolean flying = !entity.isHanged();
        float horizontalSpeed = (float) entity.getDeltaMovement().horizontalDistance();
        float activity = Mth.clamp(horizontalSpeed * 5.0F, 0.0F, 1.0F);
        float wingPhase = ageInTicks * (flying ? 1.65F + activity * 0.35F : 0.32F);
        float flap =
                Mth.sin(wingPhase) * (flying ? 0.82F : 0.12F)
                        + Mth.sin(wingPhase * 2.0F + 0.6F) * (flying ? 0.1F : 0.02F);
        float wingSweep = Mth.cos(wingPhase) * (flying ? 0.09F : 0.02F);
        this.wingRight.zRot = -1.570796F + flap;
        this.wingLeft.zRot = 1.570796F - flap;
        this.wingRight.xRot = 0.08F + wingSweep;
        this.wingLeft.xRot = 0.08F + wingSweep;
        this.wingRight.yRot = -0.05F * Mth.sin(wingPhase * 0.5F);
        this.wingLeft.yRot = 0.05F * Mth.sin(wingPhase * 0.5F);
        float hover = flying ? Mth.sin(ageInTicks * 0.22F) * 0.18F : 0.0F;
        this.stinger.y = 19.0F + hover;
        this.tail.y = 18.5F + hover;
        this.body.y = 17.5F + hover;
        this.abdomen.y = 18.0F + hover;
        this.head.y = 19.5F + hover;
        this.wingRight.y = 18.0F + hover;
        this.wingLeft.y = 18.0F + hover;
        this.antennaBack.y = 19.5F + hover;
        this.antennaFront.y = 19.5F + hover;
        float flightTilt = Mth.clamp((float) (-entity.getDeltaMovement().y) * 1.25F, -0.22F, 0.22F);
        float bodyPhase = ageInTicks * 0.16F;
        float bodyPulse = Mth.sin(bodyPhase) * 0.025F;
        this.body.xRot = flightTilt + bodyPulse;
        this.abdomen.xRot = flightTilt * 0.75F - bodyPulse;
        this.tail.xRot = flightTilt * 0.55F - bodyPulse * 1.5F;
        this.stinger.xRot = flightTilt * 0.45F;
        this.head.xRot =
                Mth.clamp(headPitch * (float) (Math.PI / 180.0) * 0.35F, -0.25F, 0.25F) + bodyPulse;
        this.head.yRot = Mth.clamp(netHeadYaw * (float) (Math.PI / 180.0) * 0.35F, -0.35F, 0.35F);
        float forelegSway = Mth.sin(bodyPhase - 0.4F) * (flying ? 0.065F : 0.025F);
        this.legRight.xRot = 0.10F + forelegSway;
        this.legLeft.xRot = 0.10F - forelegSway;
        this.legRight.zRot = -0.05F;
        this.legLeft.zRot = 0.05F;
        float antennaSway = Mth.sin(ageInTicks * 0.18F) * 0.055F;
        this.antennaFront.xRot = -0.04F + antennaSway;
        this.antennaBack.xRot = -0.04F - antennaSway;
        this.antennaFront.zRot = antennaSway * 0.45F;
        this.antennaBack.zRot = -antennaSway * 0.45F;
    }

    @Override
    public void renderToBuffer(
            PoseStack poseStack,
            VertexConsumer buffer,
            int packedLight,
            int packedOverlay,
            float red,
            float green,
            float blue,
            float alpha) {
        this.stinger.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.tail.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.body.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.abdomen.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.head.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.wingRight.render(
                poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.wingLeft.render(
                poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.antennaBack.render(
                poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.antennaFront.render(
                poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
