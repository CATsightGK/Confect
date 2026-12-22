package io.github.catsightgk.confect.mixin;

import io.github.catsightgk.confect.registry.CCEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PressurePlateBlock.class)
public abstract class PressurePlateBlockMixin {
    private static final AABB PRESSURE_PLATE_TOUCH_AREA =
            new AABB(0.0625, 0.0, 0.0625, 0.9375, 0.25, 0.9375);

    @Inject(method = "getSignalStrength", at = @At("HEAD"), cancellable = true)
    private void confect$excludeMintJelly(
            Level level, BlockPos pos, CallbackInfoReturnable<Integer> callback) {
        if ((Object) this == Blocks.STONE_PRESSURE_PLATE) {
            boolean hasTriggeringEntity = false;

            for (LivingEntity entity :
                    level.getEntitiesOfClass(
                            LivingEntity.class, PRESSURE_PLATE_TOUCH_AREA.move(pos))) {
                if (!entity.isIgnoringBlockTriggers()
                        && entity.getType() != CCEntityTypes.TORNADO_JELLY.get()) {
                    hasTriggeringEntity = true;
                    break;
                }
            }

            callback.setReturnValue(hasTriggeringEntity ? 15 : 0);
        }
    }
}
