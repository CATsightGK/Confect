package io.github.catsightgk.confect.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.animation.LicoriceBeetleBossAnimations;
import io.github.catsightgk.confect.entity.BasicCandySpiderEntity;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3f;

public class BeetleModel<T extends Entity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(
                    ResourceLocation.fromNamespaceAndPath(Confect.MODID, "beetle"), "main");
    private final ModelPart leg1;
    private final ModelPart leg2;
    private final ModelPart leg3;
    private final ModelPart leg4;
    private final ModelPart leg5;
    private final ModelPart leg6;
    private final ModelPart belly;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rim;
    private final ModelPart shell;
    private final ModelPart root;
    private final Vector3f animationVector = new Vector3f();
    private static final int ANIMATION_DORMANT = -4;
    private static final int ANIMATION_IDLE = -3;
    private static final int ANIMATION_WALK = -2;
    private static final int ANIMATION_SINGLE_SHOT = -1;
    private static final int ANIMATION_MELEE = 4;
    private static final float BODY_BASE_X = -7.0F;
    private static final float BODY_BASE_Y = 11.5F;
    private static final float BODY_BASE_Z = -4.5F;
    private static final float SHELL_BASE_X = -6.666667F;
    private static final float SHELL_BASE_Y = 11.7F;
    private static final float SHELL_BASE_Z = -4.0F;
    private static final float RIM_BASE_X = -7.5F;
    private static final float RIM_BASE_Y = 13.5F;
    private static final float RIM_BASE_Z = -4.0F;

    public BeetleModel(ModelPart root) {
        this.root = root;
        this.leg1 = root.getChild("leg1");
        this.leg2 = root.getChild("leg2");
        this.leg3 = root.getChild("leg3");
        this.leg4 = root.getChild("leg4");
        this.leg5 = root.getChild("leg5");
        this.leg6 = root.getChild("leg6");
        this.belly = root.getChild("belly");
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.rim = root.getChild("rim");
        this.shell = root.getChild("shell");
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(
                "leg1",
                CubeListBuilder.create().texOffs(0, 24).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 5.0F, 3.0F),
                PartPose.offset(-5.0F, 19.0F, 4.0F));
        root.addOrReplaceChild(
                "leg2",
                CubeListBuilder.create().texOffs(0, 24).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 5.0F, 3.0F),
                PartPose.offset(0.0F, 19.0F, 4.0F));
        root.addOrReplaceChild(
                "leg3",
                CubeListBuilder.create().texOffs(0, 24).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 5.0F, 3.0F),
                PartPose.offset(5.0F, 19.0F, 4.0F));
        root.addOrReplaceChild(
                "leg4",
                CubeListBuilder.create().texOffs(0, 16).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 19.0F, -4.0F, 0.0F, 3.141593F, 0.0F));
        root.addOrReplaceChild(
                "leg5",
                CubeListBuilder.create().texOffs(0, 16).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(-5.0F, 19.0F, -4.0F, 0.0F, 3.141593F, 0.0F));
        root.addOrReplaceChild(
                "leg6",
                CubeListBuilder.create().texOffs(0, 16).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(5.0F, 19.0F, -4.0F, 0.0F, 3.141593F, 0.0F));
        root.addOrReplaceChild(
                "belly",
                CubeListBuilder.create().texOffs(46, 0).addBox(0.0F, 0.0F, 0.0F, 13.0F, 3.0F, 8.0F),
                PartPose.offset(-6.5F, 18.0F, -4.0F));
        root.addOrReplaceChild(
                "body",
                CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 14.0F, 7.0F, 9.0F),
                PartPose.offset(-7.0F, 11.5F, -4.5F));
        root.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                        .texOffs(12, 19)
                        .addBox(-7.0F, -3.0F, -3.5F, 8.0F, 6.0F, 7.0F),
                PartPose.offset(-7.0F, 17.0F, 0.0F));
        root.addOrReplaceChild(
                "rim",
                CubeListBuilder.create().texOffs(42, 17).addBox(0.0F, 0.0F, 0.0F, 1.0F, 7.0F, 8.0F),
                PartPose.offset(-7.5F, 13.5F, -4.0F));
        root.addOrReplaceChild(
                "shell",
                CubeListBuilder.create()
                        .texOffs(60, 18)
                        .addBox(0.0F, 0.0F, 0.0F, 13.0F, 6.0F, 8.0F),
                PartPose.offset(-6.666667F, 11.7F, -4.0F));
        return LayerDefinition.create(mesh, 128, 32);
    }

    @Override
    public void setupAnim(
            T entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch) {
        this.resetParts();
        float walkAmount = Mth.clamp(limbSwingAmount, 0.0F, 1.0F);
        if (entity instanceof BasicCandySpiderEntity beetle && beetle.isBossBeetle()) {
            this.applyBossAnimation(beetle, ageInTicks, walkAmount);
            this.head.zRot += -headPitch * 0.011635529F;
            this.head.yRot += netHeadYaw * 0.011635529F;
        } else {
            this.head.zRot = -headPitch * 0.011635529F;
            this.head.yRot = netHeadYaw * 0.011635529F;
            float walk = Mth.cos(limbSwing * 0.6662F) * walkAmount;
            float idle = ageInTicks * 0.085F;
            float idleWave = Mth.sin(idle);
            float idleWaveOffset = Mth.sin(idle + 1.7278761F);
            float bodyBob = idleWave * (0.08F + 0.06F * (1.0F - walkAmount));
            this.body.y += bodyBob;
            this.belly.y += bodyBob * 0.55F;
            this.head.y += idleWaveOffset * 0.2F;
            this.body.zRot += idleWave * 0.006F;
            this.head.xRot += idleWaveOffset * 0.035F;
            this.leg1.zRot = walk + idleWaveOffset * 0.055F;
            this.leg3.zRot = walk + idleWaveOffset * 0.045F;
            this.leg4.zRot = walk - idleWaveOffset * 0.045F;
            this.leg5.zRot = -walk - idleWaveOffset * 0.055F;
            this.leg6.zRot = -walk - idleWaveOffset * 0.045F;
            this.leg2.zRot = -walk + idleWaveOffset * 0.04F;
            this.syncOuterBodyToTorso();
        }
    }

    private void resetParts() {
        this.leg1.resetPose();
        this.leg2.resetPose();
        this.leg3.resetPose();
        this.leg4.resetPose();
        this.leg5.resetPose();
        this.leg6.resetPose();
        this.belly.resetPose();
        this.body.resetPose();
        this.head.resetPose();
        this.rim.resetPose();
        this.shell.resetPose();
    }

    private void applyBossAnimation(
            BasicCandySpiderEntity beetle, float ageInTicks, float walkAmount) {
        int state = beetle.getBossAttackState();
        float weight = 1.0F;
        int animationKey;
        AnimationDefinition animation;
        if (state == 0 && !beetle.isBossMeleeMode() && beetle.getBossShootTicks() > 0) {
            animationKey = -1;
            animation = LicoriceBeetleBossAnimations.SINGLE_SHOT;
        } else if (!beetle.isBossAwake()) {
            animationKey = -4;
            animation = LicoriceBeetleBossAnimations.DORMANT;
        } else if (beetle.isBossMeleeMode()) {
            animationKey = 4;
            animation = LicoriceBeetleBossAnimations.MELEE;
        } else if (state == 1) {
            animationKey = 1;
            animation = LicoriceBeetleBossAnimations.VOLLEY_CHARGE;
        } else if (state == 2) {
            animationKey = 2;
            animation = LicoriceBeetleBossAnimations.VOLLEY_FIRE;
        } else if (state == 3) {
            animationKey = 3;
            animation = LicoriceBeetleBossAnimations.SPIN_FIRE;
        } else if (walkAmount > 0.05F) {
            animationKey = -2;
            animation = LicoriceBeetleBossAnimations.WALK;
            weight = Mth.clamp(walkAmount * 4.0F, 0.0F, 1.0F);
        } else {
            animationKey = -3;
            animation = LicoriceBeetleBossAnimations.IDLE;
        }

        float animationSeconds = beetle.getClientBossAnimationSeconds(animationKey, ageInTicks);
        KeyframeAnimations.animate(
                this, animation, (long) (animationSeconds * 1000.0F), weight, this.animationVector);
    }

    private void syncOuterBodyToTorso() {
        this.shell.x = -6.666667F + (this.body.x - -7.0F);
        this.shell.y = 11.7F + (this.body.y - 11.5F);
        this.shell.z = -4.0F + (this.body.z - -4.5F);
        this.shell.xRot = this.body.xRot;
        this.shell.yRot = this.body.yRot;
        this.shell.zRot = this.body.zRot;
        this.rim.x = -7.5F + (this.body.x - -7.0F);
        this.rim.y = 13.5F + (this.body.y - 11.5F);
        this.rim.z = -4.0F + (this.body.z - -4.5F);
        this.rim.xRot = this.body.xRot;
        this.rim.yRot = this.body.yRot;
        this.rim.zRot = this.body.zRot;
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
        this.leg1.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leg2.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leg3.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leg4.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leg5.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leg6.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.belly.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.body.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.head.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.rim.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.shell.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
