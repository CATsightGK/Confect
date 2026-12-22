package io.github.catsightgk.confect.entity.monster.jelly;

import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class PezJellyEntity extends BasicCandySlimeEntity {
    private static final EntityDataAccessor<Quaternionf> ROLL_ORIENTATION =
            SynchedEntityData.defineId(PezJellyEntity.class, EntityDataSerializers.QUATERNION);
    private static final EntityDataAccessor<Vector3f> ROLL_OFFSET =
            SynchedEntityData.defineId(PezJellyEntity.class, EntityDataSerializers.VECTOR3);
    private static final int ROLL_TICKS = 320;
    private static final int APPROACH_TICKS = 160;
    private static final int SEEK_HEIGHT_TICK = 62;
    private static final int EARLIEST_CHARGE_TICK = 112;
    private static final int STRIKE_START_TICK = 230;
    private static final int REST_START_TICK = 260;
    private static final double SURFACE_PROBE = 0.10;
    private static final double SURFACE_PRESS = 0.045;
    private static final Direction[] ATTACH_FACES = {
        Direction.DOWN,
        Direction.NORTH,
        Direction.SOUTH,
        Direction.WEST,
        Direction.EAST,
        Direction.UP
    };
    private final Quaternionf previousClientRoll = new Quaternionf();
    private final Quaternionf clientRoll = new Quaternionf();
    private final Quaternionf rollOrientation = new Quaternionf();
    private final Quaternionf settledRoll = new Quaternionf();
    private final Vector3f previousClientOffset = new Vector3f();
    private final Vector3f clientOffset = new Vector3f();
    @Nullable private AABB rollRoom;
    private double tumbleLength;
    private double tumbleDistance;
    private boolean clientRolling;
    private int clientTumbleStep;
    private int clientTumbleStart;
    private double openRollFallSpeed;
    private int pezSlamCount;
    private int pezRollCooldown;
    private int pezRollBrushDamageCooldown;
    private boolean pezRollAttackReleased;
    private boolean pezOpenGroundRoll;
    private final Set<Integer> pezOpenRollHitTargets = new HashSet<>();
    @Nullable private LivingEntity pezRollTarget;
    private boolean pezDeathSplitSpawned;

    public PezJellyEntity(EntityType<BasicCandySlimeEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ROLL_ORIENTATION, new Quaternionf());
        this.entityData.define(ROLL_OFFSET, new Vector3f());
    }

    @Override
    protected void tickClientJellyEffects() {
        boolean rolling = this.getPezRollTicks() > 0;
        if (rolling) {
            Quaternionf orientation = this.entityData.get(ROLL_ORIENTATION);
            this.previousClientRoll.set(this.clientRolling ? this.clientRoll : orientation);
            this.clientRoll.set(orientation);
            Vector3f offset = this.entityData.get(ROLL_OFFSET);
            this.previousClientOffset.set(this.clientRolling ? this.clientOffset : offset);
            this.clientOffset.set(offset);
            int step = this.getPezRollSteps();
            if (!this.clientRolling || step != this.clientTumbleStep) {
                this.clientTumbleStart = this.tickCount;
                this.clientTumbleStep = step;
            }
        }
        this.clientRolling = rolling;
    }

    public Quaternionf getRollOrientation(float partialTick) {
        if (!this.clientRolling) {
            return new Quaternionf(this.entityData.get(ROLL_ORIENTATION));
        }
        return new Quaternionf(this.previousClientRoll).slerp(this.clientRoll, partialTick);
    }

    public Vector3f getRollOffset(float partialTick) {
        if (!this.clientRolling) {
            return new Vector3f(this.entityData.get(ROLL_OFFSET));
        }
        return new Vector3f(this.previousClientOffset).lerp(this.clientOffset, partialTick);
    }

    public float ticksSinceTumbleStarted(float partialTick) {
        return this.tickCount - this.clientTumbleStart + partialTick;
    }

    @Override
    protected int legacySpawnSize() {
        return 10;
    }

    @Override
    protected Item jellyLandingParticleItem() {
        return CCItems.PEZ_JELLY_BALL.get();
    }

    @Override
    protected int getJumpDelay() {
        return 8;
    }

    @Override
    public void setSize(int size, boolean resetHealth) {
        super.setSize(size, resetHealth);
        AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            setBaseValueIfChanged(maxHealth, size * 20.0);
            if (resetHealth) {
                this.setHealth(this.getMaxHealth());
            }
        }
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        if (this.getSize() <= 1) {
            this.spawnAtLocation(CCItems.JELLY_SENTRY_KEY.get());
            this.dropBossJellyBalls(this.jellyLandingParticleItem());
        }
    }

    @Override
    protected int bossJellyBallVisual() {
        return 104;
    }

    @Override
    protected int nextBossRangedCooldown() {
        return 58 + this.random.nextInt(32);
    }

    @Override
    protected int nextSlamCooldown() {
        return 12 + this.random.nextInt(22);
    }

    @Override
    protected double awakeMovementSpeed() {
        return 0.38;
    }

    @Override
    protected void performBossSlamSpecials(LivingEntity target) {
        if (this.level() instanceof ServerLevel serverLevel && this.random.nextInt(5) == 0) {
            this.summonJelly(serverLevel, CCEntityTypes.TORNADO_JELLY.get(), target);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        putIntIfNonZero(tag, "PezSlamCount", this.pezSlamCount);
        putIntIfNonZero(tag, "PezRollCooldown", this.pezRollCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.pezSlamCount = tag.getInt("PezSlamCount");
        this.pezRollCooldown = tag.getInt("PezRollCooldown");
    }

    @Override
    protected void tickPezRollTrigger(LivingEntity target) {
        if (this.isPezJelly()) {
            if (this.pezRollCooldown > 0) {
                this.pezRollCooldown--;
            }

            if (this.pezSlamCount >= 5
                    && this.pezRollCooldown <= 0
                    && this.getPezRollTicks() == 0) {
                int chance = Math.max(1, 11 - this.pezSlamCount);
                if (this.pezSlamCount < 10 && this.random.nextInt(chance) != 0) {
                    return;
                }

                this.startPezRollSkill(target);
                this.pezSlamCount = 0;
            }
        }
    }

    @Override
    protected void tickPezExpandSpecial(LivingEntity target) {
        if (this.isPezJelly()
                && this.getPezRollTicks() <= 0
                && this.getKingExpandTicks() <= 0
                && this.kingExpandCooldown <= 0
                && this.onGround()
                && !(Math.abs(this.getDeltaMovement().y) >= 0.05)) {
            if (this.distanceToSqr(target) < 81.0 && this.random.nextInt(42) == 0) {
                this.startKingExpandAttack();
            }
        }
    }

    @Override
    protected void tickPezRollSkill() {
        if (this.isPezJelly() && !this.level().isClientSide) {
            int ticks = this.getPezRollTicks();
            if (ticks <= 0) {
                this.setNoGravity(false);
            } else {
                this.tickPezAttachTransition();
                this.setPezRollTicks(ticks - 1);
                int elapsed = ROLL_TICKS - ticks;
                LivingEntity target =
                        this.pezRollTarget != null && this.pezRollTarget.isAlive()
                                ? this.pezRollTarget
                                : this.findBossAttackTarget();
                if (target == null) {
                    this.finishPezRollSkill();
                } else {
                    this.pezRollTarget = target;
                    if (this.pezOpenGroundRoll) {
                        if (elapsed < APPROACH_TICKS) {
                            this.rollPezOnOpenGround(elapsed);
                        } else {
                            this.finishPezRollSkill();
                        }
                    } else {
                        if (elapsed < APPROACH_TICKS) {
                            this.rollPezThroughRoom(elapsed);
                        } else if (elapsed < STRIKE_START_TICK) {
                            this.stickPezToFace();
                        } else if (elapsed < REST_START_TICK) {
                            if (!this.pezRollAttackReleased) {
                                this.releasePezRollAttack(target);
                            }

                            this.damagePezRollAttackTargets();
                        } else {
                            this.restPezAfterRoll();
                        }

                        if (ticks - 1 <= 0) {
                            this.finishPezRollSkill();
                        }
                    }
                }
            }
        }
    }

    private void startPezRollSkill(LivingEntity target) {
        this.setPezRollTicks(ROLL_TICKS);
        this.setPezAttachFace(Direction.UP);
        this.setPezRollDirection(Plane.HORIZONTAL.getRandomDirection(this.random));
        this.setPezRollSteps(0);
        this.setPezRollDistance(0.0F);
        float snappedYaw = Math.round((180.0F - this.yBodyRot) / 90.0F) * Mth.HALF_PI;
        this.settledRoll.rotationY(snappedYaw);
        this.rollOrientation.set(this.settledRoll);
        this.entityData.set(ROLL_ORIENTATION, new Quaternionf(this.rollOrientation));
        this.entityData.set(ROLL_OFFSET, new Vector3f());
        this.tumbleLength = 0.0;
        this.tumbleDistance = 0.0;
        this.openRollFallSpeed = Math.min(0.0, this.getDeltaMovement().y);
        this.pezRollTarget = target;
        this.pezRollAttackReleased = false;
        this.rollRoom = this.findPezRollRoom();
        this.pezOpenGroundRoll = this.rollRoom == null;
        this.pezOpenRollHitTargets.clear();
        this.pezRollCooldown = 240;
        this.bossSlamAttackActive = false;
        this.bossSlamDamageReady = false;
        this.getNavigation().stop();
        this.playSound(SoundEvents.SLIME_SQUISH, 1.4F, 0.62F);
    }

    @Nullable
    private AABB findPezRollRoom() {
        Vec3 center = this.getBoundingBox().getCenter();
        var ceiling = this.probeRoomBoundary(center, Direction.UP);
        if (ceiling.getType() == Type.MISS) {
            return null;
        }

        double minX = center.x - 12.0;
        double maxX = center.x + 12.0;
        double minZ = center.z - 12.0;
        double maxZ = center.z + 12.0;
        int walls = 0;
        for (Direction direction : Plane.HORIZONTAL) {
            var wall = this.probeRoomBoundary(center, direction);
            // Sample beside the centre line so a doorway doesn't extend the roll into the next
            // room.
            Vec3 side = directionVector(direction.getClockWise()).scale(this.getBbWidth());
            for (Vec3 start : new Vec3[] {center.add(side), center.subtract(side)}) {
                var sideWall = this.probeRoomBoundary(start, direction);
                if (sideWall.getType() != Type.MISS
                        && (wall.getType() == Type.MISS
                                || sideWall.getLocation()
                                                .subtract(wall.getLocation())
                                                .dot(directionVector(direction))
                                        < 0.0)) {
                    wall = sideWall;
                }
            }
            if (wall.getType() != Type.MISS) {
                walls++;
                Vec3 boundary = wall.getLocation();
                switch (direction) {
                    case WEST -> minX = boundary.x;
                    case EAST -> maxX = boundary.x;
                    case NORTH -> minZ = boundary.z;
                    case SOUTH -> maxZ = boundary.z;
                    default ->
                            throw new IllegalStateException("Expected a horizontal room boundary");
                }
            }
        }
        var floor = this.probeRoomBoundary(center, Direction.DOWN);
        double floorY = floor.getType() == Type.MISS ? this.getY() : floor.getLocation().y;
        return walls >= 3
                ? new AABB(minX, floorY, minZ, maxX, ceiling.getLocation().y, maxZ)
                : null;
    }

    private HitResult probeRoomBoundary(Vec3 start, Direction direction) {
        Vec3 end = start.add(directionVector(direction).scale(32.0));
        return this.level().clip(new ClipContext(start, end, Block.COLLIDER, Fluid.NONE, this));
    }

    private void rollPezOnOpenGround(int elapsed) {
        this.setNoGravity(false);
        this.getNavigation().stop();
        Vec3 previousPosition = this.position();
        if (this.tumbleLength == 0.0) {
            Direction direction = this.getPezRollDirection();
            if (this.horizontalCollision || (elapsed > 0 && this.random.nextInt(4) == 0)) {
                direction = Plane.HORIZONTAL.getRandomDirection(this.random);
                this.pezOpenRollHitTargets.clear();
            }
            this.applyPezRollDirection(direction);
            this.tumbleLength = this.cubeEdge();
        }

        Vec3 rollDirection = directionVector(this.getPezRollDirection());
        double speed =
                Math.min(this.tumbleLength - this.tumbleDistance, this.pezRollSpeed(elapsed));
        double vertical = this.onGround() ? -SURFACE_PRESS : (this.openRollFallSpeed - 0.08) * 0.98;
        this.move(MoverType.SELF, rollDirection.scale(speed).add(0.0, vertical, 0.0));
        Vec3 displacement = this.position().subtract(previousPosition);
        this.openRollFallSpeed = this.verticalCollision ? 0.0 : vertical;
        this.setDeltaMovement(displacement);
        this.hasImpulse = true;
        double distance = Math.max(0.0, displacement.dot(rollDirection));
        if (distance <= 1.0E-4 && this.horizontalCollision) {
            this.resetTumble();
        } else {
            this.advanceTumble(Direction.UP, rollDirection, distance);
        }
        this.alignPezBodyToRoll(rollDirection);

        this.damagePezOpenRollTargets(rollDirection, previousPosition);
        if (this.tickCount % 3 == 0) {
            this.spawnPezRollBreakParticles(rollDirection.scale(-1.0));
        }
    }

    private void damagePezOpenRollTargets(Vec3 rollDirection, Vec3 previousPosition) {
        if (this.level() instanceof ServerLevel serverLevel) {
            AABB attackBounds =
                    this.getBoundingBox()
                            .minmax(
                                    this.getBoundingBox()
                                            .move(previousPosition.subtract(this.position())))
                            .inflate(0.55);

            for (LivingEntity target :
                    serverLevel.getEntitiesOfClass(
                            LivingEntity.class, attackBounds, this::canBossTarget)) {
                if (target != this
                        && this.pezOpenRollHitTargets.add(target.getId())
                        && target.hurt(
                                this.damageSources().mobAttack(this),
                                this.pezSourceContactDamage())) {
                    Vec3 push =
                            rollDirection.lengthSqr() > 1.0E-4
                                    ? rollDirection.normalize()
                                    : target.position().subtract(this.position()).normalize();
                    target.push(push.x * 0.9, 0.3, push.z * 0.9);
                    target.hurtMarked = true;
                    this.playSound(SoundEvents.SLIME_ATTACK, 1.35F, 0.58F);
                }
            }
        }
    }

    private void finishPezRollSkill() {
        this.setPezRollTicks(0);
        this.setNoGravity(false);
        this.setPezAttachTransitionTicks(0);
        this.openRollFallSpeed = 0.0;
        this.rollRoom = null;
        this.pezRollAttackReleased = false;
        this.pezOpenGroundRoll = false;
        this.pezOpenRollHitTargets.clear();
        this.pezRollTarget = null;
        this.pezRollCooldown = 120;
    }

    @Override
    public boolean debugStartPezRoll(LivingEntity target) {
        if (this.isPezJelly() && !this.level().isClientSide && target != null && target.isAlive()) {
            this.setBossAwake(true);
            this.setTarget(target);
            this.startPezRollSkill(target);
            return true;
        } else {
            return false;
        }
    }

    private void rollPezThroughRoom(int elapsed) {
        Direction face = this.getPezAttachFace();
        if (!this.hasAttachSurface(face)) {
            this.resetTumble();
            face = this.findPezAttachFace();
            if (face == null) {
                this.setNoGravity(false);
                double vertical = (this.openRollFallSpeed - 0.08) * 0.98;
                this.move(MoverType.SELF, new Vec3(0.0, vertical, 0.0));
                this.openRollFallSpeed = this.verticalCollision ? 0.0 : vertical;
                return;
            }
            this.setPezAttachFace(face);
        }

        if (this.tumbleLength == 0.0
                && (this.shouldChargeHere(face, elapsed) || elapsed >= APPROACH_TICKS - 8)) {
            this.setPezRollTicks(ROLL_TICKS - APPROACH_TICKS);
            return;
        }

        Direction direction = this.getPezRollDirection();
        if (this.tumbleLength == 0.0) {
            this.planTumble(face, direction, elapsed);
            if (this.tumbleLength == 0.0) {
                this.setDeltaMovement(Vec3.ZERO);
                return;
            }
            face = this.getPezAttachFace();
            direction = this.getPezRollDirection();
        }

        Vec3 tangent = directionVector(direction);
        double speed =
                Math.min(this.tumbleLength - this.tumbleDistance, this.pezRollSpeed(elapsed));
        Vec3 start = this.position();
        this.setNoGravity(face != Direction.UP);
        this.move(
                MoverType.SELF,
                tangent.scale(speed).add(directionVector(face).scale(-SURFACE_PRESS)));
        Vec3 displacement = this.position().subtract(start);
        double distance = Math.max(0.0, displacement.dot(tangent));
        if (speed > 0.05 && distance <= 1.0E-4) {
            this.resetTumble();
        } else {
            this.advanceTumble(face, tangent, distance);
        }
        this.setDeltaMovement(displacement);
        this.hasImpulse = true;
        this.alignPezBodyToRoll(tangent);
        this.damagePezRollBrushTargets(tangent, start);
    }

    private boolean shouldChargeHere(Direction face, int elapsed) {
        if (elapsed < EARLIEST_CHARGE_TICK || face == Direction.UP || this.rollRoom == null) {
            return false;
        }
        double height = this.getY() - this.rollRoom.minY;
        double climbableHeight = this.rollRoom.getYsize() - this.getBbHeight();
        return height >= climbableHeight - 0.5
                || (elapsed >= 140 && height >= Math.min(4.0, climbableHeight * 0.7));
    }

    private void planTumble(Direction face, Direction previous, int elapsed) {
        if (previous.getAxis() != face.getAxis()
                && this.rollStepLength(face, previous, Vec3.ZERO) < 0.08
                && this.turnPezCorner(face, previous)) {
            return;
        }

        double bestScore = -Double.MAX_VALUE;
        Direction best = null;
        for (Direction candidate : DIRECTIONS) {
            if (candidate.getAxis() == face.getAxis()) {
                continue;
            }
            double length = this.rollStepLength(face, candidate, Vec3.ZERO);
            if (length < 0.08) {
                continue;
            }
            double score = this.random.nextDouble() * 4.0;
            if (candidate == previous) {
                score += 1.7;
            } else if (candidate == previous.getOpposite()) {
                score -= 4.0;
            }
            if (elapsed >= SEEK_HEIGHT_TICK) {
                score += this.heightRouteScore(face, candidate);
            }
            if (score > bestScore) {
                bestScore = score;
                best = candidate;
                this.tumbleLength = length;
            }
        }
        if (best != null) {
            this.applyPezRollDirection(best);
        }
    }

    private boolean turnPezCorner(Direction face, Direction direction) {
        Direction inside = direction.getOpposite();
        if (this.hasAttachSurface(inside)) {
            double length = this.rollStepLength(inside, face, Vec3.ZERO);
            if (length >= 0.08) {
                this.setPezAttachFace(inside);
                this.applyPezRollDirection(face);
                this.tumbleLength = length;
                return true;
            }
        }

        // Clear the trailing edge of a lip before turning onto its outer face.
        Direction around = face.getOpposite();
        Vec3 clearance =
                directionVector(direction).scale(0.075).add(directionVector(around).scale(0.075));
        if (this.hasAttachSurfaceAt(direction, clearance)
                && !this.level()
                        .getBlockCollisions(this, this.getBoundingBox().move(clearance))
                        .iterator()
                        .hasNext()) {
            double length = this.rollStepLength(direction, around, clearance);
            if (length >= 0.08) {
                this.move(MoverType.SELF, clearance);
                this.setPezAttachFace(direction);
                this.applyPezRollDirection(around);
                this.tumbleLength = length;
                return true;
            }
        }
        return false;
    }

    private double heightRouteScore(Direction face, Direction direction) {
        if (direction == Direction.UP) {
            return 14.0;
        }
        if (direction == Direction.DOWN) {
            return -12.0;
        }
        if (face == Direction.UP) {
            return 18.0 / (1.0 + this.distanceToRoomWall(direction) * 0.4);
        }
        if (face == Direction.DOWN && this.getBoundingBox().maxY < this.rollRoom.maxY - 0.5) {
            // On the underside of a ledge, head toward its outer edge to climb around it.
            return Math.max(0.0, 10.0 - this.distanceToRoomWall(direction.getOpposite()) * 4.0);
        }
        return 0.0;
    }

    private double distanceToRoomWall(Direction direction) {
        AABB box = this.getBoundingBox();
        return Math.max(
                0.0,
                switch (direction) {
                    case NORTH -> box.minZ - this.rollRoom.minZ;
                    case SOUTH -> this.rollRoom.maxZ - box.maxZ;
                    case WEST -> box.minX - this.rollRoom.minX;
                    case EAST -> this.rollRoom.maxX - box.maxX;
                    case UP -> this.rollRoom.maxY - box.maxY;
                    case DOWN -> box.minY - this.rollRoom.minY;
                });
    }

    private double rollStepLength(Direction face, Direction direction, Vec3 offset) {
        Vec3 tangent = directionVector(direction);
        AABB box = this.getBoundingBox().move(offset);
        double available = this.distanceToRoomWall(direction) - offset.dot(tangent);
        double distance = Mth.clamp(available + 1.0E-5, 0.0, this.cubeEdge());
        AABB swept = box.expandTowards(tangent.scale(distance)).inflate(1.0E-5);
        int sign = direction.getAxisDirection().getStep();
        distance =
                Math.abs(
                        Shapes.collide(
                                direction.getAxis(),
                                box,
                                this.level().getBlockCollisions(this, swept),
                                distance * sign));
        double supported = 0.0;
        for (double probe = Math.min(0.35, distance);
                probe > supported;
                probe = Math.min(probe + 0.35, distance)) {
            if (!this.hasAttachSurfaceAt(face, offset.add(tangent.scale(probe)))) {
                double unsupported = probe;
                for (int i = 0; i < 5; i++) {
                    double middle = (supported + unsupported) * 0.5;
                    if (this.hasAttachSurfaceAt(face, offset.add(tangent.scale(middle)))) {
                        supported = middle;
                    } else {
                        unsupported = middle;
                    }
                }
                break;
            }
            supported = probe;
        }
        return supported;
    }

    private double cubeEdge() {
        return Math.max(0.25, Math.min(this.getBbWidth(), this.getBbHeight()));
    }

    private void advanceTumble(Direction face, Vec3 tangent, double distance) {
        if (distance <= 1.0E-6) {
            return;
        }
        this.tumbleDistance += distance;
        this.addPezRollDistance(distance);
        double progress = Math.min(1.0, this.tumbleDistance / this.tumbleLength);
        float angle = progress >= 0.9999 ? Mth.HALF_PI : (float) (Mth.HALF_PI * progress);
        Vec3 normal = directionVector(face);
        Vec3 axis = normal.cross(tangent);
        this.rollOrientation
                .rotationAxis(angle, (float) axis.x, (float) axis.y, (float) axis.z)
                .mul(this.settledRoll)
                .normalize();
        // The centre traces an arc around the leading edge, so that edge
        // stays on the contact plane while the next face turns into place.
        double sine = Math.sin(angle);
        double cosine = Math.cos(angle);
        double lift = (sine + cosine - 1.0) * this.cubeEdge() * 0.5;
        double travelOffset = ((1.0 + sine - cosine) * 0.5 - progress) * this.tumbleLength;
        Vec3 offset =
                progress >= 0.9999
                        ? Vec3.ZERO
                        : normal.scale(lift).add(tangent.scale(travelOffset));
        this.entityData.set(ROLL_ORIENTATION, new Quaternionf(this.rollOrientation));
        this.entityData.set(
                ROLL_OFFSET, new Vector3f((float) offset.x, (float) offset.y, (float) offset.z));
        if (progress >= 0.9999) {
            this.settledRoll.set(this.rollOrientation);
            this.tumbleLength = 0.0;
            this.tumbleDistance = 0.0;
        }
    }

    private void resetTumble() {
        this.tumbleLength = 0.0;
        this.tumbleDistance = 0.0;
        this.entityData.set(ROLL_ORIENTATION, new Quaternionf(this.settledRoll));
        this.entityData.set(ROLL_OFFSET, new Vector3f());
    }

    private double pezRollSpeed(int elapsed) {
        double phase = this.tumbleDistance / this.tumbleLength;
        double speed = Mth.clamp(this.cubeEdge() / 4.0, 0.25, 0.78);
        double edgeCurve = 0.56 + 0.64 * Math.sin(Math.PI * phase);
        return speed * edgeCurve * smootherStep((elapsed + 1.0F) / 8.0F);
    }

    private void alignPezBodyToRoll(Vec3 direction) {
        Vec3 horizontal = direction.multiply(1.0, 0.0, 1.0);
        if (!(horizontal.lengthSqr() < 1.0E-4)) {
            float yaw =
                    (float) (Mth.atan2(horizontal.z, horizontal.x) * 180.0F / (float) Math.PI)
                            - 90.0F;
            this.setYRot(yaw);
            this.setYHeadRot(yaw);
            this.yBodyRot = yaw;
        }
    }

    private void applyPezRollDirection(Direction direction) {
        this.setPezRollDirection(direction);
        this.setPezRollSteps(this.getPezRollSteps() + 1);
    }

    @Nullable
    private Direction findPezAttachFace() {
        for (Direction face : ATTACH_FACES) {
            if (this.hasAttachSurface(face)) {
                return face;
            }
        }
        return null;
    }

    private Direction choosePezStrikeAttachFace() {
        Direction best = Direction.UP;
        double bestScore = -Double.MAX_VALUE;

        for (Direction candidate : ATTACH_FACES) {
            if (this.hasAttachSurface(candidate)) {
                double score = this.random.nextDouble();
                if (candidate == Direction.DOWN) {
                    score += 9.0;
                } else if (candidate != Direction.UP) {
                    score += 6.0;
                }

                if (candidate == this.getPezAttachFace()) {
                    score++;
                }

                if (score > bestScore) {
                    best = candidate;
                    bestScore = score;
                }
            }
        }

        return best;
    }

    private boolean hasAttachSurface(Direction face) {
        return (face == Direction.UP && this.onGround())
                || this.hasAttachSurfaceAt(face, Vec3.ZERO);
    }

    private boolean hasAttachSurfaceAt(Direction face, Vec3 offset) {
        AABB box = this.getBoundingBox().move(offset);
        Vec3 inward = directionVector(face).scale(-SURFACE_PROBE);
        // Probe a thin slice just beyond the contact side, so a side wall
        // cannot count as ground and nearby entities cannot count as a wall.
        AABB contact =
                switch (face.getAxis()) {
                    case X ->
                            new AABB(
                                    face == Direction.EAST ? box.minX : box.maxX,
                                    box.minY + 0.02,
                                    box.minZ + 0.02,
                                    face == Direction.EAST ? box.minX : box.maxX,
                                    box.maxY - 0.02,
                                    box.maxZ - 0.02);
                    case Y ->
                            new AABB(
                                    box.minX + 0.02,
                                    face == Direction.UP ? box.minY : box.maxY,
                                    box.minZ + 0.02,
                                    box.maxX - 0.02,
                                    face == Direction.UP ? box.minY : box.maxY,
                                    box.maxZ - 0.02);
                    case Z ->
                            new AABB(
                                    box.minX + 0.02,
                                    box.minY + 0.02,
                                    face == Direction.SOUTH ? box.minZ : box.maxZ,
                                    box.maxX - 0.02,
                                    box.maxY - 0.02,
                                    face == Direction.SOUTH ? box.minZ : box.maxZ);
                };
        return this.level()
                .getBlockCollisions(this, contact.expandTowards(inward))
                .iterator()
                .hasNext();
    }

    private void stickPezToFace() {
        Direction face = this.getPezAttachFace();
        if (!this.hasAttachSurface(face)) {
            face = this.choosePezStrikeAttachFace();
            this.setPezAttachFace(face);
        }
        this.setNoGravity(face != Direction.UP);
        this.move(MoverType.SELF, directionVector(face).scale(-SURFACE_PRESS));
    }

    private void releasePezRollAttack(LivingEntity target) {
        Direction face = this.getPezAttachFace();
        this.setNoGravity(false);
        Vec3 toTarget = target.getEyePosition().subtract(this.position());
        if (toTarget.lengthSqr() < 1.0E-4) {
            toTarget = this.getLookAngle();
        }

        Vec3 faceKick = directionVector(face).scale(0.38);
        Vec3 dash = toTarget.normalize().scale(2.65).add(faceKick);
        this.alignPezBodyToRoll(dash);
        this.setDeltaMovement(dash);
        this.hasImpulse = true;
        this.pezRollAttackReleased = true;
        this.playSound(SoundEvents.SLIME_JUMP, 1.5F, 0.7F);
    }

    private void damagePezRollAttackTargets() {
        if (this.level() instanceof ServerLevel serverLevel) {
            for (LivingEntity target :
                    serverLevel.getEntitiesOfClass(
                            LivingEntity.class,
                            this.getBoundingBox().inflate(0.9),
                            this::canBossTarget)) {
                if (target != this) {
                    if (target.isBlocking()) {
                        Vec3 away = this.position().subtract(target.position());
                        target.push(-away.x * 0.08, 0.12, -away.z * 0.08);
                        target.hurtMarked = true;
                        this.setPezRollTicks(Math.min(this.getPezRollTicks(), 60));
                    } else if (target.hurt(
                            this.damageSources().mobAttack(this), this.pezSourceContactDamage())) {
                        Vec3 velocity = this.getDeltaMovement();
                        double horizontal = Math.max(0.1, velocity.horizontalDistance());
                        target.push(
                                velocity.x / horizontal * 1.35,
                                0.58,
                                velocity.z / horizontal * 1.35);
                        target.hurtMarked = true;
                        this.setPezRollTicks(Math.min(this.getPezRollTicks(), 60));
                    }
                }
            }
        }
    }

    private void damagePezRollBrushTargets(Vec3 tangent, Vec3 previousPosition) {
        if (this.level() instanceof ServerLevel serverLevel) {
            if (this.pezRollBrushDamageCooldown > 0) {
                this.pezRollBrushDamageCooldown--;
            } else {
                AABB sweptBox =
                        this.getBoundingBox()
                                .minmax(
                                        this.getBoundingBox()
                                                .move(previousPosition.subtract(this.position())))
                                .inflate(0.35);

                for (LivingEntity target :
                        serverLevel.getEntitiesOfClass(
                                LivingEntity.class, sweptBox, this::canBossTarget)) {
                    if (target != this) {
                        Vec3 contact = target.position().subtract(this.position());
                        if (contact.lengthSqr() < 1.0E-4) {
                            contact = tangent;
                        }

                        this.spawnPezRollBreakParticles(contact.normalize());
                        if (target.hurt(
                                this.damageSources().mobAttack(this),
                                this.pezSourceContactDamage() * 0.5F)) {
                            target.push(tangent.x * 0.65, 0.22, tangent.z * 0.65);
                            this.pezRollBrushDamageCooldown = 4;
                        }

                        target.hurtMarked = true;
                    }
                }
            }
        }
    }

    private void spawnPezRollBreakParticles(Vec3 normal) {
        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 direction = normal.lengthSqr() > 1.0E-4 ? normal.normalize() : Vec3.ZERO;
            serverLevel.sendParticles(
                    new ItemParticleOption(
                            ParticleTypes.ITEM, new ItemStack(CCItems.PEZ_JELLY_BALL.get())),
                    this.getX() + direction.x * (double) this.getBbWidth() * 0.55,
                    this.getY()
                            + (double) this.getBbHeight() * 0.5
                            + direction.y * (double) this.getBbHeight() * 0.45,
                    this.getZ() + direction.z * (double) this.getBbWidth() * 0.55,
                    12,
                    0.12,
                    0.12,
                    0.12,
                    0.08);
        }
    }

    private void restPezAfterRoll() {
        this.setNoGravity(false);
        this.setDeltaMovement(0.0, Math.min(0.0, this.getDeltaMovement().y), 0.0);
        this.getNavigation().stop();
        if (this.level() instanceof ServerLevel serverLevel && this.tickCount % 4 == 0) {
            serverLevel.sendParticles(
                    ParticleTypes.FALLING_WATER,
                    this.getX(),
                    this.getY() + (double) this.getBbHeight() * 0.75,
                    this.getZ(),
                    10,
                    (double) this.getBbWidth() * 0.35,
                    (double) this.getBbHeight() * 0.25,
                    (double) this.getBbWidth() * 0.35,
                    0.04);
        }
    }

    private float pezSourceContactDamage() {
        return (float) this.getSize();
    }

    private static float smootherStep(float value) {
        float clamped = Mth.clamp(value, 0.0F, 1.0F);
        return clamped * clamped * clamped * (clamped * (clamped * 6.0F - 15.0F) + 10.0F);
    }

    @Override
    protected boolean isPezRollingMovement() {
        return this.getPezRollTicks() >= ROLL_TICKS - STRIKE_START_TICK;
    }

    private void setPezRollTicks(int ticks) {
        if (this.isPezJelly()) {
            this.entityData.set(PEZ_ROLL_TICKS, Mth.clamp(ticks, 0, ROLL_TICKS));
        }
    }

    private void setPezAttachFace(Direction face) {
        if (this.isPezJelly()) {
            Direction currentFace = this.getPezAttachFace();
            if (currentFace != face) {
                this.entityData.set(PEZ_PREVIOUS_ATTACH_FACE, currentFace.ordinal());
                this.entityData.set(PEZ_ATTACH_FACE, face.ordinal());
                this.setPezAttachTransitionTicks(6);
            }
        }
    }

    private void tickPezAttachTransition() {
        int ticks = this.entityData.get(PEZ_ATTACH_TRANSITION_TICKS);
        if (ticks > 0) {
            this.setPezAttachTransitionTicks(ticks - 1);
        }
    }

    private void setPezAttachTransitionTicks(int ticks) {
        if (this.isPezJelly()) {
            this.entityData.set(PEZ_ATTACH_TRANSITION_TICKS, Mth.clamp(ticks, 0, 6));
        }
    }

    private void setPezRollDirection(Direction direction) {
        if (this.isPezJelly()) {
            this.entityData.set(PEZ_ROLL_DIRECTION, direction.ordinal());
        }
    }

    private void setPezRollSteps(int steps) {
        if (this.isPezJelly()) {
            this.entityData.set(PEZ_ROLL_STEPS, Math.max(0, steps));
        }
    }

    private void setPezRollDistance(float distance) {
        if (this.isPezJelly()) {
            this.entityData.set(PEZ_ROLL_DISTANCE, Math.max(0.0F, distance));
        }
    }

    private void addPezRollDistance(double distance) {
        if (distance > 1.0E-4) {
            this.setPezRollDistance(this.getPezRollDistance() + (float) distance);
        }
    }

    @Override
    public int getPezRollTicks() {
        return this.isPezJelly() ? this.entityData.get(PEZ_ROLL_TICKS) : 0;
    }

    @Override
    public Direction getPezAttachFace() {
        if (!this.isPezJelly()) {
            return Direction.UP;
        } else {
            int ordinal = Mth.clamp(this.entityData.get(PEZ_ATTACH_FACE), 0, DIRECTIONS.length - 1);
            return DIRECTIONS[ordinal];
        }
    }

    @Override
    public Direction getPezPreviousAttachFace() {
        if (!this.isPezJelly()) {
            return Direction.UP;
        } else {
            int ordinal =
                    Mth.clamp(
                            this.entityData.get(PEZ_PREVIOUS_ATTACH_FACE),
                            0,
                            DIRECTIONS.length - 1);
            return DIRECTIONS[ordinal];
        }
    }

    @Override
    public float getPezAttachTransitionProgress(float partialTicks) {
        if (!this.isPezJelly()) {
            return 1.0F;
        } else {
            float remaining =
                    Math.max(
                            0.0F,
                            (float) this.entityData.get(PEZ_ATTACH_TRANSITION_TICKS).intValue()
                                    - partialTicks);
            return 1.0F - Mth.clamp(remaining / 6.0F, 0.0F, 1.0F);
        }
    }

    @Override
    public Direction getPezRollDirection() {
        if (!this.isPezJelly()) {
            return Direction.NORTH;
        } else {
            int ordinal =
                    Mth.clamp(this.entityData.get(PEZ_ROLL_DIRECTION), 0, DIRECTIONS.length - 1);
            return DIRECTIONS[ordinal];
        }
    }

    @Override
    public int getPezRollSteps() {
        return this.isPezJelly() ? this.entityData.get(PEZ_ROLL_STEPS) : 0;
    }

    @Override
    public float getPezRollDistance() {
        return this.isPezJelly() ? this.entityData.get(PEZ_ROLL_DISTANCE) : 0.0F;
    }

    @Override
    public float getPezRollProgress(float partialTicks) {
        if (!this.isPezJelly()) {
            return 0.0F;
        } else {
            float ticks = Math.max(0.0F, (float) this.getPezRollTicks() - partialTicks);
            return Mth.clamp(ticks / ROLL_TICKS, 0.0F, 1.0F);
        }
    }

    @Override
    public float getPezRollElapsed(float partialTicks) {
        return !this.isPezJelly()
                ? 0.0F
                : Mth.clamp(1.0F - this.getPezRollProgress(partialTicks), 0.0F, 1.0F);
    }

    @Override
    protected void splitPezJellyOnDeath() {
        if (!this.pezDeathSplitSpawned
                && this.isPezJelly()
                && !(this.getHealth() > 0.0F)
                && this.level() instanceof ServerLevel serverLevel) {
            this.pezDeathSplitSpawned = true;
            serverLevel.explode(
                    this, this.getX(), this.getY(), this.getZ(), 3.0F, ExplosionInteraction.NONE);
            BasicCandySlimeEntity slime = CCEntityTypes.PEZ_JELLY.get().create(serverLevel);
            if (slime != null) {
                slime.setSize(this.getSize() - 1, true);
                slime.setBossAwake(false);
                slime.moveTo(
                        this.getX(),
                        this.getY() + 0.5,
                        this.getZ(),
                        this.random.nextFloat() * 360.0F,
                        0.0F);
                serverLevel.addFreshEntity(slime);
            }
        }
    }

    @Override
    protected void trackBossSlamCombo(int hits) {
        this.pezSlamCount++;
        if (this.pezSlamCount >= 10 && this.pezRollCooldown <= 0 && this.getPezRollTicks() == 0) {
            LivingEntity target = this.findBossAttackTarget();
            if (target != null) {
                this.startPezRollSkill(target);
            }

            this.pezSlamCount = 0;
        }
    }

    @Override
    protected void preparePezRollState() {
        this.pezSlamCount = 0;
        this.pezRollCooldown = 0;
        this.pezRollTarget = null;
        this.pezRollAttackReleased = false;
        this.pezOpenGroundRoll = false;
        this.pezOpenRollHitTargets.clear();
        this.setPezRollTicks(0);
        this.setPezAttachFace(Direction.UP);
        this.setPezRollSteps(0);
        this.setPezRollDistance(0.0F);
    }

    @Override
    protected void resetPezRollState() {
        this.pezRollTarget = null;
        this.pezRollAttackReleased = false;
        this.pezOpenGroundRoll = false;
        this.rollRoom = null;
        this.resetTumble();
        this.pezOpenRollHitTargets.clear();
        this.pezRollBrushDamageCooldown = 0;
        this.setPezRollTicks(0);
        this.setPezRollSteps(0);
        this.setPezRollDistance(0.0F);
    }
}
