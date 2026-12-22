package io.github.catsightgk.confect.world.levelgen.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.catsightgk.confect.registry.CCStructures;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationStub;
import net.minecraft.world.level.levelgen.structure.Structure.StructureSettings;
import net.minecraft.world.level.levelgen.structure.StructureType;

public final class FeatureLocatorStructure extends Structure {
    public static final Codec<FeatureLocatorStructure> CODEC =
            RecordCodecBuilder.create(
                    instance ->
                            instance.group(
                                            settingsCodec(instance),
                                            ResourceLocation.CODEC
                                                    .fieldOf("feature")
                                                    .forGetter(FeatureLocatorStructure::feature))
                                    .apply(instance, FeatureLocatorStructure::new));
    private final ResourceLocation feature;

    public FeatureLocatorStructure(StructureSettings settings, ResourceLocation feature) {
        super(settings);
        this.feature = feature;
    }

    public ResourceLocation feature() {
        return this.feature;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        return Optional.empty();
    }

    @Override
    public StructureType<?> type() {
        return CCStructures.FEATURE_LOCATOR.get();
    }
}
