package io.github.catsightgk.confect.world.levelgen;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCWorldgen;
import io.github.catsightgk.confect.world.levelgen.noise.LegacyPerlinOctaveNoise;
import io.github.catsightgk.confect.world.levelgen.structure.CandyFeatureLocator;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.GenerationStep.Carving;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.material.FluidState;

public class CandyWorldChunkGenerator extends ChunkGenerator {
    public static final Codec<CandyWorldChunkGenerator> CODEC =
            RecordCodecBuilder.create(
                    instance ->
                            instance.group(
                                            BiomeSource.CODEC
                                                    .fieldOf("biome_source")
                                                    .forGetter(ChunkGenerator::getBiomeSource))
                                    .apply(instance, CandyWorldChunkGenerator::new));
    private static final int MIN_Y = 0;
    private static final int HEIGHT = 256;
    private static final int SEA_LEVEL = 63;
    private static final int LAVA_LEVEL = 10;
    private static final int CARVER_RANGE = 8;
    private static final int NOISE_SIZE_XZ = 5;
    private static final int NOISE_SIZE_Y = 33;
    private static final int MAX_POND_SCAN_COLUMNS = 32768;
    private static final int CELL_WIDTH = 4;
    private static final int CELL_HEIGHT = 8;
    private static final double COORDINATE_SCALE = 684.412;
    private static final double HEIGHT_SCALE = 684.412;
    private static final double MAIN_NOISE_SCALE_XZ = 80.0;
    private static final double MAIN_NOISE_SCALE_Y = 160.0;
    private static final double LOWER_LIMIT_SCALE = 512.0;
    private static final double UPPER_LIMIT_SCALE = 512.0;
    private static final double DEPTH_NOISE_SCALE_XZ = 200.0;
    private static final double BIOME_DEPTH_WEIGHT = 1.0;
    private static final double BIOME_SCALE_WEIGHT = 1.0;
    private static final double BIOME_DEPTH_OFFSET = 0.0;
    private static final double BIOME_SCALE_OFFSET = 0.0;
    private static final double BASE_SIZE = 8.5;
    private static final double STRETCH_Y = 12.0;
    private static final ResourceLocation PLAINS =
            ResourceLocation.fromNamespaceAndPath("minecraft", "plains");
    private static final ResourceLocation SUGAR_OCEANS =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "sugar_oceans");
    private static final ResourceLocation SUGAR_RIVER =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "sugar_river");
    private static final ResourceLocation WHITE_CHOCOLATE_RIVER =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "white_chocolate_river");
    private static final ResourceLocation COTTON_CANDY_PLAINS =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "cotton_candy_plains");
    private static final ResourceLocation CHOCOLATE_FOREST =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "chocolate_forest");
    private static final ResourceLocation GUMMY_SWAMP =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "gummy_swamp");
    private static final ResourceLocation SUGAR_MOUNTAINS =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "sugar_mountains");
    private static final ResourceLocation SUGAR_HELL_MOUNTAINS =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "sugar_hell_mountains");
    private static final ResourceLocation ICE_CREAM_SKY_MOUNTAINS =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "ice_cream_sky_mountains");
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState WATER = Blocks.WATER.defaultBlockState();
    private static final BlockState FLAT_BOTTOM =
            CCBlocks.JAW_BREAKER_BLOCK.get().defaultBlockState();
    private static final BlockState BASE_STONE =
            CCBlocks.CRYSTALLIZED_SUGAR.get().defaultBlockState();
    private static final BlockState LIQUID_CANDY = CCBlocks.LIQUID_CANDY.get().defaultBlockState();
    private static final BlockState LIQUID_CHOCOLATE =
            CCBlocks.LIQUID_CHOCOLATE.get().defaultBlockState();
    private static final float[] PARABOLIC_FIELD = makeParabolicField();
    private static final ResourceLocation LEGACY_RANDOM =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "legacy_major_release");
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final int BANK_BLEND_WIDTH = 12;
    private static final int NO_RIVER_CAP = HEIGHT - 1;
    private final Cache<Long, int[]> riverProfiles =
            CacheBuilder.newBuilder().maximumSize(256).build();
    private volatile TerrainSeed terrainSeed;
    private final Map<Long, CandyWorldChunkGenerator.BiomeShape> biomeShapeCache =
            new ConcurrentHashMap<>();
    private final Map<Long, Boolean> pondChocolateCache = new ConcurrentHashMap<>();
    private final Map<Long, Boolean> openWaterColumnCache = new ConcurrentHashMap<>();

    private record TerrainSeed(RandomState random, long worldSeed, LegacyTerrainNoise noise) {}

    public CandyWorldChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CCWorldgen.CANDY_WORLD_CHUNK_GENERATOR.get();
    }

    @Override
    public Pair<BlockPos, Holder<Structure>> findNearestMapStructure(
            ServerLevel level,
            HolderSet<Structure> structures,
            BlockPos center,
            int radius,
            boolean skipKnownStructures) {
        Pair<BlockPos, Holder<Structure>> located =
                CandyFeatureLocator.find(this, level, structures, center, radius);
        return located != null
                ? located
                : super.findNearestMapStructure(
                        level, structures, center, radius, skipKnownStructures);
    }

    @Override
    public void createStructures(
            RegistryAccess registryAccess,
            ChunkGeneratorStructureState structureState,
            StructureManager structureManager,
            ChunkAccess chunk,
            StructureTemplateManager templateManager) {
        this.syncBiomeSourceSeed(structureState.randomState());
        super.createStructures(
                registryAccess, structureState, structureManager, chunk, templateManager);
    }

    @Override
    public CompletableFuture<ChunkAccess> createBiomes(
            Executor executor,
            RandomState randomState,
            Blender blender,
            StructureManager structureManager,
            ChunkAccess chunk) {
        this.syncBiomeSourceSeed(randomState);
        return super.createBiomes(executor, randomState, blender, structureManager, chunk);
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(
            Executor executor,
            Blender blender,
            RandomState randomState,
            StructureManager structureManager,
            ChunkAccess chunk) {
        return CompletableFuture.supplyAsync(
                () -> {
                    this.syncBiomeSourceSeed(randomState);
                    this.fillLegacyTerrain(chunk, randomState);
                    Heightmap.primeHeightmaps(
                            chunk,
                            Set.of(
                                    Types.WORLD_SURFACE_WG,
                                    Types.OCEAN_FLOOR_WG,
                                    Types.MOTION_BLOCKING,
                                    Types.MOTION_BLOCKING_NO_LEAVES));
                    return chunk;
                },
                executor);
    }

    private void syncBiomeSourceSeed(RandomState randomState) {
        TerrainSeed current = this.terrainSeed;
        if (current != null && current.random() == randomState) {
            return;
        }
        synchronized (this) {
            current = this.terrainSeed;
            if (current != null && current.random() == randomState) {
                return;
            }
            var factory = randomState.getOrCreateRandomFactory(LEGACY_RANDOM);
            long seed = factory.fromHashOf("world").nextLong();
            if (current == null || current.worldSeed() != seed) {
                this.biomeShapeCache.clear();
                this.pondChocolateCache.clear();
                this.openWaterColumnCache.clear();
                this.riverProfiles.invalidateAll();
            }
            if (this.getBiomeSource() instanceof CandyBiomeSource source) {
                source.setWorldSeed(seed);
            }
            this.terrainSeed =
                    new TerrainSeed(
                            randomState,
                            seed,
                            new LegacyTerrainNoise(factory.fromHashOf("terrain").nextLong()));
        }
    }

    private long worldSeed(RandomState randomState) {
        this.syncBiomeSourceSeed(randomState);
        return this.terrainSeed.worldSeed();
    }

    private void fillLegacyTerrain(ChunkAccess chunk, RandomState randomState) {
        ChunkPos pos = chunk.getPos();
        double[] heightMap = this.generateHeightMap(pos.x * 4, pos.z * 4, randomState);
        MutableBlockPos mutable = new MutableBlockPos();
        int[] worldXs = new int[16];
        int[] worldZs = new int[16];

        for (int i = 0; i < 16; i++) {
            worldXs[i] = pos.getBlockX(i);
            worldZs[i] = pos.getBlockZ(i);
        }

        BlockState[] columnFluids = new BlockState[256];
        int[] riverCaps = this.riverProfile(pos.x, pos.z, randomState);
        int minY = chunk.getMinBuildHeight();
        int maxY = chunk.getMaxBuildHeight();

        for (int cellX = 0; cellX < 4; cellX++) {
            int x0 = cellX * 5;
            int x1 = (cellX + 1) * 5;

            for (int cellZ = 0; cellZ < 4; cellZ++) {
                int z0 = (x0 + cellZ) * 33;
                int z1 = (x0 + cellZ + 1) * 33;
                int z2 = (x1 + cellZ) * 33;
                int z3 = (x1 + cellZ + 1) * 33;

                for (int cellY = 0; cellY < 32; cellY++) {
                    double density000 = heightMap[z0 + cellY];
                    double density001 = heightMap[z1 + cellY];
                    double density100 = heightMap[z2 + cellY];
                    double density101 = heightMap[z3 + cellY];
                    double step000 = (heightMap[z0 + cellY + 1] - density000) / 8.0;
                    double step001 = (heightMap[z1 + cellY + 1] - density001) / 8.0;
                    double step100 = (heightMap[z2 + cellY + 1] - density100) / 8.0;
                    double step101 = (heightMap[z3 + cellY + 1] - density101) / 8.0;

                    for (int subY = 0; subY < 8; subY++) {
                        double yLerp0 = density000;
                        double yLerp1 = density001;
                        double xStep0 = (density100 - density000) / 4.0;
                        double xStep1 = (density101 - density001) / 4.0;

                        for (int subX = 0; subX < 4; subX++) {
                            double density = yLerp0;
                            double zStep = (yLerp1 - yLerp0) / 4.0;

                            for (int subZ = 0; subZ < 4; subZ++) {
                                int localX = cellX * 4 + subX;
                                int localZ = cellZ * 4 + subZ;
                                int worldX = worldXs[localX];
                                int worldZ = worldZs[localZ];
                                int y = cellY * 8 + subY;
                                int column = localX * 16 + localZ;
                                int cap = riverCaps.length == 0 ? NO_RIVER_CAP : riverCaps[column];
                                BlockState state;
                                if (y > cap) {
                                    state = y < SEA_LEVEL ? WATER : AIR;
                                } else if (density > 0.0 || (cap < SEA_LEVEL && y >= cap - 3)) {
                                    state = BASE_STONE;
                                } else if (y < SEA_LEVEL) {
                                    BlockState fluid = columnFluids[column];
                                    if (fluid == null) {
                                        fluid =
                                                cap < SEA_LEVEL
                                                        ? WATER
                                                        : this.fluidForColumn(
                                                                worldX, worldZ, randomState);
                                        columnFluids[column] = fluid;
                                    }
                                    state = fluid;
                                } else {
                                    state = AIR;
                                }
                                if (!state.isAir() && y >= minY && y < maxY) {
                                    chunk.setBlockState(
                                            mutable.set(worldX, y, worldZ), state, false);
                                }

                                density += zStep;
                            }

                            yLerp0 += xStep0;
                            yLerp1 += xStep1;
                        }

                        density000 += step000;
                        density001 += step001;
                        density100 += step100;
                        density101 += step101;
                    }
                }
            }
        }

        this.applyBedrock(chunk);
        this.carveLegacyCaves(chunk, randomState);
    }

    private static final int[] NO_RIVER_PROFILE = new int[0];

    private int[] riverProfile(int chunkX, int chunkZ, RandomState randomState) {
        if (!(this.getBiomeSource() instanceof CandyBiomeSource source)) {
            return NO_RIVER_PROFILE;
        }
        long key = packColumnPos(chunkX, chunkZ);
        return this.riverProfiles
                .asMap()
                .computeIfAbsent(
                        key,
                        ignored -> this.buildRiverProfile(source, chunkX, chunkZ, randomState));
    }

    private int[] buildRiverProfile(
            CandyBiomeSource source, int chunkX, int chunkZ, RandomState randomState) {
        // Sample the river mask on the biome grid, then smooth a signed distance field
        // around its cell centers. The halo keeps the same curve on both sides of a chunk seam.
        int blendCells = BANK_BLEND_WIDTH / CELL_WIDTH;
        int margin = blendCells + 3;
        int stride = 16 / CELL_WIDTH + 2 * margin;
        boolean[] channel = new boolean[stride * stride];
        boolean hasRiver = false;
        for (int x = 0; x < stride; x++) {
            for (int z = 0; z < stride; z++) {
                boolean river =
                        source.isBorderRiver(
                                chunkX * 4 + x - margin,
                                chunkZ * 4 + z - margin,
                                randomState.sampler());
                channel[x * stride + z] = river;
                hasRiver |= river;
            }
        }
        if (!hasRiver) {
            return NO_RIVER_PROFILE;
        }

        double[] distances = new double[channel.length];
        int search = blendCells + 1;
        for (int x = margin - 2; x < stride - margin + 2; x++) {
            for (int z = margin - 2; z < stride - margin + 2; z++) {
                boolean wet = channel[x * stride + z];
                int nearestSquared = search * search;
                for (int dx = Math.max(-search, -x); dx <= Math.min(search, stride - 1 - x); dx++) {
                    for (int dz = Math.max(-search, -z);
                            dz <= Math.min(search, stride - 1 - z);
                            dz++) {
                        if (channel[(x + dx) * stride + z + dz] != wet) {
                            nearestSquared = Math.min(nearestSquared, dx * dx + dz * dz);
                        }
                    }
                }
                double distance = Math.sqrt(nearestSquared) * CELL_WIDTH - CELL_WIDTH * 0.5;
                distances[x * stride + z] = wet ? distance : -distance;
            }
        }

        long seed = this.worldSeed(randomState);
        int[] caps = new int[256];
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                double worldX = chunkX * 16 + x;
                double worldZ = chunkZ * 16 + z;
                double detail =
                        smoothNoise2D(worldX * 0.075, worldZ * 0.075, seed ^ 0x5249564552424544L);
                double distance =
                        smoothRiverDistance(distances, stride, margin, x, z) + 0.65 + detail * 0.8;
                if (distance > 0.0) {
                    double bedDepth =
                            1.35 + distance * 0.56 + Math.min(1.0, distance / 4.0) * detail;
                    int depth = Mth.clamp(Mth.floor(bedDepth + 0.5), 1, 7);
                    caps[x * 16 + z] = SEA_LEVEL - 1 - depth;
                } else {
                    double bank = -distance / BANK_BLEND_WIDTH;
                    caps[x * 16 + z] =
                            bank >= 1.0
                                    ? NO_RIVER_CAP
                                    : Math.min(
                                            NO_RIVER_CAP,
                                            SEA_LEVEL
                                                    - 1
                                                    + Mth.floor(
                                                            bank * (6.0 + 188.0 * bank * bank)));
                }
            }
        }
        return caps;
    }

    private static double smoothRiverDistance(
            double[] distances, int stride, int margin, int x, int z) {
        double sampleX = (x + 0.5) / CELL_WIDTH - 0.5;
        double sampleZ = (z + 0.5) / CELL_WIDTH - 0.5;
        int cellX = Mth.floor(sampleX);
        int cellZ = Mth.floor(sampleZ);
        int first = (cellX + margin - 1) * stride + cellZ + margin - 1;
        double u = sampleX - cellX;
        double v = sampleZ - cellZ;
        return cubicSpline(
                u,
                cubicSpline(
                        v,
                        distances[first],
                        distances[first + 1],
                        distances[first + 2],
                        distances[first + 3]),
                cubicSpline(
                        v,
                        distances[first + stride],
                        distances[first + stride + 1],
                        distances[first + stride + 2],
                        distances[first + stride + 3]),
                cubicSpline(
                        v,
                        distances[first + 2 * stride],
                        distances[first + 2 * stride + 1],
                        distances[first + 2 * stride + 2],
                        distances[first + 2 * stride + 3]),
                cubicSpline(
                        v,
                        distances[first + 3 * stride],
                        distances[first + 3 * stride + 1],
                        distances[first + 3 * stride + 2],
                        distances[first + 3 * stride + 3]));
    }

    private static double cubicSpline(double t, double a, double b, double c, double d) {
        double inverse = 1.0 - t;
        double t2 = t * t;
        double t3 = t2 * t;
        return (a * inverse * inverse * inverse
                        + b * (4.0 - 6.0 * t2 + 3.0 * t3)
                        + c * (1.0 + 3.0 * t + 3.0 * t2 - 3.0 * t3)
                        + d * t3)
                / 6.0;
    }

    private int riverCap(int x, int z, RandomState randomState) {
        int[] caps = this.riverProfile(x >> 4, z >> 4, randomState);
        return caps.length == 0 ? NO_RIVER_CAP : caps[(x & 15) * 16 + (z & 15)];
    }

    private double[] generateHeightMap(int baseNoiseX, int baseNoiseZ, RandomState randomState) {
        double[] heightMap = new double[825];
        CandyWorldChunkGenerator.LegacyTerrainNoise noise = terrainNoise(randomState);
        int index = 0;

        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 5; z++) {
                CandyWorldChunkGenerator.HeightConfig heightConfig =
                        this.heightConfigAt(
                                (double) (baseNoiseX + x), (double) (baseNoiseZ + z), randomState);
                double depthNoise =
                        sampleDepthNoise(
                                noise, (double) (baseNoiseX + x), (double) (baseNoiseZ + z));

                for (int y = 0; y < 33; y++) {
                    heightMap[index++] =
                            sampleMajorReleaseDensity(
                                    noise,
                                    (double) (baseNoiseX + x),
                                    (double) y,
                                    (double) (baseNoiseZ + z),
                                    heightConfig,
                                    depthNoise);
                }
            }
        }

        return heightMap;
    }

    @Override
    public void buildSurface(
            WorldGenRegion region,
            StructureManager structureManager,
            RandomState randomState,
            ChunkAccess chunk) {
        this.syncBiomeSourceSeed(randomState);
        MutableBlockPos mutable = new MutableBlockPos();
        ChunkPos pos = chunk.getPos();

        for (int localX = 0; localX < 16; localX++) {
            int worldX = pos.getBlockX(localX);

            for (int localZ = 0; localZ < 16; localZ++) {
                int worldZ = pos.getBlockZ(localZ);
                ResourceLocation biomeId = this.biomeId(worldX, worldZ, randomState);
                int top = this.findTopSolid(chunk, worldX, worldZ);
                boolean underwater =
                        top < SEA_LEVEL - 1 || biomeId.equals(SUGAR_OCEANS) || isRiver(biomeId);
                SurfaceMaterials materials =
                        underwater
                                ? null
                                : this.surfaceMaterials(biomeId, worldX, worldZ, randomState);
                int depth = 3 + Math.abs(hash(worldX, 0, worldZ)) % 3;
                int replaced = 0;

                for (int y = top; y > 0 && replaced <= depth; y--) {
                    BlockState state = chunk.getBlockState(mutable.set(worldX, y, worldZ));
                    if (!isBaseStone(state)) {
                        if (replaced > 0) {
                            break;
                        }
                    } else {
                        BlockState replacement =
                                underwater
                                        ? underwaterMaterial(replaced)
                                        : (replaced > 0 ? materials.under() : materials.top());
                        chunk.setBlockState(mutable, replacement, false);
                        replaced++;
                    }
                }
            }
        }

        this.generateSurfacePools(region, chunk, randomState);
        this.generateMountainCandySprings(region, chunk, randomState);
        this.decoratePinkCrystallizedSugar(region, chunk, randomState);
    }

    private void decoratePinkCrystallizedSugar(
            WorldGenRegion region, ChunkAccess chunk, RandomState randomState) {
        ChunkPos chunkPos = chunk.getPos();
        long seed = worldSeed(randomState) ^ 5785241281961874009L;
        int maxY = Math.min(chunk.getMaxBuildHeight() - 1, 255);
        MutableBlockPos liquidPos = new MutableBlockPos();
        MutableBlockPos targetPos = new MutableBlockPos();

        for (int localX = 0; localX < 16; localX++) {
            int worldX = chunkPos.getBlockX(localX);

            for (int localZ = 0; localZ < 16; localZ++) {
                int worldZ = chunkPos.getBlockZ(localZ);
                if ((positiveHash(worldX, 0, worldZ, seed) & 7L) == 0L) {
                    for (int worldY = 1; worldY <= maxY; worldY++) {
                        BlockState liquid =
                                chunk.getBlockState(liquidPos.set(worldX, worldY, worldZ));
                        if (liquid.is(CCBlocks.LIQUID_CANDY.get())) {
                            for (Direction direction : DIRECTIONS) {
                                int targetX = worldX + direction.getStepX();
                                int targetY = worldY + direction.getStepY();
                                int targetZ = worldZ + direction.getStepZ();
                                if (targetY > 0
                                        && targetY <= maxY
                                        && targetX >= chunkPos.getMinBlockX()
                                        && targetX <= chunkPos.getMaxBlockX()
                                        && targetZ >= chunkPos.getMinBlockZ()
                                        && targetZ <= chunkPos.getMaxBlockZ()) {
                                    BlockState target =
                                            chunk.getBlockState(
                                                    targetPos.set(targetX, targetY, targetZ));
                                    if (!target.isAir()
                                            && target.getFluidState().isEmpty()
                                            && !target.is(Blocks.BEDROCK)
                                            && !target.is(CCBlocks.PINK_CRYSTALLIZED_SUGAR.get())) {
                                        boolean surface = targetY >= 59;
                                        boolean validTarget =
                                                isBaseStone(target)
                                                        || surface
                                                                && target.isCollisionShapeFullBlock(
                                                                        region, targetPos);
                                        if (validTarget) {
                                            int chance =
                                                    direction == Direction.DOWN
                                                            ? (surface ? 10 : 22)
                                                            : (surface ? 18 : 32);
                                            if (positiveHash(targetX, targetY, targetZ, seed)
                                                            % (long) chance
                                                    == 0L) {
                                                chunk.setBlockState(
                                                        targetPos,
                                                        CCBlocks.PINK_CRYSTALLIZED_SUGAR
                                                                .get()
                                                                .defaultBlockState(),
                                                        false);
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void generateSurfacePools(
            WorldGenRegion region, ChunkAccess chunk, RandomState randomState) {
        ChunkPos pos = chunk.getPos();
        long seed = worldSeed(randomState);
        long poolRoll = positiveHash(pos.x, pos.z, 0, seed ^ 5139246327187917134L);
        if (poolRoll % 1200L == 0L) {
            this.generateSurfacePool(
                    region,
                    chunk,
                    randomState,
                    CCBlocks.GRENADINE.get().defaultBlockState(),
                    seed ^ 7809641311973634661L);
        }

        long candyRoll = positiveHash(pos.x, pos.z, 0, seed ^ 5497014246925681473L);
        if (candyRoll % 1400L == 0L) {
            this.generateSurfacePool(
                    region, chunk, randomState, liquidCandy(), seed ^ 7809641311973368174L);
        }
    }

    private void generateSurfacePool(
            WorldGenRegion region,
            ChunkAccess chunk,
            RandomState randomState,
            BlockState fluid,
            long salt) {
        ChunkPos pos = chunk.getPos();
        long bits = positiveHash(pos.x, pos.z, 0, salt);
        int centerX = pos.getBlockX(8);
        int centerZ = pos.getBlockZ(8);
        ResourceLocation biomeId = this.biomeId(centerX, centerZ, randomState);
        if (!biomeId.equals(SUGAR_OCEANS) && !isRiver(biomeId)) {
            int centerTop = this.findTopTerrain(chunk, centerX, centerZ);
            if (centerTop > 59 && centerTop < 253) {
                Random random = new Random(bits);
                boolean[] lake = new boolean[2048];
                int ellipsoids = 4 + random.nextInt(4);

                for (int i = 0; i < ellipsoids; i++) {
                    double sizeX = random.nextDouble() * 6.0 + 3.0;
                    double sizeY = random.nextDouble() * 4.0 + 2.0;
                    double sizeZ = random.nextDouble() * 6.0 + 3.0;
                    double ellipsoidX =
                            random.nextDouble() * (16.0 - sizeX - 2.0) + 1.0 + sizeX / 2.0;
                    double ellipsoidY =
                            random.nextDouble() * (8.0 - sizeY - 4.0) + 2.0 + sizeY / 2.0;
                    double ellipsoidZ =
                            random.nextDouble() * (16.0 - sizeZ - 2.0) + 1.0 + sizeZ / 2.0;

                    for (int x = 1; x < 15; x++) {
                        double dx = ((double) x - ellipsoidX) / (sizeX / 2.0);

                        for (int z = 1; z < 15; z++) {
                            double dz = ((double) z - ellipsoidZ) / (sizeZ / 2.0);

                            for (int y = 1; y < 7; y++) {
                                double dy = ((double) y - ellipsoidY) / (sizeY / 2.0);
                                if (dx * dx + dy * dy + dz * dz < 1.0) {
                                    lake[(x * 16 + z) * 8 + y] = true;
                                }
                            }
                        }
                    }
                }

                MutableBlockPos mutable = new MutableBlockPos();
                int waterline = centerTop - 1;
                int originY = waterline - 3;

                for (int x = 0; x < 16; x++) {
                    int worldX = pos.getMinBlockX() + x;

                    for (int z = 0; z < 16; z++) {
                        int worldZ = pos.getMinBlockZ() + z;
                        if (this.riverCap(worldX, worldZ, randomState) >= SEA_LEVEL
                                && Math.abs(this.findTopTerrain(chunk, worldX, worldZ) - centerTop)
                                        <= 4) {
                            for (int yx = 0; yx < 8; yx++) {
                                if (lake[(x * 16 + z) * 8 + yx]) {
                                    int worldY = originY + yx;
                                    if (worldY > levelMin(chunk)
                                            && worldY < chunk.getMaxBuildHeight()) {
                                        BlockState state = yx < 4 ? fluid : AIR;
                                        chunk.setBlockState(
                                                mutable.set(worldX, worldY, worldZ), state, false);
                                        scheduleFluidTick(region, mutable, state);
                                    }
                                }
                            }
                        }
                    }
                }

                for (int x = 0; x < 16; x++) {
                    int worldX = pos.getMinBlockX() + x;

                    for (int zx = 0; zx < 16; zx++) {
                        int worldZ = pos.getMinBlockZ() + zx;
                        if (this.riverCap(worldX, worldZ, randomState) < SEA_LEVEL) {
                            continue;
                        }
                        ResourceLocation localBiome = this.biomeId(worldX, worldZ, randomState);
                        BlockState rim =
                                this.surfaceMaterials(localBiome, worldX, worldZ, randomState)
                                        .under();

                        for (int yxx = 0; yxx < 8; yxx++) {
                            if (lake[(x * 16 + zx) * 8 + yxx] && yxx < 4) {
                                int worldY = originY + yxx;
                                BlockPos floor = mutable.set(worldX, worldY - 1, worldZ);
                                if (worldY > levelMin(chunk)
                                        && chunk.getBlockState(floor).isAir()) {
                                    chunk.setBlockState(floor, rim, false);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static int levelMin(ChunkAccess chunk) {
        return chunk.getMinBuildHeight();
    }

    private void generateMountainCandySprings(
            WorldGenRegion region, ChunkAccess chunk, RandomState randomState) {
        ChunkPos pos = chunk.getPos();
        long seed = worldSeed(randomState);
        long roll = positiveHash(pos.x, pos.z, 0, seed ^ 5572164810291368528L);
        if (roll % 90L == 0L) {
            int worldX = pos.getBlockX(2 + (int) (roll >>> 8 & 11L));
            int worldZ = pos.getBlockZ(2 + (int) (roll >>> 12 & 11L));
            ResourceLocation biomeId = this.biomeId(worldX, worldZ, randomState);
            if (biomeId.equals(SUGAR_MOUNTAINS)
                    || biomeId.equals(SUGAR_HELL_MOUNTAINS)
                    || biomeId.equals(ICE_CREAM_SKY_MOUNTAINS)) {
                int top = this.findTopTerrain(chunk, worldX, worldZ);
                if (top >= 71 && top <= 248) {
                    MutableBlockPos mutable = new MutableBlockPos();

                    for (int attempt = 0; attempt < 6; attempt++) {
                        int y = top - 2 - attempt * 2;
                        if (y > 63
                                && y < 254
                                && this.tryPlaceMountainCandySpring(
                                        region,
                                        chunk,
                                        mutable,
                                        worldX,
                                        y,
                                        worldZ,
                                        springFluidForMountain(biomeId))) {
                            return;
                        }
                    }
                }
            }
        }
    }

    private boolean tryPlaceMountainCandySpring(
            WorldGenRegion region,
            ChunkAccess chunk,
            MutableBlockPos mutable,
            int worldX,
            int y,
            int worldZ,
            BlockState fluid) {
        if (!isBaseStone(chunk.getBlockState(mutable.set(worldX, y, worldZ)))) {
            return false;
        } else {
            int airSides = 0;
            int solidSides = 0;
            int outX = worldX;
            int outZ = worldZ;
            int[][] directions = new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

            for (int[] direction : directions) {
                BlockState neighbor =
                        chunk.getBlockState(
                                mutable.set(worldX + direction[0], y, worldZ + direction[1]));
                if (neighbor.isAir()) {
                    airSides++;
                    outX = worldX + direction[0];
                    outZ = worldZ + direction[1];
                } else if (isBaseStone(neighbor)) {
                    solidSides++;
                }
            }

            if (airSides == 1
                    && solidSides >= 3
                    && isBaseStone(chunk.getBlockState(mutable.set(worldX, y - 1, worldZ)))) {
                chunk.setBlockState(mutable.set(worldX, y, worldZ), fluid, false);
                scheduleFluidTick(region, mutable, fluid);
                chunk.setBlockState(mutable.set(outX, y, outZ), fluid, false);
                scheduleFluidTick(region, mutable, fluid);
                return true;
            } else {
                return false;
            }
        }
    }

    private static void scheduleFluidTick(WorldGenRegion region, BlockPos pos, BlockState state) {
        FluidState fluidState = state.getFluidState();
        if (!fluidState.isEmpty()) {
            region.scheduleTick(
                    pos.immutable(),
                    fluidState.getType(),
                    fluidState.getType().getTickDelay(region));
        }
    }

    @Override
    public void applyCarvers(
            WorldGenRegion region,
            long seed,
            RandomState randomState,
            BiomeManager biomeManager,
            StructureManager structureManager,
            ChunkAccess chunk,
            Carving carvingStep) {}

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
        ChunkPos chunkPos = region.getCenter();
        BlockPos center =
                new BlockPos(chunkPos.getMinBlockX() + 8, 63, chunkPos.getMinBlockZ() + 8);
        Holder<Biome> biome = region.getBiome(center);
        RandomSource random = RandomSource.create(region.getSeed() ^ Mth.getSeed(center));
        NaturalSpawner.spawnMobsForChunkGeneration(region, biome, chunkPos, random);
    }

    @Override
    public int getGenDepth() {
        return 256;
    }

    @Override
    public int getSeaLevel() {
        return 63;
    }

    @Override
    public int getMinY() {
        return 0;
    }

    @Override
    public int getBaseHeight(
            int x, int z, Types type, LevelHeightAccessor heightAccessor, RandomState randomState) {
        this.syncBiomeSourceSeed(randomState);
        int cap = this.riverCap(x, z, randomState);
        int minY = heightAccessor.getMinBuildHeight();
        int maxY = heightAccessor.getMaxBuildHeight();
        int top = Math.min(maxY - 1, Math.max(SEA_LEVEL - 1, cap));
        if (cap < SEA_LEVEL && top >= cap && cap >= minY) {
            return (type.isOpaque().test(WATER) ? top : cap) + 1;
        }

        LegacyTerrainNoise noise = this.terrainNoise(randomState);
        double noiseX = (double) x / CELL_WIDTH;
        double noiseZ = (double) z / CELL_WIDTH;
        HeightConfig config =
                this.heightConfigAt(Mth.floor(noiseX), Mth.floor(noiseZ), randomState);
        double depthNoise = sampleDepthNoise(noise, noiseX, noiseZ);
        for (int y = top; y >= minY; y--) {
            BlockState state =
                    this.baseColumnState(noise, noiseX, noiseZ, y, config, depthNoise, cap, WATER);
            if (type.isOpaque().test(state)) {
                return y + 1;
            }
        }
        return minY;
    }

    @Override
    public NoiseColumn getBaseColumn(
            int x, int z, LevelHeightAccessor heightAccessor, RandomState randomState) {
        this.syncBiomeSourceSeed(randomState);
        return new NoiseColumn(
                heightAccessor.getMinBuildHeight(),
                this.buildColumn(x, z, heightAccessor, randomState));
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState randomState, BlockPos pos) {
        this.syncBiomeSourceSeed(randomState);
        info.add("Confect legacy 1.12-style density terrain");
        info.add("Candy biome shape: " + this.biomeShape(pos.getX(), pos.getZ(), randomState));
    }

    private BlockState[] buildColumn(
            int x, int z, LevelHeightAccessor heightAccessor, RandomState randomState) {
        int minY = heightAccessor.getMinBuildHeight();
        BlockState[] states = new BlockState[heightAccessor.getHeight()];
        LegacyTerrainNoise noise = this.terrainNoise(randomState);
        double noiseX = (double) x / CELL_WIDTH;
        double noiseZ = (double) z / CELL_WIDTH;
        HeightConfig config =
                this.heightConfigAt(Mth.floor(noiseX), Mth.floor(noiseZ), randomState);
        double depthNoise = sampleDepthNoise(noise, noiseX, noiseZ);
        int cap = this.riverCap(x, z, randomState);
        BlockState fluid = cap < SEA_LEVEL ? WATER : this.fluidForColumn(x, z, randomState);

        for (int i = 0; i < states.length; i++) {
            states[i] =
                    this.baseColumnState(
                            noise, noiseX, noiseZ, minY + i, config, depthNoise, cap, fluid);
        }
        return states;
    }

    private BlockState baseColumnState(
            LegacyTerrainNoise noise,
            double noiseX,
            double noiseZ,
            int y,
            HeightConfig config,
            double depthNoise,
            int cap,
            BlockState fluid) {
        if (y <= 1) {
            return FLAT_BOTTOM;
        }
        if (y > cap) {
            return y < SEA_LEVEL ? WATER : AIR;
        }
        if ((cap < SEA_LEVEL && y >= cap - 3)
                || sampleMajorReleaseDensity(
                                noise, noiseX, (double) y / CELL_HEIGHT, noiseZ, config, depthNoise)
                        > 0.0) {
            return BASE_STONE;
        }
        return y < SEA_LEVEL ? fluid : AIR;
    }

    private LegacyTerrainNoise terrainNoise(RandomState randomState) {
        this.syncBiomeSourceSeed(randomState);
        return this.terrainSeed.noise();
    }

    private CandyWorldChunkGenerator.HeightConfig heightConfigAt(
            double noiseX, double noiseZ, RandomState randomState) {
        long seed = worldSeed(randomState);
        CandyWorldChunkGenerator.BiomeShape center =
                this.biomeShape(Mth.floor(noiseX * 4.0), Mth.floor(noiseZ * 4.0), randomState);
        double scale = 0.0;
        double depth = 0.0;
        double totalWeight = 0.0;

        for (int offX = -2; offX <= 2; offX++) {
            for (int offZ = -2; offZ <= 2; offZ++) {
                CandyWorldChunkGenerator.BiomeShape nearby =
                        this.biomeShape(
                                Mth.floor((noiseX + (double) offX) * 4.0),
                                Mth.floor((noiseZ + (double) offZ) * 4.0),
                                randomState);
                double nearbyScale = 0.0 + (double) nearby.variation() * 1.0;
                double nearbyDepth = 0.0 + (double) nearby.baseHeight() * 1.0;
                double weight =
                        (double) PARABOLIC_FIELD[offX + 2 + (offZ + 2) * 5]
                                / Math.max(nearbyDepth + 2.0, 0.01);
                if (nearby.baseHeight() > center.baseHeight()) {
                    weight *= 0.5;
                }

                scale += nearbyScale * weight;
                depth += nearbyDepth * weight;
                totalWeight += weight;
            }
        }

        scale /= totalWeight;
        depth /= totalWeight;
        scale = scale * 0.9 + 0.1;
        depth = (depth * 4.0 - 1.0) / 8.0;
        double blockX = noiseX * 4.0;
        double blockZ = noiseZ * 4.0;
        double spawnIsland = CandyBiomeSource.spawnIslandInfluence(blockX, blockZ, seed);
        if (spawnIsland > 0.0) {
            double islandNoise =
                    octaveNoise2D(blockX * 0.018, blockZ * 0.018, 4, seed ^ 99306754366030L);
            double detailNoise =
                    octaveNoise2D(blockX * 0.055, blockZ * 0.055, 2, seed ^ 89781213744668L);
            depth += spawnIsland * (0.045 + islandNoise * 0.035 + detailNoise * 0.012);
            scale += spawnIsland * (0.035 + Math.abs(islandNoise) * 0.025);
        }

        return new CandyWorldChunkGenerator.HeightConfig(depth, scale);
    }

    private static double sampleMajorReleaseDensity(
            CandyWorldChunkGenerator.LegacyTerrainNoise noise,
            double noiseX,
            double noiseY,
            double noiseZ,
            CandyWorldChunkGenerator.HeightConfig heightConfig) {
        return sampleMajorReleaseDensity(
                noise,
                noiseX,
                noiseY,
                noiseZ,
                heightConfig,
                sampleDepthNoise(noise, noiseX, noiseZ));
    }

    private static double sampleDepthNoise(
            CandyWorldChunkGenerator.LegacyTerrainNoise noise, double noiseX, double noiseZ) {
        return noise.depth.sampleXZWrapped(noiseX, noiseZ, 200.0, 200.0);
    }

    private static double sampleMajorReleaseDensity(
            CandyWorldChunkGenerator.LegacyTerrainNoise noise,
            double noiseX,
            double noiseY,
            double noiseZ,
            CandyWorldChunkGenerator.HeightConfig heightConfig,
            double rawDepthNoise) {
        double depthNoise = rawDepthNoise / 8000.0;
        if (depthNoise < 0.0) {
            depthNoise = -depthNoise * 0.3;
        }

        depthNoise = depthNoise * 3.0 - 2.0;
        if (depthNoise < 0.0) {
            depthNoise /= 2.0;
            depthNoise = Math.max(depthNoise, -1.0);
            depthNoise /= 1.4;
            depthNoise /= 2.0;
        } else {
            depthNoise = Math.min(depthNoise, 1.0);
            depthNoise /= 8.0;
        }

        double depth = heightConfig.depth() + depthNoise * 0.2;
        depth *= 1.0625;
        depth = 8.5 + depth * 4.0;
        double densityOffset = (noiseY - depth) * 12.0 / heightConfig.scale();
        if (densityOffset < 0.0) {
            densityOffset *= 4.0;
        }

        double mainNoise =
                (noise.main.sampleWrapped(
                                                noiseX,
                                                noiseY,
                                                noiseZ,
                                                8.555150000000001,
                                                4.277575000000001,
                                                8.555150000000001)
                                        / 10.0
                                + 1.0)
                        / 2.0;
        double density;
        if (mainNoise < 0.0) {
            density =
                    noise.minLimit.sampleWrapped(noiseX, noiseY, noiseZ, 684.412, 684.412, 684.412)
                            / 512.0;
        } else if (mainNoise > 1.0) {
            density =
                    noise.maxLimit.sampleWrapped(noiseX, noiseY, noiseZ, 684.412, 684.412, 684.412)
                            / 512.0;
        } else {
            double minLimitNoise =
                    noise.minLimit.sampleWrapped(noiseX, noiseY, noiseZ, 684.412, 684.412, 684.412)
                            / 512.0;
            double maxLimitNoise =
                    noise.maxLimit.sampleWrapped(noiseX, noiseY, noiseZ, 684.412, 684.412, 684.412)
                            / 512.0;
            density = Mth.lerp(mainNoise, minLimitNoise, maxLimitNoise);
        }

        density -= densityOffset;
        if (noiseY > 29.0) {
            double topFade = (noiseY - 29.0) / 3.0;
            density = Mth.lerp(topFade, density, -10.0);
        }

        return density;
    }

    private void applyBedrock(ChunkAccess chunk) {
        ChunkPos pos = chunk.getPos();
        MutableBlockPos mutable = new MutableBlockPos();

        for (int localX = 0; localX < 16; localX++) {
            int worldX = pos.getBlockX(localX);

            for (int localZ = 0; localZ < 16; localZ++) {
                int worldZ = pos.getBlockZ(localZ);
                chunk.setBlockState(mutable.set(worldX, 0, worldZ), FLAT_BOTTOM, false);
                chunk.setBlockState(mutable.set(worldX, 1, worldZ), FLAT_BOTTOM, false);
            }
        }
    }

    private void carveLegacyCaves(ChunkAccess chunk, RandomState randomState) {
        long seed =
                randomState.getOrCreateRandomFactory(LEGACY_RANDOM).fromHashOf("caves").nextLong();
        Random seedRandom = new Random(seed);
        long xSeed = seedRandom.nextLong() / 2L * 2L + 1L;
        long zSeed = seedRandom.nextLong() / 2L * 2L + 1L;
        ChunkPos pos = chunk.getPos();

        for (int sourceChunkX = pos.x - 8; sourceChunkX <= pos.x + 8; sourceChunkX++) {
            for (int sourceChunkZ = pos.z - 8; sourceChunkZ <= pos.z + 8; sourceChunkZ++) {
                Random random =
                        new Random(
                                (long) sourceChunkX * xSeed + (long) sourceChunkZ * zSeed ^ seed);
                this.carveLegacyCaveStarts(chunk, sourceChunkX, sourceChunkZ, random);
                this.carveLegacyRavineStart(chunk, sourceChunkX, sourceChunkZ, random);
            }
        }
    }

    private void carveLegacyCaveStarts(
            ChunkAccess chunk, int sourceChunkX, int sourceChunkZ, Random random) {
        int caveCount = random.nextInt(random.nextInt(random.nextInt(40) + 1) + 1);
        if (random.nextInt(15) != 0) {
            caveCount = 0;
        }

        for (int i = 0; i < caveCount; i++) {
            double x = (double) (sourceChunkX * 16 + random.nextInt(16));
            double y = (double) random.nextInt(random.nextInt(120) + 8);
            double z = (double) (sourceChunkZ * 16 + random.nextInt(16));
            int tunnelCount = 1;
            if (random.nextInt(4) == 0) {
                this.carveLegacyCaveRoom(chunk, random, x, y, z);
                tunnelCount += random.nextInt(4);
            }

            for (int tunnel = 0; tunnel < tunnelCount; tunnel++) {
                float yaw = random.nextFloat() * (float) Math.PI * 2.0F;
                float pitch = (random.nextFloat() - 0.5F) * 0.25F;
                float width = random.nextFloat() * 2.0F + random.nextFloat();
                if (random.nextInt(10) == 0) {
                    width *= random.nextFloat() * random.nextFloat() * 3.0F + 1.0F;
                }

                this.carveLegacyTunnel(
                        chunk, random.nextLong(), x, y, z, width, yaw, pitch, 0, 0, 1.0);
            }
        }
    }

    private void carveLegacyCaveRoom(
            ChunkAccess chunk, Random random, double x, double y, double z) {
        this.carveLegacyTunnel(
                chunk,
                random.nextLong(),
                x,
                y,
                z,
                1.0F + random.nextFloat() * 6.0F,
                0.0F,
                0.0F,
                -1,
                -1,
                0.5);
    }

    private void carveLegacyTunnel(
            ChunkAccess chunk,
            long seed,
            double x,
            double y,
            double z,
            float width,
            float yaw,
            float pitch,
            int branch,
            int branchCount,
            double yawPitchRatio) {
        ChunkPos pos = chunk.getPos();
        double centerX = (double) (pos.x * 16 + 8);
        double centerZ = (double) (pos.z * 16 + 8);
        float yawVelocity = 0.0F;
        float pitchVelocity = 0.0F;
        Random random = new Random(seed);
        if (branchCount <= 0) {
            int maxBranchCount = 112;
            branchCount = maxBranchCount - random.nextInt(maxBranchCount / 4);
        }

        boolean room = false;
        if (branch == -1) {
            branch = branchCount / 2;
            room = true;
        }

        int splitBranch = random.nextInt(branchCount / 2) + branchCount / 4;

        for (boolean slowPitch = random.nextInt(6) == 0; branch < branchCount; branch++) {
            double horizontalScale =
                    1.5
                            + (double)
                                    (Mth.sin((float) branch * (float) Math.PI / (float) branchCount)
                                            * width);
            double verticalScale = horizontalScale * yawPitchRatio;
            float pitchCos = Mth.cos(pitch);
            x += (double) (Mth.cos(yaw) * pitchCos);
            y += (double) Mth.sin(pitch);
            z += (double) (Mth.sin(yaw) * pitchCos);
            pitch *= slowPitch ? 0.92F : 0.7F;
            pitch += pitchVelocity * 0.1F;
            yaw += yawVelocity * 0.1F;
            pitchVelocity *= 0.9F;
            yawVelocity *= 0.75F;
            pitchVelocity += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2.0F;
            yawVelocity += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4.0F;
            if (!room && branch == splitBranch && width > 1.0F) {
                this.carveLegacyTunnel(
                        chunk,
                        random.nextLong(),
                        x,
                        y,
                        z,
                        random.nextFloat() * 0.5F + 0.5F,
                        yaw - (float) (Math.PI / 2),
                        pitch / 3.0F,
                        branch,
                        branchCount,
                        1.0);
                this.carveLegacyTunnel(
                        chunk,
                        random.nextLong(),
                        x,
                        y,
                        z,
                        random.nextFloat() * 0.5F + 0.5F,
                        yaw + (float) (Math.PI / 2),
                        pitch / 3.0F,
                        branch,
                        branchCount,
                        1.0);
                return;
            }

            if (room || random.nextInt(4) != 0) {
                double dx = x - centerX;
                double dz = z - centerZ;
                double remaining = (double) (branchCount - branch);
                double maxDistance = (double) (width + 18.0F);
                if (dx * dx + dz * dz - remaining * remaining > maxDistance * maxDistance) {
                    return;
                }

                this.carveLegacyRegion(chunk, x, y, z, horizontalScale, verticalScale);
                if (room) {
                    break;
                }
            }
        }
    }

    private void carveLegacyRavineStart(
            ChunkAccess chunk, int sourceChunkX, int sourceChunkZ, Random random) {
        if (random.nextInt(50) == 0) {
            double x = (double) (sourceChunkX * 16 + random.nextInt(16));
            double y = (double) (random.nextInt(random.nextInt(40) + 8) + 20);
            double z = (double) (sourceChunkZ * 16 + random.nextInt(16));
            float yaw = random.nextFloat() * (float) Math.PI * 2.0F;
            float pitch = (random.nextFloat() - 0.5F) * 0.25F;
            float width = (random.nextFloat() * 2.0F + random.nextFloat()) * 2.0F;
            this.carveLegacyRavine(chunk, random.nextLong(), x, y, z, width, yaw, pitch, 0, 0);
        }
    }

    private void carveLegacyRavine(
            ChunkAccess chunk,
            long seed,
            double x,
            double y,
            double z,
            float width,
            float yaw,
            float pitch,
            int branch,
            int branchCount) {
        ChunkPos pos = chunk.getPos();
        double centerX = (double) (pos.x * 16 + 8);
        double centerZ = (double) (pos.z * 16 + 8);
        Random random = new Random(seed);
        float yawVelocity = 0.0F;
        float pitchVelocity = 0.0F;
        float[] verticalFactors = new float[256];
        float factor = 1.0F;

        for (int i = 0; i < verticalFactors.length; i++) {
            if (i == 0 || random.nextInt(3) == 0) {
                factor = 1.0F + random.nextFloat() * random.nextFloat();
            }

            verticalFactors[i] = factor * factor;
        }

        if (branchCount <= 0) {
            int maxBranchCount = 112;
            branchCount = maxBranchCount - random.nextInt(maxBranchCount / 4);
        }

        while (branch < branchCount) {
            double horizontalScale =
                    1.5
                            + (double)
                                    (Mth.sin((float) branch * (float) Math.PI / (float) branchCount)
                                            * width);
            double verticalScale = horizontalScale * 3.0;
            float pitchCos = Mth.cos(pitch);
            x += (double) (Mth.cos(yaw) * pitchCos);
            y += (double) Mth.sin(pitch);
            z += (double) (Mth.sin(yaw) * pitchCos);
            pitch *= 0.7F;
            pitch += pitchVelocity * 0.05F;
            yaw += yawVelocity * 0.05F;
            pitchVelocity *= 0.8F;
            yawVelocity *= 0.5F;
            pitchVelocity += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2.0F;
            yawVelocity += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4.0F;
            if (random.nextInt(4) != 0) {
                double dx = x - centerX;
                double dz = z - centerZ;
                double remaining = (double) (branchCount - branch);
                double maxDistance = (double) (width + 18.0F);
                if (dx * dx + dz * dz - remaining * remaining > maxDistance * maxDistance) {
                    return;
                }

                this.carveLegacyRavineRegion(
                        chunk, x, y, z, horizontalScale, verticalScale, verticalFactors);
            }

            branch++;
        }
    }

    private void carveLegacyRegion(
            ChunkAccess chunk,
            double x,
            double y,
            double z,
            double horizontalScale,
            double verticalScale) {
        this.carveEllipsoid(chunk, x, y, z, horizontalScale, verticalScale, null);
    }

    private void carveLegacyRavineRegion(
            ChunkAccess chunk,
            double x,
            double y,
            double z,
            double horizontalScale,
            double verticalScale,
            float[] verticalFactors) {
        this.carveEllipsoid(chunk, x, y, z, horizontalScale, verticalScale, verticalFactors);
    }

    private void carveEllipsoid(
            ChunkAccess chunk,
            double x,
            double y,
            double z,
            double horizontalScale,
            double verticalScale,
            float[] verticalFactors) {
        ChunkPos pos = chunk.getPos();
        int chunkStartX = pos.x * 16;
        int chunkStartZ = pos.z * 16;
        int minX = Mth.floor(x - horizontalScale) - chunkStartX - 1;
        int maxX = Mth.floor(x + horizontalScale) - chunkStartX + 1;
        int minY = Mth.floor(y - verticalScale) - 1;
        int maxY = Mth.floor(y + verticalScale) + 1;
        int minZ = Mth.floor(z - horizontalScale) - chunkStartZ - 1;
        int maxZ = Mth.floor(z + horizontalScale) - chunkStartZ + 1;
        minX = Mth.clamp(minX, 0, 16);
        maxX = Mth.clamp(maxX, 0, 16);
        minY = Mth.clamp(minY, 1, 248);
        maxY = Mth.clamp(maxY, 1, 248);
        minZ = Mth.clamp(minZ, 0, 16);
        maxZ = Mth.clamp(maxZ, 0, 16);
        if (!this.isLegacyRegionBlockedByFluid(chunk, minX, maxX, minY, maxY, minZ, maxZ)) {
            MutableBlockPos mutable = new MutableBlockPos();

            for (int localX = minX; localX < maxX; localX++) {
                double scaledX = ((double) (localX + chunkStartX) + 0.5 - x) / horizontalScale;

                for (int localZ = minZ; localZ < maxZ; localZ++) {
                    double scaledZ = ((double) (localZ + chunkStartZ) + 0.5 - z) / horizontalScale;
                    if (!(scaledX * scaledX + scaledZ * scaledZ >= 1.0)) {
                        for (int localY = maxY; localY > minY; localY--) {
                            double scaledY = ((double) localY - 0.5 - y) / verticalScale;
                            double shape = scaledX * scaledX + scaledZ * scaledZ;
                            if (verticalFactors != null
                                    && localY >= 0
                                    && localY < verticalFactors.length) {
                                shape *= (double) verticalFactors[localY];
                            }

                            double verticalShape =
                                    verticalFactors == null
                                            ? scaledY * scaledY
                                            : scaledY * scaledY / 6.0;
                            if (!(shape + verticalShape >= 1.0)) {
                                int worldX = chunkStartX + localX;
                                int worldZ = chunkStartZ + localZ;
                                BlockState state =
                                        chunk.getBlockState(mutable.set(worldX, localY, worldZ));
                                if (isBaseStone(state)) {
                                    chunk.setBlockState(
                                            mutable, localY <= 10 ? liquidCandy() : AIR, false);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean isLegacyRegionBlockedByFluid(
            ChunkAccess chunk, int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        ChunkPos pos = chunk.getPos();
        MutableBlockPos mutable = new MutableBlockPos();

        for (int localX = minX; localX < maxX; localX++) {
            int worldX = pos.getBlockX(localX);

            for (int localZ = minZ; localZ < maxZ; localZ++) {
                int worldZ = pos.getBlockZ(localZ);

                for (int y = maxY + 1; y >= minY - 1; y--) {
                    if (y >= 0 && y < 256) {
                        BlockState state = chunk.getBlockState(mutable.set(worldX, y, worldZ));
                        if (state.is(Blocks.WATER)
                                || state.is(CCBlocks.LIQUID_CHOCOLATE.get())
                                || state.is(CCBlocks.LIQUID_CANDY.get()) && y > 10) {
                            return true;
                        }

                        if (y != minY - 1
                                && localX != minX
                                && localX != maxX - 1
                                && localZ != minZ
                                && localZ != maxZ - 1) {
                            y = minY;
                        }
                    }
                }
            }
        }

        return false;
    }

    private int findTopSolid(ChunkAccess chunk, int worldX, int worldZ) {
        MutableBlockPos mutable = new MutableBlockPos();

        for (int y = chunk.getHeight(Types.OCEAN_FLOOR_WG, worldX & 15, worldZ & 15); y >= 0; y--) {
            BlockState state = chunk.getBlockState(mutable.set(worldX, y, worldZ));
            if (isBaseStone(state)) {
                return y;
            }
        }

        return 0;
    }

    private int findTopTerrain(ChunkAccess chunk, int worldX, int worldZ) {
        MutableBlockPos mutable = new MutableBlockPos();

        for (int y = Math.min(chunk.getMaxBuildHeight() - 1, 255); y >= 0; y--) {
            BlockState state = chunk.getBlockState(mutable.set(worldX, y, worldZ));
            if (!state.isAir() && state.getFluidState().isEmpty()) {
                return y;
            }
        }

        return 0;
    }

    private static BlockState baseStone() {
        return BASE_STONE;
    }

    private static BlockState liquidCandy() {
        return LIQUID_CANDY;
    }

    private static BlockState springFluidForMountain(ResourceLocation biomeId) {
        return biomeId.equals(SUGAR_HELL_MOUNTAINS)
                ? liquidCandy()
                : CCBlocks.GRENADINE.get().defaultBlockState();
    }

    private static boolean isBaseStone(BlockState state) {
        return state.is(BASE_STONE.getBlock());
    }

    private CandyWorldChunkGenerator.SurfaceMaterials surfaceMaterials(
            ResourceLocation biomeId, int worldX, int worldZ, RandomState randomState) {
        if (biomeId.equals(CHOCOLATE_FOREST)) {
            BlockState under = CCBlocks.FLOUR.get().defaultBlockState();
            return new CandyWorldChunkGenerator.SurfaceMaterials(
                    CCBlocks.CHOCOLATE_COVERED_WHITE_BROWNIE.get().defaultBlockState(),
                    under,
                    under);
        } else if (biomeId.equals(GUMMY_SWAMP)) {
            return gummySurfaceMaterials(worldX, worldZ, randomState);
        } else if (biomeId.equals(ICE_CREAM_SKY_MOUNTAINS)) {
            return new CandyWorldChunkGenerator.SurfaceMaterials(
                    CCBlocks.ICE_CREAM.get().defaultBlockState(),
                    CCBlocks.FLOUR.get().defaultBlockState(),
                    CCBlocks.FLOUR.get().defaultBlockState());
        } else {
            BlockState under = CCBlocks.FLOUR.get().defaultBlockState();
            return new CandyWorldChunkGenerator.SurfaceMaterials(
                    CCBlocks.PUDDING.get().defaultBlockState(), under, under);
        }
    }

    private SurfaceMaterials gummySurfaceMaterials(
            int worldX, int worldZ, RandomState randomState) {
        double noise =
                octaveNoise2D(
                                (double) worldX * 0.0075,
                                (double) worldZ * 0.0075,
                                4,
                                worldSeed(randomState) ^ 7668906108338393670L)
                        * 12.0;
        int index = (int) (noise * 1.6) % 10;
        if (index < 0) {
            index += 10;
        }
        return switch (index) {
            case 1, 8 ->
                    new CandyWorldChunkGenerator.SurfaceMaterials(
                            CCBlocks.ORANGE_GUMMY_BLOCK.get().defaultBlockState(),
                            CCBlocks.ORANGE_HARDENED_GUMMY_BLOCK.get().defaultBlockState(),
                            CCBlocks.ORANGE_GUMMY_BLOCK.get().defaultBlockState());
            case 2, 5, 7 ->
                    new CandyWorldChunkGenerator.SurfaceMaterials(
                            CCBlocks.YELLOW_GUMMY_BLOCK.get().defaultBlockState(),
                            CCBlocks.YELLOW_HARDENED_GUMMY_BLOCK.get().defaultBlockState(),
                            CCBlocks.YELLOW_GUMMY_BLOCK.get().defaultBlockState());
            case 3, 4 ->
                    new CandyWorldChunkGenerator.SurfaceMaterials(
                            CCBlocks.GREEN_GUMMY_BLOCK.get().defaultBlockState(),
                            CCBlocks.GREEN_HARDENED_GUMMY_BLOCK.get().defaultBlockState(),
                            CCBlocks.GREEN_GUMMY_BLOCK.get().defaultBlockState());
            case 6 ->
                    new CandyWorldChunkGenerator.SurfaceMaterials(
                            CCBlocks.WHITE_GUMMY_BLOCK.get().defaultBlockState(),
                            CCBlocks.WHITE_HARDENED_GUMMY_BLOCK.get().defaultBlockState(),
                            CCBlocks.WHITE_GUMMY_BLOCK.get().defaultBlockState());
            default ->
                    new CandyWorldChunkGenerator.SurfaceMaterials(
                            CCBlocks.RED_GUMMY_BLOCK.get().defaultBlockState(),
                            CCBlocks.RED_HARDENED_GUMMY_BLOCK.get().defaultBlockState(),
                            CCBlocks.RED_GUMMY_BLOCK.get().defaultBlockState());
        };
    }

    private BlockState fluidForColumn(int worldX, int worldZ, RandomState randomState) {
        if (!CHOCOLATE_FOREST.equals(this.biomeId(worldX, worldZ, randomState))) {
            return WATER;
        } else {
            long key = packColumnPos(worldX, worldZ);
            Boolean chocolate = this.pondChocolateCache.get(key);
            if (chocolate == null) {
                this.scanChocolatePond(worldX, worldZ, randomState);
                chocolate = this.pondChocolateCache.getOrDefault(key, Boolean.FALSE);
            }

            return chocolate ? LIQUID_CHOCOLATE : WATER;
        }
    }

    private void scanChocolatePond(int startX, int startZ, RandomState randomState) {
        if (this.pondChocolateCache.size() >= 131072) {
            this.pondChocolateCache.clear();
        }
        if (!this.isOpenWaterColumn(startX, startZ, randomState)) {
            // Preserve the forest's legacy underground fluid in closed columns.
            this.pondChocolateCache.put(packColumnPos(startX, startZ), true);
            return;
        }

        ArrayDeque<Long> queue = new ArrayDeque<>();
        Set<Long> checked = new HashSet<>();
        Set<Long> pond = new HashSet<>();
        long start = packColumnPos(startX, startZ);
        checked.add(start);
        queue.add(start);
        boolean enclosed = true;
        while (!queue.isEmpty()) {
            long packed = queue.removeFirst();
            int x = (int) (packed >> 32);
            int z = (int) packed;
            if (!this.isOpenWaterColumn(x, z, randomState)) {
                continue;
            }
            if (!CHOCOLATE_FOREST.equals(this.biomeId(x, z, randomState))
                    || pond.size() >= MAX_POND_SCAN_COLUMNS) {
                enclosed = false;
                break;
            }
            pond.add(packed);
            for (Direction step : Direction.Plane.HORIZONTAL) {
                long neighbor = packColumnPos(x + step.getStepX(), z + step.getStepZ());
                if (checked.add(neighbor)) {
                    queue.addLast(neighbor);
                }
            }
        }
        if (this.pondChocolateCache.size() + pond.size() > 131072) {
            this.pondChocolateCache.clear();
        }
        for (long packed : pond) {
            this.pondChocolateCache.put(packed, enclosed);
        }
    }

    private boolean isOpenWaterColumn(int x, int z, RandomState randomState) {
        long key = packColumnPos(x, z);
        Boolean cached = this.openWaterColumnCache.get(key);
        if (cached != null) {
            return cached;
        } else {
            if (this.riverCap(x, z, randomState) < SEA_LEVEL) {
                return true;
            }
            CandyWorldChunkGenerator.LegacyTerrainNoise noise = terrainNoise(randomState);
            double noiseX = (double) x / 4.0;
            double noiseZ = (double) z / 4.0;
            CandyWorldChunkGenerator.HeightConfig heightConfig =
                    this.heightConfigAt(
                            (double) Mth.floor(noiseX), (double) Mth.floor(noiseZ), randomState);
            double depthNoise = sampleDepthNoise(noise, noiseX, noiseZ);
            boolean water =
                    sampleMajorReleaseDensity(noise, noiseX, 7.75, noiseZ, heightConfig, depthNoise)
                                    <= 0.0
                            && sampleMajorReleaseDensity(
                                            noise, noiseX, 7.875, noiseZ, heightConfig, depthNoise)
                                    <= 0.0;
            if (this.openWaterColumnCache.size() >= 131072) {
                this.openWaterColumnCache.clear();
            }

            this.openWaterColumnCache.putIfAbsent(key, water);
            return water;
        }
    }

    private static long packColumnPos(int x, int z) {
        return (long) x << 32 ^ (long) z & 4294967295L;
    }

    private static BlockState underwaterMaterial(int replaced) {
        return replaced == 0
                ? CCBlocks.SUGAR_SAND.get().defaultBlockState()
                : CCBlocks.FLOUR.get().defaultBlockState();
    }

    private CandyWorldChunkGenerator.BiomeShape biomeShape(int x, int z, RandomState randomState) {
        long key = (long) x << 32 ^ (long) z & 4294967295L;
        CandyWorldChunkGenerator.BiomeShape cached = this.biomeShapeCache.get(key);
        if (cached != null) {
            return cached;
        } else {
            ResourceLocation location = this.biomeId(x, z, randomState);
            CandyWorldChunkGenerator.BiomeShape result =
                    switch (location.getPath()) {
                        case "ice_cream_sky_mountains" ->
                                new CandyWorldChunkGenerator.BiomeShape(3.55F, 2.9F);
                        case "sugar_mountains" ->
                                new CandyWorldChunkGenerator.BiomeShape(0.5F, 0.8F);
                        case "sugar_hell_mountains" ->
                                new CandyWorldChunkGenerator.BiomeShape(1.9F, 2.0F);
                        case "sugar_plains" -> new CandyWorldChunkGenerator.BiomeShape(0.05F, 0.1F);
                        case "sugar_forest" -> new CandyWorldChunkGenerator.BiomeShape(0.1F, 0.15F);
                        case "chocolate_forest" ->
                                new CandyWorldChunkGenerator.BiomeShape(0.1F, 0.15F);
                        case "sugar_cold_forest" ->
                                new CandyWorldChunkGenerator.BiomeShape(0.1F, 0.3F);
                        case "sugar_river", "white_chocolate_river" ->
                                new CandyWorldChunkGenerator.BiomeShape(-0.5F, 0.0F);
                        case "sugar_oceans" -> new CandyWorldChunkGenerator.BiomeShape(-1.0F, 0.1F);
                        case "sugar_enchanted_forest" ->
                                new CandyWorldChunkGenerator.BiomeShape(0.23F, 0.25F);
                        case "caramel_forest" ->
                                new CandyWorldChunkGenerator.BiomeShape(0.05F, 0.1F);
                        case "cotton_candy_plains" ->
                                new CandyWorldChunkGenerator.BiomeShape(0.05F, 0.1F);
                        case "gummy_swamp" -> new CandyWorldChunkGenerator.BiomeShape(-0.1F, 0.1F);
                        case "ice_cream_plains" ->
                                new CandyWorldChunkGenerator.BiomeShape(0.05F, 0.1F);
                        default -> new CandyWorldChunkGenerator.BiomeShape(0.05F, 0.1F);
                    };
            if (this.biomeShapeCache.size() >= 131072) {
                this.biomeShapeCache.clear();
            }

            CandyWorldChunkGenerator.BiomeShape previous =
                    this.biomeShapeCache.putIfAbsent(key, result);
            return previous != null ? previous : result;
        }
    }

    private static boolean isRiver(ResourceLocation biome) {
        return SUGAR_RIVER.equals(biome) || WHITE_CHOCOLATE_RIVER.equals(biome);
    }

    private ResourceLocation biomeId(int x, int z, RandomState randomState) {
        Holder<Biome> biome =
                this.getBiomeSource()
                        .getNoiseBiome(
                                Mth.floorDiv(x, 4), 16, Mth.floorDiv(z, 4), randomState.sampler());
        return biome instanceof Holder.Reference<Biome> reference
                ? reference.key().location()
                : PLAINS;
    }

    private static float[] makeParabolicField() {
        float[] field = new float[25];

        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                field[x + 2 + (z + 2) * 5] = 10.0F / Mth.sqrt((float) (x * x + z * z) + 0.2F);
            }
        }

        return field;
    }

    private static double octaveNoise2D(double x, double z, int octaves, long salt) {
        double value = 0.0;
        double amplitude = 1.0;
        double frequency = 1.0;
        double total = 0.0;

        for (int i = 0; i < octaves; i++) {
            value +=
                    smoothNoise2D(
                                    x * frequency,
                                    z * frequency,
                                    salt + (long) i * 7146057691288625177L)
                            * amplitude;
            total += amplitude;
            amplitude *= 0.5;
            frequency *= 2.0;
        }

        return value / total;
    }

    private static double octaveNoise3D(double x, double y, double z, int octaves, long salt) {
        double value = 0.0;
        double amplitude = 1.0;
        double frequency = 1.0;
        double total = 0.0;

        for (int i = 0; i < octaves; i++) {
            value +=
                    smoothNoise3D(
                                    x * frequency,
                                    y * frequency,
                                    z * frequency,
                                    salt + (long) i * 7146057691288625177L)
                            * amplitude;
            total += amplitude;
            amplitude *= 0.5;
            frequency *= 2.0;
        }

        return value / total;
    }

    private static double smoothNoise2D(double x, double z, long salt) {
        int x0 = Mth.floor(x);
        int z0 = Mth.floor(z);
        double tx = fade(x - (double) x0);
        double tz = fade(z - (double) z0);
        double a = randomUnit(x0, 0, z0, salt);
        double b = randomUnit(x0 + 1, 0, z0, salt);
        double c = randomUnit(x0, 0, z0 + 1, salt);
        double d = randomUnit(x0 + 1, 0, z0 + 1, salt);
        return Mth.lerp(tz, Mth.lerp(tx, a, b), Mth.lerp(tx, c, d));
    }

    private static double smoothNoise3D(double x, double y, double z, long salt) {
        int x0 = Mth.floor(x);
        int y0 = Mth.floor(y);
        int z0 = Mth.floor(z);
        double tx = fade(x - (double) x0);
        double ty = fade(y - (double) y0);
        double tz = fade(z - (double) z0);
        double a = Mth.lerp(tx, randomUnit(x0, y0, z0, salt), randomUnit(x0 + 1, y0, z0, salt));
        double b =
                Mth.lerp(
                        tx, randomUnit(x0, y0, z0 + 1, salt), randomUnit(x0 + 1, y0, z0 + 1, salt));
        double c =
                Mth.lerp(
                        tx, randomUnit(x0, y0 + 1, z0, salt), randomUnit(x0 + 1, y0 + 1, z0, salt));
        double d =
                Mth.lerp(
                        tx,
                        randomUnit(x0, y0 + 1, z0 + 1, salt),
                        randomUnit(x0 + 1, y0 + 1, z0 + 1, salt));
        return Mth.lerp(tz, Mth.lerp(ty, a, c), Mth.lerp(ty, b, d));
    }

    private static double fade(double value) {
        return value * value * value * (value * (value * 6.0 - 15.0) + 10.0);
    }

    private static double randomUnit(int x, int y, int z, long salt) {
        long bits = hash(x, y, z, salt);
        return (double) (bits >>> 11) * 1.110223E-16F * 2.0 - 1.0;
    }

    private static int hash(int x, int y, int z) {
        return (int) hash(x, y, z, -3750763034362895579L);
    }

    private static long positiveHash(int x, int y, int z, long salt) {
        return hash(x, y, z, salt) & Long.MAX_VALUE;
    }

    private static long hash(int x, int y, int z, long salt) {
        long h = salt ^ (long) x * -7046029254386353131L;
        h = Long.rotateLeft(h, 27) * -7723592293110705685L;
        h ^= (long) y * -4417276706812531889L;
        h = Long.rotateLeft(h, 31) * 2685821657736338717L;
        h ^= (long) z * 1609587929392839161L;
        h ^= h >>> 33;
        h *= -49064778989728563L;
        h ^= h >>> 33;
        h *= -4265267296055464877L;
        return h ^ h >>> 33;
    }

    private static record BiomeShape(float baseHeight, float variation) {}

    private static record HeightConfig(double depth, double scale) {}

    private static final class LegacyTerrainNoise {
        private final LegacyPerlinOctaveNoise minLimit;
        private final LegacyPerlinOctaveNoise maxLimit;
        private final LegacyPerlinOctaveNoise main;
        private final LegacyPerlinOctaveNoise depth;

        private LegacyTerrainNoise(long seed) {
            Random random = new Random(seed);
            this.minLimit = new LegacyPerlinOctaveNoise(random, 16, true);
            this.maxLimit = new LegacyPerlinOctaveNoise(random, 16, true);
            this.main = new LegacyPerlinOctaveNoise(random, 8, true);
            new LegacyPerlinOctaveNoise(random, 4, false);
            new LegacyPerlinOctaveNoise(random, 10, true);
            this.depth = new LegacyPerlinOctaveNoise(random, 16, true);
            new LegacyPerlinOctaveNoise(random, 8, true);
        }
    }

    private static record SurfaceMaterials(
            BlockState top, BlockState under, BlockState underwater) {}
}
