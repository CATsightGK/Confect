package io.github.catsightgk.confect.world.levelgen.biome.fractal;

public class LayerAddMushroomIsland extends Layer {
    private final BiomeInfo ocean;
    private final BiomeInfo mushroomIsland;

    public LayerAddMushroomIsland(long seed, Layer parent) {
        this(seed, parent, DummyBiome.OCEAN.biomeInfo, DummyBiome.MUSHROOM_ISLAND.biomeInfo);
    }

    public LayerAddMushroomIsland(
            long seed, Layer parent, BiomeInfo ocean, BiomeInfo mushroomIsland) {
        super(seed, parent);
        this.ocean = BiomeInfo.of(ocean);
        this.mushroomIsland = BiomeInfo.of(mushroomIsland);
    }

    @Override
    protected BiomeInfo[] getNewBiomes(int x, int z, int width, int length) {
        return this.forEachWithNeighbors(
                x,
                z,
                width,
                length,
                (b, ix, iz, n) ->
                        b.equals(this.ocean)
                                        && allNeighborsEqual(n, this.ocean)
                                        && this.nextInt(100) == 0
                                ? this.mushroomIsland
                                : b,
                true);
    }
}
