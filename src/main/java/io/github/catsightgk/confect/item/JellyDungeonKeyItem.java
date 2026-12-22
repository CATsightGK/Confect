package io.github.catsightgk.confect.item;

import io.github.catsightgk.confect.block.DungeonTeleporterBlock;
import io.github.catsightgk.confect.world.CCDimensions;
import io.github.catsightgk.confect.world.dungeon.DungeonProgressData;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class JellyDungeonKeyItem extends Item {
    private static final String OWNER_TAG = "ConfectDungeonKeyOwner";
    private static final String INSTANCE_TAG = "ConfectDungeonKeyInstance";
    private static final String COMPLETIONS_TAG = "ConfectDungeonKeyCompletions";
    private static final String ACTIVE_TAG = "ConfectDungeonKeyActive";
    private static final String EXHAUSTED_TAG = "ConfectDungeonKeyExhausted";
    private static final String PORTAL_PLACED_TAG = "ConfectDungeonKeyPortalPlaced";
    private final DungeonTeleporterBlock.DungeonKind kind;

    public JellyDungeonKeyItem(Properties properties) {
        this(properties, false);
    }

    public JellyDungeonKeyItem(Properties properties, boolean suguardDungeon) {
        super(properties);
        this.kind =
                suguardDungeon
                        ? DungeonTeleporterBlock.DungeonKind.SUGUARD
                        : DungeonTeleporterBlock.DungeonKind.JELLY;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (context.getClickedFace() == Direction.UP && context.getPlayer() != null) {
            BlockPos supportPos = context.getClickedPos();
            if (!level.getBlockState(supportPos).isCollisionShapeFullBlock(level, supportPos)) {
                return InteractionResult.FAIL;
            } else {
                BlockPos pos = supportPos.above();
                BlockState replaced = level.getBlockState(pos);
                if (!replaced.canBeReplaced()) {
                    return InteractionResult.FAIL;
                } else if (level.isClientSide) {
                    return InteractionResult.SUCCESS;
                } else if (context.getPlayer() instanceof ServerPlayer player
                        && level instanceof ServerLevel serverLevel) {
                    ItemStack keyStack = context.getItemInHand();
                    this.refreshState(keyStack, player);
                    CompoundTag tag = keyStack.getOrCreateTag();
                    if (tag.getBoolean("ConfectDungeonKeyExhausted")) {
                        player.displayClientMessage(
                                Component.translatable("message.confect.dungeon.key_exhausted"),
                                true);
                        return InteractionResult.FAIL;
                    } else {
                        ServerLevel dungeonLevel =
                                player.server.getLevel(
                                        this.kind == DungeonTeleporterBlock.DungeonKind.JELLY
                                                ? CCDimensions.JELLY_DUNGEON
                                                : CCDimensions.SUGUARD_DUNGEON);
                        if (dungeonLevel == null) {
                            return InteractionResult.FAIL;
                        } else {
                            DungeonProgressData data = DungeonProgressData.get(player.server);
                            DungeonProgressData.Instance active =
                                    data.getActive(player.getUUID(), this.kind);
                            boolean bound = tag.contains("ConfectDungeonKeyInstance");
                            if (bound
                                    && (tag.hasUUID("ConfectDungeonKeyOwner")
                                                    && !tag.getUUID("ConfectDungeonKeyOwner")
                                                            .equals(player.getUUID())
                                            || active == null
                                            || active.id()
                                                    != tag.getLong("ConfectDungeonKeyInstance"))) {
                                tag.putBoolean("ConfectDungeonKeyExhausted", true);
                                player.displayClientMessage(
                                        Component.translatable(
                                                "message.confect.dungeon.key_exhausted"),
                                        true);
                                return InteractionResult.FAIL;
                            } else if (active != null
                                    && data.hasLiveEntrancePortal(
                                            player.server,
                                            player.getUUID(),
                                            this.kind,
                                            active.id())) {
                                tag.putBoolean("ConfectDungeonKeyPortalPlaced", true);
                                player.displayClientMessage(
                                        Component.translatable(
                                                "message.confect.dungeon.portal_already_open"),
                                        true);
                                return InteractionResult.FAIL;
                            } else {
                                DungeonProgressData.Instance instance =
                                        active == null
                                                ? data.getOrCreate(player, this.kind)
                                                : active;
                                if (!level.setBlock(
                                        pos,
                                        DungeonTeleporterBlock.state(
                                                this.kind, DungeonTeleporterBlock.PortalRole.ENTRY),
                                        3)) {
                                    return InteractionResult.FAIL;
                                } else {
                                    bind(
                                            keyStack,
                                            player,
                                            instance,
                                            data.getCompletionCount(player.getUUID(), this.kind),
                                            true);
                                    data.registerPortal(
                                            serverLevel,
                                            pos,
                                            player.getUUID(),
                                            this.kind,
                                            instance.id());
                                    level.playSound(
                                            null,
                                            pos,
                                            SoundEvents.PORTAL_TRIGGER,
                                            SoundSource.BLOCKS,
                                            1.0F,
                                            1.25F);
                                    player.displayClientMessage(
                                            Component.translatable(
                                                    "message.confect.dungeon.portal_opened"),
                                            true);
                                    return InteractionResult.CONSUME;
                                }
                            }
                        }
                    }
                } else {
                    return InteractionResult.FAIL;
                }
            }
        } else {
            return InteractionResult.FAIL;
        }
    }

    public boolean recoverPortal(
            ItemStack stack, ServerPlayer player, DungeonProgressData.PortalRecord portal) {
        if (portal.kind() == this.kind && portal.owner().equals(player.getUUID())) {
            DungeonProgressData data = DungeonProgressData.get(player.server);
            DungeonProgressData.Instance active = data.getActive(player.getUUID(), this.kind);
            if (active != null && active.id() == portal.instanceId()) {
                bind(
                        stack,
                        player,
                        active,
                        data.getCompletionCount(player.getUUID(), this.kind),
                        false);
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public boolean matchesDungeon(DungeonTeleporterBlock.DungeonKind dungeonKind) {
        return this.kind == dungeonKind;
    }

    @Override
    public void inventoryTick(
            ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (!level.isClientSide
                && entity instanceof ServerPlayer player
                && player.tickCount % 10 == 0) {
            this.refreshState(stack, player);
        }
    }

    private void refreshState(ItemStack stack, ServerPlayer player) {
        DungeonProgressData data = DungeonProgressData.get(player.server);
        CompoundTag tag = stack.getOrCreateTag();
        DungeonProgressData.Instance active = data.getActive(player.getUUID(), this.kind);
        boolean bound = tag.contains("ConfectDungeonKeyInstance");
        boolean exhausted =
                bound
                        && (active == null
                                || active.id() != tag.getLong("ConfectDungeonKeyInstance"));
        boolean portalPlaced =
                bound
                        && !exhausted
                        && data.hasLiveEntrancePortal(
                                player.server,
                                player.getUUID(),
                                this.kind,
                                tag.getLong("ConfectDungeonKeyInstance"));
        tag.putInt(
                "ConfectDungeonKeyCompletions",
                data.getCompletionCount(player.getUUID(), this.kind));
        tag.putBoolean("ConfectDungeonKeyActive", bound && !exhausted);
        tag.putBoolean("ConfectDungeonKeyExhausted", exhausted);
        tag.putBoolean("ConfectDungeonKeyPortalPlaced", portalPlaced);
    }

    private static void bind(
            ItemStack stack,
            ServerPlayer player,
            DungeonProgressData.Instance instance,
            int completions,
            boolean portalPlaced) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putUUID("ConfectDungeonKeyOwner", player.getUUID());
        tag.putLong("ConfectDungeonKeyInstance", instance.id());
        tag.putInt("ConfectDungeonKeyCompletions", completions);
        tag.putBoolean("ConfectDungeonKeyActive", true);
        tag.putBoolean("ConfectDungeonKeyExhausted", false);
        tag.putBoolean("ConfectDungeonKeyPortalPlaced", portalPlaced);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return false;
    }

    @Override
    public void appendHoverText(
            ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag tag = stack.getTag();
        int completions = tag == null ? 0 : tag.getInt("ConfectDungeonKeyCompletions");
        tooltip.add(
                Component.translatable(
                                "tooltip.confect.dungeon_key.progress."
                                        + this.kind.getSerializedName(),
                                completions)
                        .withStyle(ChatFormatting.GRAY));
        if (tag != null && tag.getBoolean("ConfectDungeonKeyExhausted")) {
            tooltip.add(
                    Component.translatable("tooltip.confect.dungeon_key.exhausted")
                            .withStyle(ChatFormatting.RED));
        } else if (tag != null
                && tag.getBoolean("ConfectDungeonKeyActive")
                && tag.getBoolean("ConfectDungeonKeyPortalPlaced")) {
            tooltip.add(
                    Component.translatable("tooltip.confect.dungeon_key.active")
                            .withStyle(ChatFormatting.YELLOW));
        } else if (tag != null && tag.getBoolean("ConfectDungeonKeyActive")) {
            tooltip.add(
                    Component.translatable("tooltip.confect.dungeon_key.charged")
                            .withStyle(ChatFormatting.GREEN));
        }
    }
}
