package io.github.catsightgk.confect.world.levelgen.noise;

import java.util.Random;
import net.minecraft.util.Mth;

public final class LegacyPerlinNoise {
    private final int[] permutations = new int[512];
    private final double offsetX;
    private final double offsetY;
    private final double offsetZ;

    public LegacyPerlinNoise(Random random, boolean useOffset) {
        this.offsetX = useOffset ? random.nextDouble() * 256.0 : 0.0;
        this.offsetY = useOffset ? random.nextDouble() * 256.0 : 0.0;
        this.offsetZ = useOffset ? random.nextDouble() * 256.0 : 0.0;
        int i = 0;

        while (i < 256) {
            this.permutations[i] = i++;
        }

        for (int ix = 0; ix < 256; ix++) {
            int j = random.nextInt(256 - ix) + ix;
            int value = this.permutations[ix];
            this.permutations[ix] = this.permutations[j];
            this.permutations[j] = value;
            this.permutations[ix + 256] = this.permutations[ix];
        }
    }

    public double sampleXZ(double x, double z, double frequency) {
        frequency = 1.0 / frequency;
        x += this.offsetX;
        z += this.offsetZ;
        int floorX = Mth.floor(x);
        int floorZ = Mth.floor(z);
        int gridX = floorX & 0xFF;
        int gridZ = floorZ & 0xFF;
        x -= floorX;
        z -= floorZ;
        double u = fade(x);
        double w = fade(z);
        int a = this.permutations[gridX];
        int aa = this.permutations[a] + gridZ;
        int b = this.permutations[gridX + 1];
        int ba = this.permutations[b] + gridZ;
        double front =
                lerp(
                        u,
                        grad(this.permutations[aa], x, 0.0, z),
                        grad(this.permutations[ba], x - 1.0, 0.0, z));
        double back =
                lerp(
                        u,
                        grad(this.permutations[aa + 1], x, 0.0, z - 1.0),
                        grad(this.permutations[ba + 1], x - 1.0, 0.0, z - 1.0));
        return lerp(w, front, back) * frequency;
    }

    public double sampleXYZ(double x, double y, double z, double yScale, double yMax) {
        x += this.offsetX;
        y += this.offsetY;
        z += this.offsetZ;
        int floorX = Mth.floor(x);
        int floorY = Mth.floor(y);
        int floorZ = Mth.floor(z);
        x -= floorX;
        y -= floorY;
        z -= floorZ;
        double yOffset;
        if (yScale != 0.0) {
            double clippedY = yMax >= 0.0 && yMax < y ? yMax : y;
            yOffset = Mth.floor(clippedY / yScale + 1.0E-7F) * yScale;
        } else {
            yOffset = 0.0;
        }

        return this.sampleXYZ(floorX, floorY, floorZ, x, y - yOffset, z, y);
    }

    private double sampleXYZ(
            int floorX,
            int floorY,
            int floorZ,
            double localX,
            double localOffsetY,
            double localZ,
            double localY) {
        int gridX = floorX & 0xFF;
        int gridY = floorY & 0xFF;
        int gridZ = floorZ & 0xFF;
        int a = this.permutations[gridX] + gridY;
        int aa = this.permutations[a] + gridZ;
        int ab = this.permutations[a + 1] + gridZ;
        int b = this.permutations[gridX + 1] + gridY;
        int ba = this.permutations[b] + gridZ;
        int bb = this.permutations[b + 1] + gridZ;
        double u = fade(localX);
        double v = fade(localY);
        double w = fade(localZ);
        return Mth.lerp3(
                u,
                v,
                w,
                grad(this.permutations[aa], localX, localOffsetY, localZ),
                grad(this.permutations[ba], localX - 1.0, localOffsetY, localZ),
                grad(this.permutations[ab], localX, localOffsetY - 1.0, localZ),
                grad(this.permutations[bb], localX - 1.0, localOffsetY - 1.0, localZ),
                grad(this.permutations[aa + 1], localX, localOffsetY, localZ - 1.0),
                grad(this.permutations[ba + 1], localX - 1.0, localOffsetY, localZ - 1.0),
                grad(this.permutations[ab + 1], localX, localOffsetY - 1.0, localZ - 1.0),
                grad(this.permutations[bb + 1], localX - 1.0, localOffsetY - 1.0, localZ - 1.0));
    }

    private static double lerp(double delta, double start, double end) {
        return start + delta * (end - start);
    }

    private static double fade(double value) {
        return value * value * value * (value * (value * 6.0 - 15.0) + 10.0);
    }

    private static double grad(int hash, double x, double y, double z) {
        return switch (hash & 15) {
            case 0 -> x + y;
            case 1 -> -x + y;
            case 2 -> x - y;
            case 3 -> -x - y;
            case 4 -> x + z;
            case 5 -> -x + z;
            case 6 -> x - z;
            case 7 -> -x - z;
            case 8 -> y + z;
            case 9 -> -y + z;
            case 10 -> y - z;
            case 11 -> -y - z;
            case 12 -> y + x;
            case 13 -> -y + z;
            case 14 -> y - x;
            default -> -y - z;
        };
    }
}
