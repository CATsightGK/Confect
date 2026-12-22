package io.github.catsightgk.confect.event;

import io.github.catsightgk.confect.Confect;
import io.github.catsightgk.confect.item.ForkItem;
import io.github.catsightgk.confect.registry.CCItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(modid = Confect.MODID, bus = Bus.FORGE)
public final class ForkInteractionEvents {
    private static final String BLOCK_ENTITY_ARMED = "confect.fork_block_entity_armed";
    private static final String BLOCK_ENTITY_POS = "confect.fork_block_entity_pos";
    private static final String BLOCK_ENTITY_DIMENSION = "confect.fork_block_entity_dimension";
    private static final String BLOCK_ENTITY_EXPIRES = "confect.fork_block_entity_expires";
    private static final int BLOCK_ENTITY_ARM_TICKS = 600;

    private ForkInteractionEvents() {}

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClickBlock(RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (stack.is(CCItems.FORK.get())) {
            Player player = event.getEntity();
            BlockState state = event.getLevel().getBlockState(event.getPos());
            BlockEntity blockEntity = event.getLevel().getBlockEntity(event.getPos());
            if (blockEntity != null) {
                if (!player.isShiftKeyDown()) {
                    clearBlockEntityTarget(player, event.getLevel());
                } else if (isArmedFor(player, event.getLevel(), event.getPos().asLong())) {
                    clearBlockEntityTarget(player, event.getLevel());
                    if (ForkItem.beginForkingBlock(
                            stack,
                            event.getLevel(),
                            event.getPos(),
                            player,
                            event.getHand(),
                            state)) {
                        event.setCanceled(true);
                        event.setCancellationResult(
                                InteractionResult.sidedSuccess(event.getLevel().isClientSide));
                    }
                } else {
                    armBlockEntityTarget(player, event.getLevel(), event.getPos().asLong());
                    event.setUseBlock(Result.ALLOW);
                    event.setUseItem(Result.DENY);
                }
            } else {
                clearBlockEntityTarget(player, event.getLevel());
                if (state.getBlock() instanceof DoorBlock
                        || state.getBlock() instanceof TrapDoorBlock) {
                    if (ForkItem.beginForkingBlock(
                            stack,
                            event.getLevel(),
                            event.getPos(),
                            player,
                            event.getHand(),
                            state)) {
                        event.setCanceled(true);
                        event.setCancellationResult(
                                InteractionResult.sidedSuccess(event.getLevel().isClientSide));
                    }
                }
            }
        }
    }

    private static void armBlockEntityTarget(Player player, Level level, long pos) {
        CompoundTag data = player.getPersistentData();
        data.putBoolean(sideKey("confect.fork_block_entity_armed", level), true);
        data.putLong(sideKey("confect.fork_block_entity_pos", level), pos);
        data.putString(
                sideKey("confect.fork_block_entity_dimension", level),
                level.dimension().location().toString());
        data.putLong(
                sideKey("confect.fork_block_entity_expires", level), level.getGameTime() + 600L);
    }

    private static boolean isArmedFor(Player player, Level level, long pos) {
        CompoundTag data = player.getPersistentData();
        ResourceLocation dimension =
                ResourceLocation.tryParse(
                        data.getString(sideKey("confect.fork_block_entity_dimension", level)));
        return data.getBoolean(sideKey("confect.fork_block_entity_armed", level))
                && data.getLong(sideKey("confect.fork_block_entity_pos", level)) == pos
                && level.getGameTime()
                        <= data.getLong(sideKey("confect.fork_block_entity_expires", level))
                && level.dimension().location().equals(dimension);
    }

    private static void clearBlockEntityTarget(Player player, Level level) {
        CompoundTag data = player.getPersistentData();
        data.remove(sideKey("confect.fork_block_entity_armed", level));
        data.remove(sideKey("confect.fork_block_entity_pos", level));
        data.remove(sideKey("confect.fork_block_entity_dimension", level));
        data.remove(sideKey("confect.fork_block_entity_expires", level));
    }

    private static String sideKey(String key, Level level) {
        return key + (level.isClientSide ? ".client" : ".server");
    }
}
