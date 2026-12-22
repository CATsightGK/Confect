package io.github.catsightgk.confect.registry;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.enchantment.ForkEnchantment;
import io.github.catsightgk.confect.enchantment.HoneySourceEnchantment;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantment.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CCEnchantments {
    private static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, Confect.MODID);
    public static final RegistryObject<Enchantment> HONEY_SOURCE =
            ENCHANTMENTS.register("honey_source", HoneySourceEnchantment::new);
    public static final RegistryObject<Enchantment> GLUTTONY =
            ENCHANTMENTS.register(
                    "gluttony", () -> new ForkEnchantment(Rarity.VERY_RARE, 1, 25, true));
    public static final RegistryObject<Enchantment> DEVOURING =
            ENCHANTMENTS.register(
                    "devouring", () -> new ForkEnchantment(Rarity.RARE, 3, 10, false));

    private CCEnchantments() {}

    public static void register(IEventBus eventBus) {
        ENCHANTMENTS.register(eventBus);
    }
}
