package io.github.catsightgk.confect.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;

final class CandyPortalFrame {
    private final BlockPos origin;
    private final Axis axis;
    private final int width;
    private final int height;

    CandyPortalFrame(BlockPos origin, Axis axis, int width, int height) {
        this.origin = origin;
        this.axis = axis;
        this.width = width;
        this.height = height;
    }

    BlockPos origin() {
        return this.origin;
    }

    Axis axis() {
        return this.axis;
    }

    int width() {
        return this.width;
    }

    int height() {
        return this.height;
    }
}
