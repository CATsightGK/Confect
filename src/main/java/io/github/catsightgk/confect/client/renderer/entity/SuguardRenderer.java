package io.github.catsightgk.confect.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.model.SuguardModel;
import io.github.catsightgk.confect.client.renderer.entity.layer.SuguardGemGlowLayer;
import io.github.catsightgk.confect.client.renderer.entity.layer.SuguardHeldItemLayer;
import io.github.catsightgk.confect.entity.BasicCandyZombieEntity;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SuguardRenderer
        extends MobRenderer<BasicCandyZombieEntity, SuguardModel<BasicCandyZombieEntity>> {
    private static final ResourceLocation SUGUARD = texture("sugarde.png");
    private static final ResourceLocation SOLDIER = texture("suguardesoldier.png");
    private static final ResourceLocation MAGE = texture("suguardemage.png");
    private static final ResourceLocation BOSS_AWAKE = texture("sugardeboss.png");
    private static final ResourceLocation BOSS_SLEEPING = texture("sugardeboss1.png");
    private static final ResourceLocation BOSS_STAT_1 = texture("sugardeboss2.png");
    private static final ResourceLocation BOSS_STAT_2 = texture("sugardeboss3.png");
    private static final ResourceLocation BOSS_STAT_3 = texture("sugardeboss4.png");

    public SuguardRenderer(Context context) {
        super(context, new SuguardModel<>(context.bakeLayer(SuguardModel.LAYER)), 0.5F);
        this.addLayer(new SuguardGemGlowLayer(this));
        this.addLayer(new SuguardHeldItemLayer(this, context.getItemInHandRenderer()));
    }

    public void render(
            BasicCandyZombieEntity entity,
            float entityYaw,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight) {
        this.shadowRadius = entity.getType() == CCEntityTypes.BOSS_SUGUARD.get() ? 0.55F : 0.26F;
        float ageInTicks = entity.tickCount + partialTicks;
        float idleBlend = SuguardModel.getIdleHurtBlend(entity, partialTicks);
        float jump =
                canRenderDance(entity, partialTicks)
                        ? SuguardModel.getDanceJump(entity, ageInTicks) * idleBlend
                        : 0.0F;
        if (jump > 0.0F) {
            poseStack.pushPose();
            poseStack.translate(0.0F, jump * 0.34F, 0.0F);
            poseStack.mulPose(
                    Axis.YP.rotationDegrees(
                            SuguardModel.getDanceSpinDegrees(entity, ageInTicks) * idleBlend));
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        if (jump > 0.0F) {
            poseStack.popPose();
        }
    }

    private static boolean canRenderDance(BasicCandyZombieEntity entity, float partialTicks) {
        return SuguardModel.hasDanceIdle(entity)
                && !entity.isPassenger()
                && entity.getDeltaMovement().horizontalDistanceSqr() < 0.001
                && entity.getAttackAnim(partialTicks) <= 0.0F
                && entity.getBossBowDrawTicks() <= 0;
    }

    protected void scale(
            BasicCandyZombieEntity entity, PoseStack poseStack, float partialTickTime) {
        if (entity.getType() == CCEntityTypes.BOSS_SUGUARD.get()) {
            poseStack.scale(2.0F, 2.0F, 2.0F);
        }

        super.scale(entity, poseStack, partialTickTime);
    }

    public ResourceLocation getTextureLocation(BasicCandyZombieEntity entity) {
        if (entity.getType() == CCEntityTypes.MAGE_SUGUARD.get()) {
            return MAGE;
        } else if (entity.getType() == CCEntityTypes.BOSS_SUGUARD.get()) {
            if (!entity.isBossSuguardAwake()) {
                return BOSS_SLEEPING;
            } else {
                return switch (entity.getBossSuguardStat()) {
                    case 1 -> BOSS_STAT_1;
                    case 2 -> BOSS_STAT_2;
                    case 3 -> BOSS_STAT_3;
                    default -> BOSS_AWAKE;
                };
            }
        } else {
            return !entity.isChocolateForestSuguard()
                            && !entity.getMainHandItem().is(CCItems.DYNAMITE.get())
                    ? SUGUARD
                    : SOLDIER;
        }
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/entity/" + name);
    }
}
