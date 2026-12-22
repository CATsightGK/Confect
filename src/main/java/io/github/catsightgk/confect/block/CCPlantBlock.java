package io.github.catsightgk.confect.block;

import io.github.catsightgk.confect.Confect;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;

public class CCPlantBlock extends BushBlock {
    public static final ResourceLocation CANDY_DIRT_TAG =
            ResourceLocation.fromNamespaceAndPath(Confect.MODID, "candy_dirt");

    public CCPlantBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.create(CANDY_DIRT_TAG));
    }
}
