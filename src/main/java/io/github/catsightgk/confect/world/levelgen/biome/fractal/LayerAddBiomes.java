package io.github.catsightgk.confect.world.levelgen.biome.fractal;

import java.util.List;
import java.util.Map;

public class LayerAddBiomes extends Layer {
    private final List<BiomeInfo> biomes;
    private final Map<BiomeInfo, BiomeInfo> replacedBiomes;
    private final List<ClimaticBiomeList<BiomeInfo>> climaticBiomes;

    public LayerAddBiomes(
            long seed,
            Layer parent,
            List<BiomeInfo> biomes,
            Map<BiomeInfo, BiomeInfo> replacedBiomes,
            List<ClimaticBiomeList<BiomeInfo>> climaticBiomes) {
        super(seed);
        this.parent = parent;
        this.biomes = biomes;
        this.replacedBiomes = replacedBiomes;
        this.climaticBiomes = climaticBiomes;
    }

    @Override
    protected BiomeInfo[] getNewBiomes(int x, int z, int width, int length) {
        return this.forEach(
                x,
                z,
                width,
                length,
                i -> {
                    if (i.equals(DummyBiome.CLIMATE.biomeInfo) && this.climaticBiomes != null) {
                        int index = (i.type() & -3841) - 1;
                        if (index >= 0 && index < this.climaticBiomes.size()) {
                            ClimaticBiomeList<BiomeInfo> climate = this.climaticBiomes.get(index);
                            List<BiomeInfo> biomeList =
                                    (i.type() & 3840) >> 8 > 0
                                            ? climate.rareBiomes()
                                            : climate.normalBiomes();
                            if (biomeList.isEmpty()) {
                                biomeList = climate.normalBiomes();
                            }

                            if (biomeList.isEmpty()) {
                                biomeList = this.biomes;
                            }

                            return biomeList.get(this.nextInt(biomeList.size()));
                        }
                    }

                    return this.replacedBiomes.containsKey(i)
                            ? this.replacedBiomes.get(i)
                            : this.biomes.get(this.nextInt(this.biomes.size()));
                });
    }
}
