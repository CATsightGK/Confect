package io.github.catsightgk.confect.client.animation;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationChannel.Interpolations;
import net.minecraft.client.animation.AnimationChannel.Targets;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.AnimationDefinition.Builder;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class LicoriceBeetleBossAnimations {
    public static final AnimationDefinition DORMANT =
            Builder.withLength(5.0F)
                    .looping()
                    .addAnimation(
                            "belly",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.25F,
                                            KeyframeAnimations.posVec(0.0F, 0.035F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.5F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.75F,
                                            KeyframeAnimations.posVec(0.0F, -0.035F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            5.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "belly",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            5.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "body",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.25F,
                                            KeyframeAnimations.posVec(0.0F, 0.035F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.5F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.75F,
                                            KeyframeAnimations.posVec(0.0F, -0.035F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            5.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "body",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            5.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "head",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.25F,
                                            KeyframeAnimations.posVec(0.0F, 0.012F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.5F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.75F,
                                            KeyframeAnimations.posVec(0.0F, -0.012F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            5.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "rim",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.25F,
                                            KeyframeAnimations.posVec(0.0F, 0.035F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.5F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.75F,
                                            KeyframeAnimations.posVec(0.0F, -0.035F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            5.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "rim",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            5.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "shell",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.25F,
                                            KeyframeAnimations.posVec(0.0F, 0.035F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.5F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.75F,
                                            KeyframeAnimations.posVec(0.0F, -0.035F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            5.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "shell",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            5.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .build();
    public static final AnimationDefinition IDLE =
            Builder.withLength(3.0F)
                    .looping()
                    .addAnimation(
                            "leg1",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg2",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg3",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg4",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg5",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg6",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "belly",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.posVec(0.0F, 0.1F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.5F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.25F,
                                            KeyframeAnimations.posVec(0.0F, -0.1F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "belly",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.35F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -0.35F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "body",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.posVec(0.0F, 0.1F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.5F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.25F,
                                            KeyframeAnimations.posVec(0.0F, -0.1F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "body",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.35F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -0.35F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "head",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.posVec(0.0F, 0.045F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.5F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.25F,
                                            KeyframeAnimations.posVec(0.0F, -0.045F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "head",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(1.6F, 0.0F, 0.45F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.25F,
                                            KeyframeAnimations.degreeVec(-1.6F, 0.0F, -0.45F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "rim",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.posVec(0.0F, 0.1F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.5F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.25F,
                                            KeyframeAnimations.posVec(0.0F, -0.1F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "rim",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.35F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -0.35F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "shell",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.posVec(0.0F, 0.1F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.5F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.25F,
                                            KeyframeAnimations.posVec(0.0F, -0.1F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "shell",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.35F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            2.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -0.35F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            3.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .build();
    public static final AnimationDefinition WALK =
            Builder.withLength(1.0F)
                    .looping()
                    .addAnimation(
                            "leg1",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg2",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg3",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg4",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg5",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg6",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "belly",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.25F,
                                            KeyframeAnimations.posVec(0.0F, 0.065F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.posVec(0.0F, 0.065F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "belly",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.8F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -0.8F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "body",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.25F,
                                            KeyframeAnimations.posVec(0.0F, 0.065F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.posVec(0.0F, 0.065F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "body",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.8F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -0.8F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "head",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.25F,
                                            KeyframeAnimations.posVec(0.0F, 0.025F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.posVec(0.0F, 0.025F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "head",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.25F,
                                            KeyframeAnimations.degreeVec(0.8F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(-0.8F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "rim",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.25F,
                                            KeyframeAnimations.posVec(0.0F, 0.065F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.posVec(0.0F, 0.065F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "rim",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.8F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -0.8F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "shell",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.25F,
                                            KeyframeAnimations.posVec(0.0F, 0.065F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.posVec(0.0F, 0.065F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "shell",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.8F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.75F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -0.8F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .build();
    public static final AnimationDefinition SINGLE_SHOT =
            Builder.withLength(0.6F)
                    .addAnimation(
                            "leg1",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg1",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.3F,
                                            KeyframeAnimations.degreeVec(37.5F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg5",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg5",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.3F,
                                            KeyframeAnimations.degreeVec(32.5F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "belly",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "belly",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "body",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.12F,
                                            KeyframeAnimations.posVec(0.0F, -0.056F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.24F,
                                            KeyframeAnimations.posVec(0.0F, -0.24F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.34F,
                                            KeyframeAnimations.posVec(0.0F, -0.1576F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.48F,
                                            KeyframeAnimations.posVec(0.0F, -0.0384F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "body",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.12F,
                                            KeyframeAnimations.degreeVec(0.63F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.24F,
                                            KeyframeAnimations.degreeVec(2.6F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.34F,
                                            KeyframeAnimations.degreeVec(1.728F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.48F,
                                            KeyframeAnimations.degreeVec(0.432F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "head",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.12F,
                                            KeyframeAnimations.posVec(-0.042F, -0.063F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.24F,
                                            KeyframeAnimations.posVec(-0.12F, -0.23F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.34F,
                                            KeyframeAnimations.posVec(-0.0912F, -0.1593F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.48F,
                                            KeyframeAnimations.posVec(-0.0288F, -0.0432F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "head",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.3F,
                                            KeyframeAnimations.degreeVec(
                                                    0.4443F, 0.1191F, -14.9994F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "rim",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.12F,
                                            KeyframeAnimations.posVec(0.0F, -0.056F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.24F,
                                            KeyframeAnimations.posVec(0.0F, -0.24F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.34F,
                                            KeyframeAnimations.posVec(0.0F, -0.1576F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.48F,
                                            KeyframeAnimations.posVec(0.0F, -0.0384F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "rim",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.12F,
                                            KeyframeAnimations.degreeVec(0.63F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.24F,
                                            KeyframeAnimations.degreeVec(2.6F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.34F,
                                            KeyframeAnimations.degreeVec(1.728F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.48F,
                                            KeyframeAnimations.degreeVec(0.432F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "shell",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.12F,
                                            KeyframeAnimations.posVec(0.0F, -0.056F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.24F,
                                            KeyframeAnimations.posVec(0.0F, -0.24F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.34F,
                                            KeyframeAnimations.posVec(0.0F, -0.1576F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.48F,
                                            KeyframeAnimations.posVec(0.0F, -0.0384F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "shell",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.12F,
                                            KeyframeAnimations.degreeVec(0.63F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.24F,
                                            KeyframeAnimations.degreeVec(2.6F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.34F,
                                            KeyframeAnimations.degreeVec(1.728F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.48F,
                                            KeyframeAnimations.degreeVec(0.432F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .build();
    public static final AnimationDefinition VOLLEY_CHARGE =
            Builder.withLength(1.25F)
                    .looping()
                    .addAnimation(
                            "leg1",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg1",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg2",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.9F,
                                            KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.05F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg3",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.15F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg4",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.9F,
                                            KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg5",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.1F,
                                            KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg6",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.7F,
                                            KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "belly",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "belly",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "body",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.posVec(0.0F, -0.066F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.45F,
                                            KeyframeAnimations.posVec(0.0F, -0.135F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.7F,
                                            KeyframeAnimations.posVec(0.0F, -0.204F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.9F,
                                            KeyframeAnimations.posVec(0.0F, -0.264F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.1F,
                                            KeyframeAnimations.posVec(0.0F, -0.3F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.25F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "body",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.degreeVec(0.484F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.45F,
                                            KeyframeAnimations.degreeVec(0.99F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.7F,
                                            KeyframeAnimations.degreeVec(1.496F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.9F,
                                            KeyframeAnimations.degreeVec(1.936F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.1F,
                                            KeyframeAnimations.degreeVec(2.2F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "head",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "head",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -15.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "rim",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.posVec(0.0F, -0.066F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.45F,
                                            KeyframeAnimations.posVec(0.0F, -0.135F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.7F,
                                            KeyframeAnimations.posVec(0.0F, -0.204F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.9F,
                                            KeyframeAnimations.posVec(0.0F, -0.264F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.1F,
                                            KeyframeAnimations.posVec(0.0F, -0.3F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.25F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "rim",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.degreeVec(0.484F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.45F,
                                            KeyframeAnimations.degreeVec(0.99F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.7F,
                                            KeyframeAnimations.degreeVec(1.496F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.9F,
                                            KeyframeAnimations.degreeVec(1.936F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.1F,
                                            KeyframeAnimations.degreeVec(2.2F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "shell",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.posVec(0.0F, -0.066F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.45F,
                                            KeyframeAnimations.posVec(0.0F, -0.135F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.7F,
                                            KeyframeAnimations.posVec(0.0F, -0.204F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.9F,
                                            KeyframeAnimations.posVec(0.0F, -0.264F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.1F,
                                            KeyframeAnimations.posVec(0.0F, -0.3F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.25F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "shell",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.degreeVec(0.484F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.45F,
                                            KeyframeAnimations.degreeVec(0.99F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.7F,
                                            KeyframeAnimations.degreeVec(1.496F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.9F,
                                            KeyframeAnimations.degreeVec(1.936F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.1F,
                                            KeyframeAnimations.degreeVec(2.2F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.25F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .build();
    public static final AnimationDefinition VOLLEY_FIRE =
            Builder.withLength(1.0F)
                    .looping()
                    .addAnimation(
                            "leg1",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.posVec(0.0F, 2.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg1",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(-2.5F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg1",
                            new AnimationChannel(
                                    Targets.SCALE,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.scaleVec(1.0, 1.5, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg2",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.posVec(0.0F, 2.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg2",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(-2.5F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg2",
                            new AnimationChannel(
                                    Targets.SCALE,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.scaleVec(1.0, 1.5, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg3",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.posVec(0.0F, 3.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg3",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(-2.5F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg3",
                            new AnimationChannel(
                                    Targets.SCALE,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.scaleVec(1.0, 1.6F, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg4",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.posVec(0.0F, 2.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg4",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(-2.5F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg4",
                            new AnimationChannel(
                                    Targets.SCALE,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.scaleVec(1.0, 1.5, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg5",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.posVec(0.0F, 2.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg5",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(-2.5F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg5",
                            new AnimationChannel(
                                    Targets.SCALE,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.scaleVec(1.0, 1.5, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg6",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.posVec(0.0F, 3.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg6",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(-2.5F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg6",
                            new AnimationChannel(
                                    Targets.SCALE,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.scaleVec(1.0, 1.6F, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.1F, 1.0),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "belly",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "body",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "body",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "head",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -12.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "rim",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.posVec(0.0F, 1.0F, -0.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "rim",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "rim",
                            new AnimationChannel(
                                    Targets.SCALE,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.1F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "shell",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "shell",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .build();
    public static final AnimationDefinition SPIN_FIRE =
            Builder.withLength(1.6F)
                    .looping()
                    .addAnimation(
                            "leg1",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg1",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.3F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg1",
                            new AnimationChannel(
                                    Targets.SCALE,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg2",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg2",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.35F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg2",
                            new AnimationChannel(
                                    Targets.SCALE,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg3",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg3",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.3F,
                                            KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.45F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg3",
                            new AnimationChannel(
                                    Targets.SCALE,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg4",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg4",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.55F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg4",
                            new AnimationChannel(
                                    Targets.SCALE,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg5",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg5",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.4F,
                                            KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.55F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg5",
                            new AnimationChannel(
                                    Targets.SCALE,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg6",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "leg6",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.5F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.55F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg6",
                            new AnimationChannel(
                                    Targets.SCALE,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "belly",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.posVec(0.0F, -0.25F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.posVec(0.0F, -0.216F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.posVec(0.0F, -0.25F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.posVec(0.0F, -0.216F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "belly",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.degreeVec(1.6F, 0.0F, 4.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.degreeVec(1.6F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.degreeVec(1.6F, 0.0F, -4.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "body",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.posVec(0.0F, -0.25F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.posVec(0.0F, -0.216F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.posVec(0.0F, -0.25F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "body",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.degreeVec(1.6F, 0.0F, 4.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.degreeVec(1.6F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.degreeVec(1.6F, 0.0F, -4.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "head",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.posVec(-0.13F, -0.35F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.posVec(-0.13F, -0.32F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.posVec(-0.13F, -0.35F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.posVec(-0.13F, -0.32F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "head",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.degreeVec(5.8F, 8.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.degreeVec(5.8F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.degreeVec(5.8F, -8.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "rim",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.posVec(0.0F, -0.25F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.posVec(0.0F, -0.216F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.posVec(0.0F, -0.25F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "rim",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.degreeVec(1.6F, 0.0F, 4.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.degreeVec(1.6F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.degreeVec(1.6F, 0.0F, -4.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "rim",
                            new AnimationChannel(
                                    Targets.SCALE,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.scaleVec(1.0, 1.0, 1.0),
                                            Interpolations.LINEAR)))
                    .addAnimation(
                            "shell",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.posVec(0.0F, -0.25F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.posVec(0.0F, -0.216F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.posVec(0.0F, -0.25F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "shell",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.degreeVec(1.6F, 0.0F, 4.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.degreeVec(1.6F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.degreeVec(1.6F, 0.0F, -4.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .build();
    public static final AnimationDefinition MELEE =
            Builder.withLength(1.2F)
                    .looping()
                    .addAnimation(
                            "leg1",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg2",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.80219F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg3",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.80219F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg4",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg5",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.80219F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "leg6",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.80219F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.80219F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "belly",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.posVec(0.0F, 0.08F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.posVec(0.0F, -0.08F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.08F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "belly",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "body",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.posVec(0.0F, 0.08F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.posVec(0.0F, -0.08F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.08F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "body",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "head",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.posVec(0.08F, -0.02F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.posVec(0.18F, -0.055F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.posVec(0.08F, -0.02F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.posVec(0.04F, -0.01F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "head",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -9.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.degreeVec(2.0F, 0.0F, -12.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.degreeVec(4.5F, 0.0F, -16.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.degreeVec(2.0F, 0.0F, -12.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -9.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(1.0F, 0.0F, -10.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -9.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "rim",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.posVec(0.0F, 0.08F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.posVec(0.0F, -0.08F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.08F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "rim",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "shell",
                            new AnimationChannel(
                                    Targets.POSITION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.posVec(0.0F, 0.08F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.posVec(0.0F, -0.08F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.posVec(0.0F, 0.08F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .addAnimation(
                            "shell",
                            new AnimationChannel(
                                    Targets.ROTATION,
                                    new Keyframe(
                                            0.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.4F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.6F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            0.8F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.0F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.5F),
                                            Interpolations.CATMULLROM),
                                    new Keyframe(
                                            1.2F,
                                            KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                            Interpolations.CATMULLROM)))
                    .build();

    private LicoriceBeetleBossAnimations() {}
}
