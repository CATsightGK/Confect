package com.valentin4311.glazeflan.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegisterEvent;

@Mod.EventBusSubscriber(modid = "glazeflan", bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CandyCornRegistration {
    private CandyCornRegistration() {
    }

    @SubscribeEvent
    public static void registerItems(RegisterEvent event) {
        event.register(Registries.ITEM, ResourceLocation.tryParse("glazeflan:candy_corn"),
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                .nutrition(4)
                .saturationMod(0.6F)
                .build())));
    }
}
