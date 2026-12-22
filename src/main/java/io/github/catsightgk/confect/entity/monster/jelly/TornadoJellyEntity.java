package io.github.catsightgk.confect.entity.monster.jelly;

import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public final class TornadoJellyEntity extends BasicCandySlimeEntity {
    public TornadoJellyEntity(EntityType<BasicCandySlimeEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected int legacySpawnSize() {
        return 1;
    }

    @Override
    protected Item jellyLandingParticleItem() {
        return CCItems.MINT_JELLY_BALL.get();
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        this.spawnAtLocation(this.jellyLandingParticleItem());
    }

    @Override
    protected void attackTouchingPlayer(Player player) {
        this.explodeOnContact(player, 1.0F);
    }

    @Override
    protected boolean attackTarget(Entity target) {
        return this.explodeOnAttack(target, 1.0F);
    }

    @Override
    protected void tickClientJellyEffects() {
        if (!this.onGround() && this.tickCount % 4 == 0) {
            this.level()
                    .addParticle(
                            ParticleTypes.CLOUD,
                            this.getRandomX(0.8),
                            this.getRandomY(),
                            this.getRandomZ(0.8),
                            0.0,
                            0.02,
                            0.0);
        }
    }
}
