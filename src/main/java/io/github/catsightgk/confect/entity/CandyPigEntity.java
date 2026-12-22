package io.github.catsightgk.confect.entity;

import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import io.github.catsightgk.confect.util.EmblemHelper;
import java.util.EnumSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class CandyPigEntity extends Pig {
    private static final double AVOID_DISTANCE = 7.0;
    private int boostTime;
    private int boostTimeTotal;

    public CandyPigEntity(EntityType<? extends CandyPigEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.25));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(
                3,
                new CandyPigEntity.BadgeTemptGoal(
                        this,
                        1.2,
                        Ingredient.of(CCItems.DRAGIBUS_STICK.get(), CCItems.DRAGIBUS.get())));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(5, new CandyPigEntity.BadgeAvoidGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(CCItems.DRAGIBUS.get());
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 6;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.boostTime > 0 && ++this.boostTime > this.boostTimeTotal) {
            this.boostTime = 0;
            this.boostTimeTotal = 0;
        }

        if (this.isSprinting() && this.level().isClientSide && this.random.nextInt(3) == 0) {
            this.level()
                    .addParticle(
                            ParticleTypes.CLOUD,
                            this.getX() + (this.random.nextDouble() - 0.5) * this.getBbWidth(),
                            this.getY() + 0.1,
                            this.getZ() + (this.random.nextDouble() - 0.5) * this.getBbWidth(),
                            -this.getDeltaMovement().x * 0.5,
                            0.02,
                            -this.getDeltaMovement().z * 0.5);
        }
    }

    @Override
    public LivingEntity getControllingPassenger() {
        Entity entity = super.getControllingPassenger();
        if (entity instanceof Player player) {
            return this.hasDragibusStick(player) ? player : null;
        } else {
            return null;
        }
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        return this.hasDragibusStick(player)
                ? super.getRiddenInput(player, travelVector)
                : Vec3.ZERO;
    }

    @Override
    public boolean boost() {
        if (this.boostTime > 0) {
            return false;
        } else {
            this.boostTime = 1;
            this.boostTimeTotal = this.random.nextInt(841) + 140;
            return true;
        }
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        float speed = super.getRiddenSpeed(player);
        if (this.boostTime > 0 && this.boostTimeTotal > 0) {
            speed +=
                    speed
                            * 1.15F
                            * Mth.sin(
                                    (float) this.boostTime / this.boostTimeTotal * (float) Math.PI);
        }

        return speed;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("BoostTime", this.boostTime);
        tag.putInt("BoostTimeTotal", this.boostTimeTotal);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.boostTime = tag.getInt("BoostTime");
        this.boostTimeTotal = tag.getInt("BoostTimeTotal");
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        if (!this.isBaby()) {
            int count = this.random.nextInt(3);
            if (count > 0) {
                this.spawnAtLocation(new ItemStack(CCItems.CANDY_CANE.get(), count));
            }
        }
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return BuiltInLootTables.EMPTY;
    }

    private boolean shouldAvoidPlayer(Player player) {
        return !player.isSpectator() && !EmblemHelper.has(player, CCItems.GINGERBREAD_EMBLEM.get());
    }

    private boolean hasDragibusStick(Player player) {
        return player.getMainHandItem().is(CCItems.DRAGIBUS_STICK.get())
                || player.getOffhandItem().is(CCItems.DRAGIBUS_STICK.get());
    }

    @Nullable
    @Override
    public Pig getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return CCEntityTypes.CANDY_PIG.get().create(level);
    }

    private static final class BadgeAvoidGoal extends Goal {
        private final CandyPigEntity pig;
        private Player threat;
        private Vec3 wanted;

        private BadgeAvoidGoal(CandyPigEntity pig) {
            this.pig = pig;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            this.threat = this.pig.level().getNearestPlayer(this.pig, 7.0);
            if (this.threat != null && this.pig.shouldAvoidPlayer(this.threat)) {
                this.wanted = DefaultRandomPos.getPosAway(this.pig, 16, 7, this.threat.position());
                if (this.wanted == null) {
                    Vec3 away =
                            this.pig
                                    .position()
                                    .subtract(this.threat.position())
                                    .normalize()
                                    .scale(6.0);
                    this.wanted = this.pig.position().add(away);
                }

                return this.wanted != null;
            } else {
                return false;
            }
        }

        @Override
        public boolean canContinueToUse() {
            return this.threat != null
                    && this.pig.shouldAvoidPlayer(this.threat)
                    && this.pig.distanceToSqr(this.threat) < 88.2
                    && !this.pig.getNavigation().isDone();
        }

        @Override
        public void start() {
            this.pig.setSprinting(true);
            this.pig.getNavigation().moveTo(this.wanted.x, this.wanted.y, this.wanted.z, 1.15);
        }

        @Override
        public void tick() {
            if (this.threat != null && this.pig.tickCount % 10 == 0) {
                Vec3 next = DefaultRandomPos.getPosAway(this.pig, 16, 7, this.threat.position());
                if (next != null) {
                    this.wanted = next;
                    this.pig
                            .getNavigation()
                            .moveTo(this.wanted.x, this.wanted.y, this.wanted.z, 1.15);
                }
            }
        }

        @Override
        public void stop() {
            this.threat = null;
            this.wanted = null;
            this.pig.setSprinting(false);
        }
    }

    private static final class BadgeTemptGoal extends TemptGoal {
        private final CandyPigEntity pig;

        private BadgeTemptGoal(CandyPigEntity pig, double speedModifier, Ingredient items) {
            super(pig, speedModifier, items, false);
            this.pig = pig;
        }

        @Override
        public boolean canUse() {
            if (!super.canUse()) {
                return false;
            } else if (this.pig.shouldAvoidPlayer(this.player)) {
                this.player = null;
                return false;
            } else {
                return true;
            }
        }
    }
}
