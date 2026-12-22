package io.github.catsightgk.confect.util;

import io.github.catsightgk.confect.integration.curios.CuriosCompat;
import io.github.catsightgk.confect.inventory.EmblemBasketContainer;
import io.github.catsightgk.confect.menu.EmblemBasketMenu;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

public final class EmblemHelper {
    private static final Map<Player, EmblemHelper.TickCache> CACHE = new WeakHashMap<>();

    private EmblemHelper() {}

    public static synchronized boolean has(Player player, Item item) {
        EmblemHelper.TickCache cache =
                CACHE.computeIfAbsent(player, ignored -> new EmblemHelper.TickCache());
        if (cache.tick != player.tickCount) {
            cache.tick = player.tickCount;
            cache.results.clear();
            cache.basket = null;
        }

        return cache.results.computeIfAbsent(
                item, checkedItem -> hasUncached(player, checkedItem, cache));
    }

    public static synchronized void invalidate(Player player) {
        CACHE.remove(player);
    }

    private static boolean hasUncached(Player player, Item item, EmblemHelper.TickCache cache) {
        if (CuriosCompat.isLoaded()) {
            return CuriosCompat.isEquipped(player, item);
        } else {
            if (cache.basket == null) {
                cache.basket = new EmblemBasketContainer(player, EmblemBasketMenu::isEmblem);
            }

            return cache.basket.hasEmblem(item);
        }
    }

    private static final class TickCache {
        private int tick = Integer.MIN_VALUE;
        private final Map<Item, Boolean> results = new HashMap<>();
        private EmblemBasketContainer basket;
    }
}
