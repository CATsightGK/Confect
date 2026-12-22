package io.github.catsightgk.confect.client.gui.overlay;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.world.CCDimensions;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent.BossEventProgress;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent.Post;
import net.minecraftforge.client.event.RenderGuiOverlayEvent.Pre;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(modid = Confect.MODID, bus = Bus.FORGE, value = Dist.CLIENT)
public final class JellyQueenBossBarOverlay {
    private static final JellyQueenBossBarOverlay.BossBarLayout JELLY_BOSS_BAR_LAYOUT =
            new JellyQueenBossBarOverlay.BossBarLayout(
                    ResourceLocation.fromNamespaceAndPath(
                            Confect.MODID, "textures/gui/jelly_queen_boss_bar.png"),
                    128,
                    5,
                    9,
                    116,
                    17,
                    8,
                    46,
                    18,
                    46,
                    4,
                    3,
                    9);
    private static final JellyQueenBossBarOverlay.BossBarLayout LICORICE_BEETLE_LAYOUT =
            new JellyQueenBossBarOverlay.BossBarLayout(
                    ResourceLocation.fromNamespaceAndPath(
                            Confect.MODID, "textures/gui/licorice_beetle_boss_bar.png"),
                    128,
                    5,
                    8,
                    117,
                    17,
                    8,
                    46,
                    19,
                    46,
                    4,
                    3,
                    10);
    private static final JellyQueenBossBarOverlay.BossBarLayout SUGUARD_TOTEM_LAYOUT =
            new JellyQueenBossBarOverlay.BossBarLayout(
                    ResourceLocation.fromNamespaceAndPath(
                            Confect.MODID, "textures/gui/suguard_totem_boss_bar.png"),
                    128,
                    0,
                    8,
                    128,
                    18,
                    3,
                    46,
                    30,
                    46,
                    4,
                    3,
                    10);
    private static final JellyQueenBossBarOverlay.BossBarStyle JELLY_QUEEN_STYLE =
            new JellyQueenBossBarOverlay.BossBarStyle(
                    "entity.confect.jelly_queen",
                    "gui.confect.jelly_queen.angry_subtitle",
                    JELLY_BOSS_BAR_LAYOUT,
                    -1,
                    16766693);
    private static final JellyQueenBossBarOverlay.BossBarStyle PEZ_JELLY_STYLE =
            new JellyQueenBossBarOverlay.BossBarStyle(
                    "entity.confect.pez_jelly",
                    "gui.confect.pez_jelly.subtitle",
                    JELLY_BOSS_BAR_LAYOUT,
                    42,
                    15658734);
    private static final JellyQueenBossBarOverlay.BossBarStyle JELLY_KING_STYLE =
            new JellyQueenBossBarOverlay.BossBarStyle(
                    "entity.confect.king_slime",
                    "gui.confect.king_slime.subtitle",
                    JELLY_BOSS_BAR_LAYOUT,
                    47,
                    16757082);
    private static final JellyQueenBossBarOverlay.BossBarStyle LICORICE_BEETLE_STYLE =
            new JellyQueenBossBarOverlay.BossBarStyle(
                    "entity.confect.boss_beetle",
                    "gui.confect.boss_beetle.subtitle",
                    LICORICE_BEETLE_LAYOUT,
                    27,
                    16777215);
    private static final JellyQueenBossBarOverlay.BossBarStyle SUGUARD_TOTEM_STYLE =
            new JellyQueenBossBarOverlay.BossBarStyle(
                    "entity.confect.boss_suguard",
                    "gui.confect.boss_suguard.subtitle",
                    SUGUARD_TOTEM_LAYOUT,
                    27,
                    16777215);
    private static final float BAR_SCALE = 1.5F;
    private static final float SUBTITLE_SCALE = 0.625F;
    private static final int PINK_FILL_V = 27;
    private static final int BLUE_FILL_V = 32;
    private static final int CARAMEL_FILL_V = 37;
    private static final float FADE_IN_PER_SECOND = 2.5F;
    private static final float FADE_OUT_PER_SECOND = 2.0F;
    private static final float SUBTITLE_VISIBLE_SECONDS = 10.0F;
    private static final float SUBTITLE_FADE_OUT_PER_SECOND = 2.0F;
    private static final float HIDDEN_SCALE_MULTIPLIER = 0.86F;
    private static final int HIDDEN_Y_OFFSET = 9;
    private static final Map<UUID, JellyQueenBossBarOverlay.AnimatedBossBar> ANIMATED_BARS =
            new HashMap<>();
    private static final Set<UUID> VISIBLE_THIS_FRAME = new HashSet<>();
    private static final Map<
                    JellyQueenBossBarOverlay.BossBarStyle,
                    List<JellyQueenBossBarOverlay.AnimatedBossBar>>
            VISIBLE_GROUPS = new LinkedHashMap<>();
    private static int groupedBarsStartY = -1;

    private JellyQueenBossBarOverlay() {}

    @SubscribeEvent
    public static void beginBossBarFrame(Pre event) {
        if (isBossOverlay(event)) {
            VISIBLE_THIS_FRAME.clear();
            VISIBLE_GROUPS.clear();
            groupedBarsStartY = -1;
        }
    }

    @SubscribeEvent
    public static void renderJellyBossBar(BossEventProgress event) {
        LerpingBossEvent bossEvent = event.getBossEvent();
        JellyQueenBossBarOverlay.BossBarStyle style = styleFor(bossEvent);
        if (style != null) {
            UUID id = bossEvent.getId();
            long now = System.nanoTime();
            JellyQueenBossBarOverlay.AnimatedBossBar animatedBar =
                    ANIMATED_BARS.computeIfAbsent(
                            id, ignored -> new JellyQueenBossBarOverlay.AnimatedBossBar(now));
            animatedBar.capture(
                    style, bossEvent.getName(), bossEvent.getColor(), bossEvent.getProgress());
            animatedBar.update(now, true);
            VISIBLE_THIS_FRAME.add(id);
            List<JellyQueenBossBarOverlay.AnimatedBossBar> group =
                    VISIBLE_GROUPS.computeIfAbsent(style, ignored -> new ArrayList<>());
            boolean firstOfType = group.isEmpty();
            group.add(animatedBar);
            if (groupedBarsStartY < 0) {
                groupedBarsStartY = event.getY();
            }

            event.setCanceled(true);
            event.setIncrement(
                    firstOfType
                            ? subtitleGap(animatedBar, style) + displayedFrameHeight(style) + 10
                            : compactBarIncrement(style));
        }
    }

    @SubscribeEvent
    public static void finishBossBarFrame(Post event) {
        if (isBossOverlay(event)) {
            long now = System.nanoTime();
            int screenWidth = event.getWindow().getGuiScaledWidth();
            int groupY = groupedBarsStartY;
            if (groupY >= 0) {
                for (Entry<
                                JellyQueenBossBarOverlay.BossBarStyle,
                                List<JellyQueenBossBarOverlay.AnimatedBossBar>>
                        groupEntry : VISIBLE_GROUPS.entrySet()) {
                    JellyQueenBossBarOverlay.BossBarStyle style = groupEntry.getKey();
                    List<JellyQueenBossBarOverlay.AnimatedBossBar> bars = groupEntry.getValue();
                    boolean showSubtitle = shouldShowSubtitle(style);
                    int firstFrameY = groupY + subtitleGap(bars.get(0), style);

                    for (int index = 0; index < bars.size(); index++) {
                        JellyQueenBossBarOverlay.AnimatedBossBar animatedBar = bars.get(index);
                        animatedBar.setLayout(
                                firstFrameY + index * compactBarIncrement(style),
                                groupY,
                                index == 0,
                                index == 0 && showSubtitle);
                        renderAnimatedBossBar(event.getGuiGraphics(), screenWidth, animatedBar);
                    }

                    int lastFrameY = firstFrameY + (bars.size() - 1) * compactBarIncrement(style);
                    groupY = lastFrameY + displayedFrameHeight(style) + 10;
                }
            }

            Iterator<Entry<UUID, JellyQueenBossBarOverlay.AnimatedBossBar>> iterator =
                    ANIMATED_BARS.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry<UUID, JellyQueenBossBarOverlay.AnimatedBossBar> entry = iterator.next();
                if (!VISIBLE_THIS_FRAME.contains(entry.getKey())) {
                    JellyQueenBossBarOverlay.AnimatedBossBar animatedBar = entry.getValue();
                    animatedBar.update(now, false);
                    if (animatedBar.visibility <= 0.0F) {
                        iterator.remove();
                    } else {
                        if (VISIBLE_GROUPS.containsKey(animatedBar.style)) {
                            animatedBar.showLabels = false;
                            animatedBar.showSubtitle = false;
                        }

                        renderAnimatedBossBar(event.getGuiGraphics(), screenWidth, animatedBar);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void clearBossBarAnimations(LoggingOut event) {
        ANIMATED_BARS.clear();
        VISIBLE_THIS_FRAME.clear();
        VISIBLE_GROUPS.clear();
        groupedBarsStartY = -1;
    }

    private static void renderAnimatedBossBar(
            GuiGraphics graphics,
            int screenWidth,
            JellyQueenBossBarOverlay.AnimatedBossBar animatedBar) {
        float opacity = smoothStep(animatedBar.visibility);
        if (!(opacity <= 0.0F)) {
            JellyQueenBossBarOverlay.BossBarLayout layout = animatedBar.style.layout();
            float scaleProgress = 0.86F + 0.13999999F * opacity;
            float animatedScale = barScale(animatedBar.style) * scaleProgress;
            int frameX = (screenWidth - Math.round(layout.frameWidth() * animatedScale)) / 2;
            int animationYOffset = Math.round((1.0F - opacity) * 9.0F);
            int frameY = animatedBar.frameY + animationYOffset;
            graphics.setColor(1.0F, 1.0F, 1.0F, opacity);
            graphics.pose().pushPose();
            graphics.pose().translate((float) frameX, (float) frameY, 0.0F);
            graphics.pose().scale(animatedScale, animatedScale, 1.0F);
            renderSplitFill(graphics, animatedBar, layout);
            graphics.pose().translate(0.0F, 0.0F, 1.0F);
            graphics.blit(
                    layout.texture(),
                    0,
                    0,
                    layout.frameU(),
                    layout.frameV(),
                    layout.frameWidth(),
                    layout.frameHeight(),
                    layout.textureSize(),
                    layout.textureSize());
            graphics.pose().popPose();
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            if (animatedBar.showLabels) {
                Font font = Minecraft.getInstance().font;
                int nameY = animatedBar.labelY - 9 + animationYOffset;
                graphics.drawString(
                        font,
                        animatedBar.name,
                        (screenWidth - font.width(animatedBar.name)) / 2,
                        nameY,
                        colorWithAlpha(16777215, opacity),
                        true);
                if (animatedBar.showSubtitle) {
                    float subtitleOpacity = opacity * smoothStep(animatedBar.subtitleVisibility);
                    if (subtitleOpacity > 0.0F) {
                        Component subtitle =
                                Component.translatable(animatedBar.style.subtitleTranslationKey());
                        float subtitleWidth = font.width(subtitle) * 0.625F;
                        float subtitleY = animatedBar.labelY + 1.0F + animationYOffset;
                        graphics.pose().pushPose();
                        graphics.pose()
                                .translate((screenWidth - subtitleWidth) / 2.0F, subtitleY, 0.0F);
                        graphics.pose().scale(0.625F, 0.625F, 1.0F);
                        graphics.drawString(
                                font,
                                subtitle,
                                0,
                                0,
                                colorWithAlpha(animatedBar.style.subtitleColor(), subtitleOpacity),
                                true);
                        graphics.pose().popPose();
                    }
                }
            }
        }
    }

    private static void renderSplitFill(
            GuiGraphics graphics,
            JellyQueenBossBarOverlay.AnimatedBossBar animatedBar,
            JellyQueenBossBarOverlay.BossBarLayout layout) {
        int totalFillWidth = layout.leftFillWidth() + layout.rightFillWidth();
        int filledPixels =
                Math.min(
                        totalFillWidth,
                        Math.max(0, (int) Math.ceil(animatedBar.progress * totalFillWidth)));
        int leftFilled = Math.min(layout.leftFillWidth(), filledPixels);
        int rightFilled =
                Math.min(
                        layout.rightFillWidth(),
                        Math.max(0, filledPixels - layout.leftFillWidth()));
        int fillV = fillV(animatedBar.style, animatedBar.bossBarColor);
        if (leftFilled > 0) {
            graphics.blit(
                    layout.texture(),
                    layout.fillXOffset(),
                    layout.fillYOffset(),
                    layout.fillU(),
                    fillV,
                    leftFilled,
                    layout.fillHeight(),
                    layout.textureSize(),
                    layout.textureSize());
        }

        if (rightFilled > 0) {
            int rightOffset = layout.leftFillWidth() + layout.centerGapWidth();
            graphics.blit(
                    layout.texture(),
                    layout.fillXOffset() + rightOffset,
                    layout.fillYOffset(),
                    layout.fillU() + rightOffset,
                    fillV,
                    rightFilled,
                    layout.fillHeight(),
                    layout.textureSize(),
                    layout.textureSize());
        }
    }

    private static boolean isBossOverlay(RenderGuiOverlayEvent event) {
        return VanillaGuiOverlay.BOSS_EVENT_PROGRESS.id().equals(event.getOverlay().id());
    }

    private static JellyQueenBossBarOverlay.BossBarStyle styleFor(LerpingBossEvent bossEvent) {
        if (bossEvent.getName().getContents() instanceof TranslatableContents contents) {
            String translationKey = contents.getKey();
            if (JELLY_QUEEN_STYLE.entityTranslationKey().equals(translationKey)) {
                return JELLY_QUEEN_STYLE;
            } else if (PEZ_JELLY_STYLE.entityTranslationKey().equals(translationKey)) {
                return PEZ_JELLY_STYLE;
            } else if (JELLY_KING_STYLE.entityTranslationKey().equals(translationKey)) {
                return JELLY_KING_STYLE;
            } else if (LICORICE_BEETLE_STYLE.entityTranslationKey().equals(translationKey)) {
                return LICORICE_BEETLE_STYLE;
            } else {
                return SUGUARD_TOTEM_STYLE.entityTranslationKey().equals(translationKey)
                        ? SUGUARD_TOTEM_STYLE
                        : null;
            }
        } else {
            return null;
        }
    }

    private static boolean shouldShowSubtitle(JellyQueenBossBarOverlay.BossBarStyle style) {
        if (style.subtitleTranslationKey() == null) {
            return false;
        } else if (style != JELLY_QUEEN_STYLE
                && style != LICORICE_BEETLE_STYLE
                && style != SUGUARD_TOTEM_STYLE) {
            Minecraft minecraft = Minecraft.getInstance();
            return minecraft.level != null
                    && CCDimensions.JELLY_DUNGEON.equals(minecraft.level.dimension());
        } else {
            return true;
        }
    }

    private static int fillV(JellyQueenBossBarOverlay.BossBarStyle style, BossBarColor color) {
        if (style.fixedFillV() >= 0) {
            return style.fixedFillV();
        } else {
            return switch (color) {
                case BLUE -> 32;
                case YELLOW -> 37;
                default -> 27;
            };
        }
    }

    private static int displayedFrameHeight(JellyQueenBossBarOverlay.BossBarStyle style) {
        return (int) Math.ceil(style.layout().frameHeight() * barScale(style));
    }

    private static int subtitleGap(
            JellyQueenBossBarOverlay.AnimatedBossBar animatedBar,
            JellyQueenBossBarOverlay.BossBarStyle style) {
        return !shouldShowSubtitle(style)
                ? 1
                : 1 + Math.round(7.0F * smoothStep(animatedBar.subtitleVisibility));
    }

    private static int compactBarIncrement(JellyQueenBossBarOverlay.BossBarStyle style) {
        return displayedFrameHeight(style) + 1;
    }

    private static float barScale(JellyQueenBossBarOverlay.BossBarStyle style) {
        return style == SUGUARD_TOTEM_STYLE
                ? 1.5F * LICORICE_BEETLE_LAYOUT.frameWidth() / SUGUARD_TOTEM_LAYOUT.frameWidth()
                : 1.5F;
    }

    private static float smoothStep(float value) {
        float clamped = Math.max(0.0F, Math.min(1.0F, value));
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    private static int colorWithAlpha(int color, float opacity) {
        int alpha = opacity <= 0.0F ? 0 : Math.max(4, Math.min(255, Math.round(opacity * 255.0F)));
        return alpha << 24 | color & 16777215;
    }

    private static final class AnimatedBossBar {
        private long lastUpdateNanos;
        private float visibility;
        private JellyQueenBossBarOverlay.BossBarStyle style;
        private Component name = Component.empty();
        private BossBarColor bossBarColor = BossBarColor.PINK;
        private float progress;
        private int frameY;
        private int labelY;
        private boolean showLabels;
        private boolean showSubtitle;
        private boolean disappearing;
        private float subtitleVisibility = 1.0F;
        private float visibleSeconds;

        private AnimatedBossBar(long now) {
            this.lastUpdateNanos = now;
        }

        private void capture(
                JellyQueenBossBarOverlay.BossBarStyle style,
                Component name,
                BossBarColor bossBarColor,
                float progress) {
            this.style = style;
            this.name = name;
            this.bossBarColor = bossBarColor;
            this.progress = progress;
        }

        private void setLayout(int frameY, int labelY, boolean showLabels, boolean showSubtitle) {
            this.frameY = frameY;
            this.labelY = labelY;
            this.showLabels = showLabels;
            this.showSubtitle = showSubtitle;
        }

        private void update(long now, boolean visible) {
            float elapsedSeconds =
                    Math.min(0.1F, Math.max(0.0F, (float) (now - this.lastUpdateNanos) / 1.0E9F));
            this.lastUpdateNanos = now;
            boolean wasDisappearing = this.disappearing;
            this.disappearing = !visible;
            if (visible && wasDisappearing) {
                this.visibleSeconds = 0.0F;
                this.subtitleVisibility = 1.0F;
            }

            float speed = visible ? 2.5F : 2.0F;
            this.visibility =
                    Math.max(
                            0.0F,
                            Math.min(
                                    1.0F,
                                    this.visibility
                                            + (visible ? 1.0F : -1.0F) * elapsedSeconds * speed));
            if (visible) {
                this.visibleSeconds += elapsedSeconds;
                if (this.visibleSeconds >= 10.0F) {
                    this.subtitleVisibility =
                            Math.max(0.0F, this.subtitleVisibility - elapsedSeconds * 2.0F);
                }
            }
        }
    }

    private record BossBarLayout(
            ResourceLocation texture,
            int textureSize,
            int frameU,
            int frameV,
            int frameWidth,
            int frameHeight,
            int fillU,
            int leftFillWidth,
            int centerGapWidth,
            int rightFillWidth,
            int fillHeight,
            int fillXOffset,
            int fillYOffset) {}

    private record BossBarStyle(
            String entityTranslationKey,
            String subtitleTranslationKey,
            JellyQueenBossBarOverlay.BossBarLayout layout,
            int fixedFillV,
            int subtitleColor) {}
}
