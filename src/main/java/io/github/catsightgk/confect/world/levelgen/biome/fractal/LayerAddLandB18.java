package io.github.catsightgk.confect.world.levelgen.biome.fractal;

public class LayerAddLandB18 extends Layer {
    private final BiomeInfo ocean;
    private final BiomeInfo land;
    private final BiomeInfo frozenOcean;
    private final BiomeInfo snowyLand;

    public LayerAddLandB18(long seed, Layer parent) {
        this(
                seed,
                parent,
                DummyBiome.OCEAN.biomeInfo,
                DummyBiome.PLAINS.biomeInfo,
                DummyBiome.FROZEN_OCEAN.biomeInfo,
                DummyBiome.ICE_PLAINS.biomeInfo);
    }

    public LayerAddLandB18(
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
        return this.forEachWithNeighbors(
                x,
                z,
                width,
                length,
                (input, ix, iz, neighbors) -> {
                    if (input.equals(this.ocean) && !allNeighborsEqual(neighbors, this.ocean)) {
                        boolean isLand = this.nextInt(3) / 2 > 0;
                        return input.equals(this.snowyLand)
                                ? (isLand ? this.snowyLand : this.frozenOcean)
                                : (isLand ? this.land : this.ocean);
                    } else if (input.equals(this.land)
                            && !allNeighborsEqual(neighbors, this.land)) {
                        boolean isLand = 1 - this.nextInt(5) / 4 > 0;
                        return input.equals(this.snowyLand)
                                ? (isLand ? this.snowyLand : this.frozenOcean)
                                : (isLand ? this.land : this.ocean);
                    } else {
                        return input;
                    }
                },
                true);
    }
}
