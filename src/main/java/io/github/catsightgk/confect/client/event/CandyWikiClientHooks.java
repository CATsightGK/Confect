package io.github.catsightgk.confect.client.event;

import io.github.catsightgk.confect.client.gui.screen.CandyWikiScreen;
import net.minecraft.client.Minecraft;

public final class CandyWikiClientHooks {
    private CandyWikiClientHooks() {}

    public static void openWikiScreen() {
        Minecraft.getInstance().setScreen(new CandyWikiScreen());
    }
}
