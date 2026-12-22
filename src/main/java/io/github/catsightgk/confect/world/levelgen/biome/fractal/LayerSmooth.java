package io.github.catsightgk.confect.world.levelgen.biome.fractal;

public class LayerSmooth extends Layer {
    public LayerSmooth(long seed, Layer parent) {
        super(seed);
        this.parent = parent;
    }

    @Override
    protected BiomeInfo[] getNewBiomes(int x, int z, int width, int length) {
        return this.forEachWithNeighbors(
                x,
                z,
                width,
                length,
                (input, ix, iz, neighbors) -> {
                    if (neighbors[0].equals(neighbors[1]) && neighbors[2].equals(neighbors[3])) {
                        return this.nextInt(2) == 0 ? neighbors[0] : neighbors[2];
                    } else if (neighbors[2].equals(neighbors[3])) {
                        return neighbors[2];
                    } else {
                        return neighbors[0].equals(neighbors[1]) ? neighbors[0] : input;
                    }
                });
    }
}
