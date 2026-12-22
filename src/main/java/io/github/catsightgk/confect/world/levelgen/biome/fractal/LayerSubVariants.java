package io.github.catsightgk.confect.world.levelgen.biome.fractal;

import java.util.List;
import java.util.Map;

public class LayerSubVariants extends Layer {
    private final Map<BiomeInfo, List<BiomeInfo>> subVariants;

    public LayerSubVariants(long seed, Layer parent, Map<BiomeInfo, List<BiomeInfo>> subVariants) {
        super(seed, parent);
        this.subVariants = subVariants;
    }

    @Override
    protected BiomeInfo[] getNewBiomes(int x, int z, int width, int length) {
        return this.forEach(
                x,
                z,
                width,
                length,
                b ->
                        this.subVariants.containsKey(b)
                                ? this.subVariants
                                        .get(b)
                                        .get(this.nextInt(this.subVariants.get(b).size()))
                                : b);
    }
}
