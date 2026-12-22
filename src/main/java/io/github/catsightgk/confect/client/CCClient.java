package io.github.catsightgk.confect.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.color.CandyColors;
import io.github.catsightgk.confect.client.event.EmblemBasketClientEvents;
import io.github.catsightgk.confect.client.gui.screen.CandyWorkbenchScreen;
import io.github.catsightgk.confect.client.gui.screen.EmblemBasketScreen;
import io.github.catsightgk.confect.client.gui.screen.LicoriceFurnaceScreen;
import io.github.catsightgk.confect.client.gui.screen.MarshmallowChestScreen;
import io.github.catsightgk.confect.client.gui.screen.SugarFactoryScreen;
import io.github.catsightgk.confect.client.model.BeeModel;
import io.github.catsightgk.confect.client.model.BeetleModel;
import io.github.catsightgk.confect.client.model.CandyFishModel;
import io.github.catsightgk.confect.client.model.DragonModel;
import io.github.catsightgk.confect.client.model.GingerbreadManModel;
import io.github.catsightgk.confect.client.model.GummyBearModel;
import io.github.catsightgk.confect.client.model.GummyBunnyModel;
import io.github.catsightgk.confect.client.model.GummyBunnyOuterModel;
import io.github.catsightgk.confect.client.model.GummyMouseModel;
import io.github.catsightgk.confect.client.model.GummyMouseOuterModel;
import io.github.catsightgk.confect.client.model.MermaidModel;
import io.github.catsightgk.confect.client.model.NessieModel;
import io.github.catsightgk.confect.client.model.NougatGolemModel;
import io.github.catsightgk.confect.client.model.PingouinModel;
import io.github.catsightgk.confect.client.model.SuguardModel;
import io.github.catsightgk.confect.client.model.WaffleSheepModel;
import io.github.catsightgk.confect.client.particle.AlchemySplashParticle;
import io.github.catsightgk.confect.client.particle.ChocolateSplashParticle;
import io.github.catsightgk.confect.client.particle.JellyFragmentParticle;
import io.github.catsightgk.confect.client.particle.MilkRainDropParticle;
import io.github.catsightgk.confect.client.particle.MilkRainSplashParticle;
import io.github.catsightgk.confect.client.renderer.blockentity.AlchemyTableRenderer;
import io.github.catsightgk.confect.client.renderer.blockentity.MarshmallowChestRenderer;
import io.github.catsightgk.confect.client.renderer.entity.BasicCandySlimeRenderer;
import io.github.catsightgk.confect.client.renderer.entity.BeeRenderer;
import io.github.catsightgk.confect.client.renderer.entity.BeetleRenderer;
import io.github.catsightgk.confect.client.renderer.entity.CandyCreeperRenderer;
import io.github.catsightgk.confect.client.renderer.entity.CandyFishRenderer;
import io.github.catsightgk.confect.client.renderer.entity.CandyPigRenderer;
import io.github.catsightgk.confect.client.renderer.entity.CandyWolfRenderer;
import io.github.catsightgk.confect.client.renderer.entity.CottonCandySheepRenderer;
import io.github.catsightgk.confect.client.renderer.entity.CottonCandySpiderRenderer;
import io.github.catsightgk.confect.client.renderer.entity.DragonRenderer;
import io.github.catsightgk.confect.client.renderer.entity.EasterChickenRenderer;
import io.github.catsightgk.confect.client.renderer.entity.FixedThrownItemRenderer;
import io.github.catsightgk.confect.client.renderer.entity.GingerbreadManRenderer;
import io.github.catsightgk.confect.client.renderer.entity.GummyBallRenderer;
import io.github.catsightgk.confect.client.renderer.entity.GummyBearRenderer;
import io.github.catsightgk.confect.client.renderer.entity.GummyBunnyRenderer;
import io.github.catsightgk.confect.client.renderer.entity.GummyMouseRenderer;
import io.github.catsightgk.confect.client.renderer.entity.HoneyArrowRenderer;
import io.github.catsightgk.confect.client.renderer.entity.HoneyBoltRenderer;
import io.github.catsightgk.confect.client.renderer.entity.KingBeetleRenderer;
import io.github.catsightgk.confect.client.renderer.entity.MermaidRenderer;
import io.github.catsightgk.confect.client.renderer.entity.NessieRenderer;
import io.github.catsightgk.confect.client.renderer.entity.NougatGolemRenderer;
import io.github.catsightgk.confect.client.renderer.entity.PingouinRenderer;
import io.github.catsightgk.confect.client.renderer.entity.SuguardRenderer;
import io.github.catsightgk.confect.client.renderer.entity.ThrownForkBlockRenderer;
import io.github.catsightgk.confect.client.renderer.entity.ThrownForkRenderer;
import io.github.catsightgk.confect.client.renderer.entity.WaffleSheepRenderer;
import io.github.catsightgk.confect.client.renderer.entity.layer.CandyProjectileStuckLayer;
import io.github.catsightgk.confect.client.renderer.entity.layer.PropolisEntityOverlayLayer;
import io.github.catsightgk.confect.client.renderer.entity.layer.PropolisSlimeGlintLayer;
import io.github.catsightgk.confect.client.renderer.item.ForkItemRenderer;
import io.github.catsightgk.confect.client.renderer.level.CandyWorldEffects;
import io.github.catsightgk.confect.client.renderer.level.DungeonEffects;
import io.github.catsightgk.confect.client.tooltip.ForkHeldBlockClientTooltip;
import io.github.catsightgk.confect.client.update.ConfectUpdateChecker;
import io.github.catsightgk.confect.entity.BasicCandyZombieEntity;
import io.github.catsightgk.confect.inventory.tooltip.ForkHeldBlockTooltip;
import io.github.catsightgk.confect.item.DynamiteItem;
import io.github.catsightgk.confect.item.ForkItem;
import io.github.catsightgk.confect.item.JellyWandItem;
import io.github.catsightgk.confect.item.JumpWandItem;
import io.github.catsightgk.confect.item.SugarPillItem;
import io.github.catsightgk.confect.registry.CCBlockEntities;
import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCFluids;
import io.github.catsightgk.confect.registry.CCItems;
import io.github.catsightgk.confect.registry.CCMenus;
import io.github.catsightgk.confect.registry.CCParticleTypes;
import io.github.catsightgk.confect.registry.CCWoodTypes;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.GenericDirtMessageScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.particle.FlameParticle.Provider;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.SlimeRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent.AddLayers;
import net.minecraftforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions;
import net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.minecraftforge.client.event.ModelEvent.RegisterAdditional;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent.Block;
import net.minecraftforge.client.event.RegisterColorHandlersEvent.Item;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.ScreenEvent.BackgroundRendered;
import net.minecraftforge.client.event.ScreenEvent.Render.Post;
import net.minecraftforge.client.event.ScreenEvent.Render.Pre;
import net.minecraftforge.client.event.ViewportEvent.ComputeFogColor;
import net.minecraftforge.client.event.ViewportEvent.RenderFog;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

@EventBusSubscriber(modid = Confect.MODID, bus = Bus.MOD, value = Dist.CLIENT)
public final class CCClient {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation SUGAR_FACTORY_GUI =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/gui/gui_sugar.png");
    private static final ResourceLocation PUDDING_LOADING_TOP =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/block/pudding_side.png");
    private static final ResourceLocation FLOUR_LOADING_BACKGROUND =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/block/flour.png");
    private static final ResourceLocation JAWBREAKER_LOADING_BACKGROUND =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/block/jaw_breaker_block.png");
    private static final ResourceLocation JAWBREAKER_RUNE_BACKGROUND =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/block/jaw_breaker_light.png");
    private static final ResourceLocation VANILLA_PORTAL_OVERLAY =
            ResourceLocation.parse("textures/misc/nausea.png");
    private static final ResourceLocation CANDY_WORLD_EFFECTS =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "candy_world_effects");
    private static final ResourceLocation DUNGEON_EFFECTS =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "candy_dungeon_effects");
    private static final float CANDY_WORLD_MIN_DAY_FACTOR = 0.395758F;
    private static int portalOverlayTicks;
    private static boolean candyWorldLoadingActive;
    private static int candyWorldLoadingTimeoutTicks;
    private static int candyWorldLoadingGraceTicks;
    private static boolean candyWorldLoadingExit;
    private static boolean loadingBackgroundDrawnThisFrame;

    private CCClient() {}

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        MinecraftForge.EVENT_BUS.addListener(EmblemBasketClientEvents::onScreenInit);
        MinecraftForge.EVENT_BUS.addListener(ConfectUpdateChecker::onClientTick);
        event.enqueueWork(
                () -> {
                    CCWoodTypes.values().forEach(Sheets::addWoodType);
                    ItemBlockRenderTypes.setRenderLayer(
                            CCFluids.SOURCE_CARAMEL.get(), RenderType.translucent());
                    ItemBlockRenderTypes.setRenderLayer(
                            CCFluids.FLOWING_CARAMEL.get(), RenderType.translucent());
                    ItemBlockRenderTypes.setRenderLayer(
                            CCFluids.SOURCE_GRENADINE.get(), RenderType.translucent());
                    ItemBlockRenderTypes.setRenderLayer(
                            CCFluids.FLOWING_GRENADINE.get(), RenderType.translucent());
                    ItemBlockRenderTypes.setRenderLayer(
                            CCFluids.SOURCE_LIQUID_CHOCOLATE.get(), RenderType.translucent());
                    ItemBlockRenderTypes.setRenderLayer(
                            CCFluids.FLOWING_LIQUID_CHOCOLATE.get(), RenderType.translucent());
                    ItemBlockRenderTypes.setRenderLayer(
                            CCFluids.SOURCE_LIQUID_CANDY.get(), RenderType.translucent());
                    ItemBlockRenderTypes.setRenderLayer(
                            CCFluids.FLOWING_LIQUID_CANDY.get(), RenderType.translucent());
                    MenuScreens.register(CCMenus.SUGAR_FACTORY.get(), SugarFactoryScreen::new);
                    MenuScreens.register(
                            CCMenus.LICORICE_FURNACE.get(), LicoriceFurnaceScreen::new);
                    MenuScreens.register(CCMenus.EMBLEM_BASKET.get(), EmblemBasketScreen::new);
                    MenuScreens.register(CCMenus.CANDY_WORKBENCH.get(), CandyWorkbenchScreen::new);
                    MenuScreens.register(
                            CCMenus.MARSHMALLOW_CHEST.get(), MarshmallowChestScreen::new);
                    registerProjectileItemProperties();
                });
    }

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(
                CCParticleTypes.CHOCOLATE_SPLASH.get(), ChocolateSplashParticle.Provider::new);
        event.registerSpriteSet(
                CCParticleTypes.MILK_RAIN_DROP.get(), MilkRainDropParticle.Provider::new);
        event.registerSpriteSet(
                CCParticleTypes.MILK_RAIN_SPLASH.get(), MilkRainSplashParticle.Provider::new);
        event.registerSpriteSet(
                CCParticleTypes.ALCHEMY_SPLASH.get(), AlchemySplashParticle.Provider::new);
        event.registerSpriteSet(
                CCParticleTypes.STRAWBERRY_JELLY_FRAGMENT.get(),
                sprites -> new JellyFragmentParticle.Provider(sprites, 1.0F, 0.47F, 0.63F));
        event.registerSpriteSet(
                CCParticleTypes.CARAMEL_JELLY_FRAGMENT.get(),
                sprites -> new JellyFragmentParticle.Provider(sprites, 0.93F, 0.43F, 0.08F));
        event.registerSpriteSet(
                CCParticleTypes.ROYAL_RATIONS_FRAGMENT.get(),
                sprites -> new JellyFragmentParticle.Provider(sprites, 0.72F, 0.77F, 0.84F));
        event.registerSpriteSet(
                CCParticleTypes.LEMON_JELLY_FRAGMENT.get(),
                sprites -> new JellyFragmentParticle.Provider(sprites, 0.85F, 0.86F, 0.4F));
        event.registerSpriteSet(
                CCParticleTypes.RASPBERRY_JELLY_FRAGMENT.get(),
                sprites -> new JellyFragmentParticle.Provider(sprites, 0.92F, 0.37F, 0.3F));
        event.registerSpriteSet(
                CCParticleTypes.MINT_JELLY_FRAGMENT.get(),
                sprites -> new JellyFragmentParticle.Provider(sprites, 0.54F, 0.9F, 0.8F));
        event.registerSpriteSet(CCParticleTypes.LIQUID_CANDY_FLAME.get(), Provider::new);
    }

    @SubscribeEvent
    public static void registerTooltipComponents(
            RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(ForkHeldBlockTooltip.class, ForkHeldBlockClientTooltip::new);
    }

    @SubscribeEvent
    public static void registerAdditionalModels(RegisterAdditional event) {
        event.register(ForkItemRenderer.INVENTORY_MODEL);
    }

    @SubscribeEvent
    public static void registerDimensionSpecialEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(CANDY_WORLD_EFFECTS, new CandyWorldEffects());
        event.register(DUNGEON_EFFECTS, new DungeonEffects());
    }

    @SubscribeEvent
    public static void registerGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("jelly_wand_charge", CCClient::renderJellyWandChargeOverlay);
        event.registerAboveAll("candy_portal_view", CCClient::renderCandyPortalOverlay);
    }

    private static void renderCandyPortalOverlay(
            ForgeGui gui,
            GuiGraphics graphics,
            float partialTick,
            int screenWidth,
            int screenHeight) {
        if (portalOverlayTicks > 0) {
            float progress = Mth.clamp((portalOverlayTicks + partialTick) / 80.0F, 0.0F, 1.0F);
            if (progress < 1.0F) {
                progress *= progress;
                progress = progress * 0.8F + 0.2F;
            }

            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, Mth.clamp(progress, 0.0F, 1.0F));
            graphics.blit(
                    VANILLA_PORTAL_OVERLAY,
                    0,
                    0,
                    -90,
                    0.0F,
                    0.0F,
                    screenWidth,
                    screenHeight,
                    screenWidth,
                    screenHeight);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
        }
    }

    private static void renderJellyWandChargeOverlay(
            ForgeGui gui,
            GuiGraphics graphics,
            float partialTick,
            int screenWidth,
            int screenHeight) {
        Minecraft minecraft = gui.getMinecraft();
        if (minecraft.player != null
                && !minecraft.options.hideGui
                && !minecraft.player.isSpectator()) {
            ItemStack stack = activeChargeStack(minecraft.player);
            if (!stack.isEmpty()) {
                boolean jellyWand = stack.is(CCItems.JELLY_WAND.get());
                float tapProgress = jellyWand ? JellyWandItem.getTapChargeProgress(stack) : 0.0F;
                float aimProgress =
                        jellyWand
                                ? JellyWandItem.getAimProgress(minecraft.player)
                                : JumpWandItem.getChargeProgress(minecraft.player);
                if (!(tapProgress <= 0.0F) || !(aimProgress <= 0.0F)) {
                    int width = 64;
                    int height = 8;
                    int x = screenWidth / 2 - width / 2;
                    int y = screenHeight - 36;
                    float progress = Math.max(tapProgress, aimProgress);
                    int fillWidth = Math.round((width - 4) * progress);
                    RenderSystem.enableBlend();
                    RenderSystem.defaultBlendFunc();
                    if (progress > 0.0F) {
                        graphics.fill(x, y, x + width, y + height, -1440672989);
                        graphics.blit(
                                SUGAR_FACTORY_GUI,
                                x + 2,
                                y + 1,
                                0.0F,
                                114.0F,
                                width - 4,
                                height - 2,
                                256,
                                256);
                        int fillColor;
                        if (jellyWand && aimProgress >= 0.5F) {
                            fillColor =
                                    snipeChargeColor(progress, minecraft.player.tickCount)
                                            | 0xFF000000;
                        } else if (jellyWand) {
                            fillColor = jellyScatterChargeColor(progress) | 0xFF000000;
                        } else {
                            fillColor =
                                    Mth.hsvToRgb(0.58F - progress * 0.08F, 0.7F, 1.0F) | 0xFF000000;
                        }

                        graphics.fill(x + 2, y + 2, x + 2 + fillWidth, y + height - 2, fillColor);
                        graphics.fill(x + 2, y + 2, x + 2 + fillWidth, y + 3, -1996488705);
                        graphics.fill(x, y, x + width, y + 1, -856374566);
                        graphics.fill(x, y + height - 1, x + width, y + height, -865258410);
                        graphics.fill(x, y, x + 1, y + height, -856374566);
                        graphics.fill(x + width - 1, y, x + width, y + height, -865258410);
                    }

                    RenderSystem.disableBlend();
                    if (jellyWand && aimProgress >= 0.5F) {
                        int centerX = screenWidth / 2;
                        int centerY = screenHeight / 2;
                        int color =
                                Mth.hsvToRgb(minecraft.player.tickCount % 40 / 40.0F, 0.8F, 1.0F)
                                        | 0xFF000000;
                        graphics.fill(centerX - 7, centerY, centerX - 2, centerY + 1, color);
                        graphics.fill(centerX + 3, centerY, centerX + 8, centerY + 1, color);
                        graphics.fill(centerX, centerY - 7, centerX + 1, centerY - 2, color);
                        graphics.fill(centerX, centerY + 3, centerX + 1, centerY + 8, color);
                    }
                }
            }
        }
    }

    private static int jellyScatterChargeColor(float progress) {
        int[] palette = new int[] {16770906, 15286850, 7921845, 8308976, 12088626, 16742312};
        return paletteColor(palette, progress);
    }

    private static int snipeChargeColor(float progress, int tick) {
        int[] palette = new int[] {16310385, 16022085, 15286850, 16742312, 8308976, 16310385};
        float shimmer = (Mth.sin(tick * 0.22F) + 1.0F) * 0.04F;
        return paletteColor(palette, Mth.clamp(progress + shimmer, 0.0F, 1.0F));
    }

    private static int paletteColor(int[] palette, float progress) {
        if (palette.length == 0) {
            return 16777215;
        } else {
            float scaled = Mth.clamp(progress, 0.0F, 1.0F) * (palette.length - 1);
            int index = Mth.clamp((int) scaled, 0, palette.length - 1);
            int next = Math.min(index + 1, palette.length - 1);
            return CandyColors.lerpColor(palette[index], palette[next], scaled - index);
        }
    }

    private static ItemStack activeChargeStack(Player player) {
        ItemStack using = player.getUseItem();
        if (!player.isUsingItem()
                || !using.is(CCItems.JELLY_WAND.get()) && !using.is(CCItems.JUMP_WAND.get())) {
            ItemStack main = player.getMainHandItem();
            if (main.is(CCItems.JELLY_WAND.get()) && JellyWandItem.isChargingTap(main)) {
                return main;
            } else if (main.is(CCItems.JUMP_WAND.get())) {
                return main;
            } else {
                ItemStack offhand = player.getOffhandItem();
                if (offhand.is(CCItems.JELLY_WAND.get()) && JellyWandItem.isChargingTap(offhand)) {
                    return offhand;
                } else {
                    return offhand.is(CCItems.JUMP_WAND.get()) ? offhand : ItemStack.EMPTY;
                }
            }
        } else {
            return using;
        }
    }

    private static void registerProjectileItemProperties() {
        ItemProperties.register(
                CCItems.FORK.get(),
                ResourceLocation.fromNamespaceAndPath(Confect.MODID, "eating"),
                (stack, level, entity, seed) ->
                        ForkItem.getEatAnimationTicks(stack) > 0 ? 1.0F : 0.0F);
        ItemProperties.register(
                CCItems.FORK.get(),
                ResourceLocation.fromNamespaceAndPath(Confect.MODID, "throwing"),
                (stack, level, entity, seed) ->
                        entity != null && entity.isUsingItem() && entity.getUseItem() == stack
                                ? 1.0F
                                : 0.0F);
        ItemProperties.register(
                CCItems.DYNAMITE.get(),
                ResourceLocation.parse("stage"),
                (stack, level, entity, seed) ->
                        entity != null ? DynamiteItem.modelStage(stack, entity) : 0.0F);
        ItemProperties.register(
                CCItems.GLUE_DYNAMITE.get(),
                ResourceLocation.parse("stage"),
                (stack, level, entity, seed) ->
                        entity != null ? DynamiteItem.modelStage(stack, entity) : 0.0F);
        ItemProperties.register(
                CCItems.CARAMEL_BOW.get(),
                ResourceLocation.parse("pull"),
                (stack, level, entity, seed) -> {
                    if (entity instanceof BasicCandyZombieEntity suguard
                            && entity.getType() == CCEntityTypes.BOSS_SUGUARD.get()
                            && entity.getMainHandItem() == stack) {
                        return suguard.getBossBowDrawProgress(0.0F);
                    } else {
                        return entity != null && entity.getUseItem() == stack
                                ? (stack.getUseDuration() - entity.getUseItemRemainingTicks())
                                        / 10.0F
                                : 0.0F;
                    }
                });
        ItemProperties.register(
                CCItems.CARAMEL_BOW.get(),
                ResourceLocation.parse("pulling"),
                (stack, level, entity, seed) -> {
                    if (entity instanceof BasicCandyZombieEntity suguard
                            && entity.getType() == CCEntityTypes.BOSS_SUGUARD.get()
                            && entity.getMainHandItem() == stack) {
                        return suguard.getBossBowDrawTicks() > 0 ? 1.0F : 0.0F;
                    } else {
                        return entity != null
                                        && entity.isUsingItem()
                                        && entity.getUseItem() == stack
                                ? 1.0F
                                : 0.0F;
                    }
                });
        ItemProperties.register(
                CCItems.CARAMEL_CROSSBOW.get(),
                ResourceLocation.parse("pull"),
                (stack, level, entity, seed) -> {
                    if (entity != null && !CrossbowItem.isCharged(stack)) {
                        return entity.getUseItem() != stack
                                ? 0.0F
                                : (stack.getUseDuration() - entity.getUseItemRemainingTicks())
                                        / 25.0F;
                    } else {
                        return 0.0F;
                    }
                });
        ItemProperties.register(
                CCItems.CARAMEL_CROSSBOW.get(),
                ResourceLocation.parse("pulling"),
                (stack, level, entity, seed) ->
                        entity != null
                                        && entity.isUsingItem()
                                        && entity.getUseItem() == stack
                                        && !CrossbowItem.isCharged(stack)
                                ? 1.0F
                                : 0.0F);
        ItemProperties.register(
                CCItems.CARAMEL_CROSSBOW.get(),
                ResourceLocation.parse("charged"),
                (stack, level, entity, seed) -> CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);
    }

    @SubscribeEvent
    public static void registerBlockColors(Block event) {
        BlockColors colors = event.getBlockColors();
        event.register(
                (state, level, pos, tintIndex) ->
                        tintIndex == 0 && level != null && pos != null
                                ? puddingColor(level, pos)
                                : 14526378,
                CCBlocks.PUDDING.get());
        event.register(
                (state, level, pos, tintIndex) -> {
                    if (tintIndex < 0) {
                        return -1;
                    } else {
                        return level != null && pos != null
                                ? enchantedLeavesColor(level, pos)
                                : 9407176;
                    }
                },
                CCBlocks.CANDY_LEAVES_ENCHANT.get());
        registerGummyBlockColors(colors);
    }

    private static int puddingColor(BlockAndTintGetter level, BlockPos pos) {
        String biomePath = biomePath(biomeAt(level, pos));
        return "sugar_enchanted_forest".equals(biomePath)
                ? averageLegacyCandyGrassColor(level, pos, 3)
                : averageLegacyCandyGrassColor(level, pos, 1);
    }

    private static int enchantedLeavesColor(BlockAndTintGetter level, BlockPos pos) {
        return averageLegacyCandyGrassColor(level, pos, 1);
    }

    private static int averageLegacyCandyGrassColor(
            BlockAndTintGetter level, BlockPos center, int radius) {
        int red = 0;
        int green = 0;
        int blue = 0;
        int samples = 0;

        for (int dz = -radius; dz <= radius; dz++) {
            for (int dx = -radius; dx <= radius; dx++) {
                BlockPos samplePos = center.offset(dx, 0, dz);
                String biomePath = biomePath(biomeAt(level, samplePos));
                if (biomePath != null) {
                    int color =
                            legacyCandyGrassColor(
                                    biomePath,
                                    (double) samplePos.getX(),
                                    (double) samplePos.getZ());
                    red += color >> 16 & 0xFF;
                    green += color >> 8 & 0xFF;
                    blue += color & 0xFF;
                    samples++;
                }
            }
        }

        return samples == 0
                ? 15641275
                : (red / samples & 0xFF) << 16
                        | (green / samples & 0xFF) << 8
                        | blue / samples & 0xFF;
    }

    private static Holder<Biome> biomeAt(BlockAndTintGetter level, BlockPos pos) {
        if (level instanceof LevelReader reader) {
            return reader.getBiome(pos);
        } else {
            Minecraft minecraft = Minecraft.getInstance();
            return minecraft.level != null ? minecraft.level.getBiome(pos) : null;
        }
    }

    private static int legacyCandyGrassColor(Holder<Biome> biome, double x, double z) {
        String path = biomePath(biome);
        return path != null
                ? legacyCandyGrassColor(path, x, z)
                : (biome != null
                        ? biome.value().getGrassColor(x, z)
                        : legacyCandyGrassColor("sugar_plains", x, z));
    }

    private static int legacyCandyFogColor(Level level, BlockPos pos) {
        if (!level.hasChunkAt(pos)) {
            return 15641275;
        } else {
            String path = biomePath(level.getBiome(pos));
            if (path != null) {
                return legacyCandyGrassColor(path, (double) pos.getX(), (double) pos.getZ());
            } else {
                int red = 0;
                int green = 0;
                int blue = 0;
                int samples = 0;

                for (int dz = -1; dz <= 1; dz++) {
                    for (int dx = -1; dx <= 1; dx++) {
                        BlockPos samplePos = pos.offset(dx * 8, 0, dz * 8);
                        if (level.hasChunkAt(samplePos)) {
                            String samplePath = biomePath(level.getBiome(samplePos));
                            if (samplePath != null) {
                                int color =
                                        legacyCandyGrassColor(
                                                samplePath,
                                                (double) samplePos.getX(),
                                                (double) samplePos.getZ());
                                red += color >> 16 & 0xFF;
                                green += color >> 8 & 0xFF;
                                blue += color & 0xFF;
                                samples++;
                            }
                        }
                    }
                }

                return samples == 0
                        ? 15641275
                        : (red / samples & 0xFF) << 16
                                | (green / samples & 0xFF) << 8
                                | blue / samples & 0xFF;
            }
        }
    }

    private static int legacyCandySkyColor(Level level, BlockPos pos, float partialTick) {
        return !level.hasChunkAt(pos) ? 16636119 : level.getBiome(pos).value().getSkyColor();
    }

    private static String biomePath(Holder<Biome> biome) {
        return biome == null
                ? null
                : biome.unwrapKey()
                        .map(key -> key.location())
                        .filter(id -> Confect.MODID.equals(id.getNamespace()))
                        .map(ResourceLocation::getPath)
                        .orElse(null);
    }

    private static int legacyCandyGrassColor(String biomePath, double x, double z) {
        return switch (biomePath) {
            case "sugar_enchanted_forest" -> enchantedColor(x, z);
            case "sugar_plains", "hard_candy_plains", "sugar_forest" -> 15641275;
            case "sugar_mountains" -> 15645644;
            case "sugar_cold_forest" -> 16768494;
            case "ice_cream_plains", "ice_cream_sky_mountains", "sugar_hell_mountains" -> 16777215;
            case "sugar_oceans" -> 11755263;
            case "caramel_forest" -> 11557928;
            case "cotton_candy_plains" -> 16762596;
            case "gummy_swamp" -> 16776880;
            case "chocolate_forest" -> 15982504;
            case "sugar_river", "confect_dungeon" -> 16759756;
            default -> 16759756;
        };
    }

    private static int enchantedColor(double x, double z) {
        double noise = smoothNoise2D(x * 0.0225, z * 0.0225, 6001414064075657817L);
        if (noise < -0.5) {
            double blend = smoothstep(-0.85, -0.5, noise);
            return CandyColors.lerpColor(11595007, 11589887, blend);
        } else if (noise < -0.1) {
            double blend = smoothstep(-0.5, -0.1, noise);
            return CandyColors.lerpColor(11589887, 11579647, blend);
        } else {
            double blend = smoothstep(-0.1, 0.45, noise);
            return CandyColors.lerpColor(11579647, 10712794, blend);
        }
    }

    private static double smoothNoise2D(double x, double z, long salt) {
        int x0 = (int) Math.floor(x);
        int z0 = (int) Math.floor(z);
        double tx = fade(x - x0);
        double tz = fade(z - z0);
        double a = randomUnit2D(x0, 0, z0, salt);
        double b = randomUnit2D(x0 + 1, 0, z0, salt);
        double c = randomUnit2D(x0, 0, z0 + 1, salt);
        double d = randomUnit2D(x0 + 1, 0, z0 + 1, salt);
        return Mth.lerp(tz, Mth.lerp(tx, a, b), Mth.lerp(tx, c, d));
    }

    private static double fade(double value) {
        return value * value * value * (value * (value * 6.0 - 15.0) + 10.0);
    }

    private static double randomUnit2D(int x, int y, int z, long salt) {
        long bits = hash2D(x, y, z, salt);
        return (bits >>> 11) * 1.110223E-16F * 2.0 - 1.0;
    }

    private static long hash2D(int x, int y, int z, long salt) {
        long h = salt ^ x * -7046029254386353131L;
        h = Long.rotateLeft(h, 27) * -7723592293110705685L;
        h ^= y * -4417276706812531889L;
        h ^= h >>> 33;
        h *= -49064778989728563L;
        h ^= h >>> 33;
        h *= -4265267296055464877L;
        return h ^ h >>> 33;
    }

    private static double smoothstep(double edge0, double edge1, double value) {
        double t = (value - edge0) / (edge1 - edge0);
        t = Math.max(0.0, Math.min(1.0, t));
        return t * t * (3.0 - 2.0 * t);
    }

    @SubscribeEvent
    public static void registerItemColors(Item event) {
        ItemColors colors = event.getItemColors();
        colors.register(
                (stack, tintIndex) -> tintIndex >= 0 ? 14526378 : -1, CCBlocks.PUDDING.get());
        colors.register(SugarPillItem::getLayerColor, CCItems.SUGAR_PILL.get());
        colors.register(
                (stack, tintIndex) -> 16729392,
                CCBlocks.RED_GUMMY_BLOCK.get(),
                CCBlocks.RED_HARDENED_GUMMY_BLOCK.get(),
                CCBlocks.RED_GUMMY_WORKBENCH.get(),
                CCBlocks.RED_GUMMY_WORM_BLOCK.get());
        colors.register(
                (stack, tintIndex) -> 16751439,
                CCBlocks.ORANGE_GUMMY_BLOCK.get(),
                CCBlocks.ORANGE_HARDENED_GUMMY_BLOCK.get(),
                CCBlocks.ORANGE_GUMMY_WORKBENCH.get(),
                CCBlocks.ORANGE_GUMMY_WORM_BLOCK.get());
        colors.register(
                (stack, tintIndex) -> 16770403,
                CCBlocks.YELLOW_GUMMY_BLOCK.get(),
                CCBlocks.YELLOW_HARDENED_GUMMY_BLOCK.get(),
                CCBlocks.YELLOW_GUMMY_WORKBENCH.get(),
                CCBlocks.YELLOW_GUMMY_WORM_BLOCK.get());
        colors.register(
                (stack, tintIndex) -> 16776880,
                CCBlocks.WHITE_GUMMY_BLOCK.get(),
                CCBlocks.WHITE_HARDENED_GUMMY_BLOCK.get(),
                CCBlocks.WHITE_GUMMY_WORKBENCH.get(),
                CCBlocks.WHITE_GUMMY_WORM_BLOCK.get());
        colors.register(
                (stack, tintIndex) -> 8446507,
                CCBlocks.GREEN_GUMMY_BLOCK.get(),
                CCBlocks.GREEN_HARDENED_GUMMY_BLOCK.get(),
                CCBlocks.GREEN_GUMMY_WORKBENCH.get(),
                CCBlocks.GREEN_GUMMY_WORM_BLOCK.get());
    }

    private static void registerGummyBlockColors(BlockColors colors) {
        colors.register(
                (state, level, pos, tintIndex) -> 16729392,
                CCBlocks.RED_GUMMY_BLOCK.get(),
                CCBlocks.RED_HARDENED_GUMMY_BLOCK.get(),
                CCBlocks.RED_GUMMY_WORKBENCH.get(),
                CCBlocks.RED_GUMMY_WORM_BLOCK.get());
        colors.register(
                (state, level, pos, tintIndex) -> 16751439,
                CCBlocks.ORANGE_GUMMY_BLOCK.get(),
                CCBlocks.ORANGE_HARDENED_GUMMY_BLOCK.get(),
                CCBlocks.ORANGE_GUMMY_WORKBENCH.get(),
                CCBlocks.ORANGE_GUMMY_WORM_BLOCK.get());
        colors.register(
                (state, level, pos, tintIndex) -> 16770403,
                CCBlocks.YELLOW_GUMMY_BLOCK.get(),
                CCBlocks.YELLOW_HARDENED_GUMMY_BLOCK.get(),
                CCBlocks.YELLOW_GUMMY_WORKBENCH.get(),
                CCBlocks.YELLOW_GUMMY_WORM_BLOCK.get());
        colors.register(
                (state, level, pos, tintIndex) -> 16776880,
                CCBlocks.WHITE_GUMMY_BLOCK.get(),
                CCBlocks.WHITE_HARDENED_GUMMY_BLOCK.get(),
                CCBlocks.WHITE_GUMMY_WORKBENCH.get(),
                CCBlocks.WHITE_GUMMY_WORM_BLOCK.get());
        colors.register(
                (state, level, pos, tintIndex) -> 8446507,
                CCBlocks.GREEN_GUMMY_BLOCK.get(),
                CCBlocks.GREEN_HARDENED_GUMMY_BLOCK.get(),
                CCBlocks.GREEN_GUMMY_WORKBENCH.get(),
                CCBlocks.GREEN_GUMMY_WORM_BLOCK.get());
    }

    @SubscribeEvent
    public static void registerEntityRenderers(RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                CCBlockEntities.ALCHEMY_TABLE.get(), AlchemyTableRenderer::new);
        event.registerBlockEntityRenderer(
                CCBlockEntities.MARSHMALLOW_CHEST.get(), MarshmallowChestRenderer::new);
        event.registerBlockEntityRenderer(CCBlockEntities.CANDY_SIGN.get(), SignRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.HONEY_ARROW.get(), HoneyArrowRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.HONEY_BOLT.get(), HoneyBoltRenderer::new);
        event.registerEntityRenderer(
                CCEntityTypes.DYNAMITE.get(),
                context ->
                        new FixedThrownItemRenderer<>(
                                context, new ItemStack(CCItems.DYNAMITE.get()), 0.5F));
        event.registerEntityRenderer(
                CCEntityTypes.GLUE_DYNAMITE.get(),
                context ->
                        new FixedThrownItemRenderer<>(
                                context, new ItemStack(CCItems.GLUE_DYNAMITE.get()), 0.5F));
        event.registerEntityRenderer(CCEntityTypes.THROWN_FORK.get(), ThrownForkRenderer::new);
        event.registerEntityRenderer(
                CCEntityTypes.THROWN_FORK_BLOCK.get(), ThrownForkBlockRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.GUMMY_BALL.get(), GummyBallRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.CANDY_PIG.get(), CandyPigRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.WAFFLE_SHEEP.get(), WaffleSheepRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.CANDY_CREEPER.get(), CandyCreeperRenderer::new);
        event.registerEntityRenderer(
                CCEntityTypes.COTTON_CANDY_SPIDER.get(), CottonCandySpiderRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.SUGUARD.get(), SuguardRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.MAGE_SUGUARD.get(), SuguardRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.CANDY_WOLF.get(), CandyWolfRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.GUMMY_BUNNY.get(), GummyBunnyRenderer::new);
        event.registerEntityRenderer(
                CCEntityTypes.COTTON_CANDY_SHEEP.get(), CottonCandySheepRenderer::new);
        event.registerEntityRenderer(
                CCEntityTypes.EASTER_CHICKEN.get(), EasterChickenRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.GUMMY_MOUSE.get(), GummyMouseRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.GUMMY_BEAR.get(), GummyBearRenderer::new);
        event.registerEntityRenderer(
                CCEntityTypes.GINGERBREAD_MAN.get(), GingerbreadManRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.CANDY_FISH.get(), CandyFishRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.PINGOUIN.get(), PingouinRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.NESSIE.get(), NessieRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.DRAGON.get(), DragonRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.KING_BEETLE.get(), KingBeetleRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.MERMAID.get(), MermaidRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.NOUGAT_GOLEM.get(), NougatGolemRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.BOSS_SUGUARD.get(), SuguardRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.CARAMEL_BEE.get(), BeeRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.BEETLE.get(), BeetleRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.BOSS_BEETLE.get(), BeetleRenderer::new);
        event.registerEntityRenderer(
                CCEntityTypes.YELLOW_JELLY.get(), BasicCandySlimeRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.RED_JELLY.get(), BasicCandySlimeRenderer::new);
        event.registerEntityRenderer(
                CCEntityTypes.TORNADO_JELLY.get(), BasicCandySlimeRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.PEZ_JELLY.get(), BasicCandySlimeRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.KING_SLIME.get(), BasicCandySlimeRenderer::new);
        event.registerEntityRenderer(CCEntityTypes.JELLY_QUEEN.get(), BasicCandySlimeRenderer::new);
    }

    @SubscribeEvent
    public static void addLivingRenderLayers(AddLayers event) {
        int attached = 0;

        for (EntityType<?> entityType : ForgeRegistries.ENTITY_TYPES.getValues()) {
            if (addPropolisLayer(event, entityType)) {
                attached++;
            }
        }

        for (String skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            renderer.addLayer(
                    new CandyProjectileStuckLayer(
                            event.getContext().getEntityRenderDispatcher(), renderer));
            renderer.addLayer(new PropolisEntityOverlayLayer<>(renderer));
            attached++;
        }

        LOGGER.info("Attached Confect propolis overlays to {} living entity renderers", attached);
    }

    // Forge exposes all entity types, including non-living renderers, through this event.
    @SuppressWarnings("unchecked")
    private static boolean addPropolisLayer(AddLayers event, EntityType<?> entityType) {
        try {
            var renderer = event.getRenderer((EntityType<? extends LivingEntity>) entityType);
            if (renderer == null) {
                return false;
            }
            if (renderer instanceof SlimeRenderer slimeRenderer) {
                slimeRenderer.addLayer(
                        new PropolisSlimeGlintLayer(
                                slimeRenderer, event.getContext().getModelSet()));
            } else {
                attachPropolisLayer(renderer);
            }
            return true;
        } catch (ClassCastException nonLivingRenderer) {
            return false;
        }
    }

    private static <T extends LivingEntity, M extends EntityModel<T>> void attachPropolisLayer(
            LivingEntityRenderer<T, M> renderer) {
        renderer.addLayer(new PropolisEntityOverlayLayer<>(renderer));
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CandyFishModel.LAYER, CandyFishModel::createBodyLayer);
        event.registerLayerDefinition(PingouinModel.LAYER, PingouinModel::createBodyLayer);
        event.registerLayerDefinition(GummyBunnyModel.LAYER, GummyBunnyModel::createBodyLayer);
        event.registerLayerDefinition(
                GummyBunnyOuterModel.LAYER, GummyBunnyOuterModel::createBodyLayer);
        event.registerLayerDefinition(GummyMouseModel.LAYER, GummyMouseModel::createBodyLayer);
        event.registerLayerDefinition(
                GummyMouseOuterModel.LAYER, GummyMouseOuterModel::createBodyLayer);
        event.registerLayerDefinition(GummyBearModel.LAYER, GummyBearModel::createBodyLayer);
        event.registerLayerDefinition(
                GingerbreadManModel.LAYER, GingerbreadManModel::createBodyLayer);
        event.registerLayerDefinition(SuguardModel.LAYER, SuguardModel::createBodyLayer);
        event.registerLayerDefinition(WaffleSheepModel.LAYER, WaffleSheepModel::createBodyLayer);
        event.registerLayerDefinition(WaffleSheepModel.FUR_LAYER, WaffleSheepModel::createFurLayer);
        event.registerLayerDefinition(BeeModel.LAYER, BeeModel::createBodyLayer);
        event.registerLayerDefinition(BeetleModel.LAYER, BeetleModel::createBodyLayer);
        event.registerLayerDefinition(NessieModel.LAYER, NessieModel::createBodyLayer);
        event.registerLayerDefinition(DragonModel.LAYER, DragonModel::createBodyLayer);
        event.registerLayerDefinition(MermaidModel.LAYER, MermaidModel::createBodyLayer);
        event.registerLayerDefinition(NougatGolemModel.LAYER, NougatGolemModel::createBodyLayer);
    }

    @EventBusSubscriber(modid = Confect.MODID, bus = Bus.FORGE, value = Dist.CLIENT)
    public static final class ForgeEvents {
        private static final int FLUID_NONE = 0;
        private static final int FLUID_CHOCOLATE = 1;
        private static final int FLUID_CANDY = 2;
        private static final int FLUID_GRENADINE = 3;
        private static final int FLUID_CARAMEL = 4;
        private static ResourceKey<Level> fogLevelKey;
        private static float smoothedFogRed;
        private static float smoothedFogGreen;
        private static float smoothedFogBlue;
        private static long lastFogSampleTime;
        private static boolean fogColorInitialized;

        private ForgeEvents() {}

        @SubscribeEvent
        public static void computeFogColor(ComputeFogColor event) {
            int view = fluidView(event.getCamera());
            if (view == 1) {
                setFogColor(event, 4729623);
            } else if (view == 2) {
                setFogColor(event, 15103178);
            } else if (view == 3) {
                setFogColor(event, 15870249);
            } else if (view == 4) {
                setFogColor(event, 9519104);
            } else if (isCandyWorld(event.getCamera())) {
                Level level = event.getCamera().getEntity().level();
                BlockPos pos = event.getCamera().getBlockPosition();
                int color = CCClient.legacyCandyFogColor(level, pos);
                float dayFactor = candyDayFactor(level, (float) event.getPartialTick());
                float targetRed = (color >> 16 & 0xFF) / 255.0F * dayFactor;
                float targetGreen = (color >> 8 & 0xFF) / 255.0F * dayFactor;
                float targetBlue = (color & 0xFF) / 255.0F * dayFactor;
                long now = System.nanoTime();
                if (fogColorInitialized && fogLevelKey == level.dimension()) {
                    float deltaSeconds =
                            Math.max(
                                    0.0F,
                                    Math.min(0.25F, (float) (now - lastFogSampleTime) / 1.0E9F));
                    lastFogSampleTime = now;
                    float blend = 1.0F - (float) Math.exp(-deltaSeconds * 3.0F);
                    smoothedFogRed = smoothedFogRed + (targetRed - smoothedFogRed) * blend;
                    smoothedFogGreen = smoothedFogGreen + (targetGreen - smoothedFogGreen) * blend;
                    smoothedFogBlue = smoothedFogBlue + (targetBlue - smoothedFogBlue) * blend;
                } else {
                    fogLevelKey = level.dimension();
                    smoothedFogRed = targetRed;
                    smoothedFogGreen = targetGreen;
                    smoothedFogBlue = targetBlue;
                    lastFogSampleTime = now;
                    fogColorInitialized = true;
                }

                event.setRed(smoothedFogRed);
                event.setGreen(smoothedFogGreen);
                event.setBlue(smoothedFogBlue);
            }
        }

        @SubscribeEvent
        public static void onClientTick(ClientTickEvent event) {
            if (event.phase == Phase.END) {
                Minecraft minecraft = Minecraft.getInstance();
                if (minecraft.player == null) {
                    CCClient.portalOverlayTicks = 0;
                    clearCandyWorldLoadingState(false);
                } else {
                    tickCandyWorldLoadingScreen(minecraft);
                    updateCandyPortalOverlay(minecraft);
                }
            }
        }

        @SubscribeEvent
        public static void renderLoadingBackground(BackgroundRendered event) {
            Screen screen = event.getScreen();
            if (screen instanceof ReceivingLevelScreen
                    || screen instanceof LevelLoadingScreen
                    || screen instanceof GenericDirtMessageScreen) {
                CCClient.loadingBackgroundDrawnThisFrame = true;
                renderCustomLoadingBackground(event.getGuiGraphics(), screen);
            }
        }

        @SubscribeEvent
        public static void beforeLoadingScreenRender(Pre event) {
            Screen screen = event.getScreen();
            if (isLevelLoadingScreen(screen)) {
                CCClient.loadingBackgroundDrawnThisFrame = false;
                if (isDungeonLoadingContext()) {
                    CCClient.loadingBackgroundDrawnThisFrame = true;
                    renderDungeonLoadingFrame(event.getGuiGraphics());
                    event.setCanceled(true);
                }
            }
        }

        @SubscribeEvent
        public static void afterLoadingScreenRender(Post event) {
            if (!CCClient.loadingBackgroundDrawnThisFrame
                    && isLevelLoadingScreen(event.getScreen())
                    && !isDungeonLoadingContext()) {
                renderCustomLoadingBackground(event.getGuiGraphics(), event.getScreen());
            }
        }

        private static boolean isDungeonLoadingContext() {
            Minecraft minecraft = Minecraft.getInstance();
            return isDungeonLevel(minecraft.level);
        }

        private static void renderDungeonLoadingFrame(GuiGraphics graphics) {
            Minecraft minecraft = Minecraft.getInstance();
            int width = minecraft.getWindow().getGuiScaledWidth();
            int height = minecraft.getWindow().getGuiScaledHeight();
            renderDungeonLoadingBackground(graphics, width, height);
            boolean suguard =
                    minecraft.level != null
                            && "suguard_dungeon"
                                    .equals(minecraft.level.dimension().location().getPath());
            ItemStack key =
                    new ItemStack(suguard ? CCItems.SUGUARD_KEY.get() : CCItems.JELLY_KEY.get());
            double timeSeconds = System.nanoTime() / 1.0E9;
            float bob = (float) Math.sin(timeSeconds * 2.2) * 4.0F;
            graphics.pose().pushPose();
            graphics.pose().translate(width * 0.5F, height * 0.5F + bob, 0.0F);
            graphics.pose().scale(2.0F, 2.0F, 1.0F);
            graphics.renderItem(key, -8, -8);
            graphics.pose().popPose();
        }

        private static void renderCustomLoadingBackground(GuiGraphics graphics, Screen screen) {
            Minecraft minecraft = Minecraft.getInstance();
            boolean dungeon = isDungeonLevel(minecraft.level);
            int width = minecraft.getWindow().getGuiScaledWidth();
            int height = minecraft.getWindow().getGuiScaledHeight();
            if (dungeon) {
                renderDungeonLoadingBackground(graphics, width, height);
            } else if (CCClient.candyWorldLoadingActive || isCandyWorldLevel(minecraft.level)) {
                renderCandyWorldLoadingBackground(graphics, width, height);
            }
        }

        private static void beginCandyWorldLoadingScreen() {
            Minecraft minecraft = Minecraft.getInstance();
            boolean inCandyWorld = isCandyWorldLevel(minecraft.level);
            if (!CCClient.candyWorldLoadingActive) {
                CCClient.candyWorldLoadingExit = inCandyWorld;
            } else {
                CCClient.candyWorldLoadingExit |= inCandyWorld;
            }

            CCClient.candyWorldLoadingActive = true;
            CCClient.candyWorldLoadingTimeoutTicks = 600;
            CCClient.candyWorldLoadingGraceTicks = 60;
        }

        private static void tickCandyWorldLoadingScreen(Minecraft minecraft) {
            if (CCClient.candyWorldLoadingActive) {
                if (minecraft.screen instanceof ReceivingLevelScreen
                        || minecraft.screen instanceof LevelLoadingScreen) {
                    if (--CCClient.candyWorldLoadingTimeoutTicks <= 0) {
                        clearCandyWorldLoadingState(false);
                    }
                } else if (CCClient.portalOverlayTicks > 0) {
                    CCClient.candyWorldLoadingGraceTicks = 60;
                } else {
                    if (--CCClient.candyWorldLoadingGraceTicks <= 0
                            || --CCClient.candyWorldLoadingTimeoutTicks <= 0) {
                        clearCandyWorldLoadingState(true);
                    }
                }
            }
        }

        private static void clearCandyWorldLoadingState(boolean closeLegacyScreen) {
            CCClient.candyWorldLoadingActive = false;
            CCClient.candyWorldLoadingTimeoutTicks = 0;
            CCClient.candyWorldLoadingGraceTicks = 0;
            CCClient.candyWorldLoadingExit = false;
            if (closeLegacyScreen
                    && Minecraft.getInstance().screen instanceof GenericDirtMessageScreen) {
                Minecraft.getInstance().setScreen(null);
            }
        }

        private static boolean isLevelLoadingScreen(Screen screen) {
            return screen instanceof ReceivingLevelScreen
                    || screen instanceof LevelLoadingScreen
                    || screen instanceof GenericDirtMessageScreen;
        }

        private static void updateCandyPortalOverlay(Minecraft minecraft) {
            if (minecraft.level != null && !minecraft.player.isSpectator()) {
                BlockPos eyePos = BlockPos.containing(minecraft.player.getEyePosition());
                BlockState state = minecraft.level.getBlockState(eyePos);
                if (!state.is(CCBlocks.CANDY_PORTAL.get())
                        && !state.is(CCBlocks.LIQUID_CANDY_PORTAL.get())) {
                    CCClient.portalOverlayTicks = Math.max(0, CCClient.portalOverlayTicks - 4);
                } else {
                    CCClient.portalOverlayTicks = Math.min(80, CCClient.portalOverlayTicks + 1);
                    beginCandyWorldLoadingScreen();
                }
            } else {
                CCClient.portalOverlayTicks = 0;
            }
        }

        private static void renderDungeonLoadingBackground(
                GuiGraphics graphics, int width, int height) {
            renderTiledBackground(
                    graphics, CCClient.JAWBREAKER_LOADING_BACKGROUND, width, height, 32, -1);
            int tile = 32;

            for (int x = 0; x < width + tile; x += tile * 4) {
                for (int y = x / tile % 2 * tile * 2; y < height + tile; y += tile * 4) {
                    graphics.blit(
                            CCClient.JAWBREAKER_RUNE_BACKGROUND,
                            x,
                            y,
                            0.0F,
                            0.0F,
                            tile,
                            tile,
                            tile,
                            tile);
                }
            }
        }

        private static void renderCandyWorldLoadingBackground(
                GuiGraphics graphics, int width, int height) {
            int tile = 32;
            renderTiledBackground(
                    graphics, CCClient.FLOUR_LOADING_BACKGROUND, width, height, tile, -1);

            for (int x = 0; x < width + tile; x += tile) {
                graphics.blit(
                        CCClient.PUDDING_LOADING_TOP, x, 0, 0.0F, 0.0F, tile, tile, tile, tile);
            }
        }

        private static void renderTiledBackground(
                GuiGraphics graphics,
                ResourceLocation texture,
                int width,
                int height,
                int tile,
                int color) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            int x = 0;

            while (x < width + tile) {
                for (int y = 0; y < height + tile; y += tile) {
                    graphics.blit(texture, x, y, 0.0F, 0.0F, tile, tile, tile, tile);
                }

                x += tile;
            }

            if (color >>> 24 < 255) {
                graphics.fill(0, 0, width, height, color);
            }

            RenderSystem.disableBlend();
        }

        @SubscribeEvent
        public static void renderFog(RenderFog event) {
            int view = fluidView(event.getCamera());
            if (view == 1 || view == 2) {
                event.setNearPlaneDistance(0.25F);
                event.setFarPlaneDistance(1.0F);
                event.setCanceled(true);
            } else if (view == 3 || view == 4) {
                event.setNearPlaneDistance(-8.0F);
                event.setFarPlaneDistance(Math.min(event.getFarPlaneDistance(), 48.0F));
                event.setCanceled(true);
            }
        }

        private static int fluidView(Camera camera) {
            Level level = camera.getEntity().level();
            BlockPos pos = camera.getBlockPosition();
            FluidState state = level.getFluidState(pos);
            if (!state.isEmpty()
                    && camera.getPosition().y >= pos.getY() + state.getHeight(level, pos)) {
                return 0;
            } else if (state.is(CCFluids.SOURCE_LIQUID_CHOCOLATE.get())
                    || state.is(CCFluids.FLOWING_LIQUID_CHOCOLATE.get())) {
                return 1;
            } else if (state.is(CCFluids.SOURCE_LIQUID_CANDY.get())
                    || state.is(CCFluids.FLOWING_LIQUID_CANDY.get())) {
                return 2;
            } else if (state.is(CCFluids.SOURCE_GRENADINE.get())
                    || state.is(CCFluids.FLOWING_GRENADINE.get())) {
                return 3;
            } else {
                return !state.is(CCFluids.SOURCE_CARAMEL.get())
                                && !state.is(CCFluids.FLOWING_CARAMEL.get())
                        ? 0
                        : 4;
            }
        }

        private static void setFogColor(ComputeFogColor event, int rgb) {
            event.setRed((rgb >> 16 & 0xFF) / 255.0F);
            event.setGreen((rgb >> 8 & 0xFF) / 255.0F);
            event.setBlue((rgb & 0xFF) / 255.0F);
        }

        private static boolean isCandyWorld(Camera camera) {
            ResourceLocation dimension = camera.getEntity().level().dimension().location();
            return Confect.MODID.equals(dimension.getNamespace())
                    && "candy_world".equals(dimension.getPath());
        }

        private static boolean isDungeonLevel(Level level) {
            if (level == null) {
                return false;
            } else {
                ResourceLocation dimension = level.dimension().location();
                return Confect.MODID.equals(dimension.getNamespace())
                        && ("jelly_dungeon".equals(dimension.getPath())
                                || "suguard_dungeon".equals(dimension.getPath()));
            }
        }

        private static boolean isCandyWorldLevel(Level level) {
            if (level == null) {
                return false;
            } else {
                ResourceLocation dimension = level.dimension().location();
                return Confect.MODID.equals(dimension.getNamespace())
                        && "candy_world".equals(dimension.getPath());
            }
        }

        private static float candyDayFactor(Level level, float partialTick) {
            float value =
                    (float) Math.cos(level.getTimeOfDay(partialTick) * (float) (Math.PI * 2)) * 2.0F
                            + 0.5F;
            return Math.max(0.395758F, Math.min(1.0F, value));
        }
    }
}
