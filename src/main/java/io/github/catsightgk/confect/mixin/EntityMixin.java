package io.github.catsightgk.confect.mixin;

import io.github.catsightgk.confect.entity.PurpleJellyStuckEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Entity.class)
public abstract class EntityMixin implements PurpleJellyStuckEntity {
    @Unique private boolean confect$purpleJellyStuck;

    @Override
    public void confect$setPurpleJellyStuck() {
        this.confect$purpleJellyStuck = true;
    }

    @ModifyVariable(
            method = "move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V",
            at = @At("HEAD"),
            argsOnly = true)
    private Vec3 confect$applyLegacyPurpleJellyStuckMovement(Vec3 movement) {
        if (!this.confect$purpleJellyStuck) {
            return movement;
        } else {
            this.confect$purpleJellyStuck = false;
            Entity entity = (Entity) (Object) this;
            entity.setDeltaMovement(Vec3.ZERO);
            return movement.multiply(0.25, 0.05, 0.25);
        }
    }
}
