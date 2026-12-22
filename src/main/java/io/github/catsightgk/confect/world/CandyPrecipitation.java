package io.github.catsightgk.confect.world;

import io.github.catsightgk.confect.Confect;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome.Precipitation;

public final class CandyPrecipitation {
    private static final ResourceLocation CHOCOLATE_FOREST = candyBiome("chocolate_forest");
    private static final ResourceLocation ICE_CREAM_PLAINS = candyBiome("ice_cream_plains");
    private static final ResourceLocation ICE_CREAM_SKY_MOUNTAINS =
            candyBiome("ice_cream_sky_mountains");
    private static final ResourceLocation SUGAR_COLD_FOREST = candyBiome("sugar_cold_forest");

    private CandyPrecipitation() {}

    public static Precipitation at(LevelReader level, BlockPos pos) {
        ResourceLocation biome =
                level.getBiome(pos).unwrapKey().map(key -> key.location()).orElse(null);
        if (CHOCOLATE_FOREST.equals(biome)) {
            return Precipitation.RAIN;
        } else {
            return !ICE_CREAM_PLAINS.equals(biome)
                            && !ICE_CREAM_SKY_MOUNTAINS.equals(biome)
                            && !SUGAR_COLD_FOREST.equals(biome)
                    ? Precipitation.NONE
                    : Precipitation.SNOW;
        }
    }

    private static ResourceLocation candyBiome(String path) {
        return ResourceLocation.fromNamespaceAndPath(Confect.MODID, path);
    }
}
