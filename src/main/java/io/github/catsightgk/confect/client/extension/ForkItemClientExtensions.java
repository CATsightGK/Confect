package io.github.catsightgk.confect.client.extension;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.catsightgk.confect.client.animation.ForkClientAnimations;
import io.github.catsightgk.confect.client.renderer.item.ForkItemRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public final class ForkItemClientExtensions implements IClientItemExtensions {

    private BlockEntityWithoutLevelRenderer renderer;

    @Override
    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        if (this.renderer == null) {
            this.renderer =
                    new ForkItemRenderer(Minecraft.getInstance().getBlockEntityRenderDispatcher());
        }

        return this.renderer;
    }

    @Override
    public ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
        return ForkClientAnimations.getArmPose(stack);
    }

    @Override
    public boolean applyForgeHandTransform(
            PoseStack poseStack,
            LocalPlayer player,
            HumanoidArm arm,
            ItemStack stack,
            float partialTick,
            float equipProcess,
            float swingProcess) {
        return ForkClientAnimations.applyFirstPersonTransform(poseStack, arm, stack, partialTick);
    }
}
