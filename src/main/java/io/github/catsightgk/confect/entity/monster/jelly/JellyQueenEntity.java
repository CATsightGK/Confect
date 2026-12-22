package io.github.catsightgk.confect.entity.monster.jelly;

import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import org.jetbrains.annotations.Nullable;

public final class JellyQueenEntity extends BasicCandySlimeEntity {
    public JellyQueenEntity(EntityType<BasicCandySlimeEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected int legacySpawnSize() {
        return 6;
    }

    @Override
    protected Item jellyLandingParticleItem() {
        return CCItems.STRAWBERRY_QUEEN_JELLY_BALL.get();
    }

    @Override
    public void setSize(int size, boolean resetHealth) {
        super.setSize(size, resetHealth);
        AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            this.xpReward = 500;
            setBaseValueIfChanged(maxHealth, 300.0);
            if (resetHealth) {
                this.setHealth(this.getMaxHealth());
            }
        }
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        this.spawnAtLocation(CCItems.RECORD_1.get());
        this.spawnAtLocation(CCItems.JELLY_KEY.get());
        this.spawnAtLocation(CCItems.JELLY_EMBLEM.get());
        this.dropBossJellyBalls(this.jellyLandingParticleItem());
    }

    @Override
    protected int bossJellyBallVisual() {
        return 106;
    }

    @Override
    protected int nextBossRangedCooldown() {
        return 48 + this.random.nextInt(28);
    }

    @Override
    protected double awakeMovementSpeed() {
        return 0.7;
    }

    @Override
    protected float bossSlamDamage() {
        return this.getSize() * 2.0F;
    }

    @Override
    protected double bossSlamHorizontalPower() {
        return this.getJellyQueenMode() == 2 ? 0.82 : 0.58;
    }

    @Override
    protected void triggerBossSlamLandingEffects() {
        if (this.level() instanceof ServerLevel serverLevel && this.getJellyQueenMode() == 3) {
            serverLevel.explode(
                    this, this.getX(), this.getY(), this.getZ(), 3.0F, ExplosionInteraction.NONE);
            serverLevel.explode(
                    this,
                    this.getX(),
                    this.getY() + 2.0,
                    this.getZ(),
                    3.0F,
                    ExplosionInteraction.NONE);
        }
    }

    @Override
    protected BossBarColor getBossBarColor() {
        return switch (this.getJellyQueenMode()) {
            case 2 -> BossBarColor.BLUE;
            case 3 -> BossBarColor.YELLOW;
            default -> BossBarColor.PINK;
        };
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("JellyQueenMode", this.getJellyQueenMode());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setJellyQueenMode(
                tag.contains("JellyQueenMode")
                        ? tag.getInt("JellyQueenMode")
                        : (this.isBossAwake() ? 1 : 0));
    }

    @Override
    protected void tickJellyQueenBossBehavior() {
        LivingEntity target = this.findBossAttackTarget();
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (target == null) {
            this.tickBossLostTarget(speed);
        } else {
            this.bossLostTargetTicks = 200;
            if (!this.isBossAwake()) {
                this.setJellyQueenMode(0);
                setBaseValueIfChanged(speed, 0.0);
                this.stopHorizontalMovement(false);
            } else {
                if (this.isBossSpecialMovementLocked()) {
                    setBaseValueIfChanged(speed, 0.0);
                    this.stopHorizontalMovement(true);
                    this.getNavigation().stop();
                } else {
                    setBaseValueIfChanged(speed, this.awakeMovementSpeed());
                    this.updateJellyQueenMode();
                    this.tickBossRangedAttack(target);
                    if (this.tickKingSlimeSpecials(target)) {
                        return;
                    }
                    if (this.bossJumpCooldown > 0) {
                        this.bossJumpCooldown--;
                    }

                    if (this.onGround() && this.bossJumpCooldown <= 0) {
                        this.bossJumpCooldown = Math.max(2, this.nextJellyQueenJumpDelay() / 3);
                        this.launchBossSlamAt(target);
                    }
                }
            }
        }
    }

    @Override
    protected void updateJellyQueenMode() {
        if (!this.isBossAwake()) {
            this.setJellyQueenMode(0);
        } else if (this.getHealth() <= this.getMaxHealth() * 0.25F) {
            this.setJellyQueenMode(3);
        } else if (this.getHealth() <= this.getMaxHealth() * 0.5F) {
            this.setJellyQueenMode(2);
        } else {
            this.setJellyQueenMode(1);
        }
    }

    @Override
    protected void setJellyQueenMode(int mode) {
        if (this.isJellyQueen()) {
            this.entityData.set(JELLY_QUEEN_MODE, Mth.clamp(mode, 0, 3));
        }
    }

    @Override
    public int getJellyQueenMode() {
        return this.isJellyQueen() ? this.entityData.get(JELLY_QUEEN_MODE) : 0;
    }

    private int nextJellyQueenJumpDelay() {
        return this.getJellyQueenMode() == 2
                ? this.random.nextInt(10) + 5
                : this.random.nextInt(40) + 5;
    }

    @Override
    protected int getJumpDelay() {
        return this.nextJellyQueenJumpDelay();
    }

    @Override
    protected boolean hurtAsBoss(
            DamageSource source, float amount, @Nullable LivingEntity livingAttacker) {
        if (!this.level().isClientSide && livingAttacker != null) {
            this.activateBossFromDamage(livingAttacker);
            if (this.isBossAwake()) {
                this.updateJellyQueenMode();
            }

            if (source.getEntity() instanceof Player player
                    && amount > 1.0F
                    && !player.getAbilities().instabuild) {
                this.knockbackAttackingPlayer(player);
            }
        }

        boolean hurt = this.hurtAsSlime(source, amount);
        if (!this.level().isClientSide && hurt && livingAttacker != null) {
            this.activateBossFromDamage(livingAttacker);
        }

        return hurt;
    }
}
