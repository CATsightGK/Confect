package io.github.catsightgk.confect.entity.projectile;

import io.github.catsightgk.confect.registry.CCEntityTypes;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

public class ThrownForkBlockEntity extends ThrowableProjectile {
    private static final float ENTITY_HIT_DAMAGE = 4.0F;
    private static final EntityDataAccessor<BlockState> BLOCK_STATE =
            SynchedEntityData.defineId(
                    ThrownForkBlockEntity.class, EntityDataSerializers.BLOCK_STATE);
    private static final EntityDataAccessor<Boolean> SHATTERS_ON_IMPACT =
            SynchedEntityData.defineId(ThrownForkBlockEntity.class, EntityDataSerializers.BOOLEAN);

    public ThrownForkBlockEntity(
            EntityType<? extends ThrownForkBlockEntity> entityType, Level level) {
        super(entityType, level);
    }

    public ThrownForkBlockEntity(Level level, LivingEntity owner, BlockState state) {
        this(level, owner, state, false);
    }

    public ThrownForkBlockEntity(
            Level level, LivingEntity owner, BlockState state, boolean shattersOnImpact) {
        super(CCEntityTypes.THROWN_FORK_BLOCK.get(), owner, level);
        this.setBlockState(state);
        this.entityData.set(SHATTERS_ON_IMPACT, shattersOnImpact);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(BLOCK_STATE, Blocks.AIR.defaultBlockState());
        this.entityData.define(SHATTERS_ON_IMPACT, false);
    }

    public BlockState getBlockState() {
        return this.entityData.get(BLOCK_STATE);
    }

    private void setBlockState(BlockState state) {
        this.entityData.set(BLOCK_STATE, state);
    }

    @Override
    protected float getGravity() {
        return 0.02F;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.tickCount > 100) {
            this.shatter();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hitResult) {
        if (!this.level().isClientSide) {
            BlockState state = this.getBlockState();
            if (!this.entityData.get(SHATTERS_ON_IMPACT)
                    && !(state.getBlock() instanceof BushBlock)
                    && this.placeBlock(state, hitResult)) {
                this.discard();
            } else {
                this.shatter();
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        if (!this.level().isClientSide) {
            hitResult.getEntity().hurt(this.damageSources().thrown(this, this.getOwner()), 4.0F);
            this.shatter();
        }
    }

    private boolean placeBlock(BlockState state, BlockHitResult hitResult) {
        if (state.getBlock().asItem() instanceof BlockItem blockItem
                && this.getOwner() instanceof Player player) {
            ItemStack blockStack = new ItemStack(blockItem);
            BlockPlaceContext context =
                    new BlockPlaceContext(
                            this.level(), player, InteractionHand.MAIN_HAND, blockStack, hitResult);
            InteractionResult result = blockItem.place(context);
            return result.consumesAction();
        } else {
            return false;
        }
    }

    private void shatter() {
        BlockState state = this.getBlockState();
        if (this.level() instanceof ServerLevel serverLevel && !state.isAir()) {
            serverLevel.sendParticles(
                    new BlockParticleOption(ParticleTypes.BLOCK, state),
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    28,
                    0.28,
                    0.28,
                    0.28,
                    0.08);
            this.level()
                    .playSound(
                            null,
                            this.blockPosition(),
                            state.getSoundType(this.level(), this.blockPosition(), this)
                                    .getBreakSound(),
                            SoundSource.BLOCKS,
                            0.8F,
                            1.1F);
        }

        this.discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("BlockState", NbtUtils.writeBlockState(this.getBlockState()));
        tag.putBoolean("ShattersOnImpact", this.entityData.get(SHATTERS_ON_IMPACT));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("BlockState", 10)) {
            this.setBlockState(
                    NbtUtils.readBlockState(
                            BuiltInRegistries.BLOCK.asLookup(), tag.getCompound("BlockState")));
        }

        this.entityData.set(SHATTERS_ON_IMPACT, tag.getBoolean("ShattersOnImpact"));
    }
}
