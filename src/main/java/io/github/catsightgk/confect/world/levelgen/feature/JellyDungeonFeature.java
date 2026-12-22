package io.github.catsightgk.confect.world.levelgen.feature;

import com.mojang.serialization.Codec;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.block.DungeonTeleporterBlock;
import io.github.catsightgk.confect.block.MarshmallowChestBlock;
import io.github.catsightgk.confect.block.entity.MarshmallowChestBlockEntity;
import io.github.catsightgk.confect.entity.monster.jelly.BasicCandySlimeEntity;
import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import io.github.catsightgk.confect.world.dungeon.DungeonResetManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.phys.AABB;

public class JellyDungeonFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceLocation LOOT_TABLE =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "chests/jelly_dungeon");
    private static final int LEGACY_WATER_ROOM_MINT_JELLY_COUNT = 87;
    public static final int CLEAR_MIN_X = -36;
    public static final int CLEAR_MAX_X = 36;
    public static final int CLEAR_MIN_Y = -7;
    public static final int CLEAR_MAX_Y = 56;
    public static final int CLEAR_MIN_Z = -430;
    public static final int CLEAR_MAX_Z = 24;
    private int posX;
    private int incrementer;

    public JellyDungeonFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public static boolean beginPrepare(ServerLevel level, BlockPos origin) {
        purgeDungeonEntities(level, origin);
        return DungeonResetManager.beginPrepareSteps(
                level, origin, -36, 36, -7, 56, -430, 24, buildSteps(level, origin));
    }

    public static boolean beginGenerate(ServerLevel level, BlockPos origin) {
        purgeDungeonEntities(level, origin);
        return DungeonResetManager.beginBuild(level, origin, buildSteps(level, origin));
    }

    private static List<Runnable> buildSteps(ServerLevel level, BlockPos origin) {
        JellyDungeonFeature feature = new JellyDungeonFeature(NoneFeatureConfiguration.CODEC);
        RandomSource random = RandomSource.create(level.getSeed() ^ origin.asLong());
        List<Runnable> steps = new ArrayList<>();
        int x = origin.getX();
        int y = origin.getY();
        int z = origin.getZ();
        feature.posX = 0;
        int route = random.nextInt(4);
        boolean jumpBeforeMob = random.nextBoolean();
        steps.add(() -> feature.spawnRoom189(level, random, x - 1, y - 1, z - 1));
        steps.add(() -> feature.genCoridor189(level, random, x + 7, y, z - feature.posX));
        if (route == 0 || route == 2) {
            steps.add(() -> feature.genJumpCraft189(level, random, x + 5, y - 3, z - feature.posX));
        } else if (route == 1) {
            steps.add(() -> feature.genMob189(level, random, x + 7, y, z - feature.posX));
        } else {
            steps.add(() -> feature.genWaterRoom189(level, random, x + 7, y, z - feature.posX));
        }

        steps.add(() -> feature.genCoridor189(level, random, x + 7, y, z - feature.posX));
        if (route != 0 && route != 1) {
            steps.add(() -> feature.genMob189(level, random, x + 7, y, z - feature.posX));
        } else {
            steps.add(() -> feature.genWaterRoom189(level, random, x + 7, y, z - feature.posX));
        }

        steps.add(() -> feature.genCoridor189(level, random, x + 7, y, z - feature.posX));
        if (route == 0) {
            steps.add(() -> feature.genMob189(level, random, x + 7, y, z - feature.posX));
        } else if (route == 1) {
            steps.add(() -> feature.genJumpCraft189(level, random, x + 5, y - 3, z - feature.posX));
        } else if (route == 2) {
            steps.add(() -> feature.genWaterRoom189(level, random, x + 7, y, z - feature.posX));
        } else {
            steps.add(() -> feature.genJumpCraft189(level, random, x + 5, y - 3, z - feature.posX));
        }

        steps.add(() -> feature.genCoridor189(level, random, x + 7, y, z - feature.posX));
        steps.add(
                () -> {
                    int pezZ = z - feature.posX;
                    feature.genMiniBossRoom189(level, random, x + 7, y, pezZ);
                    feature.fillLoweredPezGap(level, x + 7, y, pezZ);
                });
        int postPezY = y - 2;
        int kingY = postPezY - 1;
        steps.add(() -> feature.genCoridor189(level, random, x + 7, postPezY, z - feature.posX));
        if (jumpBeforeMob) {
            steps.add(
                    () ->
                            feature.genJumpCraft189(
                                    level, random, x + 5, postPezY - 3, z - feature.posX));
            steps.add(
                    () -> feature.genCoridor189(level, random, x + 7, postPezY, z - feature.posX));
            steps.add(() -> feature.genMob189(level, random, x + 7, postPezY, z - feature.posX));
        } else {
            steps.add(() -> feature.genMob189(level, random, x + 7, postPezY, z - feature.posX));
            steps.add(
                    () -> feature.genCoridor189(level, random, x + 7, postPezY, z - feature.posX));
            steps.add(
                    () ->
                            feature.genJumpCraft189(
                                    level, random, x + 5, postPezY - 3, z - feature.posX));
        }

        steps.add(() -> feature.genCoridor189(level, random, x + 7, postPezY, z - feature.posX));
        steps.add(
                () -> {
                    int kingZ = z - feature.posX;
                    feature.genBossRoom189(level, random, x + 7, kingY, kingZ);
                    feature.fillLoweredKingGap(level, x + 7, kingY, kingZ);
                });
        int postKingY = kingY - 1;
        steps.add(() -> feature.genCoridor189(level, random, x + 7, postKingY, z - feature.posX));
        steps.add(() -> feature.genReward189(level, random, x + 7, postKingY, z - feature.posX));
        return steps;
    }

    public static void purgeDungeonEntities(ServerLevel level, BlockPos origin) {
        AABB bounds =
                new AABB(
                        origin.getX() + -36,
                        origin.getY() + -7,
                        origin.getZ() + -430,
                        origin.getX() + 36 + 1,
                        origin.getY() + 56 + 1,
                        origin.getZ() + 24 + 1);

        for (Entity entity :
                level.getEntitiesOfClass(
                        Entity.class, bounds, entityx -> !(entityx instanceof Player))) {
            entity.discard();
        }
    }

    public static void clearDungeonInstance(ServerLevel level, BlockPos origin) {
        purgeDungeonEntities(level, origin);
        DungeonResetManager.enqueueClear(level, origin, -36, 36, -7, 56, -430, 24);
    }

    public static void generateDebugShowcase(ServerLevel level, BlockPos origin) {
        RandomSource random = RandomSource.create(189L);
        JellyDungeonFeature feature = new JellyDungeonFeature(NoneFeatureConfiguration.CODEC);
        clearArea(level, origin, -50, 135, -12, 65, -470, 40);
        feature.legacyDungeon(level, random, origin);
        int baseX = origin.getX() + 85;
        int baseY = origin.getY();
        int baseZ = origin.getZ();
        feature.posX = 0;
        feature.spawnRoom189(level, RandomSource.create(1001L), baseX - 1, baseY - 1, baseZ - 1);
        int zCursor = baseZ - 16;
        feature.posX = 0;
        feature.genCoridor189(level, RandomSource.create(1002L), baseX + 7, baseY, zCursor);
        zCursor -= 20;
        feature.posX = 0;
        feature.genJumpCraft189(level, RandomSource.create(1003L), baseX + 5, baseY - 3, zCursor);
        zCursor -= 58;
        feature.posX = 0;
        feature.genWaterRoom189(level, RandomSource.create(1004L), baseX + 7, baseY, zCursor);
        zCursor -= 40;
        feature.posX = 0;
        feature.genMob189(level, RandomSource.create(1005L), baseX + 7, baseY, zCursor);
        zCursor -= 70;
        feature.posX = 0;
        feature.genMiniBossRoom189(level, RandomSource.create(1006L), baseX + 7, baseY, zCursor);
        zCursor -= 38;
        feature.posX = 0;
        feature.genBossRoom189(level, RandomSource.create(1007L), baseX + 7, baseY - 3, zCursor);
        zCursor -= 62;
        feature.posX = 0;
        feature.genReward189(level, RandomSource.create(1008L), baseX + 7, baseY - 3, zCursor);
    }

    public static void generateDebugWaterRoom(ServerLevel level, BlockPos origin) {
        JellyDungeonFeature feature = new JellyDungeonFeature(NoneFeatureConfiguration.CODEC);
        clearArea(level, origin, -24, 24, -4, 32, -36, 8);
        feature.genWaterRoom189(
                level, RandomSource.create(1004L), origin.getX(), origin.getY(), origin.getZ());
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        if (origin.getY() < level.getMinBuildHeight() + 12
                || origin.getY() > level.getMaxBuildHeight() - 48) {
            return false;
        } else if (!canFit(level, origin)) {
            return false;
        } else {
            new JellyDungeonFeature(NoneFeatureConfiguration.CODEC)
                    .legacyDungeon(level, random, origin);
            return true;
        }
    }

    private void legacyDungeon(WorldGenLevel level, RandomSource random, BlockPos origin) {
        int x = origin.getX();
        int y = origin.getY();
        int z = origin.getZ();
        this.posX = 0;
        this.spawnRoom189(level, random, x - 1, y - 1, z - 1);
        int route = random.nextInt(4);
        if (route == 0) {
            this.genCoridor189(level, random, x + 7, y, z - this.posX);
            this.genJumpCraft189(level, random, x + 5, y - 3, z - this.posX);
            this.genCoridor189(level, random, x + 7, y, z - this.posX);
            this.genWaterRoom189(level, random, x + 7, y, z - this.posX);
            this.genCoridor189(level, random, x + 7, y, z - this.posX);
            this.genMob189(level, random, x + 7, y, z - this.posX);
        } else if (route == 1) {
            this.genCoridor189(level, random, x + 7, y, z - this.posX);
            this.genMob189(level, random, x + 7, y, z - this.posX);
            this.genCoridor189(level, random, x + 7, y, z - this.posX);
            this.genWaterRoom189(level, random, x + 7, y, z - this.posX);
            this.genCoridor189(level, random, x + 7, y, z - this.posX);
            this.genJumpCraft189(level, random, x + 5, y - 3, z - this.posX);
        } else if (route == 2) {
            this.genCoridor189(level, random, x + 7, y, z - this.posX);
            this.genJumpCraft189(level, random, x + 5, y - 3, z - this.posX);
            this.genCoridor189(level, random, x + 7, y, z - this.posX);
            this.genMob189(level, random, x + 7, y, z - this.posX);
            this.genCoridor189(level, random, x + 7, y, z - this.posX);
            this.genWaterRoom189(level, random, x + 7, y, z - this.posX);
        } else {
            this.genCoridor189(level, random, x + 7, y, z - this.posX);
            this.genWaterRoom189(level, random, x + 7, y, z - this.posX);
            this.genCoridor189(level, random, x + 7, y, z - this.posX);
            this.genMob189(level, random, x + 7, y, z - this.posX);
            this.genCoridor189(level, random, x + 7, y, z - this.posX);
            this.genJumpCraft189(level, random, x + 5, y - 3, z - this.posX);
        }

        this.genCoridor189(level, random, x + 7, y, z - this.posX);
        int pezZ = z - this.posX;
        this.genMiniBossRoom189(level, random, x + 7, y, pezZ);
        this.fillLoweredPezGap(level, x + 7, y, pezZ);
        int postPezY = y - 2;
        int kingY = postPezY - 1;
        this.genCoridor189(level, random, x + 7, postPezY, z - this.posX);
        if (random.nextBoolean()) {
            this.genJumpCraft189(level, random, x + 5, postPezY - 3, z - this.posX);
            this.genCoridor189(level, random, x + 7, postPezY, z - this.posX);
            this.genMob189(level, random, x + 7, postPezY, z - this.posX);
        } else {
            this.genMob189(level, random, x + 7, postPezY, z - this.posX);
            this.genCoridor189(level, random, x + 7, postPezY, z - this.posX);
            this.genJumpCraft189(level, random, x + 5, postPezY - 3, z - this.posX);
        }

        this.genCoridor189(level, random, x + 7, postPezY, z - this.posX);
        int kingZ = z - this.posX;
        this.genBossRoom189(level, random, x + 7, kingY, kingZ);
        this.fillLoweredKingGap(level, x + 7, kingY, kingZ);
        int postKingY = kingY - 1;
        this.genCoridor189(level, random, x + 7, postKingY, z - this.posX);
        this.genReward189(level, random, x + 7, postKingY, z - this.posX);
    }

    private void spawnRoom189(WorldGenLevel level, RandomSource random, int x, int y, int z) {
        for (int i = 0; i < 10; i++) {
            for (int k = 0; k < 2; k++) {
                for (int j = 0; j < 3; j++) {
                    set(level, x + i, y + 1 + k * 4, z + j, jawBreaker(random));
                }
            }
        }

        for (int i = 0; i < 10; i++) {
            for (int k = 0; k < 3; k++) {
                for (int j = 0; j < 2; j++) {
                    if (j != 0 || i < 8) {
                        set(level, x + i, y + 2 + k, z - 1 + j * 4, jawBreaker(random));
                    }
                }
            }
        }

        for (int i = 0; i < 2; i++) {
            for (int k = 0; k < 3; k++) {
                for (int jx = 0; jx < 3; jx++) {
                    set(level, x - 1 + i * 11, y + 2 + k, z + jx, jawBreaker(random));
                }
            }
        }

        for (int i = 0; i < 2; i++) {
            for (int k = 0; k < 2; k++) {
                for (int jx = 0; jx < 3; jx++) {
                    set(level, x + 8 + i, y + 1 + k * 4, z + jx - 3, jawBreaker(random));
                }
            }
        }

        for (int i = 0; i < 2; i++) {
            for (int k = 0; k < 3; k++) {
                for (int jx = 0; jx < 3; jx++) {
                    set(level, x + 7 + i * 3, y + 2 + k, z + jx - 3, jawBreaker(random));
                }
            }
        }

        this.legacyEntranceDoor189(level, x, y, z - 4);
        set(level, x + 1, y + 1, z + 1, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(
                level,
                x + 1,
                y + 2,
                z + 1,
                DungeonTeleporterBlock.state(
                        DungeonTeleporterBlock.DungeonKind.JELLY,
                        DungeonTeleporterBlock.PortalRole.ENTRY));
        set(level, x - 1, y + 3, z + 1, CCBlocks.TRAMPOJELLY.get().defaultBlockState());
        set(level, x - 2, y + 3, z + 1, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x + 10, y + 3, z + 1, CCBlocks.TRAMPOJELLY.get().defaultBlockState());
        set(level, x + 11, y + 3, z + 1, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x + 10, y + 3, z - 2, CCBlocks.TRAMPOJELLY.get().defaultBlockState());
        set(level, x + 11, y + 3, z - 2, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x + 7, y + 3, z - 2, CCBlocks.TRAMPOJELLY.get().defaultBlockState());
        set(level, x + 6, y + 3, z - 2, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x + 6, y + 3, z - 1, CCBlocks.TRAMPOJELLY.get().defaultBlockState());
        set(level, x + 6, y + 3, z + 3, CCBlocks.TRAMPOJELLY.get().defaultBlockState());
        set(level, x + 6, y + 3, z + 4, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x + 2, y + 3, z - 1, CCBlocks.TRAMPOJELLY.get().defaultBlockState());
        set(level, x + 2, y + 3, z - 2, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x + 2, y + 3, z + 3, CCBlocks.TRAMPOJELLY.get().defaultBlockState());
        set(level, x + 2, y + 3, z + 4, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());

        for (int i = 0; i < 3; i++) {
            set(
                    level,
                    x + 6,
                    y + 2 + i,
                    z + 1,
                    CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        }

        this.posX += 5;
    }

    private void genCoridor189(WorldGenLevel level, RandomSource random, int x, int y, int z) {
        for (int i = 0; i < 4; i++) {
            for (int k = 0; k < 2; k++) {
                for (int j = 0; j < 10; j++) {
                    set(level, x - 1 + i, y + 1 + k * 4, z - 1 - j, jawBreaker(random));
                }
            }
        }

        boolean lamp = false;
        boolean side = false;

        for (int i = 0; i < 2; i++) {
            for (int k = 0; k < 3; k++) {
                for (int j = 0; j < 10; j++) {
                    int px = x - 1 + i * 3;
                    int py = y + 2 + k;
                    int pz = z - 1 - j;
                    if (!lamp) {
                        set(level, px, py, pz, jawBreaker(random));
                    } else {
                        set(
                                level,
                                px,
                                py,
                                pz,
                                j < 9
                                        ? CCBlocks.RED_TRAMPOJELLY.get().defaultBlockState()
                                        : jawBreaker(random));
                        set(
                                level,
                                px + (side ? 1 : -1),
                                py,
                                pz,
                                CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
                    }

                    lamp = !lamp;
                }
            }

            side = !side;
        }

        this.legacyCorridorDoor189(level, x - 8, y, z - 6);
        this.posX += 10;
    }

    private void genJumpCraft189(WorldGenLevel level, RandomSource random, int x, int y, int z) {
        this.incrementer = -2;

        for (int i = 0; i < 8; i++) {
            for (int k = 0; k < 2; k++) {
                for (int j = 0; j < 41; j++) {
                    set(level, x - 1 + i, y + 1 + k * 32, z - 1 - j, jawBreaker(random));
                }
            }
        }

        boolean lamp = false;
        boolean side = false;

        for (int i = 0; i < 2; i++) {
            for (int k = 0; k < 31; k++) {
                for (int j = 0; j < 41; j++) {
                    int px = x - 1 + i * 7;
                    int py = y + 2 + k;
                    int pz = z - 1 - j;
                    if (!lamp) {
                        set(level, px, py, pz, jawBreaker(random));
                    } else {
                        set(
                                level,
                                px,
                                py,
                                pz,
                                CCBlocks.JELLY_SHOCK_ABSORBER.get().defaultBlockState());
                        set(
                                level,
                                px + (side ? 1 : -1),
                                py,
                                pz,
                                CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
                    }

                    lamp = !lamp;
                }
            }

            side = !side;
        }

        for (int i = 0; i < 8; i++) {
            for (int k = 0; k < 31; k++) {
                for (int j = 0; j < 10; j++) {
                    set(level, x - 1 + i, y + 2 + k, z - 41, jawBreaker(random));
                }
            }
        }

        for (int i = 0; i < 8; i++) {
            for (int k = 0; k < 25; k++) {
                for (int j = 0; j < 10; j++) {
                    set(level, x - 1 + i, y + 8 + k, z + j, jawBreaker(random));
                }
            }
        }

        for (int i = 0; i < 8; i++) {
            for (int k = 0; k < 4; k++) {
                for (int j = 0; j < 10; j++) {
                    set(level, x - 1 + i, y + 1 + k, z + j, jawBreaker(random));
                }
            }
        }

        for (int i = 0; i < 6; i++) {
            for (int k = 0; k < 2; k++) {
                for (int j = 0; j < 40; j++) {
                    set(level, x + i, y + 2 + k, z + j - 40, Blocks.WATER.defaultBlockState());
                }
            }
        }

        set(
                level,
                x + 1 + random.nextInt(5),
                y + 5,
                z - 2,
                CCBlocks.PURPLE_TRAMPOJELLY.get().defaultBlockState());

        for (int i = 0; i < 9; i++) {
            this.genStep189(level, random, x, y, z + (i == 0 ? 0 : this.incrementer));
        }

        clearDoor(level, x + 2, y + 5, z - 41, 2, 3);
        set(level, x + 3, y + 4, z, jawBreaker(random));
        set(level, x + 2, y + 4, z, jawBreaker(random));
        set(
                level,
                x + 3,
                y + 4,
                z - 1,
                CCBlocks.MARSHMALLOW_LADDER
                        .get()
                        .defaultBlockState()
                        .setValue(LadderBlock.FACING, Direction.NORTH));
        set(
                level,
                x + 2,
                y + 4,
                z - 1,
                CCBlocks.MARSHMALLOW_LADDER
                        .get()
                        .defaultBlockState()
                        .setValue(LadderBlock.FACING, Direction.NORTH));
        set(level, x, y + 8, z - 40, CCBlocks.JELLY_SHOCK_ABSORBER.get().defaultBlockState());
        set(level, x + 1, y + 8, z - 40, CCBlocks.JELLY_SHOCK_ABSORBER.get().defaultBlockState());
        set(level, x + 4, y + 8, z - 40, CCBlocks.JELLY_SHOCK_ABSORBER.get().defaultBlockState());
        set(level, x + 5, y + 8, z - 40, CCBlocks.JELLY_SHOCK_ABSORBER.get().defaultBlockState());

        for (int i = 0; i < 4; i++) {
            for (int k = 0; k < 2; k++) {
                for (int j = 0; j < 3; j++) {
                    set(level, x + 1 + i, y + 4 + k * 4, z - 42 - j, jawBreaker(random));
                }
            }
        }

        for (int i = 0; i < 2; i++) {
            for (int k = 0; k < 3; k++) {
                for (int j = 0; j < 3; j++) {
                    set(level, x + 1 + i * 3, y + 5 + k, z - 42 - j, jawBreaker(random));
                }
            }
        }

        clearDoor(level, x + 2, y + 4, z - 41, 2, 4);
        set(
                level,
                x + 4,
                y + 11,
                z - 41,
                Blocks.REDSTONE_LAMP.defaultBlockState().setValue(BlockStateProperties.LIT, true));
        set(
                level,
                x + 4,
                y + 11,
                z - 40,
                Blocks.LEVER
                        .defaultBlockState()
                        .setValue(LeverBlock.FACE, AttachFace.WALL)
                        .setValue(LeverBlock.FACING, Direction.SOUTH)
                        .setValue(LeverBlock.POWERED, true));
        this.genRedstone189(level, x + 4, y + 10, z - 42);
        this.genRedstone189(level, x + 5, y + 8, z - 42);
        this.genRedstone189(level, x + 6, y + 6, z - 42);
        this.genRedstone189(level, x + 6, y + 4, z - 43);
        set(level, x + 5, y + 10, z - 42, wallTorchFromLegacyMeta(1, true));
        set(level, x + 6, y + 8, z - 42, wallTorchFromLegacyMeta(1, false));
        set(level, x + 6, y + 6, z - 43, wallTorchFromLegacyMeta(4, true));

        for (int i = 0; i < 6; i++) {
            setStatic(level, x + i, y + 3, z - 40, Blocks.AIR.defaultBlockState());
            setStatic(
                    level,
                    x + i,
                    y + 3,
                    z - 41,
                    CCBlocks.JELLY_SHOCK_ABSORBER.get().defaultBlockState());
            setStatic(level, x + i, y + 3, z - 42, stickyPiston(Direction.SOUTH));
            this.genRedstone189(level, x + i, y + 3, z - 43);
        }

        set(level, x + 2, y + 5, z - 43, slab(CCBlocks.LICORICE_BRICK_SLAB.get(), false));
        set(level, x + 3, y + 5, z - 43, slab(CCBlocks.LICORICE_BRICK_SLAB.get(), false));
        clearDoor(level, x + 2, y + 4, z - 41, 2, 4);
        set(level, x + 2, y + 4, z - 41, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x + 3, y + 4, z - 41, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        this.forceJumpEndPistonsRetracted(level, x, y, z);
        this.legacyCorridorDoor189(level, x - 6, y + 3, z + 4);
        this.posX += 44;
    }

    private void forceJumpEndPistonsRetracted(WorldGenLevel level, int x, int y, int z) {
        for (int i = 0; i < 6; i++) {
            setStatic(level, x + i, y + 3, z - 40, Blocks.AIR.defaultBlockState());
            setStatic(
                    level,
                    x + i,
                    y + 3,
                    z - 41,
                    CCBlocks.JELLY_SHOCK_ABSORBER.get().defaultBlockState());
            setStatic(level, x + i, y + 3, z - 42, stickyPiston(Direction.SOUTH));
            setStatic(
                    level,
                    x + i,
                    y + 3,
                    z - 43,
                    CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
            setStatic(level, x + i, y + 4, z - 43, Blocks.AIR.defaultBlockState());
        }
    }

    private void genStep189(WorldGenLevel level, RandomSource random, int x, int y, int z) {
        if (random.nextBoolean()) {
            this.incrementer -= 4;
            set(
                    level,
                    x + 1 + random.nextInt(5),
                    y + 5 + random.nextInt(4),
                    z - 6,
                    CCBlocks.PURPLE_TRAMPOJELLY.get().defaultBlockState());
        } else {
            this.incrementer -= 3;
            set(
                    level,
                    x + 2 + random.nextInt(3),
                    y + 20,
                    z - 4,
                    CCBlocks.HONEY_LAMP.get().defaultBlockState());
        }
    }

    private void genWaterRoom189(WorldGenLevel level, RandomSource random, int x, int y, int z) {
        for (int i = 0; i < 24; i++) {
            for (int j = 1; j < 24; j++) {
                for (int k = 0; k < 24; k++) {
                    if (i == 0 || i == 23 || j == 1 || j == 23 || k == 0 || k == 23) {
                        set(level, x + i - 12, y + j, z - k - 1, jawBreaker(random));
                    }
                }
            }
        }

        this.restoreLayeredWater(level, x, y, z);
        this.spawnWaterRoomMintJellies(level, random, x, y, z);

        for (int i = 1; i < 23; i++) {
            for (int kx = 1; kx < 23; kx++) {
                BlockState floor =
                        random.nextBoolean()
                                ? slab(CCBlocks.LICORICE_BRICK_SLAB.get(), false)
                                : (random.nextBoolean()
                                        ? CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState()
                                        : (random.nextBoolean()
                                                ? CCBlocks.LICORICE_BLOCK.get().defaultBlockState()
                                                : CCBlocks.JAW_BREAKER_LIGHT
                                                        .get()
                                                        .defaultBlockState()));
                set(level, x + i - 12, y + 2, z - kx - 1, floor);
            }
        }

        clearDoor(level, x, y + 2, z - 1, 2, 3);
        clearDoor(level, x, y + 20, z - 24, 2, 3);
        this.sealLayeredWaterDoorways(level, random, x, y, z);

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 19; j++) {
                set(level, x + i - 1, y + j + 5, z - 27, jawBreaker(random));
            }
        }

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 23; j++) {
                set(level, x - 1, y + j + 1, z - 25 - i, jawBreaker(random));
                set(level, x + 2, y + j + 1, z - 25 - i, jawBreaker(random));
            }
        }

        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = -26; dz <= -25; dz++) {
                set(level, x + dx, y + 23, z + dz, jawBreaker(random));
                set(
                        level,
                        x + dx,
                        y + 1,
                        z + dz,
                        CCBlocks.JELLY_SHOCK_ABSORBER.get().defaultBlockState());
                set(level, x + dx, y, z + dz, jawBreaker(random));
            }
        }

        set(level, x + 1, y + 1, z - 27, jawBreaker(random));
        set(level, x, y + 1, z - 27, jawBreaker(random));
        this.restoreLayeredWater(level, x, y, z);
        this.legacyCorridorDoor189(level, x - 8, y, z + 4);
        this.posX += 27;
    }

    private void restoreLayeredWater(WorldGenLevel level, int x, int y, int z) {
        BlockState sourceWater = CCBlocks.STATIC_WATER.get().defaultBlockState();

        for (int i = 1; i < 23; i++) {
            boolean water = true;

            for (int j = 5; j < 23; j++) {
                BlockState state = water && j < 21 ? sourceWater : Blocks.AIR.defaultBlockState();

                for (int k = 1; k < 23; k++) {
                    setStatic(level, x + i - 12, y + j, z - k - 1, state);
                }

                water = !water;
            }
        }
    }

    private void spawnWaterRoomMintJellies(
            WorldGenLevel level, RandomSource random, int x, int y, int z) {
        int placed = 0;

        for (int cursor = random.nextInt(3872); placed < 87; placed++) {
            int local = Math.floorMod(cursor, 3872);
            int i = 1 + local % 22;
            int j = 6 + local / 22 % 8 * 2;
            int k = 1 + local / 176 % 22;
            spawnEntity(
                    level,
                    CCEntityTypes.TORNADO_JELLY.get(),
                    x + i - 12 + 0.5,
                    y + j + 0.5,
                    z - k - 1 + 0.5,
                    random);
            cursor += 101;
        }
    }

    private void sealLayeredWaterDoorways(
            WorldGenLevel level, RandomSource random, int x, int y, int z) {
        for (int dx = -1; dx <= 2; dx++) {
            set(level, x + dx, y + 1, z - 1, jawBreaker(random));
            set(level, x + dx, y + 5, z - 1, jawBreaker(random));
            set(level, x + dx, y + 19, z - 24, jawBreaker(random));
            set(level, x + dx, y + 23, z - 24, jawBreaker(random));
        }

        for (int dy = 2; dy <= 4; dy++) {
            set(level, x - 1, y + dy, z - 1, jawBreaker(random));
            set(level, x + 2, y + dy, z - 1, jawBreaker(random));
        }

        for (int dy = 20; dy <= 22; dy++) {
            set(level, x - 1, y + dy, z - 24, jawBreaker(random));
            set(level, x + 2, y + dy, z - 24, jawBreaker(random));
        }

        clearDoor(level, x, y + 2, z - 1, 2, 3);
        clearDoor(level, x, y + 20, z - 24, 2, 3);
    }

    private void genMob189(WorldGenLevel level, RandomSource random, int x, int y, int z) {
        for (int i = 0; i < 22; i++) {
            for (int j = 0; j < 7; j++) {
                for (int k = 0; k < 55; k++) {
                    if (i == 0 || i == 21 || j == 0 || j == 6 || k == 0 || k == 54) {
                        BlockState wall =
                                random.nextInt(3) != 0
                                        ? CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState()
                                        : (random.nextInt(10) == 0
                                                ? CCBlocks.LICORICE_BLOCK.get().defaultBlockState()
                                                : CCBlocks.LICORICE_BRICK
                                                        .get()
                                                        .defaultBlockState());
                        set(level, x + i - 10, y + j + 1, z - k - 1, wall);
                    }
                }
            }
        }

        for (int kx = 6; kx < 56; kx++) {
            this.genRedstone189(level, x + 8, y - 1, z - kx);
            this.genRedstone189(level, x - 7, y - 1, z - kx);
        }

        for (int kx = 6; kx < 20; kx++) {
            if (kx != 13 && kx != 12) {
                this.genRedstone189(level, x - 12 + kx, y - 1, z - 55);
            }

            this.genRedstone189(level, x - 12 + kx, y - 1, z - 53);
            this.genRedstone189(level, x - 12 + kx, y - 1, z - 51);
        }

        set(level, x + 2, y, z - 55, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x - 1, y, z - 55, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x + 1, y, z - 55, wallTorchFromLegacyMeta(2, false));
        set(level, x, y, z - 55, wallTorchFromLegacyMeta(1, false));

        for (int i = 0; i < 8; i++) {
            this.genColumn189(level, random, x + 8, y + 1, z - 7 - i * 6, true, i + 1);
            this.genColumn189(level, random, x - 7, y + 1, z - 7 - i * 6, false, i + 1);
        }

        clearDoor(level, x, y + 2, z - 1, 2, 3);
        legacyIronDoor(level, x, y + 2, z - 55, 3, 8);
        legacyIronDoor(level, x + 1, y + 2, z - 55, 3, 9);
        set(level, x + 1, y, z - 53, repeater(Direction.EAST));
        set(level, x - 2, y, z - 51, repeater(Direction.WEST));
        this.legacyCorridorDoor189(level, x - 8, y, z + 4);
        this.posX += 55;
    }

    private void genColumn189(
            WorldGenLevel level, RandomSource random, int x, int y, int z, boolean side, int id) {
        set(level, x, y, z, Blocks.SPAWNER.defaultBlockState());
        configureRedstoneRoomJellySpawner(level, new BlockPos(x, y, z), random);
        set(level, x, y + 1, z, CCBlocks.LICORICE_BLOCK.get().defaultBlockState());
        set(level, x, y + 5, z, CCBlocks.LICORICE_BLOCK.get().defaultBlockState());
        set(level, x, y + 2, z, Blocks.REDSTONE_LAMP.defaultBlockState());
        set(level, x, y + 3, z, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x, y + 4, z, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(
                level,
                x + (side ? 2 : -2),
                y + 5,
                z,
                CCBlocks.LICORICE_BRICK.get().defaultBlockState());
        set(
                level,
                x + (side ? 1 : -1),
                y + 5,
                z,
                CCBlocks.LICORICE_BRICK.get().defaultBlockState());
        set(
                level,
                x + (side ? 2 : -2),
                y + 1,
                z,
                CCBlocks.LICORICE_BRICK.get().defaultBlockState());
        set(
                level,
                x + (side ? 1 : -1),
                y + 1,
                z,
                CCBlocks.LICORICE_BRICK.get().defaultBlockState());
        set(
                level,
                x + (side ? -1 : 1),
                y + 1,
                z + 1,
                CCBlocks.LICORICE_BRICK_SLAB.get().defaultBlockState());
        set(
                level,
                x + (side ? -1 : 1),
                y + 1,
                z - 1,
                CCBlocks.LICORICE_BRICK_SLAB.get().defaultBlockState());
        set(
                level,
                x + (side ? -1 : 1),
                y + 5,
                z + 1,
                slab(CCBlocks.LICORICE_BRICK_SLAB.get(), true));
        set(
                level,
                x + (side ? -1 : 1),
                y + 5,
                z - 1,
                slab(CCBlocks.LICORICE_BRICK_SLAB.get(), true));
        set(level, x + (side ? 2 : -2), y + 4, z, slab(CCBlocks.LICORICE_BRICK_SLAB.get(), true));
        set(level, x + (side ? 1 : -1), y + 4, z, slab(CCBlocks.LICORICE_BRICK_SLAB.get(), true));
        set(
                level,
                x + (side ? 2 : -2),
                y + 2,
                z,
                CCBlocks.LICORICE_BRICK_SLAB.get().defaultBlockState());
        set(
                level,
                x + (side ? 1 : -1),
                y + 2,
                z,
                CCBlocks.LICORICE_BRICK_SLAB.get().defaultBlockState());
        set(level, x + (side ? 1 : -1), y + 1, z + 1, legacyLicoriceStair(3));
        set(level, x + (side ? 2 : -2), y + 1, z + 1, legacyLicoriceStair(3));
        set(level, x, y + 1, z + 1, legacyLicoriceStair(3));
        set(level, x + (side ? 1 : -1), y + 5, z + 1, legacyLicoriceStair(7));
        set(level, x + (side ? 2 : -2), y + 5, z + 1, legacyLicoriceStair(7));
        set(level, x, y + 5, z + 1, legacyLicoriceStair(7));
        set(level, x + (side ? 1 : -1), y + 1, z - 1, legacyLicoriceStair(2));
        set(level, x + (side ? 2 : -2), y + 1, z - 1, legacyLicoriceStair(2));
        set(level, x, y + 1, z - 1, legacyLicoriceStair(2));
        set(level, x + (side ? 1 : -1), y + 5, z - 1, legacyLicoriceStair(6));
        set(level, x + (side ? 2 : -2), y + 5, z - 1, legacyLicoriceStair(6));
        set(level, x, y + 5, z - 1, legacyLicoriceStair(6));
        set(level, x, y + 2, z - 1, CCBlocks.LICORICE_BRICK_SLAB.get().defaultBlockState());
        set(level, x, y + 2, z + 1, CCBlocks.LICORICE_BRICK_SLAB.get().defaultBlockState());
        set(
                level,
                x + (side ? -1 : 1),
                y + 1,
                z,
                Blocks.LEVER
                        .defaultBlockState()
                        .setValue(LeverBlock.FACE, AttachFace.WALL)
                        .setValue(LeverBlock.FACING, side ? Direction.WEST : Direction.EAST)
                        .setValue(LeverBlock.POWERED, false));
        set(level, x + (side ? 1 : -1), y + 1, z, wallTorchFromLegacyMeta(side ? 1 : 2, true));
        this.genRedstone189(level, x + (side ? 1 : -1), y - 1, z);
        this.genRedstone189(level, x + (side ? 1 : -1), y - 2, z - 1);
        clearDoor(level, x + (side ? 1 : -1), y, z - 1, 1, 1);
        if (id != 8) {
            set(level, x, y - 1, z - 2, repeater(Direction.SOUTH));
        }
    }

    private void genMiniBossRoom189(WorldGenLevel level, RandomSource random, int x, int y, int z) {
        y -= 2;

        for (int i = 0; i < 24; i++) {
            for (int j = 0; j < 24; j++) {
                for (int k = 0; k < 24; k++) {
                    if (i == 0 || i == 23 || j == 0 || j == 1 || j == 23 || k == 0 || k == 23) {
                        set(level, x + i - 11, y + j, z - k - 1, jawBreaker(random));
                    }

                    if (k != 0
                            && k != 23
                            && i != 23
                            && i != 0
                            && j == 1
                            && (i == 1 || i == 3 || i == 5 || i == 7 || i == 22 || i == 20
                                    || i == 18 || i == 16 || k == 1 || k == 3 || k == 5 || k == 7
                                    || k == 22 || k == 20 || k == 18 || k == 16)) {
                        set(
                                level,
                                x + i - 11,
                                y + j,
                                z - k - 1,
                                CCBlocks.GRENADINE.get().defaultBlockState());
                    }

                    if (j == 6 && (i == 1 || i == 22 || k == 1 || k == 22)) {
                        set(level, x + i - 11, y + j, z - k - 1, jawBreaker(random));
                    }

                    if (j == 6
                            && (i == 1 && k == 1
                                    || i == 22 && k == 1
                                    || i == 1 && k == 22
                                    || i == 22 && k == 22)) {
                        set(
                                level,
                                x + i - 11,
                                y + j,
                                z - k - 1,
                                CCBlocks.GRENADINE.get().defaultBlockState());
                    }
                }
            }
        }

        set(level, x - 10, y + 23, z - 2, Blocks.GLASS.defaultBlockState());
        set(level, x + 11, y + 23, z - 2, Blocks.GLASS.defaultBlockState());
        set(level, x - 10, y + 23, z - 23, Blocks.GLASS.defaultBlockState());
        set(level, x + 11, y + 23, z - 23, Blocks.GLASS.defaultBlockState());
        set(level, x, y + 2, z - 24, CCBlocks.JELLY_SENTRY_KEY_HOLE.get().defaultBlockState());
        set(level, x, y + 3, z - 24, CCBlocks.JELLY_SENTRY_KEY_HOLE.get().defaultBlockState());
        clearDoor(level, x, y + 2, z - 1, 2, 4);
        clearDoor(level, x, y + 4, z - 1, 2, 2);
        set(level, x, y + 2, z - 24, CCBlocks.JELLY_SENTRY_KEY_HOLE.get().defaultBlockState());
        set(level, x, y + 3, z - 24, CCBlocks.JELLY_SENTRY_KEY_HOLE.get().defaultBlockState());
        purgeEntityType(level, CCEntityTypes.PEZ_JELLY.get(), x - 11, y, z - 24, x + 12, y + 24, z);
        spawnEntity(level, CCEntityTypes.PEZ_JELLY.get(), x + 1.0, y + 2.0, z - 12.0, random);
        ensureEntityPresent(
                level,
                CCEntityTypes.PEZ_JELLY.get(),
                x - 11,
                y,
                z - 24,
                x + 12,
                y + 24,
                z,
                x + 1.0,
                y + 2.0,
                z - 12.0,
                random);
        this.legacyCorridorDoor189(level, x - 8, y + 2, z + 4);
        this.posX += 24;
    }

    private void fillLoweredPezGap(WorldGenLevel level, int x, int y, int z) {
        BlockState wall = CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState();

        for (int dy = 0; dy <= 4; dy++) {
            set(level, x - 1, y + dy, z - 1, wall);
            set(level, x + 2, y + dy, z - 1, wall);
        }

        for (int dx = -1; dx <= 2; dx++) {
            set(level, x + dx, y + 4, z - 1, wall);
        }

        for (int dx = 0; dx <= 1; dx++) {
            set(level, x + dx, y, z - 1, wall);
            set(level, x + dx, y + 1, z - 1, wall);
        }

        clearDoor(level, x, y + 2, z - 1, 2, 2);
    }

    private void fillLoweredKingGap(WorldGenLevel level, int x, int y, int z) {
        this.flattenKingEntranceWall(level, x, y, z);
    }

    private void flattenKingEntranceWall(WorldGenLevel level, int x, int y, int z) {
        BlockState wall = CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState();

        for (int dx = -1; dx <= 2; dx++) {
            for (int dy = 0; dy <= 5; dy++) {
                set(level, x + dx, y + dy, z - 1, wall);
            }
        }

        set(level, x, y - 1, z, wall);
        set(level, x + 1, y - 1, z, wall);
        clearDoor(level, x, y + 2, z - 1, 2, 3);
        set(level, x, y + 2, z - 1, wall);
        set(level, x + 1, y + 2, z - 1, wall);
    }

    private void genBossRoom189(WorldGenLevel level, RandomSource random, int x, int y, int z) {
        for (int i = 0; i < 50; i++) {
            for (int j = 0; j < 50; j++) {
                for (int k = 0; k < 49; k++) {
                    if (i == 0 || i == 49 || j == 0 || j == 1 || j == 49 || k == 0 || k == 48) {
                        set(level, x + i - 24, y + j - 1, z - k - 1, jawBreaker(random));
                    }
                }
            }
        }

        for (int i = 0; i < 50; i += 2) {
            for (int kx = 0; kx < 49; kx++) {
                if (i != 0 && i != 49 && kx != 0 && kx != 48) {
                    set(
                            level,
                            x + i - 24,
                            y,
                            z - kx - 1,
                            CCBlocks.CANDY_CANE_SLAB.get().defaultBlockState());
                }
            }
        }

        for (int i = 0; i < 50; i++) {
            for (int kxx = 0; kxx < 49; kxx += 2) {
                if (i != 0 && i != 49 && kxx != 0 && kxx != 48) {
                    set(
                            level,
                            x + i - 24,
                            y,
                            z - kxx - 1,
                            CCBlocks.CANDY_CANE_SLAB.get().defaultBlockState());
                }
            }
        }

        set(level, x - 23, y + 48, z - 2, Blocks.GLASS.defaultBlockState());
        set(level, x + 24, y + 48, z - 2, Blocks.GLASS.defaultBlockState());
        set(level, x - 23, y + 48, z - 48, Blocks.GLASS.defaultBlockState());
        set(level, x + 24, y + 48, z - 48, Blocks.GLASS.defaultBlockState());
        clearDoor(level, x, y + 2, z - 1, 2, 1);
        clearDoor(level, x, y + 3, z - 1, 2, 2);
        set(level, x, y + 2, z - 49, CCBlocks.JELLY_BOSS_KEY_HOLE.get().defaultBlockState());
        set(level, x, y + 1, z - 49, CCBlocks.JELLY_BOSS_KEY_HOLE.get().defaultBlockState());
        purgeEntityType(
                level, CCEntityTypes.KING_SLIME.get(), x - 24, y - 1, z - 49, x + 25, y + 50, z);
        spawnEntity(level, CCEntityTypes.KING_SLIME.get(), x + 1.0, y + 2.0, z - 25.0, random);
        ensureEntityPresent(
                level,
                CCEntityTypes.KING_SLIME.get(),
                x - 24,
                y - 1,
                z - 49,
                x + 25,
                y + 50,
                z,
                x + 1.0,
                y + 2.0,
                z - 25.0,
                random);
        this.legacyCorridorDoor189(level, x - 8, y + 1, z + 4);
        this.posX += 49;
    }

    private void genReward189(WorldGenLevel level, RandomSource random, int x, int y, int z) {
        for (int i = 0; i < 24; i++) {
            for (int j = 0; j < 24; j++) {
                for (int k = 0; k < 24; k++) {
                    if (i == 0 || i == 23 || j == 0 || j == 1 || j == 23 || k == 0 || k == 23) {
                        set(level, x + i - 11, y + j, z - k - 1, jawBreaker(random));
                    }

                    if (k != 0
                            && k != 23
                            && i != 23
                            && i != 0
                            && j == 1
                            && (i == 1 || i == 3 || i == 5 || i == 7 || i == 22 || i == 20
                                    || i == 18 || i == 16 || k == 1 || k == 3 || k == 5 || k == 7
                                    || k == 22 || k == 20 || k == 18 || k == 16)) {
                        set(
                                level,
                                x + i - 11,
                                y + j,
                                z - k - 1,
                                CCBlocks.GRENADINE.get().defaultBlockState());
                    }

                    if ((j == 12 || j == 6) && (i == 1 || i == 22 || k == 1 || k == 22)) {
                        set(level, x + i - 11, y + j, z - k - 1, jawBreaker(random));
                    }

                    if ((j == 12 || j == 6)
                            && (i == 1 && k == 1
                                    || i == 22 && k == 1
                                    || i == 1 && k == 22
                                    || i == 22 && k == 22)) {
                        set(
                                level,
                                x + i - 11,
                                y + j,
                                z - k - 1,
                                CCBlocks.GRENADINE.get().defaultBlockState());
                    }
                }
            }
        }

        set(level, x + 1, y + 2, z - 1, Blocks.AIR.defaultBlockState());
        set(level, x, y + 2, z - 1, Blocks.AIR.defaultBlockState());
        set(level, x + 1, y + 3, z - 1, Blocks.AIR.defaultBlockState());
        set(level, x, y + 3, z - 1, Blocks.AIR.defaultBlockState());
        BlockPos chestPos = new BlockPos(x + 1, y + 2, z - 13);
        this.finalRewardChest(level, random, chestPos);
        set(
                level,
                x + 1,
                y + 2,
                z - 15,
                DungeonTeleporterBlock.state(
                        DungeonTeleporterBlock.DungeonKind.JELLY,
                        DungeonTeleporterBlock.PortalRole.END));
    }

    private static boolean canFit(WorldGenLevel level, BlockPos origin) {
        int minY = origin.getY() - 8;
        int maxY = origin.getY() + 36;
        if (minY > level.getMinBuildHeight() && maxY < level.getMaxBuildHeight()) {
            for (int x = -18; x <= 18; x += 18) {
                for (int z = -18; z <= 18; z += 18) {
                    BlockPos pos = origin.offset(x, 0, z);
                    if (level.getBlockState(pos).isAir()
                            || level.getBlockState(pos.below()).isAir()) {
                        return false;
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private void legacyEntranceDoor189(WorldGenLevel level, int x, int y, int z) {
        this.placeLegacyDoorRedstone189(level, x, y, z);
        set(level, x + 7, y + 2, z, CCBlocks.LICORICE_BRICK.get().defaultBlockState());
        set(level, x + 10, y + 2, z, CCBlocks.LICORICE_BRICK.get().defaultBlockState());
        set(level, x + 8, y + 5, z, CCBlocks.LICORICE_BRICK.get().defaultBlockState());
        set(level, x + 9, y + 5, z, CCBlocks.LICORICE_BRICK.get().defaultBlockState());
        set(level, x + 8, y + 3, z, licoriceDoorStair(Direction.WEST, true));
        set(level, x + 9, y + 3, z, licoriceDoorStair(Direction.EAST, true));
        set(level, x + 8, y + 4, z, licoriceDoorStair(Direction.WEST, true));
        set(level, x + 9, y + 4, z, licoriceDoorStair(Direction.EAST, true));
        set(level, x + 8, y + 2, z, legacyLicoriceStair(3));
        set(level, x + 9, y + 2, z, legacyLicoriceStair(3));
        set(level, x + 8, y + 1, z + 1, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x + 9, y + 1, z + 1, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x + 8, y + 2, z + 1, pressurePlate());
        set(level, x + 9, y + 2, z + 1, pressurePlate());
    }

    private void legacyCorridorDoor189(WorldGenLevel level, int x, int y, int z) {
        this.placeLegacyDoorRedstone189(level, x, y, z);
        set(level, x + 7, y + 2, z, CCBlocks.LICORICE_BRICK.get().defaultBlockState());
        set(level, x + 10, y + 2, z, CCBlocks.LICORICE_BRICK.get().defaultBlockState());
        set(level, x + 8, y + 3, z, licoriceDoorStair(Direction.WEST, true));
        set(level, x + 9, y + 3, z, licoriceDoorStair(Direction.EAST, true));
        set(level, x + 8, y + 4, z, licoriceDoorStair(Direction.WEST, true));
        set(level, x + 9, y + 4, z, licoriceDoorStair(Direction.EAST, true));
        set(level, x + 8, y + 2, z, slab(CCBlocks.LICORICE_BRICK_SLAB.get(), false));
        set(level, x + 9, y + 2, z, slab(CCBlocks.LICORICE_BRICK_SLAB.get(), false));
        set(level, x + 8, y + 1, z + 1, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x + 9, y + 1, z + 1, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x + 8, y + 2, z + 1, pressurePlate());
        set(level, x + 9, y + 2, z + 1, pressurePlate());
    }

    private void placeLegacyDoorRedstone189(WorldGenLevel level, int x, int y, int z) {
        set(level, x + 6, y + 3, z, legacyStickyPiston(13));
        set(level, x + 6, y + 4, z, legacyStickyPiston(13));
        set(level, x + 7, y + 3, z, legacyPistonHead(13));
        set(level, x + 7, y + 4, z, legacyPistonHead(13));
        set(level, x + 11, y + 3, z, legacyStickyPiston(12));
        set(level, x + 11, y + 4, z, legacyStickyPiston(12));
        set(level, x + 10, y + 3, z, legacyPistonHead(12));
        set(level, x + 10, y + 4, z, legacyPistonHead(12));
        this.genRedstone189(level, x + 9, y, z);
        this.genRedstone189(level, x + 8, y, z);
        this.genRedstone189(level, x + 11, y, z);
        this.genRedstone189(level, x + 6, y, z);
        this.genRedstone189(level, x + 11, y, z + 1);
        this.genRedstone189(level, x + 6, y, z + 1);
        this.genRedstone189(level, x + 12, y + 1, z + 1);
        this.genRedstone189(level, x + 5, y + 1, z + 1);
        this.genRedstone189(level, x + 13, y + 1, z + 1);
        this.genRedstone189(level, x + 4, y + 1, z + 1);
        this.genRedstone189(level, x + 14, y + 1, z + 1);
        this.genRedstone189(level, x + 3, y + 1, z + 1);
        this.genRedstone189(level, x + 15, y + 1, z + 1);
        this.genRedstone189(level, x + 2, y + 1, z + 1);
        set(level, x + 10, y, z, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x + 7, y, z, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        placeOpposingPistonRepeaters(level, x + 7, x + 10, y + 1, z);
        this.genRedstone189(level, x + 15, y + 2, z);
        this.genRedstone189(level, x + 2, y + 2, z);
        this.genRedstone189(level, x + 14, y + 2, z);
        this.genRedstone189(level, x + 3, y + 2, z);
        set(level, x + 13, y + 3, z, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x + 4, y + 3, z, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x + 12, y + 4, z, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x + 5, y + 4, z, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x + 5, y + 3, z, wallTorchFromLegacyMeta(1, true));
        set(level, x + 12, y + 3, z, wallTorchFromLegacyMeta(2, true));
        set(level, x + 14, y + 3, z + 1, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x + 3, y + 3, z + 1, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        this.reinforceLegacyDoorCircuit189(level, x, y, z);
    }

    private void genRedstone189(WorldGenLevel level, int x, int y, int z) {
        set(level, x, y, z, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x, y + 1, z, redstoneWire());
    }

    private void reinforceLegacyDoorCircuit189(WorldGenLevel level, int x, int y, int z) {
        int[][] redstoneRuns =
                new int[][] {
                    {9, 0, 0},
                    {8, 0, 0},
                    {11, 0, 0},
                    {6, 0, 0},
                    {11, 0, 1},
                    {6, 0, 1},
                    {12, 1, 1},
                    {5, 1, 1},
                    {13, 1, 1},
                    {4, 1, 1},
                    {14, 1, 1},
                    {3, 1, 1},
                    {15, 1, 1},
                    {2, 1, 1},
                    {15, 2, 0},
                    {2, 2, 0},
                    {14, 2, 0},
                    {3, 2, 0}
                };

        for (int[] offset : redstoneRuns) {
            this.genRedstone189(level, x + offset[0], y + offset[1], z + offset[2]);
        }

        set(level, x + 7, y, z, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        set(level, x + 10, y, z, CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState());
        placeOpposingPistonRepeaters(level, x + 7, x + 10, y + 1, z);
    }

    private static void placeOpposingPistonRepeaters(
            WorldGenLevel level, int westDoorX, int eastDoorX, int y, int z) {
        set(level, westDoorX, y, z, repeater(Direction.EAST));
        set(level, eastDoorX, y, z, repeater(Direction.WEST));
    }

    private static void legacyIronDoor(
            WorldGenLevel level, int x, int y, int z, int lowerMeta, int upperMeta) {
        Direction facing =
                switch (lowerMeta & 3) {
                    case 0 -> Direction.EAST;
                    case 1 -> Direction.SOUTH;
                    case 2 -> Direction.WEST;
                    default -> Direction.NORTH;
                };
        boolean open = (lowerMeta & 4) != 0;
        boolean rightHinge = (upperMeta & 1) != 0;
        boolean powered = (upperMeta & 2) != 0;
        BlockState lower =
                Blocks.IRON_DOOR
                        .defaultBlockState()
                        .setValue(DoorBlock.FACING, facing)
                        .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
                        .setValue(
                                DoorBlock.HINGE,
                                rightHinge ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT)
                        .setValue(DoorBlock.OPEN, open)
                        .setValue(DoorBlock.POWERED, powered);
        BlockState upper = lower.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
        set(level, x, y, z, lower);
        set(level, x, y + 1, z, upper);
    }

    private static BlockState licoriceDoorStair(Direction facing, boolean top) {
        return CCBlocks.LICORICE_BRICK_STAIRS
                .get()
                .defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM);
    }

    private static BlockState legacyLicoriceStair(int meta) {
        Direction facing =
                switch (meta & 3) {
                    case 0 -> Direction.EAST;
                    case 1 -> Direction.WEST;
                    case 2 -> Direction.SOUTH;
                    default -> Direction.NORTH;
                };
        return licoriceDoorStair(facing, (meta & 4) != 0);
    }

    private static Direction legacyDirectionalMeta(int meta) {
        return switch (meta & 7) {
            case 0 -> Direction.DOWN;
            case 1 -> Direction.UP;
            case 2 -> Direction.NORTH;
            case 3 -> Direction.SOUTH;
            case 4 -> Direction.WEST;
            case 5 -> Direction.EAST;
            default -> Direction.NORTH;
        };
    }

    private static BlockState legacyStickyPiston(int meta) {
        return Blocks.STICKY_PISTON
                .defaultBlockState()
                .setValue(BlockStateProperties.FACING, legacyDirectionalMeta(meta))
                .setValue(BlockStateProperties.EXTENDED, (meta & 8) != 0);
    }

    private static BlockState legacyPistonHead(int meta) {
        return Blocks.PISTON_HEAD
                .defaultBlockState()
                .setValue(PistonHeadBlock.FACING, legacyDirectionalMeta(meta))
                .setValue(PistonHeadBlock.TYPE, PistonType.STICKY)
                .setValue(PistonHeadBlock.SHORT, false);
    }

    private static BlockState wallTorchFromLegacyMeta(int meta, boolean lit) {
        Direction facing =
                switch (meta) {
                    case 1 -> Direction.EAST;
                    case 2 -> Direction.WEST;
                    case 3 -> Direction.SOUTH;
                    case 4 -> Direction.NORTH;
                    default -> Direction.NORTH;
                };
        BlockState state =
                Blocks.REDSTONE_WALL_TORCH
                        .defaultBlockState()
                        .setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
        return state.hasProperty(BlockStateProperties.LIT)
                ? state.setValue(BlockStateProperties.LIT, lit)
                : state;
    }

    private static BlockState redstoneWire() {
        return Blocks.REDSTONE_WIRE
                .defaultBlockState()
                .setValue(BlockStateProperties.POWER, 0)
                .setValue(RedStoneWireBlock.NORTH, RedstoneSide.SIDE)
                .setValue(RedStoneWireBlock.EAST, RedstoneSide.SIDE)
                .setValue(RedStoneWireBlock.SOUTH, RedstoneSide.SIDE)
                .setValue(RedStoneWireBlock.WEST, RedstoneSide.SIDE);
    }

    private static BlockState repeater(Direction facing) {
        return Blocks.REPEATER
                .defaultBlockState()
                .setValue(RepeaterBlock.FACING, facing)
                .setValue(RepeaterBlock.POWERED, false);
    }

    private static BlockState stickyPiston(Direction facing) {
        return Blocks.STICKY_PISTON
                .defaultBlockState()
                .setValue(BlockStateProperties.FACING, facing)
                .setValue(BlockStateProperties.EXTENDED, false);
    }

    private static BlockState pressurePlate() {
        return Blocks.STONE_PRESSURE_PLATE
                .defaultBlockState()
                .setValue(BlockStateProperties.POWERED, false);
    }

    private static BlockState slab(Block block, boolean top) {
        return block.defaultBlockState()
                .setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
    }

    private static void clearDoor(WorldGenLevel level, int x, int y, int z, int width, int height) {
        for (int dx = 0; dx < width; dx++) {
            for (int dy = 0; dy < height; dy++) {
                set(level, new BlockPos(x + dx, y + dy, z), Blocks.AIR.defaultBlockState());
            }
        }
    }

    private static void spawnEntity(
            WorldGenLevel level,
            EntityType<?> type,
            double x,
            double y,
            double z,
            RandomSource random) {
        Entity entity = null;
        if (level instanceof ServerLevel serverLevel) {
            entity = type.create(serverLevel);
        } else if (level instanceof WorldGenRegion region) {
            entity = type.create(region.getLevel());
        } else {
            entity = type.create(level.getLevel());
        }

        if (entity != null) {
            BlockPos pos = BlockPos.containing(x, y, z);
            entity.moveTo(x, y, z, random.nextFloat() * 360.0F, 0.0F);
            if (entity instanceof Mob mob) {
                mob.finalizeSpawn(
                        level,
                        level.getCurrentDifficultyAt(pos),
                        MobSpawnType.STRUCTURE,
                        null,
                        null);
                mob.setPersistenceRequired();
            }

            if (entity instanceof BasicCandySlimeEntity slime
                    && (type == CCEntityTypes.PEZ_JELLY.get()
                            || type == CCEntityTypes.KING_SLIME.get()
                            || type == CCEntityTypes.JELLY_QUEEN.get())) {
                slime.prepareDungeonBossSpawn();
            }

            if (level instanceof ServerLevel serverLevel) {
                serverLevel.addFreshEntity(entity);
            } else if (level instanceof WorldGenRegion region) {
                region.addFreshEntity(entity);
            }
        }
    }

    private static void ensureEntityPresent(
            WorldGenLevel level,
            EntityType<?> type,
            int minX,
            int minY,
            int minZ,
            int maxX,
            int maxY,
            int maxZ,
            double x,
            double y,
            double z,
            RandomSource random) {
        if (level instanceof ServerLevel serverLevel) {
            AABB bounds = new AABB(minX, minY, minZ, maxX + 1, maxY + 1, maxZ + 1);
            if (!serverLevel.getEntities(type, bounds, Entity::isAlive).isEmpty()) {
                return;
            }
        }

        spawnEntity(level, type, x, y, z, random);
    }

    private static void purgeEntityType(
            WorldGenLevel level,
            EntityType<?> type,
            int minX,
            int minY,
            int minZ,
            int maxX,
            int maxY,
            int maxZ) {
        if (level instanceof ServerLevel serverLevel) {
            AABB bounds = new AABB(minX, minY, minZ, maxX + 1, maxY + 1, maxZ + 1);

            for (Entity entity : serverLevel.getEntities(type, bounds, Entity::isAlive)) {
                entity.discard();
            }
        }
    }

    private static void set(WorldGenLevel level, int x, int y, int z, BlockState state) {
        set(level, new BlockPos(x, y, z), state);
    }

    private static void setStatic(WorldGenLevel level, int x, int y, int z, BlockState state) {
        level.setBlock(new BlockPos(x, y, z), state, 18);
    }

    private void lootChest(WorldGenLevel level, RandomSource random, BlockPos pos) {
        set(level, pos, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
            chest.setLootTable(LOOT_TABLE, random.nextLong());
        }
    }

    private void keyChest(WorldGenLevel level, BlockPos pos, Item key) {
        set(level, pos, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
            chest.setItem(11, new ItemStack(CCItems.GUMMY.get(), 8));
            chest.setItem(13, new ItemStack(key));
            chest.setItem(15, new ItemStack(CCItems.PEZ.get(), 4));
        }
    }

    private void finalRewardChest(WorldGenLevel level, RandomSource random, BlockPos pos) {
        BlockState state =
                CCBlocks.MARSHMALLOW_CHEST_DARK
                        .get()
                        .defaultBlockState()
                        .setValue(MarshmallowChestBlock.FACING, Direction.SOUTH)
                        .setValue(MarshmallowChestBlock.TYPE, ChestType.SINGLE);
        set(level, pos, state);
        if (level.getBlockEntity(pos) instanceof MarshmallowChestBlockEntity chest) {
            chest.setLootTable(LOOT_TABLE, random.nextLong());
            chest.setItem(13, new ItemStack(CCItems.JELLY_CROWN.get()));
        }
    }

    private static BlockState jawBreaker(RandomSource random) {
        return random.nextInt(10) == 0
                ? CCBlocks.JAW_BREAKER_LIGHT.get().defaultBlockState()
                : CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState();
    }

    private static void setSpawner(WorldGenLevel level, BlockPos pos, EntityType<?> entityType) {
        set(level, pos, Blocks.SPAWNER.defaultBlockState());
        if (level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) {
            spawner.setEntityId(entityType, level.getRandom());
        }
    }

    private static void configureRedstoneRoomJellySpawner(
            WorldGenLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) {
            spawner.setEntityId(randomRedstoneRoomJelly(random), level.getRandom());
            CompoundTag spawnerData = spawner.saveWithFullMetadata();
            ListTag potentials = new ListTag();
            addSpawnerPotential(potentials, CCEntityTypes.YELLOW_JELLY.get(), 1);
            addSpawnerPotential(potentials, CCEntityTypes.RED_JELLY.get(), 1);
            addSpawnerPotential(potentials, CCEntityTypes.TORNADO_JELLY.get(), 1);
            spawnerData.put("SpawnPotentials", potentials);
            spawnerData.putShort("MinSpawnDelay", (short) 200);
            spawnerData.putShort("MaxSpawnDelay", (short) 800);
            spawnerData.putShort("SpawnCount", (short) 4);
            spawner.load(spawnerData);
            spawner.setChanged();
        }
    }

    private static void addSpawnerPotential(ListTag list, EntityType<?> type, int weight) {
        ResourceLocation id = EntityType.getKey(type);
        if (id != null) {
            CompoundTag entry = new CompoundTag();
            CompoundTag data = new CompoundTag();
            CompoundTag entity = new CompoundTag();
            entity.putString("id", id.toString());
            data.put("entity", entity);
            entry.put("data", data);
            entry.putInt("weight", weight);
            list.add(entry);
        }
    }

    private static EntityType<?> randomRedstoneRoomJelly(RandomSource random) {
        return switch (random.nextInt(3)) {
            case 0 -> (EntityType) CCEntityTypes.YELLOW_JELLY.get();
            case 1 -> (EntityType) CCEntityTypes.RED_JELLY.get();
            default -> (EntityType) CCEntityTypes.TORNADO_JELLY.get();
        };
    }

    private static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 2);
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
}
