package io.github.catsightgk.confect.block;

import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.world.levelgen.feature.SweetscapeChocolateTreeFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WaferChocolateSaplingBlock extends BushBlock implements BonemealableBlock {
    public static final IntegerProperty STAGE = BlockStateProperties.STAGE;
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 12.0, 14.0);

    public WaferChocolateSaplingBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(
                (BlockState) ((BlockState) this.stateDefinition.any()).setValue(STAGE, 0));
    }

    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return canGrowOn(state) || super.mayPlaceOn(state, level, pos);
    }

    public static boolean canGrowOn(BlockState state) {
        return state.is(BlockTags.DIRT)
                || state.is((Block) CCBlocks.CANDY_GRASS_BLOCK.get())
                || state.is((Block) CCBlocks.CHOCOLATE_COVERED_WHITE_BROWNIE.get())
                || state.is((Block) CCBlocks.DARK_CANDY_GRASS_BLOCK.get());
    }

    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getMaxLocalRawBrightness(pos.above()) >= 9 && random.nextInt(7) == 0) {
            this.advanceTree(level, pos, state, random);
        }
    }

    public void advanceTree(
            ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if ((Integer) state.getValue(STAGE) == 0) {
            level.setBlock(pos, (BlockState) state.cycle(STAGE), 4);
        } else {
            level.removeBlock(pos, false);
            if (!SweetscapeChocolateTreeFeature.generateFromSapling(level, random, pos)) {
                level.setBlock(pos, state, 4);
            }
        }
    }

    public boolean isValidBonemealTarget(
            LevelReader level, BlockPos pos, BlockState state, boolean isClient) {
        return true;
    }

    public boolean isBonemealSuccess(
            Level level, RandomSource random, BlockPos pos, BlockState state) {
        return random.nextFloat() < 0.45F;
    }

    public void performBonemeal(
            ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        this.advanceTree(level, pos, state, random);
    }

    public VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        builder.add(new Property[] {STAGE});
    }
}
