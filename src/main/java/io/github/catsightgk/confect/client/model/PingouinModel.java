package io.github.catsightgk.confect.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.entity.PingouinEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class PingouinModel<T extends PingouinEntity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(
                    ResourceLocation.fromNamespaceAndPath(Confect.MODID, "pingouin"), "main");
    private final ModelPart footLeft;
    private final ModelPart footRight;
    private final ModelPart body;
    private final ModelPart wingLeft;
    private final ModelPart wingRight;
    private final ModelPart head;
    private final ModelPart beak;
    private final ModelPart tail;
    private final ModelPart crest;

    public PingouinModel(ModelPart root) {
        this.body = root.getChild("body");
        this.footLeft = this.body.getChild("foot_left");
        this.footRight = this.body.getChild("foot_right");
        this.wingLeft = root.getChild("wing_left");
        this.wingRight = root.getChild("wing_right");
        this.head = root.getChild("head");
        this.beak = root.getChild("beak");
        this.tail = this.body.getChild("tail");
        this.crest = root.getChild("crest");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body =
                root.addOrReplaceChild(
                        "body",
                        CubeListBuilder.create()
                                .texOffs(24, 19)
                                .addBox(-2.0F, 0.0F, -1.0F, 4.0F, 9.0F, 4.0F),
                        PartPose.offset(0.0F, 14.0F, 0.0F));
        body.addOrReplaceChild(
                "foot_left",
                CubeListBuilder.create()
                        .texOffs(0, 12)
                        .addBox(-2.0F, 0.0F, -3.0F, 2.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 8.5F, 0.0F, 0.0F, 0.3490659F, 0.0F));
        body.addOrReplaceChild(
                "foot_right",
                CubeListBuilder.create().texOffs(0, 12).addBox(0.0F, 0.0F, -3.0F, 2.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 8.5F, 0.0F, 0.0F, -0.3490659F, 0.0F));
        body.addOrReplaceChild(
                "tail",
                CubeListBuilder.create().texOffs(10, 0).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 3.0F, 0.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 3.0F, 0.1487144F, 0.0F, 0.0F));
        root.addOrReplaceChild(
                "wing_left",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, 0.0F, -2.0F, 1.0F, 7.0F, 4.0F),
                PartPose.offsetAndRotation(-2.0F, 14.0F, 1.0F, 0.0F, 0.0F, 0.2230717F));
        root.addOrReplaceChild(
                "wing_right",
                CubeListBuilder.create().texOffs(24, 0).addBox(0.0F, 0.0F, -2.0F, 1.0F, 7.0F, 4.0F),
                PartPose.offsetAndRotation(2.0F, 14.0F, 1.0F, 0.0F, 0.0F, -0.2230717F));
        root.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .addBox(-3.0F, -6.0F, -3.0F, 6.0F, 6.0F, 6.0F),
                PartPose.offset(0.0F, 14.0F, 1.0F));
        root.addOrReplaceChild(
                "beak",
                CubeListBuilder.create()
                        .texOffs(0, 17)
                        .addBox(-1.0F, -2.0F, -5.0F, 2.0F, 1.0F, 2.0F),
                PartPose.offset(0.0F, 14.0F, 1.0F));
        root.addOrReplaceChild(
                "crest",
                CubeListBuilder.create()
                        .texOffs(12, 9)
                        .addBox(-2.5F, 0.0F, 0.0F, 5.0F, 10.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 14.0F, 3.0F, 0.2230717F, 0.0F, 0.0F));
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
        float pitch = headPitch * (float) (Math.PI / 180.0);
        float yaw = netHeadYaw * (float) (Math.PI / 180.0);
        float movement = Mth.clamp(limbSwingAmount * 1.8F, 0.0F, 1.0F);
        float step = limbSwing * 0.6662F;
        float waddle = Mth.sin(step) * 0.10F * movement;
        float bounce = Math.abs(Mth.cos(step)) * 0.45F * movement;
        this.body.y = 14.0F - bounce;
        this.body.xRot = 0.06F * movement;
        this.body.zRot = waddle;
        this.head.y = 14.0F - bounce;
        this.beak.y = 14.0F - bounce;
        this.crest.y = 14.0F - bounce;
        this.head.xRot = pitch - 0.04F * movement;
        this.head.yRot = yaw;
        this.head.zRot = waddle * 0.65F;
        this.beak.xRot = pitch - 0.04F * movement;
        this.beak.yRot = yaw;
        this.beak.zRot = waddle * 0.65F;
        this.crest.zRot = waddle * 0.65F;
        this.footLeft.xRot = Mth.cos(step) * 0.32F * movement;
        this.footRight.xRot = Mth.cos(step + (float) Math.PI) * 0.32F * movement;
        this.footLeft.yRot = 0.3490659F - waddle * 0.8F;
        this.footRight.yRot = -0.3490659F - waddle * 0.8F;
        this.footLeft.zRot = -waddle * 0.35F;
        this.footRight.zRot = -waddle * 0.35F;
        float idleFlap = (Mth.sin(ageInTicks * 0.12F) + 1.0F) * 0.045F;
        this.crest.xRot = 0.2230717F + Mth.sin(ageInTicks * 0.12F) * 0.08F + bounce * 0.08F;
        this.tail.xRot = 0.1487144F;
        this.tail.yRot = 0.0F;
        this.tail.zRot = 0.0F;
        this.wingLeft.y = 14.0F - bounce;
        this.wingRight.y = 14.0F - bounce;
        if (entity.onGround()) {
            float stepFlap = Math.abs(Mth.sin(step)) * 0.3F * movement;
            this.wingLeft.xRot = -waddle * 0.8F;
            this.wingRight.xRot = waddle * 0.8F;
            this.wingLeft.zRot = 0.2230717F + idleFlap + stepFlap;
            this.wingRight.zRot = -0.2230717F - idleFlap - stepFlap;
        } else {
            float airFlap = (Mth.sin(ageInTicks * 0.75F) + 1.0F) * 0.55F;
            this.wingLeft.xRot = 0.0F;
            this.wingRight.xRot = 0.0F;
            this.wingLeft.zRot = 0.2230717F + airFlap;
            this.wingRight.zRot = -0.2230717F - airFlap;
        }

        this.crest.visible = entity.isSuperPingouin();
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
        this.body.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.wingLeft.render(
                poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.wingRight.render(
                poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.head.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.beak.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.crest.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
