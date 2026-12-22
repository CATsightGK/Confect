package io.github.catsightgk.confect.world.levelgen.biome.fractal;

public class LayerOceanTemperature extends Layer {
    public LayerOceanTemperature() {
        super(0L);
    }

    @Override
    protected BiomeInfo[] getNewBiomes(int x, int z, int width, int length) {
        return this.forEach(
                x,
                z,
                width,
                length,
                (input, ix, iz) -> {
                    double d = this.smoothNoise((ix + x) / 8.0, (iz + z) / 8.0);
                    if (d > 0.4) {
                        return DummyBiome.WARM_OCEAN.biomeInfo;
                    } else if (d > 0.2) {
                        return DummyBiome.LUKEWARM_OCEAN.biomeInfo;
                    } else if (d < -0.4) {
                        return DummyBiome.FROZEN_OCEAN.biomeInfo;
                    } else {
                        return d < -0.2
                                ? DummyBiome.COLD_OCEAN.biomeInfo
                                : DummyBiome.OCEAN.biomeInfo;
                    }
                });
    }

    private double smoothNoise(double x, double z) {
        int x0 = (int) Math.floor(x);
        int z0 = (int) Math.floor(z);
        double tx = fade(x - x0);
        double tz = fade(z - z0);
        double a = this.randomUnit(x0, z0);
        double b = this.randomUnit(x0 + 1, z0);
        double c = this.randomUnit(x0, z0 + 1);
        double d = this.randomUnit(x0 + 1, z0 + 1);
        return lerp(tz, lerp(tx, a, b), lerp(tx, c, d));
    }

    private static double fade(double value) {
        return value * value * value * (value * (value * 6.0 - 15.0) + 10.0);
    }

    private static double lerp(double delta, double start, double end) {
        return start + delta * (end - start);
    }

    private double randomUnit(int x, int z) {
        long h = -7046029254386353131L;
        h ^= x * -4417276706812531889L;
        h = Long.rotateLeft(h, 27) * -7723592293110705685L;
        h ^= z * 1609587929392839161L;
        h ^= h >>> 33;
        h *= -49064778989728563L;
        h ^= h >>> 33;
        h *= -4265267296055464877L;
        h ^= h >>> 33;
        return (h >>> 11) * 1.110223E-16F * 2.0 - 1.0;
    }
}
