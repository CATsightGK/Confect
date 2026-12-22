package io.github.catsightgk.confect.world.levelgen.biome.fractal;

import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

public abstract class Layer {
    private long worldSeed;
    private long chunkSeed;
    private long baseSeed;
    private int cacheX;
    private int cacheZ;
    private int cacheWidth;
    private int cacheLength;
    private BiomeInfo[] cacheData;
    private final Object cacheLock = new Object();
    protected Layer parent;

    public static Layer getLayer(long seed, FractalSettings settings) {
        BiomeInfo ocean = BiomeInfo.of(BiomeIds.OCEAN);
        BiomeInfo deepOcean = BiomeInfo.of(BiomeIds.DEEP_OCEAN);
        BiomeInfo plains = settings.plains;
        BiomeInfo river = BiomeInfo.of(BiomeIds.RIVER);
        BiomeInfo frozenOcean = BiomeInfo.of(BiomeIds.FROZEN_OCEAN);
        BiomeInfo icePlains = settings.icePlains;
        BiomeInfo frozenRiver = BiomeInfo.of(BiomeIds.FROZEN_RIVER);
        BiomeInfo mushroomIsland = BiomeInfo.of(BiomeIds.MUSHROOM_FIELDS);
        BiomeInfo beach = BiomeInfo.of(BiomeIds.BEACH);
        BiomeInfo stonyShore = settings.addStonyShores ? BiomeInfo.of(BiomeIds.STONY_SHORE) : null;
        Map<BiomeInfo, BiomeInfo> replacementBiomes =
                Map.ofEntries(
                        Map.entry(DummyBiome.OCEAN.biomeInfo, BiomeInfo.of(ocean)),
                        Map.entry(DummyBiome.FROZEN_OCEAN.biomeInfo, BiomeInfo.of(icePlains)),
                        Map.entry(DummyBiome.ICE_PLAINS.biomeInfo, BiomeInfo.of(icePlains)),
                        Map.entry(
                                DummyBiome.MUSHROOM_ISLAND.biomeInfo, BiomeInfo.of(mushroomIsland)),
                        Map.entry(DummyBiome.DEEP_OCEAN.biomeInfo, BiomeInfo.of(deepOcean)));
        Layer land;
        if (!settings.oceans) {
            land = new LayerSingleBiome(DummyBiome.PLAINS.biomeInfo);
            land = addSnow(land, settings, Integer.MIN_VALUE);
            if (settings.addSnow || settings.useClimaticBiomes) {
                Layer snowZoom = new LayerZoom(2002L, land);
                land = new LayerZoom(2003L, snowZoom);
            }
        } else {
            land = new LayerInitLand(1L);
            switch (settings.terrainType) {
                case BETA:
                    for (int i = 0; i < 5 - settings.oceanShrink; i++) {
                        land = addSnow(land, settings, 3 - i);
                        land =
                                (Layer)
                                        (i == 0
                                                ? new LayerFuzzyZoom(2000L, land)
                                                : new LayerZoom(2000 + i, land));
                        land = new LayerAddLandB18(Math.min(i + 1, 3), land);
                    }
                    break;
                case EARLY_RELEASE:
                    for (int i = 0; i < 4 - settings.oceanShrink; i++) {
                        land = addSnow(land, settings, 2 - i);
                        land =
                                (Layer)
                                        (i == 0
                                                ? new LayerFuzzyZoom(2000L, land)
                                                : new LayerZoom(2000 + i, land));
                        land = new LayerAddLand(i + 1, land);
                    }
                    break;
                case MAJOR_RELEASE:
                    land = addSnow(land, settings, 2);
                    if (settings.oceanShrink <= 3) {
                        Layer fuzzyLand = new LayerFuzzyZoom(2000L, land);
                        land = new LayerAddLand(1L, fuzzyLand);
                    }

                    land = addSnow(land, settings, 1);
                    if (settings.oceanShrink <= 2) {
                        Layer zoomedLand = new LayerZoom(2001L, land);
                        Layer expandedLand = new LayerAddLand(2L, zoomedLand);
                        Layer widenedLand = new LayerAddLand(50L, expandedLand);
                        Layer filledLand = new LayerAddLand(70L, widenedLand);
                        Layer reducedOcean = new LayerReduceOcean(2L, filledLand);
                        land = maybeAddSnow(reducedOcean, settings, 0);
                        Layer climateLand = new LayerAddLand(3L, land);
                        land = maybeAddClimateEdge(climateLand, settings, 0);
                    }

                    if (settings.oceanShrink <= 1) {
                        land = new LayerZoom(2002L, land);
                    }

                    land = addSnow(land, settings, -1);
                    if (settings.oceanShrink <= 0) {
                        Layer coastalZoom = new LayerZoom(2003L, land);
                        land = new LayerAddLand(4L, coastalZoom);
                    }

                    for (int i = 0; i < -settings.oceanShrink; i++) {
                        land = addSnow(land, settings, -2 - i);
                        Layer expandedZoom = new LayerZoom(2004 + i, land);
                        land = new LayerAddLand(5 + i, expandedZoom);
                    }
            }

            if (settings.addMushroomIslands) {
                land = new LayerAddMushroomIsland(5L, land);
            }

            if (settings.addDeepOceans) {
                land = new LayerDeepenOcean(4L, land);
            }
        }

        Layer riverLayout =
                new LayerInitRiver(
                        100L,
                        land,
                        settings.terrainType == FractalSettings.TerrainType.MAJOR_RELEASE);
        Layer mutationLayout = new LayerInitMutation(100L, land);
        mutationLayout = LayerZoom.multi(1000L, mutationLayout, settings.hillScale);
        if (settings.terrainType == FractalSettings.TerrainType.MAJOR_RELEASE) {
            riverLayout = LayerZoom.multi(1000L, mutationLayout, settings.biomeScale);
        } else {
            riverLayout =
                    LayerZoom.multi(1000L, riverLayout, settings.biomeScale + settings.hillScale);
        }

        riverLayout =
                new LayerComputeRiver(
                        1L,
                        riverLayout,
                        settings.terrainType != FractalSettings.TerrainType.MAJOR_RELEASE);
        riverLayout = new LayerSmooth(1000L, riverLayout);
        Layer biomes =
                new LayerAddBiomes(
                        200L, land, settings.biomes, replacementBiomes, settings.climaticBiomes);

        for (int i = 0; i < settings.hillScale; i++) {
            Map<BiomeInfo, List<BiomeInfo>> subVariants = settings.subVariants.get(i);
            if (subVariants != null) {
                biomes = new LayerSubVariants(settings.subVariantSeed + i, biomes, subVariants);
            }

            if (settings.beachShrink == i - 2 - settings.hillScale && settings.addBeaches) {
                biomes =
                        new LayerAddEdge(
                                1000L,
                                biomes,
                                beach,
                                stonyShore,
                                ocean,
                                mushroomIsland,
                                settings.useClimaticBiomes ? null : settings.edgeVariants,
                                null);
            }

            biomes = new LayerZoom(1000 + i, biomes);
        }

        Map<BiomeInfo, List<BiomeInfo>> subVariantsx = settings.subVariants.get(settings.hillScale);
        if (subVariantsx != null) {
            biomes =
                    new LayerSubVariants(
                            settings.subVariantSeed + settings.hillScale, biomes, subVariantsx);
        }

        if (settings.useClimaticBiomes) {
            biomes = new LayerAddEdge(1000L, biomes, settings.edgeVariants, null);
        }

        if (settings.addHills) {
            int neighborRequirement =
                    settings.terrainType == FractalSettings.TerrainType.MAJOR_RELEASE ? 3 : 4;
            biomes =
                    settings.addMutations
                            ? new LayerAddHills(
                                    1000L,
                                    biomes,
                                    settings.hillVariants,
                                    null,
                                    neighborRequirement,
                                    mutationLayout,
                                    settings.mutatedVariants)
                            : new LayerAddHills(
                                    1000L,
                                    biomes,
                                    settings.hillVariants,
                                    null,
                                    neighborRequirement);
        }

        if (!settings.veryRareVariants.isEmpty()) {
            biomes = new LayerAddRareBiomes(1001L, biomes, settings.veryRareVariants);
        }

        if (settings.beachShrink == -1 && settings.addBeaches) {
            biomes =
                    new LayerAddEdge(
                            1000L,
                            biomes,
                            beach,
                            stonyShore,
                            ocean,
                            mushroomIsland,
                            settings.useClimaticBiomes ? null : settings.edgeVariants,
                            null);
        }

        for (int i = 0; i < settings.biomeScale; i++) {
            biomes = new LayerZoom(1000 + i, biomes);
            if (i == 0) {
                if (settings.oceans) {
                    biomes =
                            (Layer)
                                    (settings.terrainType == FractalSettings.TerrainType.BETA
                                            ? new LayerAddLandB18(
                                                    3L,
                                                    biomes,
                                                    ocean,
                                                    plains,
                                                    frozenOcean,
                                                    icePlains)
                                            : new LayerAddLand(
                                                    3L,
                                                    biomes,
                                                    ocean,
                                                    plains,
                                                    frozenOcean,
                                                    icePlains));
                }

                if (!settings.addBeaches && settings.addMushroomIslands) {
                    biomes = new LayerMushroomIslandShore(biomes, mushroomIsland, ocean);
                }
            }

            if (i == settings.beachShrink && settings.addBeaches) {
                biomes =
                        new LayerAddEdge(
                                1000L,
                                biomes,
                                beach,
                                stonyShore,
                                ocean,
                                mushroomIsland,
                                settings.useClimaticBiomes ? null : settings.edgeVariants,
                                null);
            }

            if (i == 1 && settings.addSwampRivers) {
                biomes = new LayerAddSwampRivers(1000L, biomes, river);
            }
        }

        biomes = new LayerSmooth(1000L, biomes);
        if (settings.addRivers) {
            biomes =
                    new LayerApplyRiver(
                            biomes,
                            riverLayout,
                            ocean,
                            deepOcean,
                            river,
                            mushroomIsland,
                            icePlains,
                            frozenRiver);
        }

        if (settings.addClimaticOceans && settings.oceans) {
            Layer oceanTemperature = new LayerOceanTemperature();
            oceanTemperature = LayerZoom.multi(2001L, oceanTemperature, 6);
            biomes = new LayerApplyOceanTemperature(biomes, oceanTemperature, null);
        }

        biomes.setWorldSeed(seed);
        return biomes;
    }

    private static Layer addSnow(Layer layer, FractalSettings settings, int oceanShrink) {
        if (settings.oceanShrink != oceanShrink && oceanShrink != Integer.MIN_VALUE) {
            return layer;
        } else {
            if (settings.useClimaticBiomes) {
                layer = new LayerAddClimate(2L, layer);
                Layer climateEdges = new LayerCoolWarmEdge(2L, layer);
                Layer heatIceEdges = new LayerHeatIceEdge(2L, climateEdges);
                layer = new LayerRareClimate(3L, heatIceEdges);
            } else if (settings.addSnow) {
                layer = new LayerAddSnow(2L, layer);
            }

            return layer;
        }
    }

    private static Layer maybeAddSnow(Layer layer, FractalSettings settings, int oceanShrink) {
        if (settings.oceanShrink != oceanShrink) {
            return layer;
        } else if (settings.useClimaticBiomes) {
            return new LayerAddClimate(2L, layer);
        } else {
            return (Layer) (settings.addSnow ? new LayerAddSnow(2L, layer) : layer);
        }
    }

    private static Layer maybeAddClimateEdge(
            Layer layer, FractalSettings settings, int oceanShrink) {
        if (settings.oceanShrink != oceanShrink) {
            return layer;
        } else {
            if (settings.useClimaticBiomes) {
                layer = new LayerCoolWarmEdge(2L, layer);
                Layer climateEdges = new LayerHeatIceEdge(2L, layer);
                layer = new LayerRareClimate(3L, climateEdges);
            }

            return layer;
        }
    }

    public Layer(long seed) {
        this.baseSeed = seed;
        this.baseSeed =
                this.baseSeed * (this.baseSeed * 6364136223846793005L + 1442695040888963407L);
        this.baseSeed += seed;
        this.baseSeed =
                this.baseSeed * (this.baseSeed * 6364136223846793005L + 1442695040888963407L);
        this.baseSeed += seed;
        this.baseSeed =
                this.baseSeed * (this.baseSeed * 6364136223846793005L + 1442695040888963407L);
        this.baseSeed += seed;
    }

    public Layer(long seed, Layer parent) {
        this(seed);
        this.parent = parent;
    }

    public void setWorldSeed(long seed) {
        this.worldSeed = seed;
        if (this.parent != null) {
            this.parent.setWorldSeed(seed);
        }

        this.worldSeed =
                this.worldSeed * (this.worldSeed * 6364136223846793005L + 1442695040888963407L);
        this.worldSeed = this.worldSeed + this.baseSeed;
        this.worldSeed =
                this.worldSeed * (this.worldSeed * 6364136223846793005L + 1442695040888963407L);
        this.worldSeed = this.worldSeed + this.baseSeed;
        this.worldSeed =
                this.worldSeed * (this.worldSeed * 6364136223846793005L + 1442695040888963407L);
        this.worldSeed = this.worldSeed + this.baseSeed;
    }

    public void setChunkSeed(long x, long z) {
        this.chunkSeed = this.worldSeed;
        this.chunkSeed =
                this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
        this.chunkSeed += x;
        this.chunkSeed =
                this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
        this.chunkSeed += z;
        this.chunkSeed =
                this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
        this.chunkSeed += x;
        this.chunkSeed =
                this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
        this.chunkSeed += z;
    }

    protected int nextInt(int bound) {
        int result = (int) ((this.chunkSeed >> 24) % bound);
        if (result < 0) {
            result += bound;
        }

        this.chunkSeed =
                this.chunkSeed * (this.chunkSeed * 6364136223846793005L + 1442695040888963407L);
        this.chunkSeed = this.chunkSeed + this.worldSeed;
        return result;
    }

    protected abstract BiomeInfo[] getNewBiomes(int x, int z, int width, int length);

    public BiomeInfo[] getBiomes(int x, int z, int width, int length) {
        synchronized (this.cacheLock) {
            if (this.cacheData == null
                    || x != this.cacheX
                    || z != this.cacheZ
                    || width != this.cacheWidth
                    || length != this.cacheLength) {
                this.cacheX = x;
                this.cacheZ = z;
                this.cacheWidth = width;
                this.cacheLength = length;
                this.cacheData = this.getNewBiomes(x, z, width, length);
            }

            return this.cacheData;
        }
    }

    protected BiomeInfo[] forEach(
            int x, int z, int width, int length, UnaryOperator<BiomeInfo> operator) {
        return this.forEach(x, z, width, length, (input, ix, iz) -> operator.apply(input));
    }

    protected BiomeInfo[] forEach(int x, int z, int width, int length, LayerOperator operator) {
        BiomeInfo[] input = this.parent != null ? this.parent.getBiomes(x, z, width, length) : null;
        BiomeInfo[] output = new BiomeInfo[width * length];
        int i = 0;

        for (int zz = 0; zz < length; zz++) {
            for (int xx = 0; xx < width; xx++) {
                this.setChunkSeed(xx + x, zz + z);
                output[i] = operator.apply(input != null ? input[i] : null, xx, zz);
                i++;
            }
        }

        return output;
    }

    protected BiomeInfo[] forEachWithNeighbors(
            int x, int z, int width, int length, NeighborLayerOperator operator) {
        return this.forEachWithNeighbors(x, z, width, length, operator, false);
    }

    protected BiomeInfo[] forEachWithNeighbors(
            int x, int z, int width, int length, NeighborLayerOperator operator, boolean diagonal) {
        int inX = x - 1;
        int inZ = z - 1;
        int inWidth = width + 2;
        int inLength = length + 2;
        BiomeInfo[] input =
                this.parent != null ? this.parent.getBiomes(inX, inZ, inWidth, inLength) : null;
        BiomeInfo[] output = new BiomeInfo[width * length];
        BiomeInfo[] neighbors = new BiomeInfo[4];
        int i = 0;

        for (int zz = 0; zz < length; zz++) {
            for (int xx = 0; xx < width; xx++) {
                BiomeInfo inputPoint = null;
                if (input != null) {
                    inputPoint = input[xx + 1 + (zz + 1) * inWidth];
                    if (diagonal) {
                        neighbors[0] = input[xx + zz * inWidth];
                        neighbors[1] = input[xx + 2 + zz * inWidth];
                        neighbors[2] = input[xx + (zz + 2) * inWidth];
                        neighbors[3] = input[xx + 2 + (zz + 2) * inWidth];
                    } else {
                        neighbors[0] = input[xx + (zz + 1) * inWidth];
                        neighbors[1] = input[xx + 2 + (zz + 1) * inWidth];
                        neighbors[2] = input[xx + 1 + zz * inWidth];
                        neighbors[3] = input[xx + 1 + (zz + 2) * inWidth];
                    }
                }

                this.setChunkSeed(xx + x, zz + z);
                output[i] = operator.apply(inputPoint, xx, zz, neighbors);
                i++;
            }
        }

        return output;
    }

    protected static boolean allNeighborsEqual(BiomeInfo[] neighbors, BiomeInfo i) {
        return neighbors[0].equals(i)
                && neighbors[1].equals(i)
                && neighbors[2].equals(i)
                && neighbors[3].equals(i);
    }

    protected static boolean neighborsContain(BiomeInfo[] neighbors, BiomeInfo i) {
        return neighbors[0].equals(i)
                || neighbors[1].equals(i)
                || neighbors[2].equals(i)
                || neighbors[3].equals(i);
    }

    protected static int countMatchingNeighbors(BiomeInfo[] neighbors, BiomeInfo i) {
        int count = 0;

        for (BiomeInfo neighbor : neighbors) {
            if (neighbor.equals(i)) {
                count++;
            }
        }

        return count;
    }
}
