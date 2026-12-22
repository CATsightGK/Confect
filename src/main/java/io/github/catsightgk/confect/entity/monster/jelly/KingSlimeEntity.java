package io.github.catsightgk.confect.entity.monster.jelly;

import io.github.catsightgk.confect.entity.CandyTargeting;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;

public final class KingSlimeEntity extends BasicCandySlimeEntity {
    private static final int EXPAND_THREAT_RANGE = 15;
    private static final int EXPAND_THREAT_MEMORY_TICKS = 100;
    private final Map<UUID, Integer> recentAttackers = new HashMap<>();

    public KingSlimeEntity(EntityType<BasicCandySlimeEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected int legacySpawnSize() {
        return 13;
    }

    @Override
    protected Item jellyLandingParticleItem() {
        return CCItems.CARAMEL_KING_JELLY_BALL.get();
    }

    @Override
    public void setSize(int size, boolean resetHealth) {
        super.setSize(size, resetHealth);
        AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            this.xpReward = 800;
            setBaseValueIfChanged(maxHealth, 800.0);
            if (resetHealth) {
                this.setHealth(this.getMaxHealth());
            }
        }
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        if (this.getSize() <= 1) {
            this.spawnAtLocation(CCItems.JELLY_BOSS_KEY.get());
        }
        this.dropBossJellyBalls(this.jellyLandingParticleItem());
    }

    @Override
    protected BossBarColor getBossBarColor() {
        return BossBarColor.YELLOW;
    }

    @Override
    protected int bossJellyBallVisual() {
        return 105;
    }

    @Override
    protected int nextBossRangedCooldown() {
        return 64 + this.random.nextInt(36);
    }

    @Override
    protected int nextSlamCooldown() {
        return 18 + this.random.nextInt(28);
    }

    @Override
    protected double awakeMovementSpeed() {
        return 0.45;
    }

    @Override
    protected float bossSlamDamage() {
        return this.getSize() * 2.5F;
    }

    @Override
    protected double bossSlamHorizontalPower() {
        return 0.52;
    }

    @Override
    protected void triggerBossSlamLandingEffects() {
        if (this.level() instanceof ServerLevel serverLevel && this.random.nextInt(5) == 0) {
            serverLevel.explode(
                    this, this.getX(), this.getY(), this.getZ(), 3.0F, ExplosionInteraction.NONE);
        }
    }

    @Override
    protected void performBossSlamSpecials(LivingEntity target) {
        if (this.level() instanceof ServerLevel serverLevel) {
            if (this.random.nextInt(3) == 0) {
                this.summonJelly(serverLevel, CCEntityTypes.YELLOW_JELLY.get(), target);
            }
            if (target instanceof Player player && this.random.nextInt(10) == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2), this);
            }
        }
    }

    @Override
    protected boolean tryReplaceSlam(LivingEntity target) {
        if (this.kingExpandCooldown > 0
                || this.distanceToSqr(target) > EXPAND_THREAT_RANGE * EXPAND_THREAT_RANGE) {
            return false;
        }

        int chance = this.expandAttackDenominator();
        if (this.random.nextInt(chance) != 0) {
            return false;
        }
        this.startKingExpandAttack();
        return true;
    }

    @Override
    protected void activateBossFromDamage(LivingEntity attacker) {
        super.activateBossFromDamage(attacker);
        if (this.canBossWakeFrom(attacker) && CandyTargeting.canAttackEntity(attacker)) {
            this.recentAttackers.values().removeIf(until -> until <= this.tickCount);
            this.recentAttackers.put(
                    attacker.getUUID(), this.tickCount + EXPAND_THREAT_MEMORY_TICKS);
        }
    }

    private int expandAttackDenominator() {
        int nearbyThreats = 0;
        for (LivingEntity candidate :
                this.level()
                        .getEntitiesOfClass(
                                LivingEntity.class,
                                this.getBoundingBox().inflate(EXPAND_THREAT_RANGE),
                                candidate ->
                                        this.canBossWakeFrom(candidate)
                                                && CandyTargeting.canAttackEntity(candidate))) {
            boolean targetingKing = candidate instanceof Mob mob && mob.getTarget() == this;
            boolean recentlyHitKing =
                    this.recentAttackers.getOrDefault(candidate.getUUID(), 0) > this.tickCount;
            if (this.distanceToSqr(candidate) <= EXPAND_THREAT_RANGE * EXPAND_THREAT_RANGE
                    && (targetingKing || recentlyHitKing)
                    && ++nearbyThreats == 2) {
                return 6;
            }
        }
        return 7;
    }

    @Override
    protected void damageKingExpandTargets() {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        double radius = Mth.clamp(8.0 + this.getBbWidth() * 0.6, 8.0, 13.0);
        double height = Math.max(2.5, this.getBbHeight() * 0.85);
        for (LivingEntity target :
                level.getEntitiesOfClass(
                        LivingEntity.class,
                        this.getBoundingBox().inflate(radius, height, radius),
                        this::canBossTarget)) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            double d = Math.sqrt(dx * dx + dz * dz);
            if (target != this
                    && d <= radius
                    && Math.abs(target.getY() - this.getY()) <= height
                    && this.hasLineOfSight(target)
                    && target.hurt(
                            this.damageSources().mobAttack(this),
                            (float) Mth.lerp(d / radius, 20.0, 10.0))) {
                double push = Mth.lerp(d / radius, 2.3, 1.3) / Math.max(0.1, d);
                target.push(dx * push, 0.52, dz * push);
                target.hurtMarked = true;
            }
        }
        level.sendParticles(
                ParticleTypes.EXPLOSION,
                this.getX(),
                this.getY() + 0.25,
                this.getZ(),
                1,
                0,
                0,
                0,
                0);
        var particle = this.jellyLandingParticle();
        for (double ring : new double[] {radius * 0.52, radius}) {
            for (int step = 0; step < 24; step++) {
                double angle = step * (Math.PI * 2.0 / 24.0);
                level.sendParticles(
                        particle,
                        this.getX() + Math.cos(angle) * ring,
                        this.getY() + 0.22,
                        this.getZ() + Math.sin(angle) * ring,
                        2,
                        0.10,
                        0.13,
                        0.10,
                        0.07);
            }
        }
        this.playSound(SoundEvents.SLIME_ATTACK, 2.4F, 0.48F);
    }

    @Override
    protected void shrinkKingSlimeFromHealth() {
        double percent = (double) (this.getHealth() / this.getMaxHealth()) * 12.0;
        int targetSize = Math.max(1, (int) percent + 1);
        if (this.getSize() > targetSize) {
            this.setSize(targetSize, false);
        }
    }
}
