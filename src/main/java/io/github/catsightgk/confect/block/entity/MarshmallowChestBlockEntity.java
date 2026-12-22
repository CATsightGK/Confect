package io.github.catsightgk.confect.block.entity;

import io.github.catsightgk.confect.block.MarshmallowChestBlock;
import io.github.catsightgk.confect.menu.MarshmallowChestMenu;
import io.github.catsightgk.confect.registry.CCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

public class MarshmallowChestBlockEntity extends RandomizableContainerBlockEntity {
    private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
    private int openCount;
    private float openness;
    private float oldOpenness;

    public MarshmallowChestBlockEntity(BlockPos pos, BlockState state) {
        super(CCBlockEntities.MARSHMALLOW_CHEST.get(), pos, state);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.confect." + this.theme().serializedName());
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new MarshmallowChestMenu(id, inventory, this, this.theme());
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public boolean stillValid(Player player) {
        return this.level != null
                && this.level.getBlockEntity(this.worldPosition) == this
                && player.distanceToSqr(
                                this.worldPosition.getX() + 0.5,
                                this.worldPosition.getY() + 0.5,
                                this.worldPosition.getZ() + 0.5)
                        <= 64.0;
    }

    @Override
    public void startOpen(Player player) {
        if (this.level != null && !player.isSpectator()) {
            this.unpackLootTable(player);
            if (this.openCount++ == 0 && this.shouldPlaySound()) {
                this.level.playSound(
                        null,
                        this.worldPosition,
                        SoundEvents.CHEST_OPEN,
                        SoundSource.BLOCKS,
                        0.5F,
                        this.level.random.nextFloat() * 0.1F + 0.9F);
            }

            this.level.blockEvent(
                    this.worldPosition, this.getBlockState().getBlock(), 1, this.openCount);
        }
    }

    @Override
    public void stopOpen(Player player) {
        if (this.level != null && !player.isSpectator()) {
            this.openCount = Math.max(0, this.openCount - 1);
            if (this.openCount == 0 && this.shouldPlaySound()) {
                this.level.playSound(
                        null,
                        this.worldPosition,
                        SoundEvents.CHEST_CLOSE,
                        SoundSource.BLOCKS,
                        0.5F,
                        this.level.random.nextFloat() * 0.1F + 0.9F);
            }

            this.level.blockEvent(
                    this.worldPosition, this.getBlockState().getBlock(), 1, this.openCount);
        }
    }

    @Override
    public boolean triggerEvent(int id, int data) {
        if (id == 1) {
            this.openCount = data;
            return true;
        } else {
            return super.triggerEvent(id, data);
        }
    }

    public float getOpenNess(float partialTick) {
        return Mth.lerp(partialTick, this.oldOpenness, this.openness);
    }

    public MarshmallowChestBlock.Theme theme() {
        return this.getBlockState().getBlock() instanceof MarshmallowChestBlock chest
                ? chest.theme()
                : MarshmallowChestBlock.Theme.NORMAL;
    }

    private boolean shouldPlaySound() {
        return !this.getBlockState().hasProperty(MarshmallowChestBlock.TYPE)
                || this.getBlockState().getValue(MarshmallowChestBlock.TYPE) != ChestType.RIGHT;
    }

    public static void lidAnimateTick(
            Level level, BlockPos pos, BlockState state, MarshmallowChestBlockEntity chest) {
        chest.oldOpenness = chest.openness;
        float target = chest.openCount > 0 ? 1.0F : 0.0F;
        chest.openness =
                Mth.clamp(chest.openness + Math.signum(target - chest.openness) * 0.1F, 0.0F, 1.0F);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        if (!this.tryLoadLootTable(tag)) {
            ContainerHelper.loadAllItems(tag, this.items);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!this.trySaveLootTable(tag)) {
            ContainerHelper.saveAllItems(tag, this.items);
        }
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }
}
