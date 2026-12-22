package io.github.catsightgk.confect.registry;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.effect.CloyingMobEffect;
import io.github.catsightgk.confect.effect.PropolisMobEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CCMobEffects {
    private static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Confect.MODID);
    public static final RegistryObject<MobEffect> HONEY_GLUE =
            MOB_EFFECTS.register("honey_glue", PropolisMobEffect::new);
    public static final RegistryObject<MobEffect> CLOYING =
            MOB_EFFECTS.register("cloying", CloyingMobEffect::new);

    private CCMobEffects() {}

    public static void register(IEventBus eventBus) {
        MOB_EFFECTS.register(eventBus);
    }
}
