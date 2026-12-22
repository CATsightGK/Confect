package io.github.catsightgk.confect.world.levelgen.biome.fractal;

public class LayerApplyRiver extends Layer {
    private final Layer riverLayout;
    private final BiomeInfo ocean;
    private final BiomeInfo deepOcean;
    private final BiomeInfo river;
    private final BiomeInfo snowyLand;
    private final BiomeInfo frozenRiver;
    private final BiomeInfo mushroomIsland;

    public LayerApplyRiver(
            Layer parent,
            Layer riverLayout,
            BiomeInfo ocean,
            BiomeInfo deepOcean,
            BiomeInfo river,
            BiomeInfo mushroomIsland,
            BiomeInfo snowyLand,
            BiomeInfo frozenRiver) {
        super(0L, parent);
        this.riverLayout = riverLayout;
        this.ocean = BiomeInfo.of(ocean);
        this.deepOcean = BiomeInfo.of(deepOcean);
        this.river = BiomeInfo.of(river);
        this.mushroomIsland = mushroomIsland;
        this.snowyLand = BiomeInfo.of(snowyLand);
        this.frozenRiver = BiomeInfo.of(frozenRiver);
    }

    @Override
    public void setWorldSeed(long seed) {
        this.riverLayout.setWorldSeed(seed);
        super.setWorldSeed(seed);
    }

    @Override
    protected BiomeInfo[] getNewBiomes(int x, int z, int width, int length) {
        BiomeInfo[] input = this.parent.getBiomes(x, z, width, length);
        BiomeInfo[] inputRiver = this.riverLayout.getBiomes(x, z, width, length);
        BiomeInfo[] output = new BiomeInfo[width * length];

        for (int i = 0; i < width * length; i++) {
            if (input[i].equals(this.ocean) || input[i].equals(this.deepOcean)) {
                output[i] = this.ocean;
            } else if (!inputRiver[i].equals(BiomeInfo.NONE)) {
                if (input[i].equals(this.snowyLand)) {
                    output[i] = this.frozenRiver;
                } else if (input[i].equals(this.mushroomIsland)) {
                    output[i] = input[i].asSpecial();
                } else if (inputRiver[i].equals(DummyBiome.RIVER.biomeInfo)) {
                    output[i] = this.river;
                } else {
                    output[i] = this.ocean;
                }
            } else {
                output[i] = input[i];
            }
        }

        return output;
    }
}
