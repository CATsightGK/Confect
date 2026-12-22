package io.github.catsightgk.confect;

import io.github.catsightgk.confect.alchemy.CloyingBrewingRecipe;
import io.github.catsightgk.confect.network.CCTasteNetwork;
import io.github.catsightgk.confect.registry.CCBlockEntities;
import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCCreativeTabs;
import io.github.catsightgk.confect.registry.CCCriteriaTriggers;
import io.github.catsightgk.confect.registry.CCEnchantments;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCFeatures;
import io.github.catsightgk.confect.registry.CCFluids;
import io.github.catsightgk.confect.registry.CCItems;
import io.github.catsightgk.confect.registry.CCMenus;
import io.github.catsightgk.confect.registry.CCMobEffects;
import io.github.catsightgk.confect.registry.CCParticleTypes;
import io.github.catsightgk.confect.registry.CCPotions;
import io.github.catsightgk.confect.registry.CCRecipeTypes;
import io.github.catsightgk.confect.registry.CCSoundEvents;
import io.github.catsightgk.confect.registry.CCStructures;
import io.github.catsightgk.confect.registry.CCWorldgen;
import java.nio.file.Path;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.Pack.Position;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.resource.PathPackResources;

@Mod("confect")
public class Confect {
    public static final String MODID = "confect";

    public Confect(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        modBus.addListener(Confect::addPackFinders);
        modBus.addListener(Confect::commonSetup);
        CCFluids.register(modBus);
        CCParticleTypes.register(modBus);
        CCRecipeTypes.register(modBus);
        CCBlocks.register(modBus);
        CCBlockEntities.register(modBus);
        CCWorldgen.register(modBus);
        CCStructures.register(modBus);
        CCFeatures.register(modBus);
        CCEntityTypes.register(modBus);
        CCMobEffects.register(modBus);
        CCPotions.register(modBus);
        CCEnchantments.register(modBus);
        CCSoundEvents.register(modBus);
        CCItems.register(modBus);
        CCMenus.register(modBus);
        CCCreativeTabs.register(modBus);
        CCCriteriaTriggers.register();
        CCTasteNetwork.register();
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(
                () -> {
                    BrewingRecipeRegistry.addRecipe(
                            new CloyingBrewingRecipe(
                                    Potions.AWKWARD,
                                    CCItems.ROCK_CANDY.get(),
                                    CCPotions.CLOYING.get()));
                    BrewingRecipeRegistry.addRecipe(
                            new CloyingBrewingRecipe(
                                    CCPotions.CLOYING.get(),
                                    Items.REDSTONE,
                                    CCPotions.LONG_CLOYING.get()));
                    BrewingRecipeRegistry.addRecipe(
                            new CloyingBrewingRecipe(
                                    CCPotions.CLOYING.get(),
                                    Items.GLOWSTONE_DUST,
                                    CCPotions.STRONG_CLOYING.get()));
                });
    }

    private static void addPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.CLIENT_RESOURCES) {
            event.addRepositorySource(
                    packConsumer -> {
                        Path packPath =
                                ModList.get()
                                        .getModFileById("confect")
                                        .getFile()
                                        .findResource(
                                                new String[] {"resourcepacks", "confect_classic"});
                        Pack pack =
                                Pack.readMetaAndCreate(
                                        "confect:classic_textures",
                                        Component.translatable("resourcePack.confect.classic"),
                                        false,
                                        id -> new PathPackResources(id, false, packPath),
                                        PackType.CLIENT_RESOURCES,
                                        Position.TOP,
                                        PackSource.BUILT_IN);
                        if (pack != null) {
                            packConsumer.accept(pack);
                        }
                    });
        }
    }
}
