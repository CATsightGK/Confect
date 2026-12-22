package io.github.catsightgk.confect.block;

import io.github.catsightgk.confect.block.entity.LicoriceFurnaceBlockEntity;
import io.github.catsightgk.confect.registry.CCBlockEntities;
import io.github.catsightgk.confect.registry.CCBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;

public class LicoriceFurnaceBlock extends FacingModelBlock implements EntityBlock {
    public static final BooleanProperty LIT = AbstractFurnaceBlock.LIT;
    private final boolean lit;

    public LicoriceFurnaceBlock(boolean lit, Properties properties) {
        super(properties);
        this.lit = lit;
        this.registerDefaultState(
                this.defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, lit));
    }

    public boolean isLit() {
        return this.lit;
    }

    public static void setLit(Level level, BlockPos pos, BlockState state, boolean lit) {
        BlockState newState =
                (lit ? CCBlocks.LICORICE_FURNACE_ON.get() : CCBlocks.LICORICE_FURNACE.get())
                        .defaultBlockState()
                        .setValue(FACING, state.getValue(FACING))
                        .setValue(LIT, lit);
        level.setBlock(pos, newState, 3);
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        if (!level.isClientSide && !player.isShiftKeyDown()) {
            if (level.getBlockEntity(pos) instanceof LicoriceFurnaceBlockEntity blockEntity
                    && player instanceof ServerPlayer serverPlayer) {
                NetworkHooks.openScreen(serverPlayer, blockEntity, pos);
            }

            return InteractionResult.CONSUME;
        } else {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    @Override
    public void onRemove(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState newState,
            boolean movedByPiston) {
        if (!newState.is(CCBlocks.LICORICE_FURNACE.get())
                && !newState.is(CCBlocks.LICORICE_FURNACE_ON.get())) {
            if (!state.is(newState.getBlock())
                    && level.getBlockEntity(pos)
                            instanceof LicoriceFurnaceBlockEntity blockEntity) {
                Containers.dropContents(level, pos, blockEntity);
                level.updateNeighbourForOutputSignal(pos, this);
            }

            super.onRemove(state, level, pos, newState, movedByPiston);
        }
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LicoriceFurnaceBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide
                ? null
                : createTicker(
                        type,
                        CCBlockEntities.LICORICE_FURNACE.get(),
                        LicoriceFurnaceBlockEntity::serverTick);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (this.lit && random.nextInt(6) == 0) {
            Direction direction = state.getValue(FACING);
            double x = pos.getX() + 0.5;
            double y = pos.getY() + random.nextDouble() * 6.0 / 16.0;
            double z = pos.getZ() + 0.5;
            double side = 0.52;
            double spread = random.nextDouble() * 0.6 - 0.3;
            level.addParticle(
                    ParticleTypes.SMOKE,
                    x
                            + direction.getStepX() * side
                            + (direction.getAxis() == Axis.Z ? spread : 0.0),
                    y,
                    z
                            + direction.getStepZ() * side
                            + (direction.getAxis() == Axis.X ? spread : 0.0),
                    0.0,
                    0.0,
                    0.0);
        }
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    @SuppressWarnings("unchecked")
    private static <E extends BlockEntity, A extends BlockEntity> BlockEntityTicker<A> createTicker(
            BlockEntityType<A> actualType,
            BlockEntityType<E> expectedType,
            BlockEntityTicker<? super E> ticker) {
        return expectedType == actualType ? (BlockEntityTicker<A>) ticker : null;
    }
}
