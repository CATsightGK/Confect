package io.github.catsightgk.confect.world.levelgen.biome.fractal;

public class LayerInitRiver extends Layer {
    private final boolean wideRandom;

    public LayerInitRiver(long seed, Layer parent, boolean wideRandom) {
        super(seed, parent);
        this.wideRandom = wideRandom;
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
                                : (this.wideRandom
                                        ? DummyBiome.RIVER.biomeInfo.withType(
                                                this.nextInt(299999) + 2)
                                        : DummyBiome.RIVER.biomeInfo.asSpecial(
                                                this.nextInt(2) == 1)));
    }
}
