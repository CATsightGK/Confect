package io.github.catsightgk.confect.block;

import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class DungeonLockBlock extends Block {
    private final DungeonLockBlock.Kind kind;

    public DungeonLockBlock(DungeonLockBlock.Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (!this.isMatchingKey(stack)) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        } else if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        } else {
            if (this.kind == DungeonLockBlock.Kind.JELLY_BOSS
                    && player instanceof ServerPlayer serverPlayer) {
                DungeonTeleporterBlock.markJellyCompletedFromBossLock(serverPlayer);
            }

            removeLockBlocks(level, pos);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }

            level.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, 0.8F);
            return InteractionResult.CONSUME;
        }
    }

    private boolean isMatchingKey(ItemStack stack) {
        Item item =
                switch (this.kind) {
                    case JELLY_SENTRY -> (Item) CCItems.JELLY_SENTRY_KEY.get();
                    case JELLY_BOSS -> (Item) CCItems.JELLY_BOSS_KEY.get();
                    case SUGUARD_SENTRY -> (Item) CCItems.SUGUARD_SENTRY_KEY.get();
                    case SUGUARD_BOSS -> (Item) CCItems.SUGUARD_BOSS_KEY.get();
                };
        return stack.is(item);
    }

    private static void removeLockBlocks(Level level, BlockPos pos) {
        for (int dy = -2; dy <= 2; dy++) {
            BlockPos lockPos = pos.offset(0, dy, 0);
            if (level.getBlockState(lockPos).getBlock() instanceof DungeonLockBlock) {
                level.setBlock(lockPos, Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }

    public static enum Kind {
        JELLY_SENTRY,
        JELLY_BOSS,
        SUGUARD_SENTRY,
        SUGUARD_BOSS;
    }
}
