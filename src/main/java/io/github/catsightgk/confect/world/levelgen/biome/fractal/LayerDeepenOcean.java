package io.github.catsightgk.confect.world.levelgen.biome.fractal;

public class LayerDeepenOcean extends Layer {
    public LayerDeepenOcean(long seed, Layer parent) {
        super(seed, parent);
    }

    @Override
    protected BiomeInfo[] getNewBiomes(int x, int z, int width, int length) {
        return this.forEachWithNeighbors(
                x,
                z,
                width,
                length,
                (input, ix, iz, neighbors) ->
                        input.equals(DummyBiome.OCEAN.biomeInfo)
                                        && allNeighborsEqual(neighbors, DummyBiome.OCEAN.biomeInfo)
                                ? DummyBiome.DEEP_OCEAN.biomeInfo
                                : input);
    }
}
