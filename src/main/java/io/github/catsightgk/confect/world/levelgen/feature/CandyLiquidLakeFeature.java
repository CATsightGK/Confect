package io.github.catsightgk.confect.world.levelgen.feature;

import com.mojang.serialization.Codec;
import io.github.catsightgk.confect.registry.CCBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class CandyLiquidLakeFeature extends Feature<NoneFeatureConfiguration> {
    private final CandyLiquidLakeFeature.FluidMode fluidMode;

    public CandyLiquidLakeFeature(Codec<NoneFeatureConfiguration> codec) {
        this(codec, CandyLiquidLakeFeature.FluidMode.WATER_OR_GRENADINE);
    }

    public CandyLiquidLakeFeature(
            Codec<NoneFeatureConfiguration> codec, CandyLiquidLakeFeature.FluidMode fluidMode) {
        super(codec);
        this.fluidMode = fluidMode;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        int baseX = origin.getX() - 8;
        int baseY = origin.getY();
        int baseZ = origin.getZ() - 8;

        while (baseY > level.getMinBuildHeight() + 5
                && level.isEmptyBlock(new BlockPos(baseX, baseY, baseZ))) {
            baseY--;
        }

        baseY -= 4;
        if (baseY <= level.getMinBuildHeight() + 1) {
            return false;
        } else {
            boolean[] lake = new boolean[2048];
            int ellipsoids = random.nextInt(4) + 4;

            for (int i = 0; i < ellipsoids; i++) {
                double width = random.nextDouble() * 6.0 + 3.0;
                double height = random.nextDouble() * 4.0 + 2.0;
                double depth = random.nextDouble() * 6.0 + 3.0;
                double centerX = random.nextDouble() * (16.0 - width - 2.0) + 1.0 + width / 2.0;
                double centerY = random.nextDouble() * (8.0 - height - 4.0) + 2.0 + height / 2.0;
                double centerZ = random.nextDouble() * (16.0 - depth - 2.0) + 1.0 + depth / 2.0;

                for (int x = 1; x < 15; x++) {
                    for (int z = 1; z < 15; z++) {
                        for (int y = 1; y < 7; y++) {
                            double dx = (x - centerX) / (width / 2.0);
                            double dy = (y - centerY) / (height / 2.0);
                            double dz = (z - centerZ) / (depth / 2.0);
                            if (dx * dx + dy * dy + dz * dz < 1.2) {
                                lake[index(x, z, y)] = true;
                            }
                        }
                    }
                }
            }

            BlockState fluid = this.chooseFluid(random);

            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    for (int yx = 0; yx < 8; yx++) {
                        if (!lake[index(x, z, yx)] && touchesLake(lake, x, z, yx)) {
                            BlockPos pos = new BlockPos(baseX + x, baseY + yx, baseZ + z);
                            BlockState state = level.getBlockState(pos);
                            if (yx >= 4 && !state.getFluidState().isEmpty()) {
                                return false;
                            }

                            if (yx < 4 && !state.isSolid() && !state.is(fluid.getBlock())) {
                                return false;
                            }
                        }
                    }
                }
            }

            boolean placed = false;

            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    for (int yxx = 0; yxx < 8; yxx++) {
                        if (lake[index(x, z, yxx)]) {
                            BlockPos posx = new BlockPos(baseX + x, baseY + yxx, baseZ + z);
                            level.setBlock(
                                    posx, yxx >= 4 ? Blocks.AIR.defaultBlockState() : fluid, 18);
                            placed = true;
                        }
                    }
                }
            }

            return placed;
        }
    }

    private BlockState chooseFluid(RandomSource random) {
        if (this.fluidMode == CandyLiquidLakeFeature.FluidMode.CHOCOLATE) {
            return CCBlocks.LIQUID_CHOCOLATE.get().defaultBlockState();
        } else {
            return random.nextInt(4) == 0
                    ? CCBlocks.GRENADINE.get().defaultBlockState()
                    : Blocks.WATER.defaultBlockState();
        }
    }

    private static boolean touchesLake(boolean[] lake, int x, int z, int y) {
        return x > 0 && lake[index(x - 1, z, y)]
                || x < 15 && lake[index(x + 1, z, y)]
                || z > 0 && lake[index(x, z - 1, y)]
                || z < 15 && lake[index(x, z + 1, y)]
                || y > 0 && lake[index(x, z, y - 1)]
                || y < 7 && lake[index(x, z, y + 1)];
    }

    private static int index(int x, int z, int y) {
        return (x * 16 + z) * 8 + y;
    }

    public static enum FluidMode {
        WATER_OR_GRENADINE,
        CHOCOLATE;
    }
}
