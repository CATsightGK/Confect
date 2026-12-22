package io.github.catsightgk.confect.world.levelgen.biome.fractal;

import java.util.Map;

public class LayerAddHills extends Layer {
    private final Map<BiomeInfo, BiomeInfo> hillVariants;
    private final Map<BiomeInfo, BiomeInfo> mutatedVariants;
    private final Layer mutationLayout;
    private final int neighborRequirement;

    public LayerAddHills(
            long seed,
            Layer parent,
            Map<BiomeInfo, BiomeInfo> hillVariants,
            Object ignored,
            int neighborRequirement) {
        this(seed, parent, hillVariants, ignored, neighborRequirement, null, null);
    }

    public LayerAddHills(
            long seed,
            Layer parent,
            Map<BiomeInfo, BiomeInfo> hillVariants,
            Object ignored,
            int neighborRequirement,
            Layer mutationLayout,
            Map<BiomeInfo, BiomeInfo> mutatedVariants) {
        super(seed, parent);
        this.hillVariants = hillVariants;
        this.neighborRequirement = neighborRequirement;
        this.mutationLayout = mutationLayout;
        this.mutatedVariants = mutatedVariants;
    }

    @Override
    protected BiomeInfo[] getNewBiomes(int x, int z, int width, int length) {
        int inX = x - 1;
        int inZ = z - 1;
        int inWidth = width + 2;
        int inLength = length + 2;
        BiomeInfo[] mutationData =
                this.mutationLayout != null
                        ? this.mutationLayout.getBiomes(inX, inZ, inWidth, inLength)
                        : null;
        return this.forEachWithNeighbors(
                x,
                z,
                width,
                length,
                (b, ix, iz, n) -> {
                    int mutationType =
                            mutationData != null
                                    ? mutationData[ix + 1 + (iz + 1) * inWidth].type()
                                    : 0;
                    if (mutationType >= 2 && (mutationType - 2) % 29 == 1) {
                        BiomeInfo mutatedVariant =
                                this.mutatedVariants != null ? this.mutatedVariants.get(b) : null;
                        return mutatedVariant != null ? mutatedVariant : b;
                    } else if (this.nextInt(3) != 0 && (mutationType - 2) % 29 != 0) {
                        return b;
                    } else {
                        BiomeInfo hillVariant = this.hillVariants.getOrDefault(b, b);
                        if (hillVariant.equals(BiomeInfo.of(BiomeIds.DEEP_OCEAN, 1))
                                && this.nextInt(3) == 0) {
                            hillVariant =
                                    BiomeInfo.of(
                                            this.nextInt(2) == 0
                                                    ? BiomeIds.PLAINS
                                                    : BiomeIds.FOREST);
                        } else if (hillVariant.is(BiomeIds.FOREST)
                                && b.is(BiomeIds.PLAINS)
                                && mutationData != null
                                && this.nextInt(3) == 0) {
                            hillVariant =
                                    this.hillVariants.getOrDefault(
                                            BiomeInfo.of(BiomeIds.FOREST), hillVariant);
                        } else if (hillVariant.is(BiomeIds.OCEAN) && hillVariant.type() == 1) {
                            hillVariant =
                                    mutationData != null
                                            ? BiomeInfo.of(BiomeIds.DEEP_OCEAN)
                                            : hillVariant.withType(0);
                        }

                        if ((mutationType - 2) % 29 == 0 && hillVariant != b) {
                            BiomeInfo mutatedVariant =
                                    this.mutatedVariants != null
                                            ? this.mutatedVariants.get(b)
                                            : null;
                            return mutatedVariant != null ? mutatedVariant : b;
                        } else {
                            return countMatchingNeighbors(n, b) >= this.neighborRequirement
                                    ? hillVariant
                                    : b;
                        }
                    }
                });
    }
}
