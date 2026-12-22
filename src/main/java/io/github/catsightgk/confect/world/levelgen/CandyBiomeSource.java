package io.github.catsightgk.confect.world.levelgen;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.registry.CCWorldgen;
import io.github.catsightgk.confect.world.levelgen.biome.fractal.BiomeIds;
import io.github.catsightgk.confect.world.levelgen.biome.fractal.BiomeInfo;
import io.github.catsightgk.confect.world.levelgen.biome.fractal.ClimaticBiomeList;
import io.github.catsightgk.confect.world.levelgen.biome.fractal.FractalSettings;
import io.github.catsightgk.confect.world.levelgen.biome.fractal.FractalSettings.Builder;
import io.github.catsightgk.confect.world.levelgen.biome.fractal.FractalSettings.TerrainType;
import io.github.catsightgk.confect.world.levelgen.biome.fractal.Layer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate.Sampler;
import net.minecraft.world.level.biome.Climate.TargetPoint;

public class CandyBiomeSource extends BiomeSource {
    public static final Codec<CandyBiomeSource> CODEC =
            RecordCodecBuilder.create(
                    instance ->
                            instance.group(
                                            Biome.CODEC
                                                    .listOf()
                                                    .fieldOf("biomes")
                                                    .forGetter(source -> source.biomes),
                                            RegistryOps.<Biome, CandyBiomeSource>retrieveGetter(
                                                    Registries.BIOME))
                                    .apply(instance, CandyBiomeSource::fromRegistry));
    private static final long LEGACY_BIOME_SEED_SALT = 1122L;
    private static final int SPAWN_LAND_RADIUS_BLOCKS = 100;
    private static final int SPAWN_LAND_MAX_RADIUS_BLOCKS = 148;
    private static final long SPAWN_ISLAND_NOISE_SALT = 6001423933475410764L;
    private static final int BIOME_TILE_SIZE = 16;
    private static final double GUMMY_REGION_THRESHOLD = 0.69;
    private static final double CHOCOLATE_REGION_THRESHOLD = 0.47;
    private static final double COTTON_CANDY_REGION_THRESHOLD = 0.51;
    private static final Set<String> SPECIAL_SURFACE_BIOMES =
            Set.of("chocolate_forest", "gummy_swamp");
    private static final String SUGAR_RIVER_PATH = "sugar_river";
    private static final String WHITE_CHOCOLATE_RIVER_PATH = "white_chocolate_river";
    private static final String SUGAR_OCEANS_PATH = "sugar_oceans";
    private final List<Holder<Biome>> biomes;
    private static final int BORDER_RADIUS = 2;
    private static final int MAX_CACHED_TILES = 256;
    private static final FractalSettings LEGACY_SETTINGS = create1122Settings();
    private final Map<String, BiomeSample> landSamples;
    private final BiomeSample defaultSample;
    private final BiomeSample borderRiver;
    private final BiomeSample chocolateBorderRiver;
    private volatile SeededBiomes seededBiomes;
    private volatile SeededBiomes fallbackBiomes;

    private static CandyBiomeSource fromRegistry(
            List<Holder<Biome>> biomes, HolderGetter<Biome> registry) {
        var riverKey =
                ResourceKey.create(
                        Registries.BIOME,
                        ResourceLocation.fromNamespaceAndPath(
                                Confect.MODID, WHITE_CHOCOLATE_RIVER_PATH));
        var river = registry.get(riverKey);
        if (river.isPresent() && !biomes.contains(river.get())) {
            var expanded = new ArrayList<>(biomes);
            expanded.add(river.get());
            return new CandyBiomeSource(expanded);
        }
        return new CandyBiomeSource(biomes);
    }

    public CandyBiomeSource(List<Holder<Biome>> biomes) {
        this.biomes = List.copyOf(biomes);
        this.defaultSample = new BiomeSample(this.biomes.get(0), false);
        Map<String, BiomeSample> samples = new HashMap<>();
        for (Holder<Biome> biome : this.biomes) {
            biome.unwrapKey()
                    .ifPresent(
                            key ->
                                    samples.put(
                                            key.location().getPath(),
                                            new BiomeSample(biome, false)));
        }
        this.landSamples = Map.copyOf(samples);
        BiomeSample river = this.landSamples.get(SUGAR_RIVER_PATH);
        this.borderRiver =
                river == null ? this.defaultSample : new BiomeSample(river.biome(), true);
        BiomeSample chocolateRiver = this.landSamples.get(WHITE_CHOCOLATE_RIVER_PATH);
        this.chocolateBorderRiver =
                chocolateRiver == null
                        ? this.borderRiver
                        : new BiomeSample(chocolateRiver.biome(), true);
    }

    @Override
    protected Codec<? extends BiomeSource> codec() {
        return CCWorldgen.CANDY_BIOME_SOURCE.get();
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return this.biomes.stream();
    }

    @Override
    public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ, Sampler sampler) {
        return this.sample(quartX, quartZ, sampler).biome();
    }

    boolean isBorderRiver(int quartX, int quartZ, Sampler sampler) {
        return this.sample(quartX, quartZ, sampler).borderRiver();
    }

    private BiomeSample sample(int quartX, int quartZ, Sampler sampler) {
        SeededBiomes context = this.seededBiomes;
        if (context == null) {
            context = this.getFallbackBiomes(sampler);
        }
        int tileX = Math.floorDiv(quartX, BIOME_TILE_SIZE);
        int tileZ = Math.floorDiv(quartZ, BIOME_TILE_SIZE);
        BiomeSample[] tile = context.tiles.getUnchecked((long) tileX << 32 | (tileZ & 0xFFFFFFFFL));
        return tile[
                Math.floorMod(quartZ, BIOME_TILE_SIZE) * BIOME_TILE_SIZE
                        + Math.floorMod(quartX, BIOME_TILE_SIZE)];
    }

    public void setWorldSeed(long worldSeed) {
        SeededBiomes context = this.seededBiomes;
        if (context == null || context.seed != worldSeed) {
            synchronized (this) {
                if (this.seededBiomes == null || this.seededBiomes.seed != worldSeed) {
                    this.seededBiomes = new SeededBiomes(worldSeed);
                    this.fallbackBiomes = null;
                }
            }
        }
    }

    private SeededBiomes getFallbackBiomes(Sampler sampler) {
        long seed = samplerSeed(sampler);
        SeededBiomes context = this.fallbackBiomes;
        if (context != null && context.seed == seed) {
            return context;
        }
        synchronized (this) {
            if (this.seededBiomes != null) {
                return this.seededBiomes;
            }
            if (this.fallbackBiomes == null || this.fallbackBiomes.seed != seed) {
                this.fallbackBiomes = new SeededBiomes(seed);
            }
            return this.fallbackBiomes;
        }
    }

    private BiomeSample[] mapTile(
            Layer layer, long seed, boolean needsSpawnLand, int tileX, int tileZ) {
        int gridSize = BIOME_TILE_SIZE + 2 * BORDER_RADIUS;
        int originX = tileX - BORDER_RADIUS;
        int originZ = tileZ - BORDER_RADIUS;
        BiomeInfo[] legacyGrid = layer.getBiomes(originX, originZ, gridSize, gridSize);
        String[] rawGrid = new String[legacyGrid.length];
        for (int i = 0; i < legacyGrid.length; i++) {
            int x = originX + i % gridSize;
            int z = originZ + i / gridSize;
            BiomeInfo biome = legacyGrid[i];
            rawGrid[i] =
                    needsSpawnLand && isOceanLike(biome) && isSpawnLandRadius(x, z, seed)
                            ? "sugar_plains"
                            : mapLegacyBiome(biome, x, z, seed);
        }

        BiomeSample[] tile = new BiomeSample[BIOME_TILE_SIZE * BIOME_TILE_SIZE];
        for (int z = 0; z < BIOME_TILE_SIZE; z++) {
            for (int x = 0; x < BIOME_TILE_SIZE; x++) {
                int index = x + BORDER_RADIUS + (z + BORDER_RADIUS) * gridSize;
                String biome = rawGrid[index];
                tile[z * BIOME_TILE_SIZE + x] =
                        isBorder(rawGrid, gridSize, index, biome)
                                ? this.borderRiver(rawGrid, gridSize, index)
                                : this.landSamples.getOrDefault(biome, this.defaultSample);
            }
        }
        return tile;
    }

    private BiomeSample borderRiver(String[] biomes, int stride, int index) {
        for (int dz = -BORDER_RADIUS; dz <= BORDER_RADIUS; dz++) {
            for (int dx = -BORDER_RADIUS; dx <= BORDER_RADIUS; dx++) {
                if ("chocolate_forest".equals(biomes[index + dz * stride + dx])) {
                    return this.chocolateBorderRiver;
                }
            }
        }
        return this.borderRiver;
    }

    private static boolean isBorder(String[] biomes, int stride, int index, String biome) {
        if (SUGAR_OCEANS_PATH.equals(biome)) {
            return false;
        }
        boolean river = SUGAR_RIVER_PATH.equals(biome);
        boolean special = SPECIAL_SURFACE_BIOMES.contains(biome);
        // Reserve two quart cells inside the special biome and one on the flour side.
        // Include diagonals so staircase corners cannot leave a dry land bridge.
        int radius = special || river ? BORDER_RADIUS : 1;
        for (int dz = -radius; dz <= radius; dz++) {
            for (int dx = -radius; dx <= radius; dx++) {
                String neighbor = biomes[index + dz * stride + dx];
                boolean nearbySpecial = SPECIAL_SURFACE_BIOMES.contains(neighbor);
                // Continue the wet channel into any legacy river it meets at the biome edge.
                if (special
                        ? !nearbySpecial
                                && !SUGAR_RIVER_PATH.equals(neighbor)
                                && !SUGAR_OCEANS_PATH.equals(neighbor)
                        : nearbySpecial) {
                    return true;
                }
            }
        }
        return false;
    }

    private record BiomeSample(Holder<Biome> biome, boolean borderRiver) {}

    private final class SeededBiomes {
        private final long seed;
        private final LoadingCache<Long, BiomeSample[]> tiles;

        private SeededBiomes(long seed) {
            this.seed = seed;
            Layer layer = Layer.getLayer(seed, LEGACY_SETTINGS);
            boolean needsSpawnLand = isOceanLike(layer.getBiomes(0, 0, 1, 1)[0]);
            this.tiles =
                    CacheBuilder.newBuilder()
                            .maximumSize(MAX_CACHED_TILES)
                            .build(
                                    new CacheLoader<>() {
                                        @Override
                                        public BiomeSample[] load(Long key) {
                                            return mapTile(
                                                    layer,
                                                    seed,
                                                    needsSpawnLand,
                                                    (int) (key >>> 32) * BIOME_TILE_SIZE,
                                                    key.intValue() * BIOME_TILE_SIZE);
                                        }
                                    });
        }
    }

    private static String mapLegacyBiome(BiomeInfo biome, int quartX, int quartZ, long worldSeed) {
        if (biome.biome() == null) {
            return "sugar_plains";
        } else if (biome.is(BiomeIds.RIVER) || biome.is(BiomeIds.FROZEN_RIVER)) {
            return "sugar_river";
        } else if (biome.isOcean()) {
            return "sugar_oceans";
        } else {
            String region = regionBiome(biome, quartX, quartZ, worldSeed);
            return region != null ? region : mapBaseBiome(biome, quartX, quartZ, worldSeed);
        }
    }

    private static String mapBaseBiome(BiomeInfo biome, int quartX, int quartZ, long worldSeed) {
        if (biome.is(BiomeIds.SNOWY_PLAINS)) {
            if (biome.type() == 1) {
                return skyMountainRegion(quartX, quartZ, worldSeed)
                        ? "ice_cream_sky_mountains"
                        : "sugar_mountains";
            } else {
                return "ice_cream_plains";
            }
        } else if (biome.is(BiomeIds.SNOWY_TAIGA)) {
            if (biome.type() == 1) {
                return skyMountainRegion(quartX, quartZ, worldSeed)
                        ? "ice_cream_sky_mountains"
                        : "sugar_mountains";
            } else {
                return "sugar_cold_forest";
            }
        } else if (biome.is(BiomeIds.SWAMP)) {
            return "sugar_plains";
        } else if (biome.is(BiomeIds.DESERT)) {
            if (biome.type() == 2) {
                return "sugar_hell_mountains";
            } else {
                return biome.type() == 1 ? "sugar_mountains" : "caramel_forest";
            }
        } else if (biome.is(BiomeIds.FOREST)) {
            return biome.type() == 1 ? "sugar_mountains" : "sugar_forest";
        } else if (biome.is(BiomeIds.JUNGLE)) {
            return biome.type() == 1 ? "sugar_mountains" : "sugar_enchanted_forest";
        } else if (biome.is(BiomeIds.SPARSE_JUNGLE)) {
            return "sugar_forest";
        } else if (!biome.is(BiomeIds.WINDSWEPT_FOREST) && !biome.is(BiomeIds.STONY_SHORE)) {
            if (biome.is(BiomeIds.MUSHROOM_FIELDS)) {
                return "sugar_plains";
            } else if (biome.is(BiomeIds.BEACH)) {
                return "sugar_plains";
            } else if (biome.is(BiomeIds.PLAINS)) {
                return biome.type() == 1 ? "sugar_mountains" : "sugar_plains";
            } else {
                return biome.type() == 1 ? "sugar_mountains" : "sugar_plains";
            }
        } else {
            return skyMountainRegion(quartX, quartZ, worldSeed)
                    ? "ice_cream_sky_mountains"
                    : "sugar_mountains";
        }
    }

    private static String regionBiome(BiomeInfo biome, int quartX, int quartZ, long worldSeed) {
        if (gummyRegionNoise(quartX, quartZ, worldSeed) > GUMMY_REGION_THRESHOLD) {
            return "gummy_swamp";
        } else if (!isColdClimate(biome)
                && regionNoise(quartX, quartZ, worldSeed ^ 1597334677L, 0.008)
                        > CHOCOLATE_REGION_THRESHOLD) {
            return "chocolate_forest";
        } else {
            return regionNoise(quartX, quartZ, worldSeed ^ 888251693L, 0.008)
                            > COTTON_CANDY_REGION_THRESHOLD
                    ? "cotton_candy_plains"
                    : null;
        }
    }

    private static boolean isColdClimate(BiomeInfo biome) {
        return biome.is(BiomeIds.SNOWY_PLAINS)
                || biome.is(BiomeIds.SNOWY_TAIGA)
                || biome.is(BiomeIds.WINDSWEPT_FOREST);
    }

    private static boolean isSpawnLandRadius(int quartX, int quartZ, long worldSeed) {
        long blockX = (long) quartX << 2;
        long blockZ = (long) quartZ << 2;
        return isWithinSpawnIsland((double) blockX, (double) blockZ, worldSeed);
    }

    static boolean isWithinSpawnIsland(double blockX, double blockZ, long worldSeed) {
        double distance = Math.sqrt(blockX * blockX + blockZ * blockZ);
        if (distance <= SPAWN_LAND_RADIUS_BLOCKS) {
            return true;
        } else {
            return distance > SPAWN_LAND_MAX_RADIUS_BLOCKS
                    ? false
                    : distance <= spawnIslandRadius(blockX, blockZ, worldSeed);
        }
    }

    static double spawnIslandInfluence(double blockX, double blockZ, long worldSeed) {
        double distance = Math.sqrt(blockX * blockX + blockZ * blockZ);
        if (distance <= SPAWN_LAND_RADIUS_BLOCKS) {
            return 1.0;
        } else {
            double radius = spawnIslandRadius(blockX, blockZ, worldSeed);
            if (distance >= radius) {
                return 0.0;
            } else {
                double blend = (radius - distance) / Math.max(radius - 100.0, 1.0);
                blend = Math.max(0.0, Math.min(1.0, blend));
                return blend * blend * (3.0 - 2.0 * blend);
            }
        }
    }

    private static double spawnIslandRadius(double blockX, double blockZ, long worldSeed) {
        double broad =
                octaveNoise2D(
                        blockX * 0.016, blockZ * 0.016, 4, worldSeed ^ SPAWN_ISLAND_NOISE_SALT);
        double detail =
                octaveNoise2D(blockX * 0.045, blockZ * 0.045, 2, worldSeed ^ 2024980866280346399L);
        double radius = 124.0 + broad * 22.0 + detail * 7.0;
        return Math.max(102.0, Math.min(148.0, radius));
    }

    private static boolean isWaterLike(BiomeInfo biome) {
        return biome != null
                && (biome.isOcean() || biome.is(BiomeIds.RIVER) || biome.is(BiomeIds.FROZEN_RIVER));
    }

    private static boolean isOceanLike(BiomeInfo biome) {
        return biome != null && biome.isOcean();
    }

    private static double gummyRegionNoise(int quartX, int quartZ, long worldSeed) {
        int blockX = quartX << 2;
        int blockZ = quartZ << 2;
        long distanceSq = (long) blockX * (long) blockX + (long) blockZ * (long) blockZ;
        return distanceSq < 250000L
                ? -1.0
                : regionNoise(quartX, quartZ, worldSeed ^ 7668906108338393670L, 0.0105);
    }

    private static boolean skyMountainRegion(int quartX, int quartZ, long worldSeed) {
        return regionNoise(quartX, quartZ, worldSeed ^ 93656490469L, 0.006) > 0.18;
    }

    private static double regionNoise(int quartX, int quartZ, long salt, double scale) {
        return octaveNoise2D((double) quartX * scale, (double) quartZ * scale, 3, salt);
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

    private static double smoothNoise2D(double x, double z, long salt) {
        int x0 = (int) Math.floor(x);
        int z0 = (int) Math.floor(z);
        double tx = fade(x - (double) x0);
        double tz = fade(z - (double) z0);
        double a = randomUnit(x0, z0, salt);
        double b = randomUnit(x0 + 1, z0, salt);
        double c = randomUnit(x0, z0 + 1, salt);
        double d = randomUnit(x0 + 1, z0 + 1, salt);
        double ab = a + (b - a) * tx;
        double cd = c + (d - c) * tx;
        return ab + (cd - ab) * tz;
    }

    private static double fade(double value) {
        return value * value * value * (value * (value * 6.0 - 15.0) + 10.0);
    }

    private static double randomUnit(int x, int z, long salt) {
        long bits = hash2D(x, z, salt);
        return (double) (bits >>> 11) * 1.110223E-16F * 2.0 - 1.0;
    }

    private static long hash2D(int x, int z, long salt) {
        long h = salt ^ (long) x * -7046029254386353131L;
        h = Long.rotateLeft(h, 27) * -7723592293110705685L;
        h ^= (long) z * 1609587929392839161L;
        h ^= h >>> 33;
        h *= -49064778989728563L;
        h ^= h >>> 33;
        h *= -4265267296055464877L;
        return h ^ h >>> 33;
    }

    private static long samplerSeed(Sampler sampler) {
        TargetPoint point = sampler.sample(0, 0, 0);
        long h = LEGACY_BIOME_SEED_SALT;
        h = mix(h, point.temperature());
        h = mix(h, point.humidity());
        h = mix(h, point.continentalness());
        h = mix(h, point.erosion());
        h = mix(h, point.depth());
        return mix(h, point.weirdness());
    }

    private static long mix(long h, long value) {
        h ^= value + -7046029254386353131L + (h << 6) + (h >>> 2);
        h ^= h >>> 33;
        h *= -49064778989728563L;
        h ^= h >>> 33;
        h *= -4265267296055464877L;
        return h ^ h >>> 33;
    }

    private static FractalSettings create1122Settings() {
        Builder builder = new Builder();
        builder.terrainType = TerrainType.MAJOR_RELEASE;
        builder.biomeScale = 4;
        builder.hillScale = 2;
        builder.oceanShrink = 0;
        builder.beachShrink = 1;
        builder.plains = BiomeInfo.of(BiomeIds.PLAINS);
        builder.icePlains = BiomeInfo.of(BiomeIds.SNOWY_PLAINS);
        builder.addSnow = true;
        builder.addMushroomIslands = true;
        builder.addBeaches = true;
        builder.addStonyShores = true;
        builder.addHills = true;
        builder.addDeepOceans = true;
        builder.addMutations = true;
        builder.useClimaticBiomes = true;
        builder.biomes =
                List.of(
                        BiomeInfo.of(BiomeIds.PLAINS),
                        BiomeInfo.of(BiomeIds.PLAINS),
                        BiomeInfo.of(BiomeIds.DESERT),
                        BiomeInfo.of(BiomeIds.FOREST),
                        BiomeInfo.of(BiomeIds.JUNGLE),
                        BiomeInfo.of(BiomeIds.SWAMP),
                        BiomeInfo.of(BiomeIds.WINDSWEPT_FOREST),
                        BiomeInfo.of(BiomeIds.SNOWY_TAIGA),
                        BiomeInfo.of(BiomeIds.SNOWY_PLAINS));
        builder.climaticBiomes =
                List.of(
                        new ClimaticBiomeList<>(
                                List.of(
                                        BiomeInfo.of(BiomeIds.JUNGLE),
                                        BiomeInfo.of(BiomeIds.DESERT)),
                                List.of(
                                        BiomeInfo.of(BiomeIds.JUNGLE),
                                        BiomeInfo.of(BiomeIds.JUNGLE),
                                        BiomeInfo.of(BiomeIds.PLAINS))),
                        new ClimaticBiomeList<>(
                                List.of(
                                        BiomeInfo.of(BiomeIds.FOREST),
                                        BiomeInfo.of(BiomeIds.PLAINS),
                                        BiomeInfo.of(BiomeIds.OCEAN)),
                                List.of(
                                        BiomeInfo.of(BiomeIds.FOREST),
                                        BiomeInfo.of(BiomeIds.FOREST),
                                        BiomeInfo.of(BiomeIds.PLAINS),
                                        BiomeInfo.of(BiomeIds.PLAINS),
                                        BiomeInfo.of(BiomeIds.SWAMP))),
                        new ClimaticBiomeList<>(
                                List.of(
                                        BiomeInfo.of(BiomeIds.SNOWY_TAIGA),
                                        BiomeInfo.of(BiomeIds.WINDSWEPT_FOREST),
                                        BiomeInfo.of(BiomeIds.SNOWY_PLAINS),
                                        BiomeInfo.of(BiomeIds.OCEAN)),
                                List.of(
                                        BiomeInfo.of(BiomeIds.WINDSWEPT_FOREST),
                                        BiomeInfo.of(BiomeIds.WINDSWEPT_FOREST),
                                        BiomeInfo.of(BiomeIds.WINDSWEPT_FOREST),
                                        BiomeInfo.of(BiomeIds.WINDSWEPT_FOREST),
                                        BiomeInfo.of(BiomeIds.WINDSWEPT_FOREST),
                                        BiomeInfo.of(BiomeIds.WINDSWEPT_FOREST),
                                        BiomeInfo.of(BiomeIds.WINDSWEPT_FOREST),
                                        BiomeInfo.of(BiomeIds.WINDSWEPT_FOREST),
                                        BiomeInfo.of(BiomeIds.WINDSWEPT_FOREST),
                                        BiomeInfo.of(BiomeIds.WINDSWEPT_FOREST),
                                        BiomeInfo.of(BiomeIds.WINDSWEPT_FOREST),
                                        BiomeInfo.of(BiomeIds.DESERT, 2))),
                        new ClimaticBiomeList<>(
                                List.of(BiomeInfo.of(BiomeIds.DESERT, 2)),
                                List.of(BiomeInfo.of(BiomeIds.DESERT, 2))));
        builder.hillVariants =
                Map.ofEntries(
                        Map.entry(BiomeInfo.of(BiomeIds.PLAINS), BiomeInfo.of(BiomeIds.PLAINS, 1)),
                        Map.entry(BiomeInfo.of(BiomeIds.DESERT), BiomeInfo.of(BiomeIds.DESERT, 1)),
                        Map.entry(BiomeInfo.of(BiomeIds.FOREST), BiomeInfo.of(BiomeIds.FOREST, 1)),
                        Map.entry(BiomeInfo.of(BiomeIds.JUNGLE), BiomeInfo.of(BiomeIds.JUNGLE, 1)),
                        Map.entry(
                                BiomeInfo.of(BiomeIds.WINDSWEPT_FOREST),
                                BiomeInfo.of(BiomeIds.WINDSWEPT_FOREST, 1)),
                        Map.entry(
                                BiomeInfo.of(BiomeIds.SNOWY_TAIGA),
                                BiomeInfo.of(BiomeIds.SNOWY_TAIGA, 1)),
                        Map.entry(
                                BiomeInfo.of(BiomeIds.SNOWY_PLAINS),
                                BiomeInfo.of(BiomeIds.SNOWY_PLAINS, 1)),
                        Map.entry(
                                BiomeInfo.of(BiomeIds.OCEAN, 1),
                                BiomeInfo.of(BiomeIds.DEEP_OCEAN)));
        builder.edgeVariants =
                Map.ofEntries(
                        Map.entry(
                                BiomeInfo.of(BiomeIds.JUNGLE),
                                BiomeInfo.of(BiomeIds.SPARSE_JUNGLE, -1)),
                        Map.entry(BiomeInfo.of(BiomeIds.DESERT), BiomeInfo.of(BiomeIds.PLAINS)));
        builder.mutatedVariants =
                Map.ofEntries(
                        Map.entry(BiomeInfo.of(BiomeIds.PLAINS), BiomeInfo.of(BiomeIds.PLAINS, 1)),
                        Map.entry(BiomeInfo.of(BiomeIds.FOREST), BiomeInfo.of(BiomeIds.FOREST, 1)),
                        Map.entry(BiomeInfo.of(BiomeIds.JUNGLE), BiomeInfo.of(BiomeIds.JUNGLE, 1)),
                        Map.entry(
                                BiomeInfo.of(BiomeIds.SNOWY_PLAINS),
                                BiomeInfo.of(BiomeIds.SNOWY_PLAINS, 1)));
        builder.veryRareVariants =
                Map.of(BiomeInfo.of(BiomeIds.PLAINS), BiomeInfo.of(BiomeIds.PLAINS, 1));
        return builder.build();
    }
}
