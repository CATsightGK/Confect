package io.github.catsightgk.confect.entity;

import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;

public enum SweetscapeGummyColor implements StringRepresentable {
    RED(0, "red", 16729392),
    ORANGE(1, "orange", 16751439),
    YELLOW(2, "yellow", 16770403),
    WHITE(3, "white", 16776880),
    GREEN(4, "green", 8446507);

    private static final SweetscapeGummyColor[] BY_ID = values();
    private final int id;
    private final String name;
    private final int color;

    private SweetscapeGummyColor(int id, String name, int color) {
        this.id = id;
        this.name = name;
        this.color = color;
    }

    public int id() {
        return this.id;
    }

    public int color() {
        return this.color;
    }

    public static SweetscapeGummyColor byId(int id) {
        return id >= 0 && id < BY_ID.length ? BY_ID[id] : RED;
    }

    public static SweetscapeGummyColor random(RandomSource random) {
        return BY_ID[random.nextInt(BY_ID.length)];
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
