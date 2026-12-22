package io.github.catsightgk.confect.world.levelgen.biome.fractal;

@FunctionalInterface
interface NeighborLayerOperator {
    BiomeInfo apply(BiomeInfo biome, int x, int z, BiomeInfo... neighbors);
}
