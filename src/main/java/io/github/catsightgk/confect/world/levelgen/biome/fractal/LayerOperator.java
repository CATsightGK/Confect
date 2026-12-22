package io.github.catsightgk.confect.world.levelgen.biome.fractal;

@FunctionalInterface
interface LayerOperator {
    BiomeInfo apply(BiomeInfo biome, int x, int z);
}
