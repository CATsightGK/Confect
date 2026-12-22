package io.github.catsightgk.confect.block;

import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WaterlilyBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CandyWaterlilyBlock extends WaterlilyBlock {
    private static final VoxelShape LILY_SHAPE = box(1.0, 0.0, 1.0, 15.0, 1.5, 15.0);
    private final boolean flower;

    public CandyWaterlilyBlock(boolean flower, Properties properties) {
        super(properties);
        this.flower = flower;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return !this.flower;
    }

    @Override
    public VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return LILY_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return LILY_SHAPE;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!this.flower
                && level.getRawBrightness(pos.above(), 0) >= 9
                && random.nextInt(80) == 0
                && !hasFlowerInChunk(level, pos)) {
            level.setBlock(pos, CCBlocks.MARSHMALLOW_FLOWER_BLOCK.get().defaultBlockState(), 2);
        }
    }

    private static boolean hasFlowerInChunk(ServerLevel level, BlockPos pos) {
        ChunkPos chunkPos = new ChunkPos(pos);
        MutableBlockPos cursor = new MutableBlockPos();
        int minY = Math.max(level.getMinBuildHeight(), pos.getY() - 2);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, pos.getY() + 2);

        for (int x = chunkPos.getMinBlockX(); x <= chunkPos.getMaxBlockX(); x++) {
            for (int z = chunkPos.getMinBlockZ(); z <= chunkPos.getMaxBlockZ(); z++) {
                for (int y = minY; y <= maxY; y++) {
                    if (level.getBlockState(cursor.set(x, y, z))
                            .is(CCBlocks.MARSHMALLOW_FLOWER_BLOCK.get())) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        if (!this.flower) {
            return InteractionResult.PASS;
        } else {
            if (!level.isClientSide) {
                level.setBlock(pos, CCBlocks.MARSHMALLOW_SLICE.get().defaultBlockState(), 2);
                popResource(level, pos, new ItemStack(CCItems.MARSHMALLOW_FLOWER.get()));
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }
}
