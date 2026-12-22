package io.github.catsightgk.confect.world.levelgen.biome.fractal;

public class LayerMushroomIslandShore extends Layer {
    private final BiomeInfo mushroomIsland;
    private final BiomeInfo ocean;

    public LayerMushroomIslandShore(Layer parent, BiomeInfo mushroomIsland, BiomeInfo ocean) {
        super(0L, parent);
        this.mushroomIsland = BiomeInfo.of(mushroomIsland);
        this.ocean = BiomeInfo.of(ocean);
    }

    @Override
    protected BiomeInfo[] getNewBiomes(int x, int z, int width, int length) {
        return this.forEachWithNeighbors(
                x,
                z,
                width,
                length,
                (b, ix, iz, n) ->
                        b.equals(this.mushroomIsland) && neighborsContain(n, this.ocean)
                                ? b.asSpecial()
                                : b);
    }
}
