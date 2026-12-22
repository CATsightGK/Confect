package io.github.catsightgk.confect.block;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.registry.CCBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

public class CandyPortalBlock extends Block {
    private static final String PORTAL_TIME_TAG = "ConfectPortalTime";
    private static final String PORTAL_LAST_TICK_TAG = "ConfectPortalLastTick";
    private static final String RETURN_PORTAL_VALID_TAG = "ConfectCandyWorldReturnPortalValid";
    private static final String RETURN_PORTAL_X_TAG = "ConfectCandyWorldReturnPortalX";
    private static final String RETURN_PORTAL_Y_TAG = "ConfectCandyWorldReturnPortalY";
    private static final String RETURN_PORTAL_Z_TAG = "ConfectCandyWorldReturnPortalZ";
    private static final ResourceKey<Level> CANDY_WORLD =
            ResourceKey.create(
                    Registries.DIMENSION,
                    ResourceLocation.fromNamespaceAndPath(Confect.MODID, "candy_world"));
    private static final int SURVIVAL_PORTAL_DELAY = 80;
    private static final int CREATIVE_PORTAL_DELAY = 1;
    private static final int ARRIVAL_PRELOAD_RADIUS = 0;
    private static final int CANDY_WORLD_ARRIVAL_Y = 300;
    private static final int ARRIVAL_SEARCH_RADIUS = 4;
    private static final int ARRIVAL_SEARCH_HEIGHT = 16;
    private static final int ARRIVAL_CLEAR_HEIGHT = 3;
    public static final EnumProperty<Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    private static final int MIN_WIDTH = 2;
    private static final int MAX_WIDTH = 21;
    private static final int MIN_HEIGHT = 3;
    private static final int MAX_HEIGHT = 21;
    private static final VoxelShape X_AXIS_AABB = Block.box(0.0, 0.0, 6.0, 16.0, 16.0, 10.0);
    private static final VoxelShape Z_AXIS_AABB = Block.box(6.0, 0.0, 0.0, 10.0, 16.0, 16.0);
    private final float particleRed;
    private final float particleGreen;
    private final float particleBlue;

    public CandyPortalBlock(Properties properties) {
        this(properties, 0.95F, 0.55F, 0.12F);
    }

    public CandyPortalBlock(
            Properties properties, float particleRed, float particleGreen, float particleBlue) {
        super(properties);
        this.particleRed = particleRed;
        this.particleGreen = particleGreen;
        this.particleBlue = particleBlue;
        this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Axis.X));
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    public VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(AXIS) == Axis.X ? X_AXIS_AABB : Z_AXIS_AABB;
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacentState, Direction side) {
        return adjacentState.is(this) || super.skipRendering(state, adjacentState, side);
    }

    @Override
    public BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos) {
        Axis portalAxis = state.getValue(AXIS);
        boolean perpendicularNeighbor =
                direction.getAxis().isHorizontal() && direction.getAxis() != portalAxis;
        if (!perpendicularNeighbor && !neighborState.is(this)) {
            return hasValidPortalFrame(level, pos, portalAxis, this)
                    ? super.updateShape(state, direction, neighborState, level, pos, neighborPos)
                    : Blocks.AIR.defaultBlockState();
        } else {
            return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        }
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide
                && !entity.isOnPortalCooldown()
                && entity instanceof ServerPlayer player) {
            long gameTime = level.getGameTime();
            long lastPortalTick = player.getPersistentData().getLong("ConfectPortalLastTick");
            int portalTime =
                    gameTime - lastPortalTick <= 1L
                            ? player.getPersistentData().getInt("ConfectPortalTime") + 1
                            : 1;
            player.getPersistentData().putInt("ConfectPortalTime", portalTime);
            player.getPersistentData().putLong("ConfectPortalLastTick", gameTime);
            if (portalTime == 1) {
                level.playSound(
                        null, pos, SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 0.7F, 1.0F);
            }

            int delay = player.getAbilities().instabuild ? 1 : 80;
            if (portalTime >= delay) {
                player.getPersistentData().putInt("ConfectPortalTime", 0);
                teleportPlayer(player, pos);
            }
        }
    }

    public static boolean teleportPlayer(ServerPlayer player) {
        return teleportPlayer(player, null);
    }

    private static boolean teleportPlayer(ServerPlayer player, BlockPos sourcePortalPos) {
        ServerLevel source = player.serverLevel();
        ServerLevel target =
                source.dimension() == CANDY_WORLD
                        ? player.server.getLevel(Level.OVERWORLD)
                        : player.server.getLevel(CANDY_WORLD);
        if (target == null) {
            return false;
        } else {
            if (source.dimension() == Level.OVERWORLD
                    && target.dimension() == CANDY_WORLD
                    && sourcePortalPos != null) {
                rememberReturnPortal(player, sourcePortalPos);
            }

            boolean fallingReturn =
                    source.dimension() == CANDY_WORLD
                            && target.dimension() == Level.OVERWORLD
                            && hasReturnPortal(player);
            BlockPos targetPos = findArrivalPos(player, target);
            player.setPortalCooldown(80);
            source.playSound(
                    null,
                    player.blockPosition(),
                    SoundEvents.PORTAL_TRAVEL,
                    SoundSource.PLAYERS,
                    0.8F,
                    1.0F);
            player.teleportTo(
                    target,
                    targetPos.getX() + 0.5,
                    targetPos.getY(),
                    targetPos.getZ() + 0.5,
                    player.getYRot(),
                    player.getXRot());
            player.setDeltaMovement(0.0, fallingReturn ? -0.08 : 0.0, 0.0);
            player.fallDistance = 0.0F;
            target.playSound(
                    null, targetPos, SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.8F, 1.0F);
            player.addEffect(
                    new MobEffectInstance(
                            MobEffects.DAMAGE_RESISTANCE, 200, 19, false, false, true));
            return true;
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(2) == 0) {
            Axis axis = state.getValue(AXIS);
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + random.nextDouble();
            double z = pos.getZ() + random.nextDouble();
            double spread = 0.25;
            double dx =
                    axis == Axis.X
                            ? (random.nextDouble() - 0.5) * 0.08
                            : (random.nextBoolean() ? spread : -spread);
            double dy = (random.nextDouble() - 0.5) * 0.08;
            double dz =
                    axis == Axis.Z
                            ? (random.nextDouble() - 0.5) * 0.08
                            : (random.nextBoolean() ? spread : -spread);
            level.addParticle(
                    new DustParticleOptions(
                            new Vector3f(this.particleRed, this.particleGreen, this.particleBlue),
                            1.0F),
                    x,
                    y,
                    z,
                    dx,
                    dy,
                    dz);
        }
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return switch (rotation) {
            case CLOCKWISE_90, COUNTERCLOCKWISE_90 ->
                    (BlockState)
                            state.setValue(AXIS, state.getValue(AXIS) == Axis.X ? Axis.Z : Axis.X);
            default -> state;
        };
    }

    public boolean trySpawnPortal(Level level, BlockPos pos) {
        for (Axis axis : new Axis[] {Axis.X, Axis.Z}) {
            CandyPortalFrame frame = findEmptyFrameContaining(level, pos, axis);
            if (frame != null) {
                if (!level.isClientSide) {
                    this.spawnPortal(level, frame);
                }

                return true;
            }
        }

        return false;
    }

    private static CandyPortalFrame findEmptyFrameContaining(
            LevelAccessor level, BlockPos interiorPos, Axis axis) {
        if (!level.getBlockState(interiorPos).isAir()) {
            return null;
        } else {
            Direction widthDirection = right(axis);
            BlockPos bottom = interiorPos;

            for (int distanceDown = 0;
                    distanceDown < 21 && level.getBlockState(bottom.below()).isAir();
                    distanceDown++) {
                bottom = bottom.below();
            }

            BlockPos left = bottom;

            for (int distanceLeft = 0;
                    distanceLeft < 21
                            && level.getBlockState(left.relative(widthDirection.getOpposite()))
                                    .isAir();
                    distanceLeft++) {
                left = left.relative(widthDirection.getOpposite());
            }

            if (!level.getBlockState(left.relative(widthDirection.getOpposite()))
                    .is(CCBlocks.SUGAR_BLOCK.get())) {
                return null;
            } else {
                int width = 0;

                BlockPos cursor;
                for (cursor = left;
                        width <= 21 && level.getBlockState(cursor).isAir();
                        cursor = cursor.relative(widthDirection)) {
                    width++;
                }

                if (width >= 2
                        && width <= 21
                        && level.getBlockState(cursor).is(CCBlocks.SUGAR_BLOCK.get())) {
                    for (int x = 0; x < width; x++) {
                        if (!level.getBlockState(left.relative(widthDirection, x).below())
                                .is(CCBlocks.SUGAR_BLOCK.get())) {
                            return null;
                        }
                    }

                    int height;
                    for (height = 0;
                            height <= 21
                                    && isCompleteEmptyRow(
                                            level, left.above(height), widthDirection, width);
                            height++) {
                        if (!level.getBlockState(
                                                left.relative(widthDirection.getOpposite())
                                                        .above(height))
                                        .is(CCBlocks.SUGAR_BLOCK.get())
                                || !level.getBlockState(
                                                left.relative(widthDirection, width).above(height))
                                        .is(CCBlocks.SUGAR_BLOCK.get())) {
                            return null;
                        }
                    }

                    if (height >= 3 && height <= 21) {
                        for (int xx = 0; xx < width; xx++) {
                            if (!level.getBlockState(
                                            left.relative(widthDirection, xx).above(height))
                                    .is(CCBlocks.SUGAR_BLOCK.get())) {
                                return null;
                            }
                        }

                        return new CandyPortalFrame(left, axis, width, height);
                    } else {
                        return null;
                    }
                } else {
                    return null;
                }
            }
        }
    }

    private static boolean isCompleteEmptyRow(
            LevelAccessor level, BlockPos left, Direction widthDirection, int width) {
        for (int x = 0; x < width; x++) {
            if (!level.getBlockState(left.relative(widthDirection, x)).isAir()) {
                return false;
            }
        }

        return true;
    }

    private static boolean hasValidPortalFrame(
            LevelAccessor level, BlockPos portalPos, Axis axis, Block portalBlock) {
        Direction widthDirection = right(axis);
        BlockPos bottom = portalPos;

        for (int distanceDown = 0;
                distanceDown < 21 && isMatchingPortal(level, bottom.below(), axis, portalBlock);
                distanceDown++) {
            bottom = bottom.below();
        }

        BlockPos left = bottom;

        for (int distanceLeft = 0;
                distanceLeft < 21
                        && isMatchingPortal(
                                level,
                                left.relative(widthDirection.getOpposite()),
                                axis,
                                portalBlock);
                distanceLeft++) {
            left = left.relative(widthDirection.getOpposite());
        }

        if (!level.getBlockState(left.relative(widthDirection.getOpposite()))
                .is(CCBlocks.SUGAR_BLOCK.get())) {
            return false;
        } else {
            int width = 0;

            BlockPos cursor;
            for (cursor = left;
                    width <= 21 && isMatchingPortal(level, cursor, axis, portalBlock);
                    cursor = cursor.relative(widthDirection)) {
                width++;
            }

            if (width >= 2
                    && width <= 21
                    && level.getBlockState(cursor).is(CCBlocks.SUGAR_BLOCK.get())) {
                for (int x = 0; x < width; x++) {
                    if (!level.getBlockState(left.relative(widthDirection, x).below())
                            .is(CCBlocks.SUGAR_BLOCK.get())) {
                        return false;
                    }
                }

                int height;
                for (height = 0;
                        height <= 21
                                && isCompletePortalRow(
                                        level,
                                        left.above(height),
                                        widthDirection,
                                        width,
                                        axis,
                                        portalBlock);
                        height++) {
                    if (!level.getBlockState(
                                            left.relative(widthDirection.getOpposite())
                                                    .above(height))
                                    .is(CCBlocks.SUGAR_BLOCK.get())
                            || !level.getBlockState(
                                            left.relative(widthDirection, width).above(height))
                                    .is(CCBlocks.SUGAR_BLOCK.get())) {
                        return false;
                    }
                }

                if (height >= 3 && height <= 21) {
                    for (int xx = 0; xx < width; xx++) {
                        if (!level.getBlockState(left.relative(widthDirection, xx).above(height))
                                .is(CCBlocks.SUGAR_BLOCK.get())) {
                            return false;
                        }
                    }

                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    private static boolean isCompletePortalRow(
            LevelAccessor level,
            BlockPos left,
            Direction widthDirection,
            int width,
            Axis axis,
            Block portalBlock) {
        for (int x = 0; x < width; x++) {
            if (!isMatchingPortal(level, left.relative(widthDirection, x), axis, portalBlock)) {
                return false;
            }
        }

        return true;
    }

    private static boolean isMatchingPortal(
            LevelAccessor level, BlockPos pos, Axis axis, Block portalBlock) {
        BlockState state = level.getBlockState(pos);
        return state.is(portalBlock) && state.getValue(AXIS) == axis;
    }

    private void spawnPortal(Level level, CandyPortalFrame frame) {
        BlockState portal = this.defaultBlockState().setValue(AXIS, frame.axis());
        Direction right = right(frame.axis());

        for (int x = 0; x < frame.width(); x++) {
            for (int y = 0; y < frame.height(); y++) {
                level.setBlock(frame.origin().relative(right, x).offset(0, y, 0), portal, 3);
            }
        }
    }

    private static Direction right(Axis axis) {
        return axis == Axis.X ? Direction.EAST : Direction.SOUTH;
    }

    private static BlockPos findArrivalPos(ServerPlayer player, ServerLevel target) {
        BlockPos returnPortal =
                target.dimension() == Level.OVERWORLD ? getReturnPortal(player) : null;
        int x = returnPortal != null ? returnPortal.getX() : player.getBlockX();
        int z = returnPortal != null ? returnPortal.getZ() : player.getBlockZ();
        preloadChunks(target, x, z, 0);
        if (target.dimension() == CANDY_WORLD) {
            int y = Mth.clamp(300, target.getMinBuildHeight() + 2, target.getMaxBuildHeight() - 3);
            BlockPos arrival = new BlockPos(x, y, z);
            clearArrivalSpace(target, arrival);
            return arrival;
        } else if (returnPortal != null) {
            int y =
                    Mth.clamp(
                            returnPortal.getY() + 200,
                            target.getMinBuildHeight() + 2,
                            target.getMaxBuildHeight() - 3);
            BlockPos arrival = new BlockPos(x, y, z);
            clearArrivalSpace(target, arrival);
            return arrival;
        } else {
            BlockPos safeArrival = findSafeSurfaceArrival(player, target, x, z);
            if (safeArrival != null) {
                return safeArrival;
            } else {
                int surfaceY = target.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                int y =
                        Mth.clamp(
                                surfaceY,
                                target.getMinBuildHeight() + 2,
                                target.getMaxBuildHeight() - 3);
                BlockPos fallback = new BlockPos(x, y, z);
                prepareEmergencyArrival(target, fallback);
                return fallback;
            }
        }
    }

    private static void rememberReturnPortal(ServerPlayer player, BlockPos portalPos) {
        player.getPersistentData().putBoolean("ConfectCandyWorldReturnPortalValid", true);
        player.getPersistentData().putInt("ConfectCandyWorldReturnPortalX", portalPos.getX());
        player.getPersistentData().putInt("ConfectCandyWorldReturnPortalY", portalPos.getY());
        player.getPersistentData().putInt("ConfectCandyWorldReturnPortalZ", portalPos.getZ());
    }

    private static boolean hasReturnPortal(ServerPlayer player) {
        return player.getPersistentData().getBoolean("ConfectCandyWorldReturnPortalValid");
    }

    private static BlockPos getReturnPortal(ServerPlayer player) {
        if (!hasReturnPortal(player)) {
            return null;
        } else {
            CompoundTag data = player.getPersistentData();
            return new BlockPos(
                    data.getInt("ConfectCandyWorldReturnPortalX"),
                    data.getInt("ConfectCandyWorldReturnPortalY"),
                    data.getInt("ConfectCandyWorldReturnPortalZ"));
        }
    }

    private static BlockPos findSafeSurfaceArrival(
            ServerPlayer player, ServerLevel level, int centerX, int centerZ) {
        int minFeetY = level.getMinBuildHeight() + 1;
        int maxFeetY = level.getMaxBuildHeight() - 3;

        for (int radius = 0; radius <= 4; radius++) {
            for (int offsetX = -radius; offsetX <= radius; offsetX++) {
                for (int offsetZ = -radius; offsetZ <= radius; offsetZ++) {
                    if (radius <= 0 || Math.max(Math.abs(offsetX), Math.abs(offsetZ)) == radius) {
                        int x = centerX + offsetX;
                        int z = centerZ + offsetZ;
                        int surfaceY = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                        int startY = Mth.clamp(surfaceY - 1, minFeetY, maxFeetY);
                        int endY = Math.min(startY + 16, maxFeetY);

                        for (int y = startY; y <= endY; y++) {
                            BlockPos candidate = new BlockPos(x, y, z);
                            if (isSafeArrival(player, level, candidate)) {
                                return candidate;
                            }
                        }
                    }
                }
            }
        }

        return null;
    }

    private static boolean isSafeArrival(ServerPlayer player, ServerLevel level, BlockPos pos) {
        BlockPos floorPos = pos.below();
        if (!level.getBlockState(floorPos).isFaceSturdy(level, floorPos, Direction.UP)) {
            return false;
        } else if (level.getFluidState(pos).isEmpty()
                && level.getFluidState(pos.above()).isEmpty()) {
            AABB standingBounds =
                    player.getDimensions(Pose.STANDING)
                            .makeBoundingBox(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5)
                            .deflate(1.0E-7);
            return level.noCollision(player, standingBounds);
        } else {
            return false;
        }
    }

    private static void preloadChunks(ServerLevel level, int blockX, int blockZ, int radius) {
        int centerChunkX = Mth.floorDiv(blockX, 16);
        int centerChunkZ = Mth.floorDiv(blockZ, 16);

        for (int chunkX = centerChunkX - radius; chunkX <= centerChunkX + radius; chunkX++) {
            for (int chunkZ = centerChunkZ - radius; chunkZ <= centerChunkZ + radius; chunkZ++) {
                level.getChunk(chunkX, chunkZ);
            }
        }
    }

    private static void clearArrivalSpace(ServerLevel level, BlockPos pos) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                for (int y = 0; y < 3; y++) {
                    level.setBlock(pos.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    private static void prepareEmergencyArrival(ServerLevel level, BlockPos pos) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                level.setBlock(pos.offset(x, -1, z), Blocks.COBBLESTONE.defaultBlockState(), 2);
            }
        }

        clearArrivalSpace(level, pos);
    }
}
