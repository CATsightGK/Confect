package io.github.catsightgk.confect.entity.monster.jelly;

import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public final class RedJellyEntity extends BasicCandySlimeEntity {
    public RedJellyEntity(EntityType<BasicCandySlimeEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected int legacySpawnSize() {
        return 2;
    }

    @Override
    protected Item jellyLandingParticleItem() {
        return CCItems.RASPBERRY_JELLY_BALL.get();
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        this.spawnAtLocation(this.jellyLandingParticleItem());
    }

    @Override
    protected void attackTouchingPlayer(Player player) {
        this.explodeOnContact(player, 3.0F);
    }

    @Override
    protected boolean attackTarget(Entity target) {
        return this.explodeOnAttack(target, 3.0F);
    }
}
