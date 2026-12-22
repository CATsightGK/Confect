package io.github.catsightgk.confect.block;

import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCFluids;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;

public class CandyLiquidBlock extends LiquidBlock {
    private final CandyLiquidBlock.Kind kind;

    public CandyLiquidBlock(
            Supplier<? extends FlowingFluid> fluid,
            Properties properties,
            CandyLiquidBlock.Kind kind) {
        super(fluid, properties);
        this.kind = kind;
    }

    @Override
    public void onPlace(
            BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        FluidState fluidState = state.getFluidState();
        if (!fluidState.isEmpty()) {
            level.scheduleTick(pos, fluidState.getType(), fluidState.getType().getTickDelay(level));
        }

        this.reactWithNeighboringFluid(state, level, pos);
    }

    @Override
    public void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block block,
            BlockPos fromPos,
            boolean moving) {
        super.neighborChanged(state, level, pos, block, fromPos, moving);
        this.reactWithNeighboringFluid(state, level, pos);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        if (this.kind == CandyLiquidBlock.Kind.LIQUID_CANDY
                && entity instanceof LivingEntity living
                && !level.isClientSide) {
            if (living.tickCount % 10 == 0) {
                living.hurt(level.damageSources().hotFloor(), 2.0F);
            }
        }
    }

    private void reactWithNeighboringFluid(BlockState state, Level level, BlockPos pos) {
        if (!level.isClientSide) {
            FluidState fluidState = state.getFluidState();
            switch (this.kind) {
                case CARAMEL:
                    this.reactCaramel(level, pos, fluidState.isSource());
                    break;
                case GRENADINE:
                    this.reactGrenadine(level, pos, fluidState.isSource());
                    break;
                case LIQUID_CHOCOLATE:
                    this.reactLiquidChocolate(level, pos, fluidState.isSource());
                    break;
                case LIQUID_CANDY:
                    this.reactLiquidCandy(level, pos, fluidState.isSource());
            }
        }
    }

    private void reactCaramel(Level level, BlockPos pos, boolean source) {
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighbor = level.getBlockState(neighborPos);
            if (neighbor.getFluidState().is(FluidTags.LAVA)) {
                if (source) {
                    level.setBlock(pos, CCBlocks.CARAMEL_BLOCK.get().defaultBlockState(), 3);
                    return;
                }

                level.setBlock(neighborPos, Blocks.OBSIDIAN.defaultBlockState(), 3);
            }
        }
    }

    private void reactGrenadine(Level level, BlockPos pos, boolean source) {
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighbor = level.getBlockState(neighborPos);
            if (neighbor.getFluidState().is(FluidTags.WATER)) {
                level.setBlock(
                        source ? pos : neighborPos,
                        source
                                ? CCBlocks.GRENADINE_BLOCK.get().defaultBlockState()
                                : CCBlocks.FRAGILE_GRENADINE_BLOCK.get().defaultBlockState(),
                        3);
                return;
            }
        }
    }

    private void reactLiquidChocolate(Level level, BlockPos pos, boolean source) {
        if (source) {
            for (Direction direction : Direction.values()) {
                if (direction != Direction.DOWN) {
                    BlockPos neighborPos = pos.relative(direction);
                    BlockState neighbor = level.getBlockState(neighborPos);
                    if (neighbor.getFluidState().is(FluidTags.WATER)) {
                        level.setBlock(
                                pos, CCBlocks.MILK_CHOCOLATE_BLOCK.get().defaultBlockState(), 3);
                        return;
                    }
                }
            }
        }
    }

    private void reactLiquidCandy(Level level, BlockPos pos, boolean source) {
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighbor = level.getBlockState(neighborPos);
            if (isNonLavaLiquid(neighbor.getFluidState())) {
                level.setBlock(
                        source ? pos : neighborPos,
                        CCBlocks.PINK_CRYSTALLIZED_SUGAR.get().defaultBlockState(),
                        3);
                return;
            }
        }
    }

    private static boolean isNonLavaLiquid(FluidState state) {
        return !state.isEmpty()
                && !state.is(FluidTags.LAVA)
                && !state.is(CCFluids.SOURCE_LIQUID_CANDY.get())
                && !state.is(CCFluids.FLOWING_LIQUID_CANDY.get());
    }

    public static enum Kind {
        CARAMEL,
        GRENADINE,
        LIQUID_CHOCOLATE,
        LIQUID_CANDY;
    }
}
