package io.github.catsightgk.confect.block;

import io.github.catsightgk.confect.entity.projectile.GummyBallEntity;
import io.github.catsightgk.confect.registry.CCEntityTypes;
import io.github.catsightgk.confect.registry.CCItems;
import io.github.catsightgk.confect.util.EmblemHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ChewingGumBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0);

    public ChewingGumBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!isChewingGumNative(entity)) {
            if (!(entity instanceof Player player
                    && EmblemHelper.has(player, CCItems.CHEWING_GUM_EMBLEM.get()))) {
                Vec3 movement = entity.getDeltaMovement();
                entity.setDeltaMovement(movement.x * 0.2, 0.0, movement.z * 0.2);
            }
        }
    }

    public static boolean isChewingGumNative(Entity entity) {
        return entity.getType() == CCEntityTypes.BEETLE.get()
                || entity.getType() == CCEntityTypes.BOSS_BEETLE.get()
                || entity.getType() == CCEntityTypes.KING_BEETLE.get()
                || entity instanceof GummyBallEntity ball && ball.isBossBeetleProjectile();
    }
}
