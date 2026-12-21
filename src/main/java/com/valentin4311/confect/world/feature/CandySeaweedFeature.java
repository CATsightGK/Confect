/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.serialization.Codec
 *  net.minecraft.core.BlockPos
 *  net.minecraft.tags.FluidTags
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.level.LevelReader
 *  net.minecraft.world.level.WorldGenLevel
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.levelgen.feature.Feature
 *  net.minecraft.world.level.levelgen.feature.FeaturePlaceContext
 *  net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration
 */
package com.valentin4311.confect.world.feature;

import com.mojang.serialization.Codec;
import com.valentin4311.confect.registry.CCBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class CandySeaweedFeature
extends Feature<NoneFeatureConfiguration> {
    public CandySeaweedFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        boolean placed = false;
        for (int i = 0; i < 64; ++i) {
            BlockPos target = origin.offset(random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8));
            if (random.nextBoolean()) {
                BlockState mint = CCBlocks.MINT.get().defaultBlockState();
                if (!level.getBlockState(target).is(Blocks.WATER) || !mint.canSurvive(level, target)) {
                    continue;
                }
                BlockState state = random.nextBoolean() ? mint : CCBlocks.BANANA_SEAWEED.get().defaultBlockState();
                placed |= CandySeaweedFeature.tryPlace(level, target, state);
                continue;
            }
            int height = random.nextInt(4) + 1;
            for (int y = 0; y < height; ++y) {
                placed |= CandySeaweedFeature.tryPlace(level, target.above(y), ((Block)CCBlocks.ROPE_LICORICE.get()).defaultBlockState());
            }
        }
        return placed;
    }

    private static boolean tryPlace(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (level.isOutsideBuildHeight(pos) || !level.getFluidState(pos).is(FluidTags.WATER)) {
            return false;
        }
        if (!state.canSurvive((LevelReader)level, pos)) {
            return false;
        }
        level.setBlock(pos, state, 18);
        return true;
    }
}
