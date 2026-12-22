package io.github.catsightgk.confect.world.levelgen.feature;

import com.mojang.serialization.Codec;
import io.github.catsightgk.confect.block.DungeonTeleporterBlock;
import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import io.github.catsightgk.confect.world.dungeon.DungeonResetManager;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.phys.AABB;

public class SuguardDungeonFeature extends Feature<NoneFeatureConfiguration> {
    private static final long DEBUG_DUNGEON_SEED = 1122L;
    private static final List<String> DEBUG_ROOM_NAMES =
            List.of(
                    "spawn",
                    "z_corridor",
                    "x_corridor",
                    "archer",
                    "water",
                    "barrier",
                    "jump",
                    "fall",
                    "fight",
                    "boss",
                    "boss_key_north",
                    "boss_key_south",
                    "boss_key_west");
    public static final int CLEAR_MIN_X = -132;
    public static final int CLEAR_MAX_X = 64;
    public static final int CLEAR_MIN_Y = -63;
    public static final int CLEAR_MAX_Y = 190;
    public static final int CLEAR_MIN_Z = -160;
    public static final int CLEAR_MAX_Z = 160;

    public SuguardDungeonFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public static boolean beginPrepare(ServerLevel level, BlockPos origin) {
        purgeDungeonEntities(level, origin);
        return DungeonResetManager.beginPrepareSteps(
                level, origin, -132, 64, -63, 190, -160, 160, buildSteps(level, origin));
    }

    public static boolean beginGenerate(ServerLevel level, BlockPos origin) {
        purgeDungeonEntities(level, origin);
        return DungeonResetManager.beginBuild(level, origin, buildSteps(level, origin));
    }

    private static List<Runnable> buildSteps(ServerLevel level, BlockPos origin) {
        SuguardDungeonFeature feature = new SuguardDungeonFeature(NoneFeatureConfiguration.CODEC);
        RandomSource random = RandomSource.create(level.getSeed() ^ origin.asLong());
        int x = origin.getX();
        int y = origin.getY();
        int z = origin.getZ();
        return List.of(
                () -> feature.spawnRoom(level, random, origin),
                () -> feature.zCorridor(level, x, y, z - 5),
                () -> feature.zCorridor(level, x, y, z + 13),
                () -> feature.xCorridor(level, x - 5, y, z),
                () -> feature.xCorridor(level, x + 19, y, z),
                () -> feature.bossRoom(level, random, x + 40, y - 3, z, -20, 3, 0, true),
                () -> feature.archerRoom(level, random, x, y, z - 14),
                () -> feature.zCorridor(level, x, y, z - 65),
                () -> feature.waterRoom(level, random, x, y, z - 73),
                () -> feature.zCorridor(level, x, y, z - 104),
                () -> feature.bossRoom(level, random, x, y - 3, z - 132, 0, 3, 20, false),
                () -> feature.barrierRoom(level, random, x, y, z + 14),
                () -> feature.zCorridor(level, x, y, z + 75),
                () -> feature.jumpRoom(level, random, x, y, z + 76),
                () -> feature.zCorridor(level, x, y - 53, z + 104),
                () -> feature.bossRoom(level, random, x, y - 56, z + 125, 0, 3, -20, false),
                () -> feature.fallRoom(level, random, x - 14, y, z),
                () -> feature.xCorridor(level, x - 27, y - 53, z),
                () -> feature.fightRoom(level, random, x - 36, y - 53, z),
                () -> feature.xCorridor(level, x - 77, y - 9, z),
                () -> feature.bossRoom(level, random, x - 105, y - 12, z, 20, 3, 0, false));
    }

    public static void purgeDungeonEntities(ServerLevel level, BlockPos origin) {
        AABB bounds =
                new AABB(
                        origin.getX() + -132,
                        origin.getY() + -63,
                        origin.getZ() + -160,
                        origin.getX() + 64 + 1,
                        origin.getY() + 190 + 1,
                        origin.getZ() + 160 + 1);

        for (Entity entity :
                level.getEntitiesOfClass(
                        Entity.class, bounds, entityx -> !(entityx instanceof Player))) {
            entity.discard();
        }
    }

    public static void clearDungeonInstance(ServerLevel level, BlockPos origin) {
        purgeDungeonEntities(level, origin);
        DungeonResetManager.enqueueClear(level, origin, -132, 64, -63, 190, -160, 160);
    }

    public static List<String> debugRoomNames() {
        return DEBUG_ROOM_NAMES;
    }

    public static void generateDebugDungeon(ServerLevel level, BlockPos origin) {
        List<SuguardDungeonFeature.DebugGenerationStep> steps = debugDungeonSteps(origin);

        for (SuguardDungeonFeature.DebugGenerationStep step : steps) {
            clearDebugRoom(level, step.origin(), step.room());
        }

        for (SuguardDungeonFeature.DebugGenerationStep step : steps) {
            placeDebugRoom(level, step.origin(), step.room());
        }
    }

    public static boolean generateDebugRoom(ServerLevel level, BlockPos origin, String roomName) {
        return clearDebugRoom(level, origin, roomName) && placeDebugRoom(level, origin, roomName);
    }

    public static boolean clearDebugRoom(ServerLevel level, BlockPos origin, String roomName) {
        String room = roomName.toLowerCase(Locale.ROOT);
        SuguardDungeonFeature.DebugBounds bounds = debugRoomBounds(room);
        if (bounds == null) {
            return false;
        } else {
            clearDebugRegion(level, origin, bounds);
            return true;
        }
    }

    public static boolean placeDebugRoom(ServerLevel level, BlockPos origin, String roomName) {
        String room = roomName.toLowerCase(Locale.ROOT);
        if (!DEBUG_ROOM_NAMES.contains(room)) {
            return false;
        } else {
            RandomSource random = RandomSource.create(2001L + DEBUG_ROOM_NAMES.indexOf(room));
            SuguardDungeonFeature feature =
                    new SuguardDungeonFeature(NoneFeatureConfiguration.CODEC);
            int x = origin.getX();
            int y = origin.getY();
            int z = origin.getZ();
            switch (room) {
                case "spawn":
                    feature.spawnRoom(level, random, origin);
                    break;
                case "z_corridor":
                    feature.zCorridor(level, x, y, z);
                    break;
                case "x_corridor":
                    feature.xCorridor(level, x, y, z);
                    break;
                case "archer":
                    feature.archerRoom(level, random, x, y, z);
                    break;
                case "water":
                    feature.waterRoom(level, random, x, y, z);
                    break;
                case "barrier":
                    feature.barrierRoom(level, random, x, y, z);
                    break;
                case "jump":
                    feature.jumpRoom(level, random, x, y, z);
                    break;
                case "fall":
                    feature.fallRoom(level, random, x, y, z);
                    break;
                case "fight":
                    feature.fightRoom(level, random, x, y, z);
                    break;
                case "boss":
                    feature.bossRoom(level, random, x, y, z, -20, 3, 0, true);
                    break;
                case "boss_key_north":
                    feature.bossRoom(level, random, x, y, z, 0, 3, 20, false);
                    break;
                case "boss_key_south":
                    feature.bossRoom(level, random, x, y, z, 0, 3, -20, false);
                    break;
                case "boss_key_west":
                    feature.bossRoom(level, random, x, y, z, 20, 3, 0, false);
                    break;
                default:
                    return false;
            }

            return true;
        }
    }

    public static List<SuguardDungeonFeature.DebugGenerationStep> debugDungeonSteps(
            BlockPos origin) {
        int x = origin.getX();
        int y = origin.getY();
        int z = origin.getZ();
        return List.of(
                new SuguardDungeonFeature.DebugGenerationStep("spawn", origin),
                new SuguardDungeonFeature.DebugGenerationStep(
                        "z_corridor", new BlockPos(x, y, z - 5)),
                new SuguardDungeonFeature.DebugGenerationStep(
                        "z_corridor", new BlockPos(x, y, z + 13)),
                new SuguardDungeonFeature.DebugGenerationStep(
                        "x_corridor", new BlockPos(x - 5, y, z)),
                new SuguardDungeonFeature.DebugGenerationStep(
                        "x_corridor", new BlockPos(x + 19, y, z)),
                new SuguardDungeonFeature.DebugGenerationStep(
                        "boss", new BlockPos(x + 40, y - 3, z)),
                new SuguardDungeonFeature.DebugGenerationStep("archer", new BlockPos(x, y, z - 14)),
                new SuguardDungeonFeature.DebugGenerationStep(
                        "z_corridor", new BlockPos(x, y, z - 65)),
                new SuguardDungeonFeature.DebugGenerationStep("water", new BlockPos(x, y, z - 73)),
                new SuguardDungeonFeature.DebugGenerationStep(
                        "z_corridor", new BlockPos(x, y, z - 104)),
                new SuguardDungeonFeature.DebugGenerationStep(
                        "boss_key_north", new BlockPos(x, y - 3, z - 132)),
                new SuguardDungeonFeature.DebugGenerationStep(
                        "barrier", new BlockPos(x, y, z + 14)),
                new SuguardDungeonFeature.DebugGenerationStep(
                        "z_corridor", new BlockPos(x, y, z + 75)),
                new SuguardDungeonFeature.DebugGenerationStep("jump", new BlockPos(x, y, z + 76)),
                new SuguardDungeonFeature.DebugGenerationStep(
                        "z_corridor", new BlockPos(x, y - 53, z + 104)),
                new SuguardDungeonFeature.DebugGenerationStep(
                        "boss_key_south", new BlockPos(x, y - 56, z + 125)),
                new SuguardDungeonFeature.DebugGenerationStep("fall", new BlockPos(x - 14, y, z)),
                new SuguardDungeonFeature.DebugGenerationStep(
                        "x_corridor", new BlockPos(x - 27, y - 53, z)),
                new SuguardDungeonFeature.DebugGenerationStep(
                        "fight", new BlockPos(x - 36, y - 53, z)),
                new SuguardDungeonFeature.DebugGenerationStep(
                        "x_corridor", new BlockPos(x - 77, y - 9, z)),
                new SuguardDungeonFeature.DebugGenerationStep(
                        "boss_key_west", new BlockPos(x - 105, y - 12, z)));
    }

    private static SuguardDungeonFeature.DebugBounds debugRoomBounds(String room) {
        return switch (room) {
            case "spawn" -> new SuguardDungeonFeature.DebugBounds(-4, 0, -4, 10, 6, 4);
            case "z_corridor" -> new SuguardDungeonFeature.DebugBounds(-1, -1, -8, 3, 4, 0);
            case "x_corridor" -> new SuguardDungeonFeature.DebugBounds(-8, -1, -1, 0, 4, 3);
            case "archer" -> new SuguardDungeonFeature.DebugBounds(-10, -20, -50, 10, 10, 0);
            case "water" -> new SuguardDungeonFeature.DebugBounds(-5, -2, -30, 5, 5, 0);
            case "barrier" -> new SuguardDungeonFeature.DebugBounds(-11, -18, 0, 11, 10, 53);
            case "jump" -> new SuguardDungeonFeature.DebugBounds(-4, -54, 0, 4, 187, 19);
            case "fall" -> new SuguardDungeonFeature.DebugBounds(-15, -54, -4, 0, 186, 4);
            case "fight" -> new SuguardDungeonFeature.DebugBounds(-40, -10, -21, 1, 60, 21);
            case "boss", "boss_key_north", "boss_key_south", "boss_key_west" ->
                    new SuguardDungeonFeature.DebugBounds(-21, -2, -21, 21, 36, 21);
            default -> null;
        };
    }

    public static void generateDebugShowcase(ServerLevel level, BlockPos origin) {
        RandomSource random = RandomSource.create(1122L);
        clearArea(level, origin, -145, 430, -70, 200, -175, 305);
        SuguardDungeonFeature feature = new SuguardDungeonFeature(NoneFeatureConfiguration.CODEC);
        feature.legacyDungeon(level, random, origin);
        int x = origin.getX() + 165;
        int y = origin.getY();
        int z = origin.getZ();
        feature.spawnRoom(level, RandomSource.create(2001L), new BlockPos(x, y, z));
        feature.zCorridor(level, x + 28, y, z);
        feature.xCorridor(level, x + 56, y, z);
        feature.archerRoom(level, RandomSource.create(2002L), x + 105, y, z + 60);
        feature.waterRoom(level, RandomSource.create(2003L), x + 145, y, z + 40);
        feature.barrierRoom(level, RandomSource.create(2004L), x + 185, y, z);
        feature.jumpRoom(level, RandomSource.create(2005L), x + 225, y, z);
        feature.fallRoom(level, RandomSource.create(2006L), x + 275, y, z);
        feature.fightRoom(level, RandomSource.create(2007L), x + 335, y, z);
        feature.bossRoom(level, RandomSource.create(2008L), x + 395, y - 3, z, -20, 3, 0, true);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        this.legacyDungeon(context.level(), context.random(), context.origin());
        return true;
    }

    private void legacyDungeon(WorldGenLevel level, RandomSource random, BlockPos origin) {
        int x = origin.getX();
        int y = origin.getY();
        int z = origin.getZ();
        this.spawnRoom(level, random, origin);
        this.zCorridor(level, x, y, z - 5);
        this.zCorridor(level, x, y, z + 13);
        this.xCorridor(level, x - 5, y, z);
        this.xCorridor(level, x + 19, y, z);
        this.bossRoom(level, random, x + 40, y - 3, z, -20, 3, 0, true);
        this.archerRoom(level, random, x, y, z - 14);
        this.zCorridor(level, x, y, z - 65);
        this.waterRoom(level, random, x, y, z - 73);
        this.zCorridor(level, x, y, z - 104);
        this.bossRoom(level, random, x, y - 3, z - 132, 0, 3, 20, false);
        this.barrierRoom(level, random, x, y, z + 14);
        this.zCorridor(level, x, y, z + 75);
        this.jumpRoom(level, random, x, y, z + 76);
        this.zCorridor(level, x, y - 53, z + 104);
        this.bossRoom(level, random, x, y - 56, z + 125, 0, 3, -20, false);
        this.fallRoom(level, random, x - 14, y, z);
        this.xCorridor(level, x - 27, y - 53, z);
        this.fightRoom(level, random, x - 36, y - 53, z);
        this.xCorridor(level, x - 77, y - 9, z);
        this.bossRoom(level, random, x - 105, y - 12, z, 20, 3, 0, false);
    }

    private void spawnRoom(WorldGenLevel level, RandomSource random, BlockPos pos) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        this.checkerBox(level, x - 4, y, z - 4, x + 4, y, z + 4, this.caramel(), this.honeyLamp());
        set(level, x, y, z, this.caramel());
        set(level, x, y + 1, z, this.suguardTeleporter(DungeonTeleporterBlock.PortalRole.ENTRY));
        this.pillar(level, x - 3, y + 1, z - 3);
        this.pillar(level, x + 3, y + 1, z - 3);
        this.pillar(level, x + 3, y + 1, z + 3);
        this.pillar(level, x - 3, y + 1, z + 3);
        this.wallBox(level, x - 4, y + 1, z - 4, x + 4, y + 3, z + 4, this.caramelBrick());
        this.wallBox(level, x - 3, y + 4, z - 3, x + 3, y + 4, z + 3, this.chocolate());
        this.wallBox(level, x - 2, y + 5, z - 2, x + 2, y + 5, z + 2, this.caramel());
        set(level, x - 2, y + 4, z - 2, this.chocolate());
        set(level, x + 2, y + 4, z - 2, this.chocolate());
        set(level, x + 2, y + 4, z + 2, this.chocolate());
        set(level, x - 2, y + 4, z + 2, this.chocolate());
        set(level, x - 1, y + 5, z - 1, this.caramel());
        set(level, x + 1, y + 5, z - 1, this.caramel());
        set(level, x + 1, y + 5, z + 1, this.caramel());
        set(level, x - 1, y + 5, z + 1, this.caramel());
        this.box(level, x - 1, y + 6, z - 1, x + 1, y + 6, z + 1, this.honeyLamp());
        this.box(
                level,
                x - 4,
                y + 1,
                z,
                x - 4,
                y + 2,
                z,
                CCBlocks.SUGUARD_SENTRY_KEY_HOLE.get().defaultBlockState());
        this.box(
                level,
                x,
                y + 1,
                z + 4,
                x,
                y + 2,
                z + 4,
                CCBlocks.SUGUARD_SENTRY_KEY_HOLE.get().defaultBlockState());
        this.box(
                level,
                x,
                y + 1,
                z - 4,
                x,
                y + 2,
                z - 4,
                CCBlocks.SUGUARD_SENTRY_KEY_HOLE.get().defaultBlockState());
        this.box(
                level,
                x + 4,
                y + 1,
                z,
                x + 4,
                y + 2,
                z,
                CCBlocks.SUGUARD_BOSS_KEY_HOLE.get().defaultBlockState());
        this.box(
                level,
                x + 6,
                y + 1,
                z,
                x + 6,
                y + 2,
                z,
                CCBlocks.SUGUARD_BOSS_KEY_HOLE.get().defaultBlockState());
        this.box(
                level,
                x + 8,
                y + 1,
                z,
                x + 8,
                y + 2,
                z,
                CCBlocks.SUGUARD_BOSS_KEY_HOLE.get().defaultBlockState());
        this.box(
                level,
                x + 10,
                y + 1,
                z,
                x + 10,
                y + 2,
                z,
                CCBlocks.SUGUARD_SENTRY_KEY_HOLE.get().defaultBlockState());
        this.checkerBox(level, x + 5, y, z, x + 10, y, z, this.caramel(), this.honeyLamp());
        this.checkerBox(
                level, x + 5, y + 3, z - 1, x + 10, y + 3, z + 1, this.caramel(), this.chocolate());
        this.box(level, x + 5, y + 1, z + 1, x + 10, y + 2, z + 1, this.caramelBrick());
        this.box(level, x + 5, y + 1, z - 1, x + 10, y + 2, z - 1, this.caramelBrick());
        int r = random.nextInt(3);
        if (r == 0) {
            this.box(level, x - 4, y + 1, z, x - 4, y + 2, z, Blocks.AIR.defaultBlockState());
        } else if (r == 1) {
            this.box(level, x, y + 1, z + 4, x, y + 2, z + 4, Blocks.AIR.defaultBlockState());
        } else {
            this.box(level, x, y + 1, z - 4, x, y + 2, z - 4, Blocks.AIR.defaultBlockState());
        }
    }

    private void zCorridor(WorldGenLevel level, int x, int y, int z) {
        this.box(level, x - 1, y, z - 8, x + 1, y, z, this.chocolate());
        this.box(level, x - 1, y + 4, z - 8, x + 1, y + 4, z, this.chocolate());
        this.box(level, x - 1, y + 1, z - 8, x - 1, y + 3, z, this.stair(Direction.WEST, false));
        this.box(level, x + 1, y + 1, z - 8, x + 1, y + 3, z, this.stair(Direction.EAST, false));
        this.box(level, x - 1, y + 1, z - 4, x, y + 3, z - 4, this.caramel());
        this.box(level, x + 1, y + 1, z - 4, x + 1, y + 2, z - 4, Blocks.AIR.defaultBlockState());
        set(level, x + 3, y, z - 4, this.chocolate());
        set(level, x + 3, y + 1, z - 4, Blocks.REDSTONE_TORCH.defaultBlockState());
        set(level, x + 3, y + 2, z - 4, this.chocolate());
        this.redstone(level, x + 1, y, z - 5);
        this.redstone(level, x + 1, y, z - 4);
        this.redstone(level, x + 1, y, z - 3);
        this.redstone(level, x + 2, y, z - 4);
        this.box(
                level, x + 2, y + 1, z - 4, x + 2, y + 2, z - 4, this.stickyPiston(Direction.WEST));
        this.box(level, x + 1, y + 1, z - 3, x + 1, y + 3, z - 3, this.caramel());
        this.box(level, x + 1, y + 1, z - 5, x + 1, y + 3, z - 5, this.caramel());
        this.box(level, x - 1, y + 1, z - 3, x - 1, y + 3, z - 3, this.caramel());
        this.box(level, x - 1, y + 1, z - 5, x - 1, y + 3, z - 5, this.caramel());
        set(level, x, y + 1, z - 3, this.pressurePlate());
        set(level, x, y + 1, z - 5, this.pressurePlate());
        this.zDoor(level, x, y + 1, z);
        this.zDoor(level, x, y + 1, z - 8);
    }

    private void xCorridor(WorldGenLevel level, int x, int y, int z) {
        this.box(level, x - 8, y, z - 1, x, y, z + 1, this.chocolate());
        this.box(level, x - 8, y + 4, z - 1, x, y + 4, z + 1, this.chocolate());
        this.box(level, x - 8, y + 1, z - 1, x, y + 3, z - 1, this.stair(Direction.NORTH, false));
        this.box(level, x - 8, y + 1, z + 1, x, y + 3, z + 1, this.stair(Direction.SOUTH, false));
        this.box(level, x - 4, y + 1, z - 1, x - 4, y + 3, z, this.caramel());
        this.box(level, x - 4, y + 1, z + 1, x - 4, y + 2, z + 1, Blocks.AIR.defaultBlockState());
        set(level, x - 4, y, z + 3, this.chocolate());
        set(level, x - 4, y + 1, z + 3, Blocks.REDSTONE_TORCH.defaultBlockState());
        set(level, x - 4, y + 2, z + 3, this.chocolate());
        this.redstone(level, x - 5, y, z + 1);
        this.redstone(level, x - 4, y, z + 1);
        this.redstone(level, x - 3, y, z + 1);
        this.redstone(level, x - 4, y, z + 2);
        this.box(
                level,
                x - 4,
                y + 1,
                z + 2,
                x - 4,
                y + 2,
                z + 2,
                this.stickyPiston(Direction.NORTH));
        this.box(level, x - 3, y + 1, z + 1, x - 3, y + 3, z + 1, this.caramel());
        this.box(level, x - 5, y + 1, z + 1, x - 5, y + 3, z + 1, this.caramel());
        this.box(level, x - 3, y + 1, z - 1, x - 3, y + 3, z - 1, this.caramel());
        this.box(level, x - 5, y + 1, z - 1, x - 5, y + 3, z - 1, this.caramel());
        set(level, x - 3, y + 1, z, this.pressurePlate());
        set(level, x - 5, y + 1, z, this.pressurePlate());
        this.xDoor(level, x, y + 1, z);
        this.xDoor(level, x - 8, y + 1, z);
    }

    private void archerRoom(WorldGenLevel level, RandomSource random, int x, int y, int z) {
        this.hollowBox(
                level,
                x - 10,
                y - 20,
                z - 50,
                x + 10,
                y + 10,
                z,
                this.fastCheckerPattern(
                        this.nougat(), this.caramel(), this.nougat(), this.honeyLamp()));
        this.box(
                level,
                x - 9,
                y - 19,
                z - 49,
                x + 9,
                y - 19,
                z - 1,
                (px, py, pz) ->
                        random.nextFloat() < 0.85F
                                ? CCBlocks.GRENADINE.get().defaultBlockState()
                                : this.nougat());

        for (int dz = 1; dz > -50; dz--) {
            int floorY = y - 12 - (int) (Math.sin(dz / 49.0 * Math.PI) * 9.0);
            this.box(
                    level,
                    x,
                    floorY,
                    z + dz,
                    x,
                    y - 1,
                    z + dz,
                    this.fastCheckerPattern(
                            this.nougat(), this.caramel(), this.nougat(), this.honeyLamp()));
            set(level, x, floorY - 1, z + dz, this.caramel());
        }

        this.box(level, x, y, z - 49, x, y, z - 1, this.caramel());

        for (int dz = 2; dz > -50; dz -= 2) {
            int offset = (int) (Math.sin(dz / 4.0F) * 3.0);
            int offset2 = offset / 2;
            this.archerTower(level, x + 5 + offset, y + offset2, z + dz);
            this.archerTower(level, x - 8 + (3 - offset), y + offset2, z + dz);
        }

        this.zDoor(level, x, y + 1, z);
        this.zDoor(level, x, y + 1, z - 50);
        this.box(
                level,
                x - 1,
                y - 18,
                z - 1,
                x - 1,
                y + 1,
                z - 1,
                CCBlocks.MARSHMALLOW_LADDER
                        .get()
                        .defaultBlockState()
                        .setValue(LadderBlock.FACING, Direction.NORTH));
        this.setSpawner(level, x, y - 17, z - 25, CCEntityTypes.SUGUARD.get());
        this.keyChest(level, x + 2, y - 18, z - 44, CCItems.SUGUARD_SENTRY_KEY.get());
    }

    private void waterRoom(WorldGenLevel level, RandomSource random, int x, int y, int z) {
        this.hollowBox(
                level,
                x - 5,
                y - 2,
                z - 30,
                x + 5,
                y + 5,
                z,
                this.fastCheckerPattern(this.honeyLamp(), this.honeyBlock()));
        this.box(
                level,
                x - 4,
                y - 1,
                z - 29,
                x + 4,
                y + 4,
                z - 1,
                CCBlocks.GRENADINE.get().defaultBlockState());
        this.zDoor(level, x, y + 1, z);
        this.box(level, x, y + 3, z, x, y + 4, z, this.chocolate());
        this.box(level, x, y, z, x, y - 1, z, this.chocolate());
        this.placeMarshmallowDoor(level, x, y + 1, z, Direction.SOUTH);
        this.zDoor(level, x, y + 1, z - 30);
        this.box(level, x, y + 3, z - 30, x, y + 4, z - 30, this.chocolate());
        this.box(level, x, y, z - 30, x, y - 1, z - 30, this.chocolate());
        this.placeMarshmallowDoor(level, x, y + 1, z - 30, Direction.NORTH);

        for (int dz = 0; dz >= -25; dz -= 5) {
            this.box(level, x - 4, y - 1, z + dz - 2, x + 4, y + 4, z + dz - 2, this.honeyLamp());
            int rx = x + random.nextInt(8) - 4;
            int ry = y + random.nextInt(5) - 1;
            this.box(
                    level,
                    rx,
                    ry,
                    z + dz - 2,
                    rx + 1,
                    ry + 1,
                    z + dz - 2,
                    Blocks.AIR.defaultBlockState());
            if (dz != 0 && dz != -25) {
                this.box(
                        level,
                        x - 4,
                        y + 4,
                        z + dz - 7,
                        x + 4,
                        y + 4,
                        z + dz - 3,
                        Blocks.AIR.defaultBlockState());
            }
        }

        this.keyChest(level, x + 3, y + 1, z - 27, CCItems.SUGUARD_SENTRY_KEY.get());
    }

    private void barrierRoom(WorldGenLevel level, RandomSource random, int x, int y, int z) {
        this.hollowBox(
                level,
                x - 11,
                y - 18,
                z,
                x + 11,
                y + 10,
                z + 52,
                this.yFastCheckerPattern(this.chocolate(), this.cobble()));
        this.wallBox(
                level,
                x - 11,
                y + 2,
                z,
                x + 11,
                y + 2,
                z + 52,
                this.fastCheckerPattern(this.chocolate(), this.honeyLamp()));
        this.box(
                level,
                x - 10,
                y - 17,
                z + 1,
                x + 10,
                y - 7,
                z + 51,
                CCBlocks.GRENADINE.get().defaultBlockState());

        for (int dx = -9; dx < 10; dx++) {
            for (int dz = 1; dz < 52; dz++) {
                if (random.nextFloat() < 0.2F) {
                    this.spikesPillar(level, random, x + dx, y - 12, z + dz);
                }

                this.box(
                        level,
                        x + dx,
                        y - 17,
                        z + dz,
                        x + dx,
                        y - 17 + random.nextInt(3),
                        z + dz,
                        this.chocolate());
            }
        }

        this.box(level, x - 10, y, z + 1, x + 10, y, z + 1, this.caramel());
        this.box(level, x - 10, y, z + 51, x + 10, y, z + 51, this.caramel());
        this.box(level, x + 10, y - 6, z + 51, x + 10, y - 1, z + 51, this.ladder(Direction.NORTH));
        this.box(level, x + 10, y - 6, z + 1, x + 10, y, z + 1, this.ladder(Direction.SOUTH));
        set(level, x + 10, y, z + 52, Blocks.AIR.defaultBlockState());
        set(level, x + 10, y, z + 53, this.stickyPiston(Direction.NORTH));
        set(
                level,
                x + 10,
                y + 2,
                z + 51,
                Blocks.LEVER
                        .defaultBlockState()
                        .setValue(LeverBlock.FACE, AttachFace.WALL)
                        .setValue(LeverBlock.FACING, Direction.NORTH)
                        .setValue(LeverBlock.POWERED, false));
        set(level, x + 10, y + 2, z + 53, this.wallRedstoneTorch(Direction.SOUTH));
        this.barrierPath(level, random, x, y, z);
        this.zDoor(level, x, y + 1, z);
        this.zDoor(level, x, y + 1, z + 52);
        this.keyChest(level, x - 8, y + 1, z + 49, CCItems.SUGUARD_SENTRY_KEY.get());
    }

    private void jumpRoom(WorldGenLevel level, RandomSource random, int x, int y, int z) {
        int verticalOffset = y - 64;
        this.hollowBox(
                level,
                x - 1,
                10 + verticalOffset,
                z,
                x + 1,
                y + 4,
                z + 2,
                this.fastCheckerPattern(this.caramelBrick(), this.honeyLamp()));
        this.box(level, x, y + 1, z, x, y + 3, z, Blocks.AIR.defaultBlockState());
        this.hollowBox(
                level,
                x - 1,
                11 + verticalOffset,
                z + 2,
                x + 1,
                14 + verticalOffset,
                z + 4,
                this.caramelBrick());
        this.hollowBox(
                level,
                x - 4,
                10 + verticalOffset,
                z + 3,
                x + 4,
                251 + verticalOffset,
                z + 11,
                this.caramelBrick());
        this.hollowBox(
                level,
                x - 3,
                11 + verticalOffset,
                z + 4,
                x + 3,
                250 + verticalOffset,
                z + 10,
                this.jumpWallPattern());
        this.jellyColumn(
                level, x - 2, 11 + verticalOffset, z + 5, 250 + verticalOffset, -verticalOffset);
        this.jellyColumn(
                level, x + 2, 11 + verticalOffset, z + 5, 250 + verticalOffset, 1 - verticalOffset);
        this.jellyColumn(
                level, x - 2, 11 + verticalOffset, z + 9, 250 + verticalOffset, 2 - verticalOffset);
        this.jellyColumn(
                level, x + 2, 11 + verticalOffset, z + 9, 250 + verticalOffset, 7 - verticalOffset);
        this.box(
                level,
                x - 2,
                11 + verticalOffset,
                z + 5,
                x + 2,
                11 + verticalOffset,
                z + 9,
                CCBlocks.YELLOW_TRAMPOJELLY.get().defaultBlockState());
        this.box(
                level,
                x,
                11 + verticalOffset,
                z + 1,
                x,
                11 + verticalOffset,
                z + 4,
                CCBlocks.JELLY_SHOCK_ABSORBER.get().defaultBlockState());
        int lastX2 = -1;
        int lastZ2 = -1;
        int yy = 15 + verticalOffset;

        while (yy < 240 + verticalOffset) {
            int x2;
            int z2;
            do {
                boolean edge = random.nextBoolean();
                x2 = edge ? random.nextInt(5) : random.nextInt(3) + 1;
                z2 = edge ? random.nextInt(3) + 1 : random.nextInt(5);
            } while (lastX2 == x2 && lastZ2 == z2);

            lastX2 = x2;
            lastZ2 = z2;
            BlockState pad = this.jumpPad(random, yy - verticalOffset);
            set(level, x - 2 + x2, yy, z + 5 + z2, pad);
            if (pad.is(CCBlocks.RED_TRAMPOJELLY.get())) {
                yy += 55;
            } else if (pad.is(CCBlocks.TRAMPOJELLY.get())) {
                yy += 15;
            } else {
                yy += 4;
            }
        }

        for (int platformY = 235 + verticalOffset;
                platformY > 20 + verticalOffset;
                platformY -= random.nextInt(3) + 3) {
            for (int i = 0; i < random.nextInt(8) + 2; i++) {
                boolean edge = random.nextBoolean();
                int x2x = edge ? random.nextInt(5) : random.nextInt(3) + 1;
                int z2x = edge ? random.nextInt(3) + 1 : random.nextInt(5);
                set(
                        level,
                        x - 2 + x2x,
                        platformY,
                        z + 13 + z2x,
                        CCBlocks.RED_TRAMPOJELLY.get().defaultBlockState());
            }
        }

        this.hollowBox(
                level,
                x - 4,
                10 + verticalOffset,
                z + 11,
                x + 4,
                251 + verticalOffset,
                z + 19,
                this.caramelBrick());
        this.hollowBox(
                level,
                x - 3,
                11 + verticalOffset,
                z + 12,
                x + 3,
                250 + verticalOffset,
                z + 18,
                this.jumpWallPattern());
        this.jellyColumn(
                level, x - 2, 11 + verticalOffset, z + 13, 250 + verticalOffset, -verticalOffset);
        this.jellyColumn(
                level,
                x + 2,
                11 + verticalOffset,
                z + 13,
                250 + verticalOffset,
                1 - verticalOffset);
        this.jellyColumn(
                level,
                x - 2,
                11 + verticalOffset,
                z + 17,
                250 + verticalOffset,
                2 - verticalOffset);
        this.jellyColumn(
                level,
                x + 2,
                11 + verticalOffset,
                z + 17,
                250 + verticalOffset,
                7 - verticalOffset);
        this.box(
                level,
                x - 2,
                11 + verticalOffset,
                z + 13,
                x + 2,
                11 + verticalOffset,
                z + 18,
                CCBlocks.JELLY_SHOCK_ABSORBER.get().defaultBlockState());
        this.box(
                level,
                x,
                12 + verticalOffset,
                z + 2,
                x,
                13 + verticalOffset,
                z + 4,
                Blocks.AIR.defaultBlockState());
        this.box(
                level,
                x - 1,
                240 + verticalOffset,
                z + 9,
                x + 1,
                249 + verticalOffset,
                z + 12,
                Blocks.AIR.defaultBlockState());
        this.zPipe(
                level,
                x - 1,
                239 + verticalOffset,
                z + 11,
                x + 1,
                249 + verticalOffset,
                z + 11,
                this.jumpWallPattern());
        this.box(
                level,
                x - 1,
                239 + verticalOffset,
                z + 10,
                x + 1,
                239 + verticalOffset,
                z + 12,
                CCBlocks.JELLY_SHOCK_ABSORBER.get().defaultBlockState());
        this.box(
                level,
                x - 4,
                250 + verticalOffset,
                z + 3,
                x + 4,
                251 + verticalOffset,
                z + 19,
                this.caramelBrick());
        this.box(
                level,
                x - 3,
                250 + verticalOffset,
                z + 4,
                x + 3,
                250 + verticalOffset,
                z + 18,
                this.jumpWallPattern());
        this.box(
                level,
                x - 4,
                251 + verticalOffset,
                z + 3,
                x + 4,
                251 + verticalOffset,
                z + 19,
                this.caramelBrick());
        this.box(
                level,
                x - 3,
                244 + verticalOffset,
                z + 11,
                x + 3,
                249 + verticalOffset,
                z + 11,
                Blocks.AIR.defaultBlockState());
        this.box(
                level,
                x,
                12 + verticalOffset,
                z + 17,
                x,
                14 + verticalOffset,
                z + 19,
                Blocks.AIR.defaultBlockState());
        this.keyChest(level, x + 3, 12 + verticalOffset, z + 17, CCItems.SUGUARD_SENTRY_KEY.get());
    }

    private void fallRoom(WorldGenLevel level, RandomSource random, int x, int y, int z) {
        int verticalOffset = y - 64;
        this.hollowBox(
                level,
                x - 3,
                y,
                z - 1,
                x,
                250 + verticalOffset,
                z + 1,
                this.fastCheckerPattern(
                        this.chocolate(), this.cobble(), this.chocolate(), this.honeyLamp()));
        set(level, x - 2, y, z, CCBlocks.RED_TRAMPOJELLY.get().defaultBlockState());
        set(level, x - 1, y + 59, z, CCBlocks.RED_TRAMPOJELLY.get().defaultBlockState());
        set(level, x - 2, y + 116, z, CCBlocks.RED_TRAMPOJELLY.get().defaultBlockState());
        set(level, x - 1, y + 166, z, CCBlocks.TRAMPOJELLY.get().defaultBlockState());
        set(level, x - 2, y - 1, z, this.chocolate());
        set(
                level,
                x - 1,
                246 + verticalOffset,
                z,
                Blocks.OAK_WALL_SIGN
                        .defaultBlockState()
                        .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
        set(
                level,
                x - 2,
                246 + verticalOffset,
                z,
                Blocks.OAK_WALL_SIGN
                        .defaultBlockState()
                        .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
        this.box(level, x, y + 1, z, x, y + 2, z, Blocks.AIR.defaultBlockState());
        int sx = x - 4;
        this.hollowBox(
                level,
                sx - 8,
                10 + verticalOffset,
                z - 4,
                sx,
                250 + verticalOffset,
                z + 4,
                this.yCheckerPattern(this.chocolate(), this.cobble(), this.honeyLamp()));
        this.box(
                level,
                sx - 7,
                11 + verticalOffset,
                z - 3,
                sx - 1,
                11 + verticalOffset,
                z + 3,
                CCBlocks.GRENADINE.get().defaultBlockState());
        this.box(
                level,
                sx - 1,
                10 + verticalOffset,
                z - 3,
                sx - 1,
                249 + verticalOffset,
                z - 3,
                this.yCheckerPattern(this.chocolate(), this.cobble(), this.honeyLamp()));
        this.box(
                level,
                sx - 1,
                10 + verticalOffset,
                z + 3,
                sx - 1,
                249 + verticalOffset,
                z + 3,
                this.yCheckerPattern(this.chocolate(), this.cobble(), this.honeyLamp()));
        this.box(
                level,
                sx - 7,
                10 + verticalOffset,
                z - 3,
                sx - 7,
                249 + verticalOffset,
                z - 3,
                this.yCheckerPattern(this.chocolate(), this.cobble(), this.honeyLamp()));
        this.box(
                level,
                sx - 7,
                10 + verticalOffset,
                z + 3,
                sx - 7,
                249 + verticalOffset,
                z + 3,
                this.yCheckerPattern(this.chocolate(), this.cobble(), this.honeyLamp()));
        this.box(
                level,
                sx,
                244 + verticalOffset,
                z - 1,
                sx + 1,
                249 + verticalOffset,
                z + 1,
                Blocks.AIR.defaultBlockState());
        this.box(
                level,
                x - 3,
                250 + verticalOffset,
                z - 1,
                x,
                250 + verticalOffset,
                z + 1,
                this.fastCheckerPattern(
                        this.chocolate(), this.cobble(), this.chocolate(), this.honeyLamp()));
        this.box(
                level,
                sx - 8,
                250 + verticalOffset,
                z - 4,
                sx,
                250 + verticalOffset,
                z + 4,
                this.yCheckerPattern(this.chocolate(), this.cobble(), this.honeyLamp()));

        for (int yy = 230 + verticalOffset; yy > 13 + verticalOffset; yy -= 8) {
            if (random.nextBoolean()) {
                int ox = random.nextInt(6);
                this.box(
                        level,
                        sx - 1 - ox,
                        yy,
                        z - 3,
                        sx - 1 - ox,
                        yy,
                        z + 3,
                        (px, py, pz) ->
                                random.nextBoolean()
                                        ? CCBlocks.JAW_BREAKER_LIGHT.get().defaultBlockState()
                                        : CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
            } else {
                int oz = random.nextInt(6);
                this.box(
                        level,
                        sx - 7,
                        yy,
                        z - 2 + oz,
                        sx - 1,
                        yy,
                        z - 2 + oz,
                        (px, py, pz) ->
                                random.nextBoolean()
                                        ? CCBlocks.JAW_BREAKER_LIGHT.get().defaultBlockState()
                                        : CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
            }
        }

        this.box(
                level,
                sx - 8,
                12 + verticalOffset,
                z,
                sx - 8,
                14 + verticalOffset,
                z,
                Blocks.AIR.defaultBlockState());
        this.keyChest(level, sx - 7, 12 + verticalOffset, z + 3, CCItems.SUGUARD_SENTRY_KEY.get());
    }

    private void fightRoom(WorldGenLevel level, RandomSource random, int x, int y, int z) {
        int verticalOffset = y - 11;
        BlockState licorice = CCBlocks.LICORICE_BLOCK.get().defaultBlockState();
        BlockState licoriceBrick = CCBlocks.LICORICE_BRICK.get().defaultBlockState();
        this.cylinder(level, x - 20, 1 + verticalOffset, z, 20, 1, licoriceBrick);
        this.cylinder(
                level,
                x - 20,
                2 + verticalOffset,
                z,
                20,
                10,
                CCBlocks.GRENADINE.get().defaultBlockState());
        this.hollowCylinder(
                level,
                x - 20,
                2 + verticalOffset,
                z,
                20,
                70,
                this.yFastCheckerPattern(
                        licorice, licoriceBrick, this.caramelBrick(), this.honeyLamp()));
        this.cylinder(level, x - 20, 70 + verticalOffset, z, 20, 1, licoriceBrick);
        this.hollowCylinder(
                level,
                x - 20,
                2 + verticalOffset,
                z,
                5,
                70,
                this.yFastCheckerPattern(licorice, licoriceBrick));
        this.cylinder(
                level,
                x - 20,
                9 + verticalOffset,
                z,
                15,
                3,
                this.checkerPattern(this.caramel(), this.nougat()));
        this.cylinder(
                level,
                x - 20,
                9 + verticalOffset,
                z,
                15,
                3,
                true,
                this.yFastCheckerPattern(licorice, licoriceBrick).offset(1));
        this.cylinder(
                level,
                x - 20,
                30 + verticalOffset,
                z,
                15,
                3,
                this.checkerPattern(this.caramel(), this.nougat()));
        this.cylinder(
                level,
                x - 20,
                30 + verticalOffset,
                z,
                15,
                3,
                true,
                this.yFastCheckerPattern(licorice, licoriceBrick).offset(2));
        this.cylinder(
                level,
                x - 20,
                51 + verticalOffset,
                z,
                15,
                3,
                this.checkerPattern(this.caramel(), this.nougat()));
        this.cylinder(
                level,
                x - 20,
                51 + verticalOffset,
                z,
                15,
                3,
                true,
                this.yFastCheckerPattern(licorice, licoriceBrick).offset(1));
        this.box(
                level,
                x - 39,
                52 + verticalOffset,
                z,
                x - 39,
                55 + verticalOffset,
                z,
                CCBlocks.MARSHMALLOW_LADDER
                        .get()
                        .defaultBlockState()
                        .setValue(LadderBlock.FACING, Direction.EAST));
        this.box(
                level,
                x,
                12 + verticalOffset,
                z,
                x,
                14 + verticalOffset,
                z,
                Blocks.AIR.defaultBlockState());
        this.box(
                level,
                x - 40,
                56 + verticalOffset,
                z,
                x - 40,
                58 + verticalOffset,
                z,
                Blocks.AIR.defaultBlockState());
        this.fightPillarLayer(level, x, y, z, 0);
        this.fightPillarLayer(level, x, y, z, 21);
        this.fightPillarLayer(level, x, y, z, 42);
        this.keyChest(level, x - 38, 56 + verticalOffset, z, CCItems.SUGUARD_BOSS_KEY.get());
    }

    private void fightPillarLayer(WorldGenLevel level, int x, int y, int z, int yOffset) {
        int verticalOffset = y - 11;
        this.setSpawner(
                level, x - 32, 12 + verticalOffset + yOffset, z, CCEntityTypes.SUGUARD.get());
        this.setSpawner(
                level, x - 8, 12 + verticalOffset + yOffset, z, CCEntityTypes.SUGUARD.get());
        this.setSpawner(
                level, x - 20, 12 + verticalOffset + yOffset, z + 12, CCEntityTypes.SUGUARD.get());
        this.setSpawner(
                level, x - 20, 12 + verticalOffset + yOffset, z - 12, CCEntityTypes.SUGUARD.get());
        this.setSpawner(
                level, x - 28, 12 + verticalOffset + yOffset, z + 8, CCEntityTypes.SUGUARD.get());
        this.setSpawner(
                level, x - 28, 12 + verticalOffset + yOffset, z - 8, CCEntityTypes.SUGUARD.get());
        this.setSpawner(
                level, x - 12, 12 + verticalOffset + yOffset, z + 8, CCEntityTypes.SUGUARD.get());
        this.setSpawner(
                level, x - 12, 12 + verticalOffset + yOffset, z - 8, CCEntityTypes.SUGUARD.get());
        this.setSpawner(
                level, x - 25, 12 + verticalOffset + yOffset, z, CCEntityTypes.MAGE_SUGUARD.get());
        this.setSpawner(
                level, x - 15, 12 + verticalOffset + yOffset, z, CCEntityTypes.MAGE_SUGUARD.get());
        this.setSpawner(
                level, x - 20, 12 + verticalOffset + yOffset, z - 5, CCEntityTypes.SUGUARD.get());
        this.setSpawner(
                level, x - 20, 12 + verticalOffset + yOffset, z + 5, CCEntityTypes.SUGUARD.get());
        if (yOffset != 42) {
            set(level, x - 25, 30 + verticalOffset + yOffset, z, Blocks.AIR.defaultBlockState());
            set(level, x - 24, 30 + verticalOffset + yOffset, z, this.stickyPiston(Direction.WEST));
            set(
                    level,
                    x - 26,
                    11 + verticalOffset + yOffset,
                    z,
                    CCBlocks.GRENADINE.get().defaultBlockState());
            this.box(
                    level,
                    x - 26,
                    31 + verticalOffset + yOffset,
                    z,
                    x - 26,
                    32 + verticalOffset + yOffset,
                    z,
                    CCBlocks.GRENADINE.get().defaultBlockState());
            set(
                    level,
                    x - 24,
                    12 + verticalOffset + yOffset,
                    z,
                    this.wallRedstoneTorch(Direction.EAST));
            set(
                    level,
                    x - 16,
                    12 + verticalOffset + yOffset,
                    z,
                    this.wallRedstoneTorch(Direction.WEST));
            set(
                    level,
                    x - 20,
                    12 + verticalOffset + yOffset,
                    z - 4,
                    this.wallRedstoneTorch(Direction.SOUTH));
            set(
                    level,
                    x - 20,
                    12 + verticalOffset + yOffset,
                    z + 4,
                    this.wallRedstoneTorch(Direction.NORTH));
            this.redstoneLampTorchColumn(
                    level,
                    x - 24,
                    13 + verticalOffset + yOffset,
                    z,
                    17,
                    yOffset == 0 ? 1 : 0,
                    Direction.EAST);
            this.redstoneLampTorchColumn(
                    level,
                    x - 16,
                    13 + verticalOffset + yOffset,
                    z,
                    17,
                    yOffset == 0 ? 1 : 0,
                    Direction.WEST);
            this.redstoneLampTorchColumn(
                    level,
                    x - 20,
                    13 + verticalOffset + yOffset,
                    z - 4,
                    17,
                    yOffset == 0 ? 1 : 0,
                    Direction.SOUTH);
            this.redstoneLampTorchColumn(
                    level,
                    x - 20,
                    13 + verticalOffset + yOffset,
                    z + 4,
                    17,
                    yOffset == 0 ? 1 : 0,
                    Direction.NORTH);
            set(level, x - 24, 30 + verticalOffset + yOffset, z, this.stickyPiston(Direction.WEST));
            this.box(
                    level,
                    x - 23,
                    28 + verticalOffset + yOffset,
                    z,
                    x - 17,
                    28 + verticalOffset + yOffset,
                    z,
                    this.caramel());
            this.box(
                    level,
                    x - 20,
                    28 + verticalOffset + yOffset,
                    z - 3,
                    x - 20,
                    28 + verticalOffset + yOffset,
                    z + 3,
                    this.caramel());
            this.box(
                    level,
                    x - 23,
                    29 + verticalOffset + yOffset,
                    z,
                    x - 17,
                    29 + verticalOffset + yOffset,
                    z,
                    this.redstoneWire());
            this.box(
                    level,
                    x - 20,
                    29 + verticalOffset + yOffset,
                    z - 3,
                    x - 20,
                    29 + verticalOffset + yOffset,
                    z + 3,
                    this.redstoneWire());
        }
    }

    private void bossRoom(
            WorldGenLevel level,
            RandomSource random,
            int x,
            int y,
            int z,
            int doorX,
            int doorY,
            int doorZ,
            boolean boss) {
        BlockState licorice = CCBlocks.LICORICE_BLOCK.get().defaultBlockState();
        BlockState licoriceBrick = CCBlocks.LICORICE_BRICK.get().defaultBlockState();
        BlockState lightJawBreaker = CCBlocks.JAW_BREAKER_LIGHT.get().defaultBlockState();
        BlockState jawBreaker = CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState();
        this.cylinder(level, x, y, z, 20, 1, this.fastCheckerPattern(licorice, licoriceBrick));
        this.hollowCylinder(
                level,
                x,
                y + 1,
                z,
                20,
                15,
                this.checkerPattern(licorice, lightJawBreaker, licorice));
        this.cylinder(level, x, y, z, 6, 1, this.checkerPattern(lightJawBreaker, jawBreaker));

        for (int dx : new int[] {-14, 14}) {
            for (int dz : new int[] {-7, 7}) {
                this.bossPillar(level, x + dx, y, z + dz);
            }
        }

        for (int dx : new int[] {-7, 7}) {
            for (int dz : new int[] {-14, 14}) {
                this.bossPillar(level, x + dx, y, z + dz);
            }
        }

        for (int dy = 10; dy < 31; dy += 5) {
            this.checkerBox(
                    level,
                    x - 14,
                    y + dy,
                    z - 14,
                    x - 14,
                    y + dy,
                    z + 14,
                    licorice,
                    lightJawBreaker);
            this.checkerBox(
                    level,
                    x + 14,
                    y + dy,
                    z - 14,
                    x + 14,
                    y + dy,
                    z + 14,
                    licorice,
                    lightJawBreaker);
            this.checkerBox(
                    level,
                    x - 14,
                    y + dy,
                    z - 14,
                    x + 14,
                    y + dy,
                    z - 14,
                    licorice,
                    lightJawBreaker);
            this.checkerBox(
                    level,
                    x - 14,
                    y + dy,
                    z + 14,
                    x + 14,
                    y + dy,
                    z + 14,
                    licorice,
                    lightJawBreaker);
            this.checkerBox(
                    level, x - 14, y + dy, z - 7, x + 14, y + dy, z - 7, licorice, lightJawBreaker);
            this.checkerBox(
                    level, x - 14, y + dy, z + 7, x + 14, y + dy, z + 7, licorice, lightJawBreaker);
            this.checkerBox(
                    level, x - 7, y + dy, z - 14, x - 7, y + dy, z + 14, licorice, lightJawBreaker);
            this.checkerBox(
                    level, x + 7, y + dy, z - 14, x + 7, y + dy, z + 14, licorice, lightJawBreaker);
        }

        this.topSphere(level, x, y + 16, z, 20, lightJawBreaker, licorice);
        this.box(
                level,
                x + doorX,
                y + doorY + 1,
                z + doorZ,
                x + doorX,
                y + doorY + 3,
                z + doorZ,
                Blocks.AIR.defaultBlockState());
        this.hollowBox(level, x - 1, y - 2, z - 1, x + 1, y, z + 1, licorice);
        if (boss) {
            spawnEntity(level, CCEntityTypes.BOSS_SUGUARD.get(), x + 0.5, y + 1.0, z + 0.5, random);
            this.keyChest(level, x + 2, y + 1, z, CCItems.SUGUARD_EMBLEM.get());
            set(
                    level,
                    x - 2,
                    y + 1,
                    z,
                    this.suguardTeleporter(DungeonTeleporterBlock.PortalRole.END));
        } else {
            set(
                    level,
                    x,
                    y,
                    z,
                    CCBlocks.MARSHMALLOW_TRAPDOOR_DARK
                            .get()
                            .defaultBlockState()
                            .setValue(TrapDoorBlock.HALF, Half.BOTTOM));
            set(
                    level,
                    x,
                    y - 1,
                    z,
                    this.suguardTeleporter(DungeonTeleporterBlock.PortalRole.RETURN));
            this.keyChest(level, x + 2, y + 1, z, CCItems.SUGUARD_BOSS_KEY.get());
        }
    }

    private void pillar(WorldGenLevel level, int x, int y, int z) {
        set(level, x, y, z, this.chocolate());
        set(level, x, y + 1, z, this.honeyBlock());
        set(level, x, y + 2, z, this.chocolate());
    }

    private void zDoor(WorldGenLevel level, int x, int y, int z) {
        this.pillar(level, x + 1, y, z);
        this.pillar(level, x - 1, y, z);
        this.box(level, x, y, z, x, y + 2, z, Blocks.AIR.defaultBlockState());
    }

    private void xDoor(WorldGenLevel level, int x, int y, int z) {
        this.pillar(level, x, y, z + 1);
        this.pillar(level, x, y, z - 1);
        this.box(level, x, y, z, x, y + 2, z, Blocks.AIR.defaultBlockState());
    }

    private void redstone(WorldGenLevel level, int x, int y, int z) {
        set(level, x, y - 1, z, this.chocolate());
        set(level, x, y, z, this.redstoneWire());
    }

    private void bossPillar(WorldGenLevel level, int x, int y, int z) {
        this.stairsLayer(level, x, y + 1, z, false);

        for (int dy = 4; dy < 30; dy += 5) {
            this.stairsLayer(level, x, y + dy, z, true);
            this.stairsLayer(level, x, y + dy + 2, z, false);
            set(level, x, y + dy, z, CCBlocks.GRENADINE.get().defaultBlockState());
            set(level, x, y + dy + 1, z, this.honeyLamp());
            set(level, x - 1, y + dy + 1, z, this.honeyLamp());
            set(level, x + 1, y + dy + 1, z, this.honeyLamp());
            set(level, x, y + dy + 1, z - 1, this.honeyLamp());
            set(level, x, y + dy + 1, z + 1, this.honeyLamp());
            set(level, x - 1, y + dy + 1, z - 1, CCBlocks.LICORICE_BLOCK.get().defaultBlockState());
            set(level, x - 1, y + dy + 1, z + 1, CCBlocks.LICORICE_BLOCK.get().defaultBlockState());
            set(level, x + 1, y + dy + 1, z - 1, CCBlocks.LICORICE_BLOCK.get().defaultBlockState());
            set(level, x + 1, y + dy + 1, z + 1, CCBlocks.LICORICE_BLOCK.get().defaultBlockState());
        }
    }

    private void stairsLayer(WorldGenLevel level, int x, int y, int z, boolean top) {
        BlockState base = CCBlocks.LICORICE_BRICK_STAIRS.get().defaultBlockState();
        set(
                level,
                x + 1,
                y,
                z,
                base.setValue(StairBlock.FACING, Direction.WEST)
                        .setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM));
        set(
                level,
                x - 1,
                y,
                z,
                base.setValue(StairBlock.FACING, Direction.EAST)
                        .setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM));
        set(
                level,
                x,
                y,
                z + 1,
                base.setValue(StairBlock.FACING, Direction.NORTH)
                        .setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM));
        set(
                level,
                x,
                y,
                z - 1,
                base.setValue(StairBlock.FACING, Direction.SOUTH)
                        .setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM));
        set(
                level,
                x + 1,
                y,
                z + 1,
                base.setValue(StairBlock.FACING, Direction.NORTH)
                        .setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM)
                        .setValue(StairBlock.SHAPE, StairsShape.OUTER_LEFT));
        set(
                level,
                x - 1,
                y,
                z + 1,
                base.setValue(StairBlock.FACING, Direction.EAST)
                        .setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM)
                        .setValue(StairBlock.SHAPE, StairsShape.OUTER_LEFT));
        set(
                level,
                x + 1,
                y,
                z - 1,
                base.setValue(StairBlock.FACING, Direction.SOUTH)
                        .setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM)
                        .setValue(StairBlock.SHAPE, StairsShape.OUTER_RIGHT));
        set(
                level,
                x - 1,
                y,
                z - 1,
                base.setValue(StairBlock.FACING, Direction.EAST)
                        .setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM)
                        .setValue(StairBlock.SHAPE, StairsShape.OUTER_RIGHT));
    }

    private BlockState jumpPad(RandomSource random, int y) {
        if (y > 220) {
            return CCBlocks.YELLOW_TRAMPOJELLY.get().defaultBlockState();
        } else if (y > 170) {
            return random.nextBoolean()
                    ? CCBlocks.YELLOW_TRAMPOJELLY.get().defaultBlockState()
                    : CCBlocks.TRAMPOJELLY.get().defaultBlockState();
        } else {
            int r = random.nextInt(3);
            return r == 0
                    ? CCBlocks.RED_TRAMPOJELLY.get().defaultBlockState()
                    : (r == 1
                            ? CCBlocks.TRAMPOJELLY.get().defaultBlockState()
                            : CCBlocks.YELLOW_TRAMPOJELLY.get().defaultBlockState());
        }
    }

    private void setSpawner(WorldGenLevel level, int x, int y, int z, EntityType<?> type) {
        set(level, x, y, z, Blocks.SPAWNER.defaultBlockState());
        BlockPos pos = new BlockPos(x, y, z);
        if (level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) {
            spawner.getSpawner().setEntityId(type, level.getLevel(), level.getRandom(), pos);
        }
    }

    private static void spawnEntity(
            WorldGenLevel level,
            EntityType<?> type,
            double x,
            double y,
            double z,
            RandomSource random) {
        if (level instanceof ServerLevel serverLevel) {
            Entity entity = type.create(serverLevel);
            if (entity != null) {
                entity.moveTo(x, y, z, random.nextFloat() * 360.0F, 0.0F);
                serverLevel.addFreshEntity(entity);
            }
        }
    }

    private void keyChest(WorldGenLevel level, int x, int y, int z, Item item) {
        BlockPos chestPos = new BlockPos(x, y, z);
        set(level, chestPos, Blocks.CHEST.defaultBlockState());
        set(level, chestPos.above(), Blocks.AIR.defaultBlockState());
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setItem(13, new ItemStack(item));
        }
    }

    private BlockState ladder(Direction facing) {
        return CCBlocks.MARSHMALLOW_LADDER
                .get()
                .defaultBlockState()
                .setValue(LadderBlock.FACING, facing);
    }

    private BlockState stair(Direction facing, boolean top) {
        return CCBlocks.CARAMEL_BRICK_STAIRS
                .get()
                .defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM)
                .setValue(StairBlock.SHAPE, StairsShape.STRAIGHT);
    }

    private BlockState checker(int x, int y, int z, BlockState a, BlockState b) {
        return Math.floorMod(x + y + z, 2) == 0 ? a : b;
    }

    private BlockState fastChecker(int x, int y, int z, BlockState a, BlockState b) {
        return (x + y + z & 1) == 0 ? a : b;
    }

    private BlockState caramel() {
        return CCBlocks.CARAMEL_BLOCK.get().defaultBlockState();
    }

    private BlockState caramelBrick() {
        return CCBlocks.CARAMEL_BRICK.get().defaultBlockState();
    }

    private BlockState chocolate() {
        return CCBlocks.CHOCOLATE_STONE.get().defaultBlockState();
    }

    private BlockState cobble() {
        return CCBlocks.CHOCOLATE_COBBLESTONE.get().defaultBlockState();
    }

    private BlockState honeyBlock() {
        return CCBlocks.HONEYCOMB_BLOCK.get().defaultBlockState();
    }

    private BlockState honeyLamp() {
        return CCBlocks.HONEY_LAMP.get().defaultBlockState();
    }

    private BlockState nougat() {
        return CCBlocks.NOUGAT_BLOCK.get().defaultBlockState();
    }

    private BlockState suguardTeleporter(DungeonTeleporterBlock.PortalRole role) {
        return DungeonTeleporterBlock.state(DungeonTeleporterBlock.DungeonKind.SUGUARD, role);
    }

    private BlockState redstoneWire() {
        return Blocks.REDSTONE_WIRE.defaultBlockState().setValue(BlockStateProperties.POWER, 0);
    }

    private BlockState stickyPiston(Direction facing) {
        return Blocks.STICKY_PISTON
                .defaultBlockState()
                .setValue(BlockStateProperties.FACING, facing)
                .setValue(BlockStateProperties.EXTENDED, false);
    }

    private BlockState pressurePlate() {
        return Blocks.STONE_PRESSURE_PLATE
                .defaultBlockState()
                .setValue(BlockStateProperties.POWERED, false);
    }

    private void archerTower(WorldGenLevel level, int x, int y, int z) {
        set(level, x, y, z, this.caramel());
    }

    private void placeMarshmallowDoor(WorldGenLevel level, int x, int y, int z, Direction facing) {
        BlockState base =
                CCBlocks.MARSHMALLOW_DOOR_DARK
                        .get()
                        .defaultBlockState()
                        .setValue(DoorBlock.FACING, facing)
                        .setValue(DoorBlock.HINGE, DoorHingeSide.LEFT)
                        .setValue(DoorBlock.OPEN, false)
                        .setValue(DoorBlock.POWERED, false);
        set(level, x, y, z, base.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        set(level, x, y + 1, z, base.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    private void spikesPillar(WorldGenLevel level, RandomSource random, int x, int y, int z) {
        int height = random.nextInt(3) + 5;
        int baseY = y + random.nextInt(3);
        this.box(level, x, baseY, z, x, y + height, z, this.caramel());
        set(level, x, y + height, z, this.honeyLamp());
        set(level, x, y + height + 1, z, CCBlocks.SUGAR_SPIKES.get().defaultBlockState());
    }

    private void barrierPath(WorldGenLevel level, RandomSource random, int x, int y, int z) {
        int currentX = random.nextInt(18) - 9;
        int currentZ = 2;
        int direction = 0;
        int lastDirection = 0;
        int holesLeft = 0;

        for (int length = random.nextInt(2) + 2;
                currentZ <= 50;
                holesLeft = random.nextInt(2) + 2) {
            for (int i = 0; i < length && currentZ <= 50; i++) {
                if (holesLeft > 0 && random.nextFloat() < 0.2F) {
                    holesLeft--;
                } else {
                    set(
                            level,
                            x + currentX,
                            y,
                            z + currentZ,
                            random.nextFloat() < 0.1F
                                    ? this.cobble()
                                    : Blocks.BARRIER.defaultBlockState());
                    set(level, x + currentX, y + 10, z + currentZ, this.honeyLamp());
                }

                if (direction == 0) {
                    currentZ++;
                } else if (direction == 1) {
                    currentX--;
                } else {
                    currentX++;
                }
            }

            if (direction == 0) {
                direction = lastDirection == 1 ? 2 : 1;
                lastDirection = direction;
                int wallX = direction == 1 ? -10 : 10;
                length = Math.max(1, Math.abs(wallX - currentX) - (random.nextInt(6) + 1));
            } else {
                direction = 0;
                length = Math.min(51 - currentZ, random.nextInt(4) + 4);
            }
        }
    }

    private void jellyColumn(WorldGenLevel level, int x, int y1, int z, int y2, int offset) {
        BlockState[] states =
                new BlockState[] {
                    CCBlocks.JELLY_SHOCK_ABSORBER.get().defaultBlockState(),
                    CCBlocks.YELLOW_TRAMPOJELLY.get().defaultBlockState(),
                    CCBlocks.RED_TRAMPOJELLY.get().defaultBlockState(),
                    CCBlocks.TRAMPOJELLY.get().defaultBlockState(),
                    CCBlocks.PURPLE_TRAMPOJELLY.get().defaultBlockState()
                };

        for (int y = y1; y <= y2; y++) {
            set(level, x, y, z, states[Math.floorMod(y + offset, states.length)]);
        }
    }

    private BlockState wallRedstoneTorch(Direction facing) {
        return Blocks.REDSTONE_WALL_TORCH
                .defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, facing)
                .setValue(BlockStateProperties.LIT, true);
    }

    private void redstoneLampTorchColumn(
            WorldGenLevel level,
            int x,
            int y,
            int z,
            int height,
            int offset,
            Direction torchFacing) {
        for (int dy = 0; dy < height; dy++) {
            if ((dy + offset & 1) == 0) {
                set(level, x, y + dy, z, Blocks.REDSTONE_LAMP.defaultBlockState());
            } else {
                set(level, x, y + dy, z, this.wallRedstoneTorch(torchFacing));
            }
        }
    }

    private void hollowBox(
            WorldGenLevel level, int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
        this.hollowBox(level, x1, y1, z1, x2, y2, z2, this.constantPattern(state));
    }

    private void hollowBox(
            WorldGenLevel level,
            int x1,
            int y1,
            int z1,
            int x2,
            int y2,
            int z2,
            SuguardDungeonFeature.StatePattern pattern) {
        int minX = Math.min(x1, x2);
        int maxX = Math.max(x1, x2);
        int minY = Math.min(y1, y2);
        int maxY = Math.max(y1, y2);
        int minZ = Math.min(z1, z2);
        int maxZ = Math.max(z1, z2);

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (x == minX || x == maxX || y == minY || y == maxY || z == minZ
                            || z == maxZ) {
                        set(level, x, y, z, pattern.get(x, y, z));
                    }
                }
            }
        }
    }

    private void wallBox(
            WorldGenLevel level, int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
        this.wallBox(level, x1, y1, z1, x2, y2, z2, this.constantPattern(state));
    }

    private void wallBox(
            WorldGenLevel level,
            int x1,
            int y1,
            int z1,
            int x2,
            int y2,
            int z2,
            SuguardDungeonFeature.StatePattern pattern) {
        int minX = Math.min(x1, x2);
        int maxX = Math.max(x1, x2);
        int minY = Math.min(y1, y2);
        int maxY = Math.max(y1, y2);
        int minZ = Math.min(z1, z2);
        int maxZ = Math.max(z1, z2);

        for (int y = minY; y <= maxY; y++) {
            for (int z = minZ; z <= maxZ; z++) {
                set(level, minX, y, z, pattern.get(minX, y, z));
                set(level, maxX, y, z, pattern.get(maxX, y, z));
            }

            for (int x = minX; x <= maxX; x++) {
                set(level, x, y, minZ, pattern.get(x, y, minZ));
                set(level, x, y, maxZ, pattern.get(x, y, maxZ));
            }
        }
    }

    private void zPipe(
            WorldGenLevel level,
            int x1,
            int y1,
            int z1,
            int x2,
            int y2,
            int z2,
            SuguardDungeonFeature.StatePattern pattern) {
        int minX = Math.min(x1, x2);
        int maxX = Math.max(x1, x2);
        int minY = Math.min(y1, y2);
        int maxY = Math.max(y1, y2);
        int minZ = Math.min(z1, z2);
        int maxZ = Math.max(z1, z2);

        for (int y = minY; y <= maxY; y++) {
            for (int z = minZ; z <= maxZ; z++) {
                set(level, minX, y, z, pattern.get(minX, y, z));
                set(level, maxX, y, z, pattern.get(maxX, y, z));
            }
        }

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                set(level, x, minY, z, pattern.get(x, minY, z));
                set(level, x, maxY, z, pattern.get(x, maxY, z));
            }
        }
    }

    private void box(
            WorldGenLevel level, int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
        this.box(level, x1, y1, z1, x2, y2, z2, this.constantPattern(state));
    }

    private void box(
            WorldGenLevel level,
            int x1,
            int y1,
            int z1,
            int x2,
            int y2,
            int z2,
            SuguardDungeonFeature.StatePattern pattern) {
        int minX = Math.min(x1, x2);
        int maxX = Math.max(x1, x2);
        int minY = Math.min(y1, y2);
        int maxY = Math.max(y1, y2);
        int minZ = Math.min(z1, z2);
        int maxZ = Math.max(z1, z2);

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    set(level, x, y, z, pattern.get(x, y, z));
                }
            }
        }
    }

    private void checkerBox(
            WorldGenLevel level,
            int x1,
            int y1,
            int z1,
            int x2,
            int y2,
            int z2,
            BlockState a,
            BlockState b) {
        int minX = Math.min(x1, x2);
        int maxX = Math.max(x1, x2);
        int minY = Math.min(y1, y2);
        int maxY = Math.max(y1, y2);
        int minZ = Math.min(z1, z2);
        int maxZ = Math.max(z1, z2);

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    set(level, x, y, z, this.fastChecker(x, y, z, a, b));
                }
            }
        }
    }

    private void cylinder(
            WorldGenLevel level, int cx, int y, int cz, int radius, int height, BlockState state) {
        this.cylinder(level, cx, y, cz, radius, height, false, this.constantPattern(state));
    }

    private void cylinder(
            WorldGenLevel level,
            int cx,
            int y,
            int cz,
            int radius,
            int height,
            SuguardDungeonFeature.StatePattern pattern) {
        this.cylinder(level, cx, y, cz, radius, height, false, pattern);
    }

    private void cylinder(
            WorldGenLevel level,
            int cx,
            int y,
            int cz,
            int radius,
            int height,
            boolean hollow,
            SuguardDungeonFeature.StatePattern pattern) {
        for (int dy = 0; dy < height; dy++) {
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    double distance = Math.sqrt(x * x + z * z);
                    if (!hollow && distance <= radius + 0.5
                            || hollow && Math.round(distance) == radius) {
                        int px = cx + x;
                        int py = y + dy;
                        int pz = cz + z;
                        set(level, px, py, pz, pattern.get(px, py, pz));
                    }
                }
            }
        }
    }

    private void hollowCylinder(
            WorldGenLevel level,
            int cx,
            int y,
            int cz,
            int radius,
            int height,
            SuguardDungeonFeature.StatePattern pattern) {
        this.cylinder(level, cx, y, cz, radius, height, true, pattern);
    }

    private void topSphere(
            WorldGenLevel level, int cx, int cy, int cz, int radius, BlockState a, BlockState b) {
        for (int x = -radius; x <= radius; x++) {
            for (int y = 0; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    double distance = Math.sqrt(x * x + y * y + z * z);
                    if (Math.round(distance) == radius) {
                        int px = cx + x;
                        int py = cy + y;
                        int pz = cz + z;
                        set(level, px, py, pz, this.fastChecker(px, py, pz, a, b));
                    }
                }
            }
        }
    }

    private static void set(WorldGenLevel level, int x, int y, int z, BlockState state) {
        set(level, new BlockPos(x, y, z), state);
    }

    private SuguardDungeonFeature.StatePattern constantPattern(BlockState state) {
        return (x, y, z) -> state;
    }

    private SuguardDungeonFeature.PatternBuilder checkerPattern(BlockState... states) {
        return new SuguardDungeonFeature.PatternBuilder(
                states, SuguardDungeonFeature.Axis.ALL, false);
    }

    private SuguardDungeonFeature.PatternBuilder fastCheckerPattern(BlockState... states) {
        return new SuguardDungeonFeature.PatternBuilder(
                states, SuguardDungeonFeature.Axis.ALL, true);
    }

    private SuguardDungeonFeature.PatternBuilder yCheckerPattern(BlockState... states) {
        return new SuguardDungeonFeature.PatternBuilder(
                states, SuguardDungeonFeature.Axis.Y, false);
    }

    private SuguardDungeonFeature.PatternBuilder yFastCheckerPattern(BlockState... states) {
        return new SuguardDungeonFeature.PatternBuilder(states, SuguardDungeonFeature.Axis.Y, true);
    }

    private SuguardDungeonFeature.PatternBuilder jumpWallPattern() {
        return this.checkerPattern(
                CCBlocks.YELLOW_TRAMPOJELLY.get().defaultBlockState(),
                CCBlocks.RED_TRAMPOJELLY.get().defaultBlockState(),
                CCBlocks.TRAMPOJELLY.get().defaultBlockState(),
                CCBlocks.PURPLE_TRAMPOJELLY.get().defaultBlockState(),
                CCBlocks.JELLY_SHOCK_ABSORBER.get().defaultBlockState());
    }

    private static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, updateNeighbors(state) ? 3 : 2);
    }

    private static boolean updateNeighbors(BlockState state) {
        Block block = state.getBlock();
        return block == Blocks.REDSTONE_WIRE
                || block == Blocks.REDSTONE_TORCH
                || block == Blocks.REDSTONE_WALL_TORCH
                || block == Blocks.REPEATER
                || block == Blocks.REDSTONE_LAMP
                || block == Blocks.STICKY_PISTON
                || block == Blocks.PISTON_HEAD
                || block == Blocks.STONE_PRESSURE_PLATE
                || block == Blocks.LEVER;
    }

    private static void clearDebugRegion(
            ServerLevel level, BlockPos origin, SuguardDungeonFeature.DebugBounds bounds) {
        loadDungeonChunks(level, origin, bounds.minX, bounds.maxX, bounds.minZ, bounds.maxZ);
        AABB worldBounds =
                new AABB(
                        origin.getX() + bounds.minX,
                        origin.getY() + bounds.minY,
                        origin.getZ() + bounds.minZ,
                        origin.getX() + bounds.maxX + 1,
                        origin.getY() + bounds.maxY + 1,
                        origin.getZ() + bounds.maxZ + 1);

        for (Entity entity :
                level.getEntitiesOfClass(
                        Entity.class, worldBounds, entityx -> !(entityx instanceof Player))) {
            entity.discard();
        }

        clearArea(
                level,
                origin,
                bounds.minX,
                bounds.maxX,
                bounds.minY,
                bounds.maxY,
                bounds.minZ,
                bounds.maxZ);
    }

    private static void clearArea(
            ServerLevel level,
            BlockPos origin,
            int minX,
            int maxX,
            int minY,
            int maxY,
            int minZ,
            int maxZ) {
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = minY; y <= maxY; y++) {
                    level.setBlock(origin.offset(x, y, z), Blocks.AIR.defaultBlockState(), 50);
                }
            }
        }
    }

    private static void loadDungeonChunks(
            ServerLevel level, BlockPos origin, int minX, int maxX, int minZ, int maxZ) {
        int minChunkX = Math.floorDiv(origin.getX() + minX, 16);
        int maxChunkX = Math.floorDiv(origin.getX() + maxX, 16);
        int minChunkZ = Math.floorDiv(origin.getZ() + minZ, 16);
        int maxChunkZ = Math.floorDiv(origin.getZ() + maxZ, 16);

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                level.getChunk(cx, cz);
            }
        }
    }

    private static enum Axis {
        ALL,
        Y;
    }

    private record DebugBounds(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {}

    public record DebugGenerationStep(String room, BlockPos origin) {}

    private static final class PatternBuilder implements SuguardDungeonFeature.StatePattern {
        private final BlockState[] states;
        private final SuguardDungeonFeature.Axis axis;
        private final boolean fast;
        private int offset;

        private PatternBuilder(BlockState[] states, SuguardDungeonFeature.Axis axis, boolean fast) {
            this.states = states;
            this.axis = axis;
            this.fast = fast;
        }

        private SuguardDungeonFeature.PatternBuilder offset(int offset) {
            this.offset = offset;
            return this;
        }

        @Override
        public BlockState get(int x, int y, int z) {
            int value = (this.axis == SuguardDungeonFeature.Axis.Y ? y : x + y + z) + this.offset;
            int index =
                    this.fast
                            ? value & this.states.length - 1
                            : Math.floorMod(value, this.states.length);
            return this.states[index];
        }
    }

    private interface StatePattern {
        BlockState get(int x, int y, int z);
    }
}
