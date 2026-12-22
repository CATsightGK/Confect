package io.github.catsightgk.confect.client.renderer.entity;

import static io.github.catsightgk.confect.entity.monster.jelly.BasicCandySlimeEntity.BOSS_SLAM_LANDING_TICKS;
import static io.github.catsightgk.confect.entity.monster.jelly.BasicCandySlimeEntity.BOSS_SLAM_POSE_TICKS;
import static io.github.catsightgk.confect.entity.monster.jelly.BasicCandySlimeEntity.KING_DASH_CHARGE_TICKS;
import static io.github.catsightgk.confect.entity.monster.jelly.BasicCandySlimeEntity.KING_DASH_POSE_TICKS;
import static io.github.catsightgk.confect.entity.monster.jelly.BasicCandySlimeEntity.KING_DASH_TRAVEL_TICKS;
import static io.github.catsightgk.confect.entity.monster.jelly.BasicCandySlimeEntity.KING_EXPAND_IMPACT_TICKS;
import static io.github.catsightgk.confect.entity.monster.jelly.BasicCandySlimeEntity.KING_EXPAND_POSE_TICKS;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.entity.monster.jelly.BasicCandySlimeEntity;
import io.github.catsightgk.confect.entity.monster.jelly.PezJellyEntity;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.SlimeRenderer;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Slime;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class BasicCandySlimeRenderer extends SlimeRenderer {
    private static final ResourceLocation DEFAULT_TEXTURE = texture("sprinterjelly");
    private static final ResourceLocation RED_JELLY_TEXTURE = texture("kamikazejelly");
    private static final ResourceLocation TORNADO_JELLY_TEXTURE = texture("tornadojelly");
    private static final ResourceLocation SLEEPING_BOSS_TEXTURE = texture("candyboss4");
    private static final ResourceLocation PEZ_TEXTURE = texture("candyboss5");
    private static final ResourceLocation KING_TEXTURE = texture("candyboss6");
    private static final ResourceLocation QUEEN_PINK_TEXTURE = texture("candyboss");
    private static final ResourceLocation QUEEN_BLUE_TEXTURE = texture("candyboss3");
    private static final ResourceLocation QUEEN_BROWN_TEXTURE = texture("candyboss2");
    private static final float PEZ_ROLL_VISUAL_END = 0.5F;
    private static final float PEZ_ATTACH_VISUAL_END = 0.71875F;
    private static final float PEZ_ATTACK_VISUAL_END = 0.8125F;

    public BasicCandySlimeRenderer(Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(Slime entity) {
        if (entity.getType() == CCEntityTypes.RED_JELLY.get()) {
            return RED_JELLY_TEXTURE;
        } else if (entity.getType() == CCEntityTypes.TORNADO_JELLY.get()) {
            return TORNADO_JELLY_TEXTURE;
        } else if (entity instanceof BasicCandySlimeEntity candy) {
            return getCandySlimeTexture(candy);
        }
        return DEFAULT_TEXTURE;
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(
                Confect.MODID, "textures/entity/" + name + ".png");
    }

    @Override
    protected void setupRotations(
            Slime entity,
            PoseStack poseStack,
            float ageInTicks,
            float rotationYaw,
            float partialTicks) {
        super.setupRotations(entity, poseStack, ageInTicks, rotationYaw, partialTicks);
        if (entity.getType() == CCEntityTypes.TORNADO_JELLY.get() && !entity.onGround()) {
            float flip = ((float) entity.tickCount + partialTicks) * 28.0F;
            poseStack.mulPose(Axis.XP.rotationDegrees(flip));
            poseStack.mulPose(
                    Axis.ZP.rotationDegrees(
                            (float)
                                            Math.sin(
                                                    (double)
                                                            (((float) entity.tickCount
                                                                            + partialTicks)
                                                                    * 0.35F))
                                    * 14.0F));
        }

        if (entity instanceof PezJellyEntity pez && pez.getPezRollTicks() > 0) {
            applyPezRollPose(pez, poseStack, rotationYaw, partialTicks);
            return;
        }

        if (entity instanceof BasicCandySlimeEntity candy
                && (candy.isPezJelly() || candy.isKingSlime() || candy.isJellyQueen())) {
            applyJellyBreathing(candy, poseStack, ageInTicks, partialTicks);
            if (candy.getKingDashTicks() > 0) {
                applyDashPose(candy, poseStack, ageInTicks, partialTicks);
            } else if (candy.getKingExpandTicks() > 0) {
                applyExpandPose(candy, poseStack, ageInTicks, partialTicks);
            } else if (candy.getBossBounceTicks() > 0) {
                applyBossBouncePose(candy, poseStack, partialTicks);
            } else if (candy.isBossResting()) {
                applyBossRestPose(candy, poseStack, partialTicks);
            } else if (candy.getBossSlamTicks() > 0) {
                applyBossSlamPose(candy, poseStack, partialTicks);
            }
            applyJellyHurtWobble(candy, poseStack, partialTicks);
        }
    }

    @Override
    protected void scale(Slime entity, PoseStack poseStack, float partialTick) {
        if (entity instanceof PezJellyEntity pez && pez.getPezRollTicks() > 0) {
            // The roll pose already controls squash and stretch. Slime's
            // landing squash would otherwise also fire when it meets a wall.
            float size = 0.999F * pez.getSize();
            float time = pez.getPezRollElapsed(partialTick) * 320.0F;
            float fit = smootherStep(time / 6.0F) * smootherStep((320.0F - time) / 12.0F);
            // The shell spans 8 of the model's 16 units per block.
            float cubeSize = 2.0F * Math.min(pez.getBbWidth(), pez.getBbHeight());
            size = Mth.lerp(fit, size, cubeSize);
            poseStack.translate(0.0F, 0.001F, 0.0F);
            poseStack.scale(size, size, size);
        } else {
            super.scale(entity, poseStack, partialTick);
        }
    }

    private static ResourceLocation getJellyQueenTexture(BasicCandySlimeEntity queen) {
        if (!queen.isBossAwake()) {
            return SLEEPING_BOSS_TEXTURE;
        } else {
            return switch (queen.getJellyQueenMode()) {
                case 2 -> QUEEN_BLUE_TEXTURE;
                case 3 -> QUEEN_BROWN_TEXTURE;
                default -> QUEEN_PINK_TEXTURE;
            };
        }
    }

    private static ResourceLocation getCandySlimeTexture(BasicCandySlimeEntity candy) {
        if (candy.isPezJelly()) {
            return candy.isBossAwake() ? PEZ_TEXTURE : SLEEPING_BOSS_TEXTURE;
        } else if (candy.isKingSlime()) {
            return candy.isBossAwake() ? KING_TEXTURE : SLEEPING_BOSS_TEXTURE;
        } else {
            return candy.isJellyQueen() ? getJellyQueenTexture(candy) : DEFAULT_TEXTURE;
        }
    }

    private static void applyJellyBreathing(
            BasicCandySlimeEntity boss, PoseStack pose, float time, float partialTick) {
        float awake = smootherStep(boss.getBossAwakeProgress(partialTick));
        float wave = Mth.sin(time * (boss.isJellyQueen() ? 0.22F : 0.14F) + boss.getId());
        float stretch = wave * Mth.lerp(awake, 0.025F, 0.013F) + (awake - 1.0F) * 0.09F;
        float rise = (float) Math.sin(awake * Math.PI);
        deform(
                pose,
                1.0F - stretch * 0.52F,
                1.0F + stretch + 0.045F * rise,
                1.0F - stretch * 0.52F,
                0.0F,
                rise * 1.8F);
    }

    private static void applyBossSlamPose(
            BasicCandySlimeEntity boss, PoseStack pose, float partialTick) {
        float ticks = boss.getBossSlamTicks() - partialTick;
        float weight = boss.isKingSlime() ? 1.22F : boss.isJellyQueen() ? 0.92F : 1.0F;
        if (boss.hasBossSlamLanded()) {
            float elapsed = BOSS_SLAM_LANDING_TICKS - ticks;
            float impact = spring(elapsed, BOSS_SLAM_LANDING_TICKS, 0.17F, 0.86F) * weight;
            deform(
                    pose,
                    1.0F + 0.32F * impact,
                    1.0F - 0.40F * impact,
                    1.0F + 0.32F * impact,
                    4.0F * impact,
                    Mth.sin(elapsed * 1.2F) * impact * 3.0F);
        } else {
            float elapsed = BOSS_SLAM_POSE_TICKS - ticks;
            float launch =
                    smootherStep(elapsed / 5.0F) * (1.0F - smootherStep((elapsed - 5.0F) / 11.0F));
            float downwardSpeed =
                    (float) Math.max(boss.yo - boss.getY(), -boss.getDeltaMovement().y);
            float fall = smootherStep(downwardSpeed / 0.72F) * smootherStep(ticks / 9.0F);
            float stretch =
                    (0.20F * launch + 0.36F * fall + 0.04F * Mth.sin(elapsed * 0.68F) * launch)
                            * weight;
            deform(
                    pose,
                    1.0F - 0.34F * stretch,
                    1.0F + stretch,
                    1.0F - 0.34F * stretch,
                    -5.0F * launch + 11.0F * fall,
                    2.2F * launch * Mth.sin(elapsed * 0.63F));
        }
    }

    private static void applyDashPose(
            BasicCandySlimeEntity boss, PoseStack pose, float time, float partialTick) {
        float elapsed = KING_DASH_POSE_TICKS - boss.getKingDashTicks() + partialTick;
        float travel = (elapsed - KING_DASH_CHARGE_TICKS) / KING_DASH_TRAVEL_TICKS;
        float charge = smootherStep(elapsed / KING_DASH_CHARGE_TICKS);
        float extend = smootherStep(travel * 4.0F);
        float settle = smootherStep((travel - 0.53F) / 1.85F);
        float weight = boss.isKingSlime() ? 1.0F : 0.82F;
        float tremor = Mth.sin(time * 1.64F) * charge * (1.0F - extend) * 0.04F;
        float impact =
                boss.getDashImpactTicks() > 0
                        ? spring(9.0F - boss.getDashImpactTicks() + partialTick, 9.0F, 0.26F, 1.35F)
                        : 0.0F;
        float load = charge * (1.0F - extend);
        float run = extend * (1.0F - settle);
        deform(
                pose,
                1.0F + (0.14F * load - 0.10F * run + 0.16F * impact) * weight,
                1.0F + (-0.32F * load - 0.28F * run + 0.17F * impact + tremor) * weight,
                1.0F + (-0.23F * load + 0.62F * run - 0.28F * impact - tremor) * weight,
                (-10.0F * load + 13.0F * run - 8.0F * impact) * weight,
                2.6F * tremor / 0.04F);
    }

    private static void applyExpandPose(
            BasicCandySlimeEntity boss, PoseStack pose, float time, float partialTick) {
        float elapsed = KING_EXPAND_POSE_TICKS - boss.getKingExpandTicks() + partialTick;
        float impactTime =
                boss.isKingSlime() ? KING_EXPAND_POSE_TICKS - KING_EXPAND_IMPACT_TICKS : 27.0F;
        float shrink = smootherStep(elapsed / (impactTime - 4.0F));
        float snap = smootherStep((elapsed - impactTime + 4.0F) / 4.0F);
        float load = shrink * (1.0F - snap);
        float burst =
                elapsed >= impactTime
                        ? spring(
                                elapsed - impactTime,
                                KING_EXPAND_POSE_TICKS - impactTime,
                                0.26F,
                                1.12F)
                        : snap;
        float tremor = Mth.sin(time * (0.70F + 0.74F * shrink)) * load * 0.043F;
        float strength = boss.isKingSlime() ? 1.0F : 0.76F;
        deform(
                pose,
                1.0F + strength * (-0.47F * load + 0.77F * burst + tremor),
                1.0F + strength * (-0.57F * load + 0.34F * burst - tremor * 0.55F),
                1.0F + strength * (-0.47F * load + 0.77F * burst - tremor),
                tremor * 52.0F,
                tremor * 74.0F);
    }

    private static void applyBossBouncePose(
            BasicCandySlimeEntity boss, PoseStack pose, float partialTick) {
        float elapsed = 64.0F - boss.getBossBounceTicks() + partialTick;
        float charge = smootherStep(elapsed / 37.0F);
        float snap = smootherStep((elapsed - 37.0F) / 4.0F);
        float load = charge * (1.0F - snap);
        float wave = elapsed >= 41.0F ? spring(elapsed - 41.0F, 23.0F, 0.19F, 0.79F) : snap;
        float amount = boss.isJellyQueen() ? 0.72F : 1.0F;
        deform(
                pose,
                1.0F + amount * (-0.22F * load + 0.36F * wave),
                1.0F + amount * (0.33F * load - 0.32F * wave),
                1.0F + amount * (-0.22F * load + 0.36F * wave),
                Mth.sin(elapsed * 0.66F) * load * 3.0F,
                wave * 3.3F);
    }

    private static void deform(
            PoseStack pose, float width, float height, float depth, float pitch, float roll) {
        pose.mulPose(Axis.XP.rotationDegrees(pitch));
        pose.mulPose(Axis.ZP.rotationDegrees(roll));
        pose.scale(width, height, depth);
    }

    private static float spring(float ticks, float duration, float damping, float frequency) {
        return (float) Math.exp(-ticks * damping)
                * Mth.cos(ticks * frequency)
                * (1.0F - smootherStep(ticks / duration));
    }

    private static void applyPezRollPose(
            PezJellyEntity pez, PoseStack poseStack, float bodyYaw, float partialTick) {
        if (pez.getPezRollTicks() <= 0) {
            return;
        }

        float elapsed = pez.getPezRollElapsed(partialTick);
        float time = pez.tickCount + partialTick;
        Quaternionf yaw = Axis.YP.rotationDegrees(180.0F - bodyYaw);
        Quaternionf orientation;
        Vector3f offset = new Vector3f();
        float rebound = 0.0F;
        float pitch = 0.0F;
        float width = 1.0F;
        float height = 1.0F;
        if (elapsed < PEZ_ROLL_VISUAL_END) {
            orientation = pez.getRollOrientation(partialTick);
            float easeIn = smootherStep(elapsed * 320.0F / 6.0F);
            orientation = new Quaternionf(yaw).slerp(orientation, easeIn);
            offset = pez.getRollOffset(partialTick).mul(easeIn);
            float ticks = pez.ticksSinceTumbleStarted(partialTick);
            rebound = 0.063F * easeIn * (float) Math.exp(-ticks * 0.52F) * Mth.cos(ticks * 2.15F);
        } else if (elapsed < PEZ_ATTACH_VISUAL_END) {
            float settled = smootherStep((elapsed - PEZ_ROLL_VISUAL_END) * 320.0F / 9.0F);
            orientation =
                    pez.getRollOrientation(partialTick)
                            .slerp(pezSurfacePose(pez, partialTick), settled);
            offset = pez.getRollOffset(partialTick).mul(1.0F - settled);
            float charge =
                    smootherStep(
                            (elapsed - PEZ_ROLL_VISUAL_END)
                                    / (PEZ_ATTACH_VISUAL_END - PEZ_ROLL_VISUAL_END));
            float pulse =
                    Mth.sin(time * (0.64F + charge * 0.55F))
                            * (0.025F + 0.039F * charge)
                            * (1.0F - charge);
            width += settled * (0.08F + 0.14F * charge + pulse);
            height -= settled * (0.16F + 0.18F * charge + pulse * 0.35F);
        } else if (elapsed < PEZ_ATTACK_VISUAL_END) {
            float attack =
                    smootherStep(
                            (elapsed - PEZ_ATTACH_VISUAL_END)
                                    / (PEZ_ATTACK_VISUAL_END - PEZ_ATTACH_VISUAL_END));
            float release = smootherStep((elapsed - PEZ_ATTACH_VISUAL_END) * 320.0F / 8.0F);
            orientation = pezSurfacePose(pez, partialTick).slerp(yaw, release);
            float stretch = Mth.sin(attack * Mth.PI);
            width = Mth.lerp(attack, 1.22F, 1.12F) - stretch * 0.35F;
            height = Mth.lerp(attack, 0.66F, 0.78F) + stretch * 0.64F;
            pitch = -24.0F * stretch;
        } else {
            orientation = yaw;
            float rest =
                    smootherStep(
                            (elapsed - PEZ_ATTACK_VISUAL_END) / (1.0F - PEZ_ATTACK_VISUAL_END));
            float drip = Mth.sin(time * 0.48F) * rest * (1.0F - rest) * 0.12F;
            width = Mth.lerp(rest, 1.12F, 1.0F) + drip;
            height = Mth.lerp(rest, 0.78F, 1.0F);
        }

        // LivingEntityRenderer already applied body yaw. Convert the world
        // orientation back into that frame and rotate about the hitbox centre.
        float centerY = pez.getBbHeight() * 0.5F;
        Quaternionf inverseYaw = new Quaternionf(yaw).invert();
        Direction face = pez.getPezAttachFace();
        if (elapsed >= PEZ_ROLL_VISUAL_END && elapsed < PEZ_ATTACH_VISUAL_END) {
            float radius = Math.min(pez.getBbWidth(), pez.getBbHeight()) * 0.5F;
            float change = radius * (height - 1.0F);
            offset.add(
                    change * face.getStepX(), change * face.getStepY(), change * face.getStepZ());
        }
        if (rebound != 0.0F) {
            float radius = Math.min(pez.getBbWidth(), pez.getBbHeight()) * 0.5F;
            float depth =
                    radius
                            + offset.x * face.getStepX()
                            + offset.y * face.getStepY()
                            + offset.z * face.getStepZ();
            offset.add(
                    -rebound * depth * face.getStepX(),
                    -rebound * depth * face.getStepY(),
                    -rebound * depth * face.getStepZ());
        }
        inverseYaw.transform(offset);
        poseStack.translate(offset.x, centerY + offset.y, offset.z);
        if (rebound != 0.0F) {
            // Compress toward the support plane so the edge remains planted.
            Quaternionf surfaceFrame = new Quaternionf(inverseYaw).mul(fromUp(face));
            poseStack.mulPose(surfaceFrame);
            poseStack.scale(1.0F + rebound * 0.47F, 1.0F - rebound, 1.0F + rebound * 0.47F);
            poseStack.mulPose(surfaceFrame.invert());
        }
        poseStack.mulPose(inverseYaw.mul(orientation));
        poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
        poseStack.scale(width, height, width);
        poseStack.translate(0.0F, -centerY, 0.0F);
    }

    private static Quaternionf pezSurfacePose(PezJellyEntity pez, float partialTick) {
        float progress = smootherStep(pez.getPezAttachTransitionProgress(partialTick));
        return fromUp(pez.getPezPreviousAttachFace())
                .slerp(fromUp(pez.getPezAttachFace()), progress);
    }

    private static Quaternionf fromUp(Direction face) {
        if (face == Direction.DOWN) {
            return Axis.XP.rotationDegrees(180.0F);
        }
        return new Quaternionf()
                .rotationTo(0.0F, 1.0F, 0.0F, face.getStepX(), face.getStepY(), face.getStepZ());
    }

    private static void applyBossRestPose(
            BasicCandySlimeEntity boss, PoseStack pose, float partialTick) {
        float elapsed = 40.0F - boss.getBossRestingTicks() + partialTick;
        float settle = smootherStep(elapsed / 5.0F) * (1.0F - smootherStep(elapsed / 40.0F));
        float wave = Mth.sin(elapsed * 0.56F) * settle;
        deform(
                pose,
                1.0F + 0.13F * settle + 0.03F * wave,
                1.0F - 0.18F * settle - 0.03F * wave,
                1.0F + 0.13F * settle - 0.02F * wave,
                wave * 2.1F,
                wave * 1.2F);
    }

    private static void applyJellyHurtWobble(
            BasicCandySlimeEntity boss, PoseStack pose, float partialTick) {
        if (boss.hurtTime > 0) {
            float ticks = 10.0F - boss.hurtTime + partialTick;
            float wave = spring(ticks, 10.0F, 0.24F, 1.37F);
            deform(
                    pose,
                    1.0F + wave * 0.06F,
                    1.0F - wave * 0.075F,
                    1.0F + wave * 0.035F,
                    wave * -2.2F,
                    wave * 3.7F);
        }
    }

    private static float smootherStep(float value) {
        float clamped = Math.max(0.0F, Math.min(1.0F, value));
        return clamped * clamped * clamped * (clamped * (clamped * 6.0F - 15.0F) + 10.0F);
    }
}
