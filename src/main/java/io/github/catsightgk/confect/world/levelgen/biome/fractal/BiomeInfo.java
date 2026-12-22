package io.github.catsightgk.confect.world.levelgen.biome.fractal;

import java.util.Objects;
import net.minecraft.resources.ResourceLocation;

public record BiomeInfo(ResourceLocation biome, int type) {
    public static final BiomeInfo NONE = new BiomeInfo(null, 0);

    public static BiomeInfo of(BiomeInfo biome) {
        return biome;
    }

    public static BiomeInfo of(BiomeInfo biome, int type) {
        return biome.withType(type);
    }

    public static BiomeInfo of(ResourceLocation biome) {
        return new BiomeInfo(biome, 0);
    }

    public static BiomeInfo of(ResourceLocation biome, int type) {
        return new BiomeInfo(biome, type);
    }

    public static BiomeInfo fromLookup(Object ignored, ResourceLocation key) {
        return of(key);
    }

    public static BiomeInfo fromLookup(Object ignored, ResourceLocation key, int type) {
        return of(key, type);
    }

    public static BiomeInfo fromId(String id, Object ignored) {
        int type = 0;
        int typeIndex = id.indexOf(42);
        if (typeIndex == 0) {
            type = 1;
            id = id.substring(1);
        } else if (typeIndex > 0) {
            try {
                type = Integer.parseInt(id.substring(0, typeIndex));
            } catch (NumberFormatException invalidType) {
                type = 0;
            }

            id = id.substring(typeIndex + 1);
        }

        return of(ResourceLocation.parse(id), type);
    }

    public BiomeInfo asSpecial() {
        return this.withType(1);
    }

    public BiomeInfo asSpecial(boolean special) {
        return this.withType(special ? 1 : 0);
    }

    public BiomeInfo withType(int type) {
        return new BiomeInfo(this.biome, type);
    }

    public boolean is(ResourceLocation id) {
        return Objects.equals(this.biome, id);
    }

    public boolean isOcean() {
        return this.is(BiomeIds.OCEAN)
                || this.is(BiomeIds.DEEP_OCEAN)
                || this.is(BiomeIds.FROZEN_OCEAN)
                || this.is(BiomeIds.DEEP_FROZEN_OCEAN)
                || this.is(BiomeIds.WARM_OCEAN)
                || this.is(BiomeIds.LUKEWARM_OCEAN)
                || this.is(BiomeIds.COLD_OCEAN)
                || this.is(BiomeIds.DEEP_LUKEWARM_OCEAN)
                || this.is(BiomeIds.DEEP_COLD_OCEAN)
                || this.is(DummyBiome.OCEAN.id)
                || this.is(DummyBiome.FROZEN_OCEAN.id)
                || this.is(DummyBiome.DEEP_OCEAN.id)
                || this.is(DummyBiome.WARM_OCEAN.id)
                || this.is(DummyBiome.LUKEWARM_OCEAN.id)
                || this.is(DummyBiome.COLD_OCEAN.id);
    }

    public String getId() {
        String id = this.biome.toString();

        return switch (this.type) {
            case 0 -> id;
            case 1 -> "*" + id;
            default -> this.type + "*" + id;
        };
    }

    @Override
    public String toString() {
        return this.getId();
    }
}
