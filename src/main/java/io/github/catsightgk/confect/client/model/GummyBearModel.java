package io.github.catsightgk.confect.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.entity.GummyBearEntity;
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

public class GummyBearModel<T extends GummyBearEntity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(
                    ResourceLocation.fromNamespaceAndPath(Confect.MODID, "gummy_bear"), "main");
    private final ModelPart head;
    private final ModelPart headOuter;
    private final ModelPart body;
    private final ModelPart bodyOuter;
    private final ModelPart leg0;
    private final ModelPart leg1;
    private final ModelPart leg2;
    private final ModelPart leg3;
    private final ModelPart leg1Outer;
    private final ModelPart leg2Outer;
    private final ModelPart leg3Outer;
    private final ModelPart leg4Outer;

    public GummyBearModel(ModelPart root) {
        this.head = root.getChild("head");
        this.headOuter = root.getChild("head_outer");
        this.body = root.getChild("body");
        this.bodyOuter = root.getChild("body_outer");
        this.leg0 = root.getChild("leg0");
        this.leg1 = root.getChild("leg1");
        this.leg2 = root.getChild("leg2");
        this.leg3 = root.getChild("leg3");
        this.leg1Outer = root.getChild("leg1_outer");
        this.leg2Outer = root.getChild("leg2_outer");
        this.leg3Outer = root.getChild("leg3_outer");
        this.leg4Outer = root.getChild("leg4_outer");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.5F, -3.0F, -3.0F, 7.0F, 7.0F, 7.0F),
                PartPose.offset(0.0F, 10.0F, -16.0F));
        root.addOrReplaceChild(
                "head_outer",
                CubeListBuilder.create()
                        .texOffs(13, 49)
                        .addBox(-4.5F, -4.0F, -4.0F, 9.0F, 9.0F, 9.0F)
                        .texOffs(0, 44)
                        .addBox(-2.5F, 1.0F, -6.0F, 5.0F, 3.0F, 3.0F)
                        .texOffs(26, 0)
                        .addBox(3.0F, -4.5F, -1.0F, 2.0F, 2.0F, 1.0F)
                        .texOffs(26, 0)
                        .mirror()
                        .addBox(-5.0F, -4.5F, -1.0F, 2.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 10.0F, -16.0F));
        root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                        .texOffs(0, 19)
                        .addBox(-9.0F, -13.0F, -7.0F, 14.0F, 14.0F, 11.0F)
                        .texOffs(39, 0)
                        .addBox(-8.0F, -25.0F, -7.0F, 12.0F, 11.99F, 10.0F),
                PartPose.offset(2.0F, 9.0F, 12.0F));
        root.addOrReplaceChild(
                "body_outer",
                CubeListBuilder.create()
                        .texOffs(58, 70)
                        .addBox(-9.0F, -26.0F, -8.0F, 14.0F, 11.99F, 12.0F)
                        .texOffs(0, 67)
                        .addBox(-10.0F, -14.0F, -8.0F, 16.0F, 15.0F, 13.0F),
                PartPose.offset(2.0F, 9.0F, 12.0F));
        root.addOrReplaceChild(
                "leg0",
                CubeListBuilder.create()
                        .texOffs(50, 22)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 8.0F),
                PartPose.offset(-4.5F, 14.0F, 6.0F));
        root.addOrReplaceChild(
                "leg1",
                CubeListBuilder.create()
                        .texOffs(50, 22)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 8.0F),
                PartPose.offset(4.5F, 14.0F, 6.0F));
        root.addOrReplaceChild(
                "leg2",
                CubeListBuilder.create()
                        .texOffs(50, 40)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 6.0F),
                PartPose.offset(-3.5F, 14.0F, -8.0F));
        root.addOrReplaceChild(
                "leg3",
                CubeListBuilder.create()
                        .texOffs(50, 40)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 6.0F),
                PartPose.offset(3.5F, 14.0F, -8.0F));
        root.addOrReplaceChild(
                "leg1_outer",
                CubeListBuilder.create()
                        .texOffs(100, 32)
                        .addBox(-2.5F, -1.0F, -2.5F, 5.0F, 11.0F, 9.0F),
                PartPose.offset(-4.5F, 14.0F, 6.0F));
        root.addOrReplaceChild(
                "leg2_outer",
                CubeListBuilder.create()
                        .texOffs(100, 32)
                        .addBox(-2.5F, -1.0F, -2.5F, 5.0F, 11.0F, 9.0F),
                PartPose.offset(4.5F, 14.0F, 6.0F));
        root.addOrReplaceChild(
                "leg3_outer",
                CubeListBuilder.create()
                        .texOffs(104, 52)
                        .addBox(-2.5F, -1.0F, -2.5F, 5.0F, 11.0F, 7.0F),
                PartPose.offset(-3.5F, 14.0F, -8.0F));
        root.addOrReplaceChild(
                "leg4_outer",
                CubeListBuilder.create()
                        .texOffs(104, 52)
                        .addBox(-2.5F, -1.0F, -2.5F, 5.0F, 11.0F, 7.0F),
                PartPose.offset(3.5F, 14.0F, -8.0F));
        return LayerDefinition.create(mesh, 128, 96);
    }

    public void setupAnim(
            T bear,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch) {
        this.resetPose();
        this.head.xRot = headPitch * (float) (Math.PI / 180.0);
        this.head.yRot = netHeadYaw * (float) (Math.PI / 180.0);
        this.body.xRot = (float) (Math.PI / 2);
        this.leg1.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        this.leg0.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        this.leg3.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        this.leg2.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        float partial = ageInTicks - bear.tickCount;
        float stand = bear.getStandingAnimationScale(partial);
        stand *= stand;
        float grounded = 1.0F - stand;
        this.body.xRot = (float) (Math.PI / 2) - stand * (float) Math.PI * 0.35F;
        this.body.y = 9.0F * grounded + 11.0F * stand;
        this.leg2.z = -8.0F * grounded - 4.0F * stand;
        this.leg2.xRot -= stand * (float) Math.PI * 0.45F;
        this.leg3.y = this.leg2.y;
        this.leg3.z = this.leg2.z;
        this.leg3.xRot -= stand * (float) Math.PI * 0.45F;
        if (bear.isBaby()) {
            this.head.y = 10.0F * grounded - 9.0F * stand;
            this.head.z = -16.0F * grounded - 7.0F * stand;
        } else {
            this.head.y = 10.0F * grounded - 14.0F * stand;
            this.head.z = -16.0F * grounded - 3.0F * stand;
        }

        this.head.xRot += stand * (float) Math.PI * 0.15F;
        this.head.y = this.head.y + Mth.sin(ageInTicks * 0.04F) * 0.3F;
        this.body.y = this.body.y + Mth.sin(ageInTicks * 0.04F + (float) (Math.PI / 2)) * 0.3F;
        this.syncOuterParts();
    }

    private void resetPose() {
        this.head.resetPose();
        this.headOuter.resetPose();
        this.body.resetPose();
        this.bodyOuter.resetPose();
        this.leg0.resetPose();
        this.leg1.resetPose();
        this.leg2.resetPose();
        this.leg3.resetPose();
        this.leg1Outer.resetPose();
        this.leg2Outer.resetPose();
        this.leg3Outer.resetPose();
        this.leg4Outer.resetPose();
    }

    private void syncOuterParts() {
        this.headOuter.copyFrom(this.head);
        this.bodyOuter.copyFrom(this.body);
        this.leg1Outer.copyFrom(this.leg0);
        this.leg2Outer.copyFrom(this.leg1);
        this.leg3Outer.copyFrom(this.leg3);
        this.leg4Outer.copyFrom(this.leg2);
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
        this.head.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.body.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leg0.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leg1.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leg2.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leg3.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.bodyOuter.render(
                poseStack, buffer, packedLight, packedOverlay, red, green, blue, 0.8F);
        this.leg1Outer.render(
                poseStack, buffer, packedLight, packedOverlay, red, green, blue, 0.8F);
        this.leg2Outer.render(
                poseStack, buffer, packedLight, packedOverlay, red, green, blue, 0.8F);
        this.leg3Outer.render(
                poseStack, buffer, packedLight, packedOverlay, red, green, blue, 0.8F);
        this.leg4Outer.render(
                poseStack, buffer, packedLight, packedOverlay, red, green, blue, 0.8F);
        this.headOuter.render(
                poseStack, buffer, packedLight, packedOverlay, red, green, blue, 0.8F);
    }
}
