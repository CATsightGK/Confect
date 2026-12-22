package io.github.catsightgk.confect.entity;

import javax.annotation.Nullable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

public final class CandyMobHelper {
    public static final int DORMANT_BOSS_HEAL_INTERVAL_TICKS = 20;
    public static final float DORMANT_BOSS_HEAL_AMOUNT = 5.0F;

    private CandyMobHelper() {}

    @Nullable
    public static LivingEntity getLivingAttacker(DamageSource source) {
        if (source.getEntity() instanceof LivingEntity attacker) {
            return attacker;
        } else {
            return source.getDirectEntity() instanceof LivingEntity attacker ? attacker : null;
        }
    }

    public static void stopHorizontalMovement(Entity entity, boolean clampUpwardMovement) {
        Vec3 movement = entity.getDeltaMovement();
        double verticalMovement = clampUpwardMovement ? Math.min(0.0, movement.y) : movement.y;
        if (movement.x != 0.0 || movement.z != 0.0 || movement.y != verticalMovement) {
            entity.setDeltaMovement(0.0, verticalMovement, 0.0);
        }
    }

    public static void setMovementSpeedBase(Mob mob, double value) {
        setBaseValueIfChanged(mob.getAttribute(Attributes.MOVEMENT_SPEED), value);
    }

    public static void setBaseValueIfChanged(@Nullable AttributeInstance attribute, double value) {
        if (attribute != null && attribute.getBaseValue() != value) {
            attribute.setBaseValue(value);
        }
    }

    public static boolean tickDormantBossRegeneration(LivingEntity boss) {
        if (boss.tickCount % 20 == 0) {
            boss.heal(5.0F);
            return true;
        } else {
            return false;
        }
    }
}
