package io.github.catsightgk.confect.block;

import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LollipopPlantBlock extends CropBlock implements BonemealableBlock {
    private static final VoxelShape[] SHAPES =
            new VoxelShape[] {
                Block.box(6.0, 0.0, 6.0, 10.0, 2.0, 10.0),
                Block.box(6.0, 0.0, 6.0, 10.0, 4.0, 10.0),
                Block.box(6.0, 0.0, 6.0, 10.0, 6.0, 10.0),
                Block.box(6.0, 0.0, 6.0, 10.0, 8.0, 10.0),
                Block.box(6.0, 0.0, 6.0, 10.0, 10.0, 10.0),
                Block.box(6.0, 0.0, 6.0, 10.0, 12.0, 10.0),
                Block.box(6.0, 0.0, 6.0, 10.0, 14.0, 10.0),
                Block.box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0)
            };

    public LollipopPlantBlock(Properties properties) {
        super(properties);
    }

    protected Item getBaseSeedId() {
        return CCItems.LOLLIPOP_SEEDS.get();
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(CCBlocks.CANDY_FARMLAND.get());
    }

    @Override
    public VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[Mth.clamp(this.getAge(state), 0, this.getMaxAge())];
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getRawBrightness(pos.above(), 0) >= 9) {
            int age = this.getAge(state);
            if (random.nextInt((int) (25.0F / getGrowthSpeed(this, level, pos)) + 1) == 0) {
                if (age >= this.getMaxAge()) {
                    BlockPos top = pos.above();
                    if (level.isEmptyBlock(top)) {
                        level.setBlock(top, CCBlocks.LOLLIPOP_BLOCK.get().defaultBlockState(), 2);
                    }
                } else {
                    level.setBlock(pos, this.getStateForAge(age + 1), 2);
                }
            }
        }
    }

    @Override
    public boolean isValidBonemealTarget(
            LevelReader level, BlockPos pos, BlockState state, boolean clientSide) {
        return this.getAge(state) < this.getMaxAge();
    }

    @Override
    public void performBonemeal(
            ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        int age = Math.min(this.getMaxAge(), this.getAge(state) + Mth.nextInt(random, 2, 5));
        level.setBlock(pos, this.getStateForAge(age), 2);
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        BlockPos fruitPos = pos.above();
        BlockState fruitState = level.getBlockState(fruitPos);
        if (this.isMaxAge(state)
                && (fruitState.isAir() || fruitState.is(CCBlocks.LOLLIPOP_BLOCK.get()))) {
            if (level instanceof ServerLevel serverLevel) {
                BlockState harvestState = CCBlocks.LOLLIPOP_BLOCK.get().defaultBlockState();

                for (ItemStack drop :
                        Block.getDrops(
                                harvestState,
                                serverLevel,
                                fruitPos,
                                null,
                                player,
                                player.getItemInHand(hand))) {
                    popResource(serverLevel, fruitPos, drop);
                }

                if (fruitState.is(CCBlocks.LOLLIPOP_BLOCK.get())) {
                    serverLevel.setBlock(fruitPos, Blocks.AIR.defaultBlockState(), 35);
                }

                serverLevel.setBlock(pos, this.getStateForAge(0), 3);
                serverLevel.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                serverLevel.playSound(
                        null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 0.8F, 1.0F);
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        } else {
            return super.use(state, level, pos, player, hand, hit);
        }
    }
}
