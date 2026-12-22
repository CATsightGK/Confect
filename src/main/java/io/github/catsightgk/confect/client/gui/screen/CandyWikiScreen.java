package io.github.catsightgk.confect.client.gui.screen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.math.Axis;
import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.client.gui.widget.WikiPageButton;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

public class CandyWikiScreen extends Screen {
    private static final int BOOK_WIDTH = 300;
    private static final int BOOK_HEIGHT = 198;
    private static final int PAGE_BUTTON_SIZE = 20;
    private static final int PAGE_BUTTON_SAFE_EXTENT = 40;
    private static final float MAX_BOOK_SCALE = 1.15F;
    private static final int LEFT_PAGE_X = 18;
    private static final int PAGE_Y = 18;
    private static final int PAGE_WIDTH = 120;
    private static final int STICKER_TEXTURE_SIZE = 32;
    private static final int INK = -12638945;
    private static final int MUTED = -9156547;
    private static final ResourceLocation PAGES_JSON =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "wiki/pages.json");
    private static final ResourceLocation BOOK_BACKGROUND =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/gui/wiki_book.png");
    private static final ResourceLocation ITEM_SLOT =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "textures/gui/wiki_item_slot.png");
    private static final ResourceLocation MARSHMALLOW_WORKBENCH =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/gui/container/marshmallow_workbench_normal.png");
    private static final ResourceLocation MARSHMALLOW_WORKBENCH_DARK =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/gui/container/marshmallow_workbench_dark.png");
    private static final ResourceLocation MARSHMALLOW_WORKBENCH_LIGHT =
            ResourceLocation.fromNamespaceAndPath(
                    Confect.MODID, "textures/gui/container/marshmallow_workbench_light.png");
    private static final Map<String, ResourceLocation> STICKERS =
            Map.ofEntries(
                    Map.entry("candy_arrow_right", sticker("candy_arrow_right")),
                    Map.entry("candy_arrow_curved", sticker("candy_arrow_curved")),
                    Map.entry("candy_exclamation", sticker("candy_exclamation")),
                    Map.entry("candy_star", sticker("candy_star")),
                    Map.entry("candy_star_cluster", sticker("candy_star_cluster")),
                    Map.entry("candy_heart", sticker("candy_heart")),
                    Map.entry("candy_double_heart", sticker("candy_double_heart")),
                    Map.entry("pink_face_happy", sticker("pink_face_happy")),
                    Map.entry("pink_face_surprised", sticker("pink_face_surprised")),
                    Map.entry("journal_arrow_right", sticker("journal_arrow_right")),
                    Map.entry("journal_arrow_curved", sticker("journal_arrow_curved")),
                    Map.entry("journal_bow", sticker("journal_bow")),
                    Map.entry("journal_washi_tape", sticker("journal_washi_tape")),
                    Map.entry("journal_flower", sticker("journal_flower")),
                    Map.entry("journal_sparkles", sticker("journal_sparkles")),
                    Map.entry("journal_heart_stamp", sticker("journal_heart_stamp")),
                    Map.entry("candy_arrow_ribbon_right", sticker("candy_arrow_ribbon_right")),
                    Map.entry("candy_arrow_hook_up", sticker("candy_arrow_hook_up")),
                    Map.entry("candy_arrow_double_right", sticker("candy_arrow_double_right")),
                    Map.entry("candy_arrow_sprinkle_down", sticker("candy_arrow_sprinkle_down")),
                    Map.entry("candy_question_gummy", sticker("candy_question_gummy")),
                    Map.entry("candy_question_cookie", sticker("candy_question_cookie")),
                    Map.entry("candy_question_cream", sticker("candy_question_cream")),
                    Map.entry("journal_lollipop_pair", sticker("journal_lollipop_pair")),
                    Map.entry("journal_cupcake", sticker("journal_cupcake")),
                    Map.entry("journal_candy_cluster", sticker("journal_candy_cluster")),
                    Map.entry("journal_strawberry", sticker("journal_strawberry")),
                    Map.entry("journal_candy_crown", sticker("journal_candy_crown")),
                    Map.entry("journal_music_note", sticker("journal_music_note")),
                    Map.entry("journal_star_garland", sticker("journal_star_garland")));
    private List<CandyWikiScreen.WikiPage> pages = List.of();
    private int pageIndex;
    private Button previousButton;
    private Button nextButton;
    private int previousButtonX = 16;
    private int previousButtonY = 168;
    private int nextButtonX = 264;
    private int nextButtonY = 168;
    private LivingEntity previewEntity;

    public CandyWikiScreen() {
        super(Component.translatable("screen.confect.wiki.title"));
    }

    @Override
    protected void init() {
        this.pages = this.loadPages();
        this.pageIndex = Math.min(this.pageIndex, Math.max(0, this.pages.size() - 1));
        float scale = this.bookScale();
        int x = this.bookX(scale);
        int y = this.bookY(scale);
        this.previousButton =
                this.addRenderableWidget(
                        new WikiPageButton(x, y, false, button -> this.changePage(-1)));
        this.nextButton =
                this.addRenderableWidget(
                        new WikiPageButton(x, y, true, button -> this.changePage(1)));
        this.updateButtons();
        this.updatePreviewEntity();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        float scale = this.bookScale();
        int x = this.bookX(scale);
        int y = this.bookY(scale);
        int localMouseX = Math.round((mouseX - x) / scale);
        int localMouseY = Math.round((mouseY - y) / scale);
        graphics.pose().pushPose();
        graphics.pose().translate((float) x, (float) y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        this.drawBook(graphics, 0, 0);
        this.drawPage(graphics, 0, 0, localMouseX, localMouseY);
        graphics.pose().popPose();
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (delta > 0.0) {
            this.changePage(-1);
            return true;
        } else if (delta < 0.0) {
            this.changePage(1);
            return true;
        } else {
            return super.mouseScrolled(mouseX, mouseY, delta);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 262) {
            this.changePage(1);
            return true;
        } else if (keyCode == 263) {
            this.changePage(-1);
            return true;
        } else {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    private void changePage(int delta) {
        int next = Math.max(0, Math.min(this.pages.size() - 1, this.pageIndex + delta));
        if (next != this.pageIndex) {
            this.pageIndex = next;
            this.updateButtons();
            this.updatePreviewEntity();
        }
    }

    private void updateButtons() {
        float scale = this.bookScale();
        int bookX = this.bookX(scale);
        int bookY = this.bookY(scale);
        if (this.previousButton != null) {
            this.previousButton.active = this.pageIndex > 0;
            this.previousButton.setX(bookX + Math.round(this.previousButtonX * scale));
            this.previousButton.setY(bookY + Math.round(this.previousButtonY * scale));
        }

        if (this.nextButton != null) {
            this.nextButton.active = this.pageIndex < this.pages.size() - 1;
            this.nextButton.setX(bookX + Math.round(this.nextButtonX * scale));
            this.nextButton.setY(bookY + Math.round(this.nextButtonY * scale));
        }
    }

    private float bookScale() {
        float availableWidthScale = (this.width - 24.0F) / this.canvasWidth();
        float availableHeightScale = (this.height - 40.0F) / this.canvasHeight();
        return Math.max(0.5F, Math.min(1.15F, Math.min(availableWidthScale, availableHeightScale)));
    }

    private int bookX(float scale) {
        return (this.width - Math.round(this.canvasWidth() * scale)) / 2
                - Math.round(this.canvasMinX() * scale);
    }

    private int bookY(float scale) {
        return (this.height - Math.round(this.canvasHeight() * scale)) / 2
                - Math.round(this.canvasMinY() * scale);
    }

    private int canvasMinX() {
        return Math.min(0, Math.min(this.previousButtonX, this.nextButtonX));
    }

    private int canvasMinY() {
        return Math.min(0, Math.min(this.previousButtonY, this.nextButtonY));
    }

    private int canvasWidth() {
        int maxX = Math.max(300, Math.max(this.previousButtonX, this.nextButtonX) + 40);
        return maxX - this.canvasMinX();
    }

    private int canvasHeight() {
        int maxY = Math.max(198, Math.max(this.previousButtonY, this.nextButtonY) + 40);
        return maxY - this.canvasMinY();
    }

    private void updatePreviewEntity() {
        this.previewEntity = null;
        if (this.minecraft != null && this.minecraft.level != null && !this.pages.isEmpty()) {
            for (CandyWikiScreen.WikiElement element : this.pages.get(this.pageIndex).elements()) {
                if ("entity".equals(element.type())) {
                    EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(element.id());
                    if ((type == null ? null : type.create(this.minecraft.level))
                            instanceof LivingEntity living) {
                        this.previewEntity = living;
                        this.previewEntity.setYRot(25.0F);
                        this.previewEntity.yRotO = 25.0F;
                    }

                    return;
                }
            }
        }
    }

    private void drawBook(GuiGraphics graphics, int x, int y) {
        graphics.blit(BOOK_BACKGROUND, x, y, 0.0F, 0.0F, 300, 198, 300, 198);
    }

    private void drawPage(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        if (!this.pages.isEmpty()) {
            CandyWikiScreen.WikiPage page = this.pages.get(this.pageIndex);
            graphics.drawString(
                    this.font,
                    this.component(page.titleKey(), page.title()),
                    x + 18 + page.titleX(),
                    y + 18 + page.titleY(),
                    -12638945,
                    false);
            graphics.drawString(
                    this.font,
                    Component.translatable(
                            "screen.confect.wiki.page", this.pageIndex + 1, this.pages.size()),
                    x + 216,
                    y + 177,
                    -9156547,
                    false);

            for (CandyWikiScreen.WikiElement element : page.elements()) {
                this.renderElement(graphics, element, x + 18, y + 18, mouseX, mouseY);
            }
        }
    }

    private void renderElement(
            GuiGraphics graphics,
            CandyWikiScreen.WikiElement element,
            int pageX,
            int pageY,
            int mouseX,
            int mouseY) {
        int x = pageX + element.x();
        int y = pageY + element.y();
        graphics.pose().pushPose();
        if (element.rotation() != 0.0F) {
            graphics.pose()
                    .translate(x + element.width() / 2.0F, y + element.height() / 2.0F, 0.0F);
            graphics.pose().mulPose(Axis.ZP.rotationDegrees(element.rotation()));
            graphics.pose()
                    .translate(-(x + element.width() / 2.0F), -(y + element.height() / 2.0F), 0.0F);
        }

        String elementType = element.type();
        switch (elementType) {
            case "text":
                this.renderText(graphics, element, x, y);
                break;
            case "item":
            case "item_slot":
                this.renderItemBox(graphics, element, x, y);
                break;
            case "entity":
                this.renderEntityBox(graphics, element, x, y, mouseX, mouseY);
                break;
            case "workbench_gui":
                this.renderWorkbench(graphics, element, x, y);
                break;
            case "sticker":
                this.renderSticker(graphics, element, x, y);
        }

        graphics.pose().popPose();
    }

    private void renderText(
            GuiGraphics graphics, CandyWikiScreen.WikiElement element, int x, int y) {
        Component text = this.component(element.key(), element.text());
        float scale = Math.max(0.5F, element.scale());
        graphics.pose().pushPose();
        graphics.pose().translate((float) x, (float) y, 150.0F);
        graphics.pose().scale(scale, scale, scale);
        graphics.drawWordWrap(
                this.font,
                text,
                0,
                0,
                Math.max(12, (int) (element.width() / scale)),
                element.color());
        graphics.pose().popPose();
    }

    private void renderItemBox(
            GuiGraphics graphics, CandyWikiScreen.WikiElement element, int x, int y) {
        if (element.slot()) {
            graphics.blit(ITEM_SLOT, x, y, 0.0F, 0.0F, 38, 38, 38, 38);
        }

        Item item = ForgeRegistries.ITEMS.getValue(element.id());
        if (item != null && item != Items.AIR) {
            float scaleX = element.slot() ? 2.0F : Math.max(1, element.width()) / 16.0F;
            float scaleY = element.slot() ? 2.0F : Math.max(1, element.height()) / 16.0F;
            int insetX = element.slot() ? 3 : 0;
            int insetY = element.slot() ? 3 : 0;
            graphics.pose().pushPose();
            graphics.pose().translate((float) (x + insetX), (float) (y + insetY), 180.0F);
            graphics.pose().scale(scaleX, scaleY, Math.max(scaleX, scaleY));
            graphics.renderItem(new ItemStack(item), 0, 0);
            graphics.pose().popPose();
        }
    }

    private void renderEntityBox(
            GuiGraphics graphics,
            CandyWikiScreen.WikiElement element,
            int x,
            int y,
            int mouseX,
            int mouseY) {
        int width = Math.max(24, element.width());
        int height = Math.max(24, element.height());
        this.drawPinkFrame(graphics, x, y, width, height);
        if (this.previewEntity != null) {
            float entityWidth = Math.max(0.1F, this.previewEntity.getBbWidth());
            float entityHeight = Math.max(0.1F, this.previewEntity.getBbHeight());
            int fittedScale =
                    Math.max(
                            1,
                            Math.round(
                                    Math.min(
                                            (width - 8) / entityWidth,
                                            (height - 8) / entityHeight)));
            float scale = this.bookScale();
            int screenX = this.bookX(scale);
            int screenY = this.bookY(scale);
            graphics.enableScissor(
                    screenX + Math.round((x + 2) * scale),
                    screenY + Math.round((y + 2) * scale),
                    screenX + Math.round((x + width - 2) * scale),
                    screenY + Math.round((y + height - 2) * scale));
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                    graphics,
                    x + width / 2,
                    y + height - 4,
                    fittedScale,
                    x + width / 2 - mouseX,
                    y + height / 2 - mouseY,
                    this.previewEntity);
            graphics.disableScissor();
        }
    }

    private void renderWorkbench(
            GuiGraphics graphics, CandyWikiScreen.WikiElement element, int x, int y) {
        String theme = element.theme().toLowerCase(Locale.ROOT);

        ResourceLocation texture =
                switch (theme) {
                    case "dark" -> MARSHMALLOW_WORKBENCH_DARK;
                    case "light" -> MARSHMALLOW_WORKBENCH_LIGHT;
                    default -> MARSHMALLOW_WORKBENCH;
                };
        float scale = Math.max(0.25F, element.scale());
        graphics.pose().pushPose();
        graphics.pose().translate((float) x, (float) y, 90.0F);
        graphics.pose().scale(scale, scale, scale);
        graphics.blit(texture, 0, 0, 0.0F, 0.0F, 176, 166, 176, 166);
        graphics.pose().popPose();
    }

    private void renderSticker(
            GuiGraphics graphics, CandyWikiScreen.WikiElement element, int x, int y) {
        ResourceLocation texture = STICKERS.get(element.asset());
        if (texture != null) {
            float scaleX = Math.max(1, element.width()) / 32.0F;
            float scaleY = Math.max(1, element.height()) / 32.0F;
            graphics.pose().pushPose();
            graphics.pose().translate((float) x, (float) y, 140.0F);
            graphics.pose().scale(scaleX, scaleY, 1.0F);
            graphics.blit(texture, 0, 0, 0.0F, 0.0F, 32, 32, 32, 32);
            graphics.pose().popPose();
        }
    }

    private void drawPinkFrame(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, -7644592);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, -737328);
        graphics.fill(x + 1, y + 1, x + width - 1, y + 2, -4690040);
        graphics.fill(x + 1, y + 1, x + 2, y + height - 1, -4690040);
        graphics.fill(x + 1, y + height - 2, x + width - 1, y + height - 1, -3851);
        graphics.fill(x + width - 2, y + 1, x + width - 1, y + height - 1, -3851);
    }

    private Component component(String key, String literal) {
        return key != null && !key.isBlank()
                ? Component.translatable(key)
                : Component.literal(literal);
    }

    private List<CandyWikiScreen.WikiPage> loadPages() {
        if (this.minecraft != null) {
            try {
                Resource resource =
                        this.minecraft.getResourceManager().getResource(PAGES_JSON).orElse(null);
                if (resource != null) {
                    try (Reader reader = resource.openAsReader()) {
                        List<CandyWikiScreen.WikiPage> loaded =
                                this.parsePages(JsonParser.parseReader(reader).getAsJsonObject());
                        if (!loaded.isEmpty()) {
                            return loaded;
                        }

                        return fallbackPages();
                    }
                }
            } catch (IOException | RuntimeException unavailableResource) {
            }
        }

        return fallbackPages();
    }

    private List<CandyWikiScreen.WikiPage> parsePages(JsonObject root) {
        JsonArray pagesJson = GsonHelper.getAsJsonArray(root, "pages", new JsonArray());
        JsonObject buttonJson =
                root.has("pageButtons") && root.get("pageButtons").isJsonObject()
                        ? root.getAsJsonObject("pageButtons")
                        : new JsonObject();
        JsonObject legacyPage =
                pagesJson.isEmpty() ? new JsonObject() : pagesJson.get(0).getAsJsonObject();
        this.previousButtonX =
                GsonHelper.getAsInt(
                        buttonJson,
                        "previousX",
                        GsonHelper.getAsInt(legacyPage, "previousButtonX", 16));
        this.previousButtonY =
                GsonHelper.getAsInt(
                        buttonJson,
                        "previousY",
                        GsonHelper.getAsInt(legacyPage, "previousButtonY", 168));
        this.nextButtonX =
                GsonHelper.getAsInt(
                        buttonJson, "nextX", GsonHelper.getAsInt(legacyPage, "nextButtonX", 264));
        this.nextButtonY =
                GsonHelper.getAsInt(
                        buttonJson, "nextY", GsonHelper.getAsInt(legacyPage, "nextButtonY", 168));
        List<CandyWikiScreen.WikiPage> parsed = new ArrayList<>();

        for (JsonElement pageElement : pagesJson) {
            JsonObject pageJson = pageElement.getAsJsonObject();
            String key = GsonHelper.getAsString(pageJson, "key", "page_" + parsed.size());
            String titleKey =
                    GsonHelper.getAsString(pageJson, "titleKey", "wiki.confect." + key + ".title");
            String title = GsonHelper.getAsString(pageJson, "title", key);
            int titleX = GsonHelper.getAsInt(pageJson, "titleX", 0);
            int titleY = GsonHelper.getAsInt(pageJson, "titleY", 0);
            List<CandyWikiScreen.WikiElement> elements = new ArrayList<>();

            for (JsonElement entry :
                    GsonHelper.getAsJsonArray(pageJson, "elements", new JsonArray())) {
                elements.add(parseElement(entry.getAsJsonObject()));
            }

            parsed.add(
                    new CandyWikiScreen.WikiPage(key, titleKey, title, titleX, titleY, elements));
        }

        return parsed;
    }

    private static CandyWikiScreen.WikiElement parseElement(JsonObject json) {
        String type = GsonHelper.getAsString(json, "type", "text");
        boolean itemElement = "item".equals(type) || "item_slot".equals(type);
        boolean slot = GsonHelper.getAsBoolean(json, "slot", itemElement);
        boolean fixedItemSlot = itemElement && slot;
        int size =
                fixedItemSlot
                        ? 38
                        : GsonHelper.getAsInt(json, "size", "entity".equals(type) ? 38 : 32);
        int defaultWidth = "entity".equals(type) ? 78 : (itemElement ? Math.max(12, size) : 120);
        int defaultHeight = "entity".equals(type) ? 96 : (itemElement ? Math.max(12, size) : 18);
        int width = fixedItemSlot ? 38 : GsonHelper.getAsInt(json, "width", defaultWidth);
        int height = fixedItemSlot ? 38 : GsonHelper.getAsInt(json, "height", defaultHeight);
        return new CandyWikiScreen.WikiElement(
                type,
                GsonHelper.getAsInt(json, "x", 0),
                GsonHelper.getAsInt(json, "y", 0),
                width,
                height,
                size,
                fixedItemSlot
                        ? 2.0F
                        : GsonHelper.getAsFloat(json, "scale", "text".equals(type) ? 1.0F : 2.0F),
                parseColor(GsonHelper.getAsString(json, "color", "#3F251F")),
                GsonHelper.getAsString(json, "key", ""),
                GsonHelper.getAsString(json, "text", ""),
                ResourceLocation.parse(GsonHelper.getAsString(json, "id", "minecraft:air")),
                slot,
                GsonHelper.getAsString(json, "theme", "normal"),
                GsonHelper.getAsString(json, "asset", ""),
                GsonHelper.getAsFloat(json, "rotation", 0.0F));
    }

    private static int parseColor(String color) {
        String clean = color.startsWith("#") ? color.substring(1) : color;

        try {
            return 0xFF000000 | Integer.parseUnsignedInt(clean, 16);
        } catch (NumberFormatException invalidColor) {
            return -12638945;
        }
    }

    private static List<CandyWikiScreen.WikiPage> fallbackPages() {
        return List.of(
                page(
                        "portal",
                        item(0, 34, "confect:sugar_block"),
                        item(46, 34, "minecraft:lava_bucket"),
                        item(0, 82, "confect:caramel_bucket"),
                        item(46, 82, "confect:liquid_candy_bucket"),
                        body("portal")),
                page(
                        "fork",
                        item(0, 42, "confect:fork"),
                        item(46, 42, "confect:sugar_block"),
                        item(0, 90, "confect:red_gummy_block"),
                        body("fork")),
                page(
                        "alchemy",
                        item(0, 34, "confect:alchemy_table"),
                        item(46, 34, "confect:alchemy_mixer_blade"),
                        item(0, 82, "confect:sugar_pill"),
                        workbench(34, 96, 0.32F),
                        body("alchemy")),
                page(
                        "dungeon_keys",
                        item(0, 34, "confect:jelly_key"),
                        item(46, 34, "confect:jelly_sentry_key"),
                        item(0, 82, "confect:jelly_boss_key"),
                        item(46, 82, "confect:jelly_boss_key_hole"),
                        body("dungeon_keys")),
                page(
                        "jelly_queen",
                        entity(22, 28, "confect:jelly_queen", 46),
                        item(50, 130, "confect:jelly_crown", 1.2F),
                        body("jelly_queen")),
                page(
                        "suguard_boss",
                        entity(26, 34, "confect:boss_suguard", 40),
                        item(50, 130, "confect:suguard_emblem", 1.2F),
                        body("suguard_boss")),
                page(
                        "dragon_egg",
                        item(0, 34, "confect:dragon_egg_block"),
                        item(46, 34, "confect:sugar_essence_flower"),
                        item(0, 82, "confect:fraise_tagada_flower"),
                        item(46, 82, "confect:dragon_spawn_egg"),
                        body("dragon_egg")),
                page(
                        "emblems",
                        item(0, 34, "confect:chewing_gum_emblem"),
                        item(46, 34, "confect:jelly_emblem"),
                        item(0, 82, "confect:water_emblem"),
                        item(46, 82, "confect:honey_emblem"),
                        body("emblems")));
    }

    private static CandyWikiScreen.WikiPage page(
            String key, CandyWikiScreen.WikiElement... elements) {
        return new CandyWikiScreen.WikiPage(
                key, "wiki.confect." + key + ".title", key, 0, 0, List.of(elements));
    }

    private static CandyWikiScreen.WikiElement body(String key) {
        return new CandyWikiScreen.WikiElement(
                "text",
                146,
                18,
                116,
                120,
                0,
                1.0F,
                -12638945,
                "wiki.confect." + key + ".body",
                "",
                ResourceLocation.parse("minecraft:air"),
                false,
                "normal",
                "",
                0.0F);
    }

    private static CandyWikiScreen.WikiElement item(int x, int y, String id) {
        return item(x, y, id, 2.0F);
    }

    private static CandyWikiScreen.WikiElement item(int x, int y, String id, float scale) {
        return new CandyWikiScreen.WikiElement(
                "item_slot",
                x,
                y,
                38,
                38,
                38,
                scale,
                -12638945,
                "",
                "",
                ResourceLocation.parse(id),
                true,
                "normal",
                "",
                0.0F);
    }

    private static CandyWikiScreen.WikiElement entity(int x, int y, String id, int size) {
        return new CandyWikiScreen.WikiElement(
                "entity",
                x,
                y,
                78,
                96,
                size,
                1.0F,
                -12638945,
                "",
                "",
                ResourceLocation.parse(id),
                true,
                "normal",
                "",
                0.0F);
    }

    private static CandyWikiScreen.WikiElement workbench(int x, int y, float scale) {
        return new CandyWikiScreen.WikiElement(
                "workbench_gui",
                x,
                y,
                176,
                166,
                0,
                scale,
                -12638945,
                "",
                "",
                ResourceLocation.parse("minecraft:air"),
                false,
                "normal",
                "",
                0.0F);
    }

    private static ResourceLocation sticker(String name) {
        return ResourceLocation.fromNamespaceAndPath(
                Confect.MODID, "textures/gui/wiki_stickers/" + name + ".png");
    }

    private record WikiElement(
            String type,
            int x,
            int y,
            int width,
            int height,
            int size,
            float scale,
            int color,
            String key,
            String text,
            ResourceLocation id,
            boolean slot,
            String theme,
            String asset,
            float rotation) {}

    private record WikiPage(
            String key,
            String titleKey,
            String title,
            int titleX,
            int titleY,
            List<CandyWikiScreen.WikiElement> elements) {}
}
