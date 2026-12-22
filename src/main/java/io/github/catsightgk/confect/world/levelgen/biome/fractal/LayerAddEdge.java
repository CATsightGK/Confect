package io.github.catsightgk.confect.world.levelgen.biome.fractal;

import java.util.Map;

public class LayerAddEdge extends Layer {
    private final BiomeInfo beach;
    private final BiomeInfo stonyShore;
    private final BiomeInfo ocean;
    private final BiomeInfo mushroomIsland;
    private final Map<BiomeInfo, BiomeInfo> edgeVariants;

    public LayerAddEdge(
            long seed, Layer parent, Map<BiomeInfo, BiomeInfo> edgeVariants, Object ignored) {
        this(seed, parent, null, null, null, null, edgeVariants, ignored);
    }

    public LayerAddEdge(
            long seed,
            Layer parent,
            BiomeInfo beach,
            BiomeInfo stonyShore,
            BiomeInfo ocean,
            BiomeInfo mushroomIsland,
            Map<BiomeInfo, BiomeInfo> edgeVariants,
            Object ignored) {
        super(seed, parent);
        this.beach = beach != null ? BiomeInfo.of(beach) : null;
        this.stonyShore = stonyShore != null ? BiomeInfo.of(stonyShore) : null;
        this.ocean = ocean != null ? BiomeInfo.of(ocean) : null;
        this.mushroomIsland = mushroomIsland != null ? BiomeInfo.of(mushroomIsland) : null;
        this.edgeVariants = edgeVariants;
    }

    @Override
    protected BiomeInfo[] getNewBiomes(int x, int z, int width, int length) {
        return this.forEachWithNeighbors(
                x,
                z,
                width,
                length,
                (b, ix, iz, n) -> {
                    if (this.beach != null && b.equals(this.mushroomIsland)) {
                        return b.asSpecial(neighborsContain(n, this.ocean));
                    } else {
                        BiomeInfo edgeVariant;
                        if (this.edgeVariants != null
                                && (edgeVariant = this.edgeVariants.get(b)) != null) {
                            if (!allNeighborsEqual(n, b)) {
                                return edgeVariant;
                            }
                        } else if (this.beach != null
                                && !b.isOcean()
                                && neighborsContain(n, this.ocean)) {
                            if (b.is(BiomeIds.WINDSWEPT_FOREST)) {
                                return this.stonyShore != null ? this.stonyShore : b;
                            }

                            return this.beach;
                        }

                        return b;
                    }
                });
    }
}
