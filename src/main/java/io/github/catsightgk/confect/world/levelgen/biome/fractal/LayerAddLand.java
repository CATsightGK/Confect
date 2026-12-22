package io.github.catsightgk.confect.world.levelgen.biome.fractal;

public class LayerAddLand extends Layer {
    private final BiomeInfo ocean;
    private final BiomeInfo land;
    private final BiomeInfo frozenOcean;
    private final BiomeInfo snowyLand;

    public LayerAddLand(long seed, Layer parent) {
        this(
                seed,
                parent,
                DummyBiome.OCEAN.biomeInfo,
                DummyBiome.PLAINS.biomeInfo,
                DummyBiome.FROZEN_OCEAN.biomeInfo,
                DummyBiome.ICE_PLAINS.biomeInfo);
    }

    public LayerAddLand(
            long seed,
            Layer parent,
            BiomeInfo ocean,
            BiomeInfo land,
            BiomeInfo frozenOcean,
            BiomeInfo snowyLand) {
        super(seed);
        this.parent = parent;
        this.ocean = BiomeInfo.of(ocean);
        this.land = BiomeInfo.of(land);
        this.frozenOcean = BiomeInfo.of(frozenOcean);
        this.snowyLand = BiomeInfo.of(snowyLand);
    }

    @Override
    protected BiomeInfo[] getNewBiomes(int x, int z, int width, int length) {
        BiomeInfo climate4 = DummyBiome.CLIMATE.biomeInfo.withType(4);
        return this.forEachWithNeighbors(
                x,
                z,
                width,
                length,
                (input, ix, iz, neighbors) -> {
                    if (input.equals(this.ocean) && !allNeighborsEqual(neighbors, this.ocean)) {
                        int landSampleChance = 1;
                        BiomeInfo sampledLand = this.land;

                        for (BiomeInfo neighbor : neighbors) {
                            if (!neighbor.equals(this.ocean)
                                    && this.nextInt(landSampleChance++) == 0) {
                                sampledLand = neighbor;
                            }
                        }

                        if (this.nextInt(3) == 0 || sampledLand.equals(climate4)) {
                            return sampledLand;
                        } else {
                            return sampledLand.equals(this.snowyLand)
                                    ? this.frozenOcean
                                    : this.ocean;
                        }
                    } else {
                        if (!input.equals(this.ocean) && neighborsContain(neighbors, this.ocean)) {
                            if (input.equals(climate4)) {
                                return input;
                            }

                            if (this.nextInt(5) == 0) {
                                return input.equals(this.snowyLand) ? this.frozenOcean : this.ocean;
                            }
                        }

                        return input;
                    }
                },
                true);
    }
}
