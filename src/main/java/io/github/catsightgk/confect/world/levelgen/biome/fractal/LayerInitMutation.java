package io.github.catsightgk.confect.world.levelgen.biome.fractal;

public class LayerInitMutation extends Layer {
    public LayerInitMutation(long seed, Layer parent) {
        super(seed, parent);
    }

    @Override
    protected BiomeInfo[] getNewBiomes(int x, int z, int width, int length) {
        return this.forEach(
                x,
                z,
                width,
                length,
                b ->
                        b.equals(DummyBiome.OCEAN.biomeInfo)
                                ? b
                                : DummyBiome.RIVER.biomeInfo.withType(this.nextInt(299999) + 2));
    }
}
