package io.github.catsightgk.confect.entity.monster.jelly;

import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public final class YellowJellyEntity extends BasicCandySlimeEntity {
    public YellowJellyEntity(EntityType<BasicCandySlimeEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected int legacySpawnSize() {
        return 1;
    }

    @Override
    protected Item jellyLandingParticleItem() {
        return CCItems.LEMON_JELLY_BALL.get();
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        this.spawnAtLocation(this.jellyLandingParticleItem());
    }

    @Override
    protected int getJumpDelay() {
        return 4;
    }

    @Override
    protected void attackTouchingPlayer(Player player) {
        this.specialAttackCooldown = 10;
        if (!this.level().isClientSide) {
            player.hurt(this.damageSources().mobAttack(this), 6.0F);
            this.playSound(SoundEvents.SLIME_ATTACK, 1.0F, 1.0F);
        }
    }

    @Override
    protected boolean attackTarget(Entity target) {
        this.specialAttackCooldown = 10;
        return this.hurtCandyTarget(target, 6.0F);
    }
}
