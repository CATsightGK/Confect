package io.github.catsightgk.confect.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class WaffleConeBlock extends Block {
    private static final VoxelShape TRAY_BASE =
            Shapes.or(box(1, 0, 1, 15, 3, 15), box(0, 3, 0, 16, 4, 16));
    private static final VoxelShape NORTH_RIM = box(0, 4, 0, 16, 6, 2);
    private static final VoxelShape EAST_RIM = box(14, 4, 2, 16, 6, 14);
    private static final VoxelShape SOUTH_RIM = box(0, 4, 14, 16, 6, 16);
    private static final VoxelShape WEST_RIM = box(0, 4, 2, 2, 6, 14);

    private final boolean withStem;

    public WaffleConeBlock(Properties properties, boolean withStem) {
        super(properties);
        this.withStem = withStem;
    }

    @Override
    public VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape tray = Shapes.or(TRAY_BASE, NORTH_RIM, EAST_RIM, SOUTH_RIM, WEST_RIM);
        if (!withStem) return tray;

        VoxelShape stem = box(3, 0, 3, 13, 10, 13);
        return Shapes.or(stem, tray.move(0, 10.0 / 16, 0));
    }
}
