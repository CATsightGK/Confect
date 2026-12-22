package io.github.catsightgk.confect.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public class LegacyTypeBlock extends Block {
    public static final IntegerProperty TYPE = IntegerProperty.create("type", 0, 3);

    public LegacyTypeBlock(Properties properties) {
        this(properties, 0);
    }

    public LegacyTypeBlock(Properties properties, int defaultType) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(TYPE, defaultType));
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        builder.add(TYPE);
    }
}
