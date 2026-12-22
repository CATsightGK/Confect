package io.github.catsightgk.confect.block.entity;

import io.github.catsightgk.confect.entity.BasicCandyZombieEntity;
import io.github.catsightgk.confect.registry.CCBlockEntities;
import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class DragonEggBlockEntity extends BlockEntity {
    private static final int HATCH_TICKS = 300;
    private static final int SPAWN_DELAY_TICKS = 50;
    private int timeLeft = -1;

    public DragonEggBlockEntity(BlockPos pos, BlockState state) {
        super(CCBlockEntities.DRAGON_EGG.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, DragonEggBlockEntity egg) {
        if (egg.timeLeft < 0) {
            egg.timeLeft = 300;
            egg.setChanged();
        } else if (egg.timeLeft > 300) {
            egg.timeLeft = 300;
            egg.setChanged();
        }

        if (hasSugarEssenceRing(level, pos) || egg.timeLeft <= 50) {
            egg.timeLeft--;
            egg.setChanged();
            if (!level.isClientSide
                    && egg.timeLeft == 50
                    && level instanceof ServerLevel serverLevel) {
                spawnHatchedEntity(serverLevel, pos, state);
            }

            if (!level.isClientSide && egg.timeLeft <= 0) {
                level.removeBlock(pos, false);
                convertSugarEssenceRing(level, pos);
            }
        }
    }

    private static void spawnHatchedEntity(ServerLevel level, BlockPos pos, BlockState state) {
        BasicCandyZombieEntity entity =
                state.is(CCBlocks.BEETLE_EGG_BLOCK.get())
                        ? CCEntityTypes.KING_BEETLE.get().create(level)
                        : CCEntityTypes.DRAGON.get().create(level);
        if (entity != null) {
            entity.moveTo(
                    pos.getX() + 0.5,
                    pos.getY() + 1.0,
                    pos.getZ() + 0.5,
                    level.getRandom().nextFloat() * 360.0F,
                    0.0F);
            level.addFreshEntity(entity);
            if (entity.getType() == CCEntityTypes.KING_BEETLE.get()) {
                entity.spawnAtLocation(new ItemStack(CCItems.CHEWING_GUM_EMBLEM.get()), 0.5F);
            }
        }
    }

    public static boolean hasSugarEssenceRing(BlockGetter level, BlockPos pos) {
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if ((Math.abs(x) == 2 || Math.abs(z) == 2)
                        && !level.getBlockState(pos.offset(x, 0, z))
                                .is(CCBlocks.SUGAR_ESSENCE_FLOWER.get())) {
                    return false;
                }
            }
        }

        return true;
    }

    private static void convertSugarEssenceRing(Level level, BlockPos pos) {
        BlockState replacement = CCBlocks.FRAISE_TAGADA_FLOWER.get().defaultBlockState();

        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (Math.abs(x) == 2 || Math.abs(z) == 2) {
                    BlockPos flowerPos = pos.offset(x, 0, z);
                    if (level.getBlockState(flowerPos).is(CCBlocks.SUGAR_ESSENCE_FLOWER.get())) {
                        level.setBlock(flowerPos, replacement, 2);
                    }
                }
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("hatch", this.timeLeft);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.timeLeft = tag.contains("hatch") ? tag.getInt("hatch") : -1;
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        this.saveAdditional(tag);
        return tag;
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
