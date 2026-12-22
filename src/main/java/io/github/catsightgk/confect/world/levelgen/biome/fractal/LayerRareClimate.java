package io.github.catsightgk.confect.world.levelgen.biome.fractal;

public class LayerRareClimate extends Layer {
    public LayerRareClimate(long seed, Layer parent) {
        super(seed, parent);
    }

    @Override
    protected BiomeInfo[] getNewBiomes(int x, int z, int width, int length) {
        return this.forEachWithNeighbors(
                x,
                z,
                width,
                length,
                (input, ix, iz, neighbors) -> {
                    if (!input.is(DummyBiome.CLIMATE.id) || input.type() == 0) {
                        return input;
                    } else {
                        return this.nextInt(13) == 0
                                ? input.withType(input.type() | 1 + this.nextInt(15) << 8 & 3840)
                                : input;
                    }
                });
    }
}
