package io.github.catsightgk.confect.event;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.registry.CCItems;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;

@Mod.EventBusSubscriber(modid = Confect.MODID)
public final class RemovedBrownieMappings {
    private RemovedBrownieMappings() {}

    @SubscribeEvent
    public static void remap(MissingMappingsEvent event) {
        for (var mapping : event.getMappings(ForgeRegistries.Keys.BLOCKS, Confect.MODID)) {
            switch (mapping.getKey().getPath()) {
                case "milk_brownie_block",
                                "milk_brownie_cake_roll_block",
                                "white_brownie_block",
                                "white_brownie_cake_roll_block",
                                "dark_brownie_block",
                                "dark_brownie_cake_roll_block" ->
                        mapping.ignore();
            }
        }
        for (var mapping : event.getMappings(ForgeRegistries.Keys.ITEMS, Confect.MODID)) {
            switch (mapping.getKey().getPath()) {
                case "milk_brownie_block" -> mapping.remap(CCItems.MILK_BROWNIE.get());
                case "white_brownie_block" -> mapping.remap(CCItems.WHITE_BROWNIE.get());
                case "dark_brownie_block" -> mapping.remap(CCItems.DARK_BROWNIE.get());
            }
        }
    }
}
