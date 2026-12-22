package io.github.catsightgk.confect.item;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

public final class CCToolProperties {
    private static final String RESOURCE_PATH = "data/confect/tool_properties.json";
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<String, CCToolProperties.Profile> PROFILES = loadProfiles();
    private static final Map<Item, Optional<CCToolProperties.Profile>> ITEM_CACHE =
            new ConcurrentHashMap<>();

    private CCToolProperties() {}

    public static CCToolProperties.Profile get(ItemStack stack) {
        return stack.isEmpty() ? null : get(stack.getItem());
    }

    public static CCToolProperties.Profile get(Item item) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        if (id == null) {
            return null;
        }
        return ITEM_CACHE
                .computeIfAbsent(item, key -> Optional.ofNullable(PROFILES.get(id.toString())))
                .orElse(null);
    }

    public static Boolean configuredEnchantmentRule(ItemStack stack, Enchantment enchantment) {
        CCToolProperties.Profile profile = get(stack);
        if (profile != null && !profile.useVanillaEnchantments()) {
            ResourceLocation id = ForgeRegistries.ENCHANTMENTS.getKey(enchantment);
            return id != null && profile.allowedEnchantments().contains(id.toString());
        } else {
            return null;
        }
    }

    private static Map<String, CCToolProperties.Profile> loadProfiles() {
        try (InputStream stream =
                CCToolProperties.class.getClassLoader().getResourceAsStream(RESOURCE_PATH)) {
            if (stream == null) {
                LOGGER.warn("Confect tool properties were not found at {}", RESOURCE_PATH);
                return Collections.emptyMap();
            }
            ToolPropertyFile file =
                    new Gson()
                            .fromJson(
                                    new InputStreamReader(stream, StandardCharsets.UTF_8),
                                    ToolPropertyFile.class);
            return file != null && file.items != null
                    ? Map.copyOf(file.items)
                    : Collections.emptyMap();
        } catch (JsonParseException | IOException exception) {
            LOGGER.error("Unable to load Confect tool properties", exception);
            return Collections.emptyMap();
        }
    }

    public static final class Profile {
        private String category;
        private String toolType;
        private Integer durability;
        private Double attackDamage;
        private Double attackSpeed;
        private Double armor;
        private Double armorToughness;
        private Double knockbackResistance;
        private Integer enchantability;
        private Boolean useVanillaEnchantments;
        private List<String> allowedEnchantments;

        public String category() {
            return this.category == null ? "other" : this.category;
        }

        public String toolType() {
            return this.toolType == null ? "other" : this.toolType;
        }

        public Integer durability() {
            return this.durability == null ? null : Math.max(0, this.durability);
        }

        public Double attackDamage() {
            return finite(this.attackDamage);
        }

        public Double attackSpeed() {
            Double value = finite(this.attackSpeed);
            if (value != null && value < 0.0 && value > -4.0) {
                value = value + 4.0;
            }

            return value != null && value > 0.0 ? value : null;
        }

        public Double armor() {
            return finite(this.armor);
        }

        public Double armorToughness() {
            return finite(this.armorToughness);
        }

        public Double knockbackResistance() {
            return finite(this.knockbackResistance);
        }

        public Integer enchantability() {
            return this.enchantability == null ? null : Math.max(0, this.enchantability);
        }

        public boolean useVanillaEnchantments() {
            return Boolean.TRUE.equals(this.useVanillaEnchantments);
        }

        public List<String> allowedEnchantments() {
            return this.allowedEnchantments == null ? List.of() : this.allowedEnchantments;
        }

        private static Double finite(Double value) {
            return value != null && Double.isFinite(value) ? value : null;
        }
    }

    private static final class ToolPropertyFile {
        private Map<String, CCToolProperties.Profile> items;
    }
}
