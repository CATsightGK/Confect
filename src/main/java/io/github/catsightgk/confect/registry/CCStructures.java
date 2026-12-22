package io.github.catsightgk.confect.registry;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.world.levelgen.structure.FeatureLocatorStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class CCStructures {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, Confect.MODID);
    public static final RegistryObject<StructureType<FeatureLocatorStructure>> FEATURE_LOCATOR =
            STRUCTURE_TYPES.register("feature_locator", () -> () -> FeatureLocatorStructure.CODEC);

    private CCStructures() {}

    public static void register(IEventBus eventBus) {
        STRUCTURE_TYPES.register(eventBus);
    }
}
