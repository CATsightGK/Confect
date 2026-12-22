package io.github.catsightgk.confect.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.entity.BasicCandyZombieEntity;
import io.github.catsightgk.confect.entity.CaramelBeeEntity;
import io.github.catsightgk.confect.registry.CCEntityTypes;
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
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;

public class SuguardModel<T extends BasicCandyZombieEntity> extends EntityModel<T> {
    private static final float DEG_TO_RAD = (float) (Math.PI / 180.0);
    private static final float RIGHT_ARM_REST_X = -1.050296F;
    private static final float LEFT_ARM_REST_X = -1.570796F;
    private static final float DANCE_CYCLE_TICKS = 150.0F;
    private static final float DANCE_JUMP_START = 72.0F;
    private static final float DANCE_JUMP_END = 90.0F;
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(
                    ResourceLocation.fromNamespaceAndPath(Confect.MODID, "suguard"), "main");
    private final ModelPart leg1;
    private final ModelPart leg2;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart nose;
    private final ModelPart hatBrim;
    private final ModelPart earRight;
    private final ModelPart earLeft;
    private final ModelPart leftArm;
    public final ModelPart rightArm;
    private final ModelPart shield;
    private final ModelPart hatTop;

    public SuguardModel(ModelPart root) {
        this.leg1 = root.getChild("leg1");
        this.leg2 = root.getChild("leg2");
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.nose = root.getChild("nose");
        this.hatBrim = root.getChild("hat_brim");
        this.earRight = root.getChild("ear_right");
        this.earLeft = root.getChild("ear_left");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.shield = this.leftArm.getChild("shield");
        this.hatTop = root.getChild("hat_top");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(
                "leg1",
                CubeListBuilder.create().texOffs(0, 16).addBox(0.0F, 0.0F, 0.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(1.0F, 20.0F, -1.0F));
        root.addOrReplaceChild(
                "leg2",
                CubeListBuilder.create().texOffs(0, 16).addBox(0.0F, 0.0F, 0.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(-3.0F, 20.0F, -1.0F));
        root.addOrReplaceChild(
                "body",
                CubeListBuilder.create().texOffs(0, 6).addBox(0.0F, 0.0F, 0.0F, 6.0F, 6.0F, 4.0F),
                PartPose.offset(-3.0F, 14.0F, -2.0F));
        root.addOrReplaceChild(
                "head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offset(0.0F, 11.0F, 0.0F));
        root.addOrReplaceChild(
                "nose",
                CubeListBuilder.create()
                        .texOffs(0, 22)
                        .addBox(-0.5F, 0.0F, -2.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        root.addOrReplaceChild(
                "hat_brim",
                CubeListBuilder.create()
                        .texOffs(12, 0)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 1.0F, 4.0F),
                PartPose.offset(0.0F, 11.0F, 0.0F));
        root.addOrReplaceChild(
                "ear_right",
                CubeListBuilder.create().texOffs(4, 22).addBox(1.0F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        root.addOrReplaceChild(
                "ear_left",
                CubeListBuilder.create()
                        .texOffs(4, 22)
                        .addBox(-2.0F, 2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 10.0F, 0.0F));
        PartDefinition leftArm =
                root.addOrReplaceChild(
                        "left_arm",
                        CubeListBuilder.create()
                                .texOffs(20, 6)
                                .addBox(0.0F, 0.0F, 0.0F, 1.0F, 4.0F, 2.0F),
                        PartPose.offsetAndRotation(3.0F, 15.0F, 0.0F, -1.570796F, 0.0F, 0.0F));
        leftArm.addOrReplaceChild(
                "shield",
                CubeListBuilder.create().texOffs(8, 16).addBox(0.0F, 0.0F, 0.0F, 5.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 5.0F, -1.5F, 1.570796F, 0.0F, 0.0F));
        root.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create().texOffs(20, 6).addBox(0.0F, 0.0F, 0.0F, 1.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-4.0F, 15.0F, 0.0F, -1.050296F, 0.0F, 0.0F));
        root.addOrReplaceChild(
                "hat_top",
                CubeListBuilder.create()
                        .texOffs(28, 0)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 1.0F, 3.0F),
                PartPose.offset(0.0F, 10.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public void setupAnim(
            T entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch) {
        this.resetPose();
        if (entity.getType() == CCEntityTypes.BOSS_SUGUARD.get() && !entity.isBossSuguardAwake()) {
            this.setDormantBossPose();
        } else {
            float yaw = Mth.clamp(netHeadYaw, -55.0F, 55.0F) * (float) (Math.PI / 180.0);
            float pitch = Mth.clamp(headPitch, -35.0F, 35.0F) * (float) (Math.PI / 180.0);
            this.setHeadGroupRotation(yaw, pitch, 0.0F);
            boolean ridingBee = entity.getVehicle() instanceof CaramelBeeEntity;
            boolean drawingBow =
                    entity.getType() == CCEntityTypes.BOSS_SUGUARD.get()
                            && entity.getBossBowDrawTicks() > 0
                            && (entity.getMainHandItem().getItem() instanceof BowItem
                                    || entity.getMainHandItem().getItem() instanceof CrossbowItem);
            float rawMovement = Mth.clamp(limbSwingAmount, 0.0F, 1.0F);
            boolean moving = rawMovement > 0.0025F;
            if (ridingBee) {
                this.applyRidingPose();
            } else if (moving) {
                float movement = Mth.clamp(rawMovement * 2.6F, 0.16F, 1.0F);
                this.animateWalk(limbSwing, movement);
            } else if (!drawingBow && this.attackTime <= 0.0F) {
                this.animateIdle(entity, ageInTicks);
                this.blendIdlePose(
                        getIdleHurtBlend(
                                entity, Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F)),
                        yaw,
                        pitch);
            }

            if (drawingBow) {
                this.animateBowAttack(entity, ageInTicks);
            } else if (this.attackTime > 0.0F) {
                this.animateMeleeAttack();
            }

            this.animateHurtHeadSpin(entity, ageInTicks);
        }
    }

    private void resetPose() {
        this.leg1.resetPose();
        this.leg2.resetPose();
        this.body.resetPose();
        this.head.resetPose();
        this.nose.resetPose();
        this.hatBrim.resetPose();
        this.earRight.resetPose();
        this.earLeft.resetPose();
        this.leftArm.resetPose();
        this.rightArm.resetPose();
        this.shield.resetPose();
        this.hatTop.resetPose();
    }

    private void applyRidingPose() {
        this.leg1.z = -2.0F;
        this.leg1.xRot = -1.41F;
        this.leg1.yRot = 0.31F;
        this.leg1.zRot = 0.08F;
        this.leg2.z = -2.0F;
        this.leg2.xRot = -1.41F;
        this.leg2.yRot = -0.31F;
        this.leg2.zRot = -0.08F;
        this.rightArm.xRot = -0.85F;
        this.rightArm.zRot = -0.1F;
        this.leftArm.xRot = -1.15F;
        this.leftArm.zRot = 0.1F;
        this.body.xRot = 0.12F;
    }

    private void animateWalk(float limbSwing, float movement) {
        float cycle = limbSwing * 0.6662F;
        float leftStep = Mth.cos(cycle);
        float rightStep = Mth.cos(cycle + (float) Math.PI);
        float bob = Mth.abs(Mth.cos(cycle)) * 0.32F * movement;
        this.leg1.xRot = leftStep * 1.15F * movement;
        this.leg2.xRot = rightStep * 1.15F * movement;
        this.leg1.zRot = -leftStep * 0.035F * movement;
        this.leg2.zRot = -rightStep * 0.035F * movement;
        this.rightArm.xRot = -1.050296F + leftStep * 0.62F * movement;
        this.leftArm.xRot = -1.570796F + rightStep * 0.62F * movement;
        this.rightArm.zRot = -rightStep * 0.055F * movement;
        this.leftArm.zRot = leftStep * 0.055F * movement;
        float torsoTurn = Mth.sin(cycle) * 0.075F * movement;
        this.body.yRot = torsoTurn;
        this.body.zRot = leftStep * 0.025F * movement;
        this.addHeadGroupYaw(-torsoTurn * 0.45F);
        this.offsetUpperBodyY(-bob);
    }

    private void animateIdle(T entity, float ageInTicks) {
        float offsetTime = ageInTicks + entity.getId() * 7.13F;
        float breath = Mth.sin(offsetTime * 0.09F);
        float sway = Mth.sin(offsetTime * 0.045F);
        this.offsetUpperBodyY(-0.055F * (breath + 1.0F));
        this.body.xRot = breath * 0.012F;
        this.rightArm.zRot = -0.025F - breath * 0.018F;
        this.leftArm.zRot = 0.025F + breath * 0.018F;
        switch (Math.floorMod(entity.getId(), 4)) {
            case 0:
                this.animateLookoutIdle(offsetTime);
                break;
            case 1:
                this.animateWeaponCheckIdle(offsetTime);
                break;
            case 2:
                this.animateWeightShiftIdle(sway);
                break;
            default:
                if (entity.getType() == CCEntityTypes.BOSS_SUGUARD.get()) {
                    this.animateBossShieldBowstringIdle(offsetTime);
                } else {
                    this.animateWeaponDanceIdle(entity, offsetTime);
                }
        }
    }

    private void animateBossShieldBowstringIdle(float time) {
        float cycle = positiveModulo(time, 150.0F);
        float reach = smoothPulse(cycle, 14.0F, 78.0F);
        float pluckEnvelope = smoothPulse(cycle, 31.0F, 65.0F);
        float pluck = Mth.sin((cycle - 31.0F) * 1.45F) * pluckEnvelope;
        this.rightArm.xRot = -1.050296F - reach * 0.28F;
        this.rightArm.yRot = -reach * 0.1F;
        this.rightArm.zRot = -reach * 0.05F;
        this.leftArm.xRot = -1.570796F + reach * 0.18F;
        this.leftArm.yRot = reach * 0.94F + pluck * 0.1F;
        this.leftArm.zRot = -reach * 0.16F + pluck * 0.055F;
        this.body.yRot = -reach * 0.08F;
        this.addHeadGroupYaw(-reach * 0.14F);
        this.addHeadGroupPitch(reach * 0.11F);
    }

    private void animateLookoutIdle(float time) {
        float look = Mth.sin(time * 0.026F) * 0.28F;
        float nod = Mth.sin(time * 0.053F) * 0.035F;
        this.addHeadGroupYaw(look);
        this.addHeadGroupPitch(nod);
        this.body.yRot = -look * 0.12F;
        this.rightArm.yRot = -look * 0.08F;
        this.leftArm.yRot = -look * 0.08F;
    }

    private void animateWeaponCheckIdle(float time) {
        float cycle = positiveModulo(time, 150.0F);
        float inspect = smoothPulse(cycle, 18.0F, 48.0F);
        this.rightArm.xRot = -1.050296F - inspect * 0.48F;
        this.rightArm.yRot = inspect * 0.22F;
        this.rightArm.zRot -= inspect * 0.12F;
        this.leftArm.xRot = -1.570796F + inspect * 0.16F;
        this.addHeadGroupYaw(-inspect * 0.18F);
        this.addHeadGroupPitch(inspect * 0.12F);
    }

    private void animateWeightShiftIdle(float sway) {
        this.body.yRot = sway * 0.07F;
        this.body.zRot = sway * 0.035F;
        this.leg1.zRot = 0.025F + sway * 0.018F;
        this.leg2.zRot = -0.025F + sway * 0.018F;
        this.rightArm.xRot = -1.050296F + sway * 0.045F;
        this.leftArm.xRot = -1.570796F - sway * 0.045F;
        this.addHeadGroupYaw(-this.body.yRot * 0.55F);
        this.addHeadGroupRoll(-this.body.zRot * 0.4F);
    }

    private void animateWeaponDanceIdle(T entity, float time) {
        float cycle = getDanceCycle(entity, time - entity.getId() * 7.13F);
        float flourish = smoothPulse(cycle, 8.0F, 54.0F);
        float handSweep = Mth.sin((cycle - 8.0F) * 0.4F) * flourish;
        float crouch = smoothPulse(cycle, 52.0F, 73.0F);
        float jump = getDanceJump(entity, time - entity.getId() * 7.13F);
        float landing = smoothPulse(cycle, 90.0F, 108.0F);
        float spinProgress = getDanceSpinProgress(entity, time - entity.getId() * 7.13F);
        this.rightArm.xRot = -1.050296F - flourish * 0.42F;
        this.rightArm.yRot = handSweep * 0.78F;
        this.rightArm.zRot = -flourish * 0.18F - handSweep * 0.3F;
        this.leftArm.xRot = -1.570796F + flourish * 0.18F;
        this.leftArm.yRot = -handSweep * 0.16F;
        this.leftArm.zRot = flourish * 0.12F;
        this.body.yRot = -handSweep * 0.11F;
        this.addHeadGroupYaw(handSweep * 0.09F);
        float airbornePose = smootherStep(jump);
        this.rightArm.xRot = Mth.lerp(airbornePose, this.rightArm.xRot, -1.22F);
        this.rightArm.zRot = Mth.lerp(airbornePose, this.rightArm.zRot, -1.02F);
        this.leftArm.xRot = Mth.lerp(airbornePose, this.leftArm.xRot, -1.32F);
        this.leftArm.zRot = Mth.lerp(airbornePose, this.leftArm.zRot, 1.02F);
        this.leg1.xRot = airbornePose * 0.52F;
        this.leg2.xRot = -airbornePose * 0.52F;
        this.leg1.zRot = -airbornePose * 0.12F;
        this.leg2.zRot = airbornePose * 0.12F;
        this.body.zRot = Mth.sin(spinProgress * (float) Math.PI * 4.0F) * airbornePose * 0.055F;
        this.addHeadGroupRoll(-this.body.zRot * 0.6F);
        float compression = crouch * 0.22F + landing * 0.16F;
        this.offsetUpperBodyY(compression);
        this.leg1.xRot -= crouch * 0.2F + landing * 0.1F;
        this.leg2.xRot -= crouch * 0.2F + landing * 0.1F;
    }

    public static boolean hasDanceIdle(BasicCandyZombieEntity entity) {
        return Math.floorMod(entity.getId(), 4) == 3
                && entity.getType() != CCEntityTypes.BOSS_SUGUARD.get();
    }

    public static float getDanceJump(BasicCandyZombieEntity entity, float ageInTicks) {
        float progress = getDanceSpinProgress(entity, ageInTicks);
        return Mth.sin(progress * (float) Math.PI);
    }

    public static float getDanceSpinDegrees(BasicCandyZombieEntity entity, float ageInTicks) {
        return smootherStep(getDanceSpinProgress(entity, ageInTicks)) * 360.0F;
    }

    public static float getIdleHurtBlend(BasicCandyZombieEntity entity, float partialTick) {
        if (entity.hurtTime > 0 && entity.hurtDuration > 0) {
            float remaining =
                    Mth.clamp((entity.hurtTime - partialTick) / entity.hurtDuration, 0.0F, 1.0F);
            float hurtEnvelope = Mth.sqrt(Math.max(0.0F, Mth.sin(remaining * (float) Math.PI)));
            return 1.0F - smootherStep(hurtEnvelope) * 0.94F;
        } else {
            return 1.0F;
        }
    }

    private static float getDanceSpinProgress(BasicCandyZombieEntity entity, float ageInTicks) {
        float cycle = getDanceCycle(entity, ageInTicks);
        return Mth.clamp((cycle - 72.0F) / 18.0F, 0.0F, 1.0F);
    }

    private static float getDanceCycle(BasicCandyZombieEntity entity, float ageInTicks) {
        return positiveModulo(ageInTicks + entity.getId() * 7.13F, 150.0F);
    }

    private void animateMeleeAttack() {
        float bodyTurn = Mth.sin(Mth.sqrt(this.attackTime) * (float) (Math.PI * 2)) * 0.18F;
        float recovery = 1.0F - this.attackTime;
        recovery *= recovery;
        recovery *= recovery;
        recovery = 1.0F - recovery;
        float strike = Mth.sin(recovery * (float) Math.PI);
        float followThrough = Mth.sin(this.attackTime * (float) Math.PI);
        this.body.yRot += bodyTurn;
        this.rightArm.xRot = -1.050296F - strike * 1.25F - followThrough * 0.18F;
        this.rightArm.yRot += bodyTurn * 2.1F;
        this.rightArm.zRot -= followThrough * 0.34F;
        this.leftArm.xRot = -1.570796F + strike * 0.42F;
        this.leftArm.yRot += bodyTurn * 1.35F;
        this.leftArm.zRot += followThrough * 0.16F;
        this.addHeadGroupYaw(-bodyTurn * 0.7F);
        this.addHeadGroupPitch(-followThrough * 0.07F);
    }

    private void animateBowAttack(T entity, float ageInTicks) {
        float partialTick = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
        float draw = entity.getBossBowDrawProgress(partialTick);
        float tension = Mth.sin(draw * (float) Math.PI) * 0.025F;
        this.body.yRot = -0.08F;
        this.rightArm.xRot = -1.48F + tension;
        this.rightArm.yRot = -0.18F;
        this.rightArm.zRot = -0.07F;
        this.leftArm.xRot = -1.42F - draw * 0.14F - tension;
        this.leftArm.yRot = 0.28F + draw * 0.42F;
        this.leftArm.zRot = 0.08F + draw * 0.08F;
        this.addHeadGroupYaw(0.06F + draw * 0.06F);
        this.addHeadGroupPitch(-0.035F);
    }

    private void animateHurtHeadSpin(T entity, float ageInTicks) {
        if (entity.hurtTime > 0 && entity.hurtDuration > 0) {
            float partialTick = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float remaining =
                    Mth.clamp((entity.hurtTime - partialTick) / entity.hurtDuration, 0.0F, 1.0F);
            float progress = smootherStep(1.0F - remaining);
            this.addHeadGroupYaw(progress * (float) (Math.PI * 2));
        }
    }

    private void setDormantBossPose() {
        this.setHeadGroupRotation(0.0F, 0.0F, 0.0F);
        this.rightArm.xRot = -1.050296F;
        this.leftArm.xRot = -1.570796F;
    }

    private void setHeadGroupRotation(float yaw, float pitch, float roll) {
        this.head.yRot = yaw;
        this.nose.yRot = yaw;
        this.hatBrim.yRot = yaw;
        this.hatTop.yRot = yaw;
        this.earRight.yRot = yaw;
        this.earLeft.yRot = yaw;
        this.head.xRot = pitch;
        this.nose.xRot = pitch;
        this.hatBrim.xRot = pitch;
        this.hatTop.xRot = pitch;
        this.earRight.xRot = pitch;
        this.earLeft.xRot = pitch;
        this.head.zRot = roll;
        this.nose.zRot = roll;
        this.hatBrim.zRot = roll;
        this.hatTop.zRot = roll;
        this.earRight.zRot = roll;
        this.earLeft.zRot = roll;
    }

    private void addHeadGroupYaw(float amount) {
        this.head.yRot += amount;
        this.nose.yRot += amount;
        this.hatBrim.yRot += amount;
        this.hatTop.yRot += amount;
        this.earRight.yRot += amount;
        this.earLeft.yRot += amount;
    }

    private void addHeadGroupPitch(float amount) {
        this.head.xRot += amount;
        this.nose.xRot += amount;
        this.hatBrim.xRot += amount;
        this.hatTop.xRot += amount;
        this.earRight.xRot += amount;
        this.earLeft.xRot += amount;
    }

    private void addHeadGroupRoll(float amount) {
        this.head.zRot += amount;
        this.nose.zRot += amount;
        this.hatBrim.zRot += amount;
        this.hatTop.zRot += amount;
        this.earRight.zRot += amount;
        this.earLeft.zRot += amount;
    }

    private void offsetUpperBodyY(float amount) {
        this.body.y += amount;
        this.head.y += amount;
        this.nose.y += amount;
        this.hatBrim.y += amount;
        this.hatTop.y += amount;
        this.earRight.y += amount;
        this.earLeft.y += amount;
        this.leftArm.y += amount;
        this.rightArm.y += amount;
    }

    private void blendIdlePose(float blend, float baseHeadYaw, float baseHeadPitch) {
        this.leg1.xRot *= blend;
        this.leg1.yRot *= blend;
        this.leg1.zRot *= blend;
        this.leg2.xRot *= blend;
        this.leg2.yRot *= blend;
        this.leg2.zRot *= blend;
        this.body.xRot *= blend;
        this.body.yRot *= blend;
        this.body.zRot *= blend;
        this.rightArm.xRot = Mth.lerp(blend, -1.050296F, this.rightArm.xRot);
        this.rightArm.yRot *= blend;
        this.rightArm.zRot *= blend;
        this.leftArm.xRot = Mth.lerp(blend, -1.570796F, this.leftArm.xRot);
        this.leftArm.yRot *= blend;
        this.leftArm.zRot *= blend;
        this.blendHeadGroupRotation(blend, baseHeadYaw, baseHeadPitch);
        this.body.y = Mth.lerp(blend, 14.0F, this.body.y);
        this.head.y = Mth.lerp(blend, 11.0F, this.head.y);
        this.nose.y = Mth.lerp(blend, 12.0F, this.nose.y);
        this.hatBrim.y = Mth.lerp(blend, 11.0F, this.hatBrim.y);
        this.hatTop.y = Mth.lerp(blend, 10.0F, this.hatTop.y);
        this.earRight.y = Mth.lerp(blend, 12.0F, this.earRight.y);
        this.earLeft.y = Mth.lerp(blend, 10.0F, this.earLeft.y);
        this.leftArm.y = Mth.lerp(blend, 15.0F, this.leftArm.y);
        this.rightArm.y = Mth.lerp(blend, 15.0F, this.rightArm.y);
    }

    private void blendHeadGroupRotation(float blend, float baseYaw, float basePitch) {
        blendHeadPart(this.head, blend, baseYaw, basePitch);
        blendHeadPart(this.nose, blend, baseYaw, basePitch);
        blendHeadPart(this.hatBrim, blend, baseYaw, basePitch);
        blendHeadPart(this.hatTop, blend, baseYaw, basePitch);
        blendHeadPart(this.earRight, blend, baseYaw, basePitch);
        blendHeadPart(this.earLeft, blend, baseYaw, basePitch);
    }

    private static void blendHeadPart(ModelPart part, float blend, float baseYaw, float basePitch) {
        part.xRot = Mth.lerp(blend, basePitch, part.xRot);
        part.yRot = Mth.lerp(blend, baseYaw, part.yRot);
        part.zRot *= blend;
    }

    private static float positiveModulo(float value, float modulus) {
        float result = value % modulus;
        return result < 0.0F ? result + modulus : result;
    }

    private static float smoothPulse(float value, float start, float end) {
        return !(value <= start) && !(value >= end)
                ? Mth.sin((value - start) / (end - start) * (float) Math.PI)
                : 0.0F;
    }

    private static float smootherStep(float value) {
        float clamped = Mth.clamp(value, 0.0F, 1.0F);
        return clamped * clamped * clamped * (clamped * (clamped * 6.0F - 15.0F) + 10.0F);
    }

    public void translateToRightArm(PoseStack poseStack) {
        this.rightArm.translateAndRotate(poseStack);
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
        this.body.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.head.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.nose.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.hatBrim.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.earRight.render(
                poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.earLeft.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leftArm.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.rightArm.render(
                poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.hatTop.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
