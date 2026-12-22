package io.github.catsightgk.confect.world.levelgen.feature;

import com.mojang.serialization.Codec;
import io.github.catsightgk.confect.registry.CCBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.Plane;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class HardCandyCaneFeature extends Feature<NoneFeatureConfiguration> {
    private static final String HARD_CANDY_PLAINS = "hard_candy_plains";
    private static final int BIOME_EDGE_CLEARANCE = 12;

    public HardCandyCaneFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        BlockPos base =
                new BlockPos(
                        origin.getX(),
                        level.getHeight(Types.WORLD_SURFACE_WG, origin.getX(), origin.getZ()),
                        origin.getZ());
        if (isBiomeInterior(level, base) && hasSolidGround(level, base)) {
            int stemHeight = 5 + random.nextInt(5);
            int hookWidth = 2 + random.nextInt(2);
            int hookDrop = hookDropForHeight(stemHeight, random);
            Direction direction = Plane.HORIZONTAL.getRandomDirection(random);
            BlockState cane = randomWarmCane(random);
            BlockState vertical = cane.setValue(RotatedPillarBlock.AXIS, Axis.Y);
            BlockState horizontal = cane.setValue(RotatedPillarBlock.AXIS, direction.getAxis());
            List<HardCandyCaneFeature.Segment> segments = new ArrayList<>();

            for (int y = 0; y < stemHeight; y++) {
                segments.add(new HardCandyCaneFeature.Segment(base.above(y), vertical));
            }

            BlockPos top = base.above(stemHeight - 1);

            for (int offset = 1; offset <= hookWidth; offset++) {
                segments.add(
                        new HardCandyCaneFeature.Segment(
                                top.relative(direction, offset), horizontal));
            }

            BlockPos hookEnd = top.relative(direction, hookWidth);

            for (int drop = 1; drop <= hookDrop; drop++) {
                segments.add(new HardCandyCaneFeature.Segment(hookEnd.below(drop), vertical));
            }

            if (segments.stream().anyMatch(segment -> !canPlace(level, segment.pos()))) {
                return false;
            } else {
                segments.forEach(segment -> level.setBlock(segment.pos(), segment.state(), 18));
                return true;
            }
        } else {
            return false;
        }
    }

    private static boolean isHardCandyPlains(WorldGenLevel level, BlockPos pos) {
        return level.getBiome(pos)
                .unwrapKey()
                .map(key -> "hard_candy_plains".equals(key.location().getPath()))
                .orElse(false);
    }

    private static boolean isBiomeInterior(WorldGenLevel level, BlockPos base) {
        for (int x = -12; x <= 12; x += 4) {
            for (int z = -12; z <= 12; z += 4) {
                if (!isHardCandyPlains(level, base.offset(x, 0, z))) {
                    return false;
                }
            }
        }

        return true;
    }

    private static boolean hasSolidGround(WorldGenLevel level, BlockPos base) {
        if (!level.isOutsideBuildHeight(base) && !level.isOutsideBuildHeight(base.below())) {
            BlockState ground = level.getBlockState(base.below());
            return !ground.isAir() && ground.getFluidState().isEmpty();
        } else {
            return false;
        }
    }

    private static boolean canPlace(WorldGenLevel level, BlockPos pos) {
        return !level.isOutsideBuildHeight(pos)
                && level.isEmptyBlock(pos)
                && level.getFluidState(pos).isEmpty();
    }

    private static int hookDropForHeight(int stemHeight, RandomSource random) {
        if (stemHeight <= 6) {
            return 1;
        } else {
            return stemHeight <= 8 ? 1 + random.nextInt(2) : 2 + random.nextInt(2);
        }
    }

    private static BlockState randomWarmCane(RandomSource random) {
        return CCBlocks.WHITE_RED_HARD_CANDY_BLOCK.get().defaultBlockState();
    }

    private record Segment(BlockPos pos, BlockState state) {}
}
