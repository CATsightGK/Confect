package io.github.catsightgk.confect.client.color;

import net.minecraft.world.phys.Vec3;

public final class CandyColors {
    public static final int CANDY_WORLD_FOG_FALLBACK = 15641275;
    public static final int CANDY_WORLD_SKY_FALLBACK = 16636119;

    private CandyColors() {}

    public static Vec3 rgbVec(int color) {
        return new Vec3(
                (color >> 16 & 0xFF) / 255.0, (color >> 8 & 0xFF) / 255.0, (color & 0xFF) / 255.0);
    }

    public static int lerpColor(int from, int to, double amount) {
        int fromRed = from >> 16 & 0xFF;
        int fromGreen = from >> 8 & 0xFF;
        int fromBlue = from & 0xFF;
        int toRed = to >> 16 & 0xFF;
        int toGreen = to >> 8 & 0xFF;
        int toBlue = to & 0xFF;
        int red = (int) Math.round(fromRed + (toRed - fromRed) * amount);
        int green = (int) Math.round(fromGreen + (toGreen - fromGreen) * amount);
        int blue = (int) Math.round(fromBlue + (toBlue - fromBlue) * amount);
        return (red & 0xFF) << 16 | (green & 0xFF) << 8 | blue & 0xFF;
    }
}
