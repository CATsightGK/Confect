package io.github.catsightgk.confect.block;

import io.github.catsightgk.confect.item.JellyDungeonKeyItem;
import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.world.CCDimensions;
import io.github.catsightgk.confect.world.dungeon.DungeonProgressData;
import io.github.catsightgk.confect.world.dungeon.DungeonResetManager;
import io.github.catsightgk.confect.world.levelgen.feature.JellyDungeonFeature;
import io.github.catsightgk.confect.world.levelgen.feature.SuguardDungeonFeature;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DungeonTeleporterBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(3.2, 0.0, 3.2, 12.8, 0.96, 12.8);
    public static final EnumProperty<DungeonTeleporterBlock.DungeonKind> DUNGEON =
            EnumProperty.create("dungeon", DungeonTeleporterBlock.DungeonKind.class);
    public static final EnumProperty<DungeonTeleporterBlock.PortalRole> ROLE =
            EnumProperty.create("role", DungeonTeleporterBlock.PortalRole.class);
    private static final String RETURN_DIM = "ConfectDungeonReturnDim";
    private static final String RETURN_X = "ConfectDungeonReturnX";
    private static final String RETURN_Y = "ConfectDungeonReturnY";
    private static final String RETURN_Z = "ConfectDungeonReturnZ";
    private static final String CURRENT_OWNER = "ConfectDungeonOwner";
    private static final String CURRENT_KIND = "ConfectDungeonKind";
    private static final String CURRENT_INSTANCE = "ConfectDungeonInstance";

    public DungeonTeleporterBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(
                this.stateDefinition
                        .any()
                        .setValue(DUNGEON, DungeonTeleporterBlock.DungeonKind.JELLY)
                        .setValue(ROLE, DungeonTeleporterBlock.PortalRole.ENTRY));
    }

    public static BlockState state(
            DungeonTeleporterBlock.DungeonKind kind, DungeonTeleporterBlock.PortalRole role) {
        return CCBlocks.BLOCK_TELEPORTER
                .get()
                .defaultBlockState()
                .setValue(DUNGEON, kind)
                .setValue(ROLE, role);
    }

    public static boolean isProtectedSupport(LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.above()).getBlock() instanceof DungeonTeleporterBlock;
    }

    public static void markSuguard(Level level, BlockPos pos) {
        if (!level.isClientSide) {
            level.setBlock(
                    pos,
                    level.getBlockState(pos)
                            .setValue(DUNGEON, DungeonTeleporterBlock.DungeonKind.SUGUARD),
                    3);
        }
    }

    public static void markJellyCompletedFromBossLock(ServerPlayer player) {
        if (player.level().dimension() == CCDimensions.JELLY_DUNGEON) {
            CompoundTag playerData = player.getPersistentData();
            if (playerData.hasUUID("ConfectDungeonOwner")
                    && DungeonTeleporterBlock.DungeonKind.JELLY
                            .getSerializedName()
                            .equals(playerData.getString("ConfectDungeonKind"))) {
                UUID owner = playerData.getUUID("ConfectDungeonOwner");
                long instanceId = playerData.getLong("ConfectDungeonInstance");
                DungeonProgressData data = DungeonProgressData.get(player.server);
                DungeonProgressData.Instance instance =
                        data.getActive(owner, DungeonTeleporterBlock.DungeonKind.JELLY);
                if (instance != null && instance.id() == instanceId && !instance.bossDefeated()) {
                    data.markCompleted(owner, DungeonTeleporterBlock.DungeonKind.JELLY, instanceId);
                }
            }
        }
    }

    @Override
    public VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isSolid();
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        if (!level.isClientSide
                && player instanceof ServerPlayer serverPlayer
                && level instanceof ServerLevel serverLevel) {
            if (!isDungeonLevel(level)
                    && state.getValue(ROLE) == DungeonTeleporterBlock.PortalRole.ENTRY) {
                ItemStack matchingKey = findMatchingKey(player, state.getValue(DUNGEON));
                if (!matchingKey.isEmpty()) {
                    JellyDungeonKeyItem key = (JellyDungeonKeyItem) matchingKey.getItem();
                    recoverEntrancePortal(state, serverLevel, pos, serverPlayer, matchingKey, key);
                    return InteractionResult.CONSUME;
                }
            }

            if (isDungeonLevel(level)) {
                useInsideDungeon(state, serverLevel, pos, serverPlayer);
            } else {
                useEntrancePortal(state, serverLevel, pos, serverPlayer);
            }

            return InteractionResult.CONSUME;
        } else {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    private static ItemStack findMatchingKey(
            Player player, DungeonTeleporterBlock.DungeonKind kind) {
        for (InteractionHand candidate : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(candidate);
            if (stack.getItem() instanceof JellyDungeonKeyItem key && key.matchesDungeon(kind)) {
                return stack;
            }
        }

        return ItemStack.EMPTY;
    }

    private static boolean recoverEntrancePortal(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            ServerPlayer player,
            ItemStack keyStack,
            JellyDungeonKeyItem key) {
        DungeonProgressData data = DungeonProgressData.get(player.server);
        DungeonProgressData.PortalRecord portal = data.getPortal(level, pos);
        if (portal != null
                && portal.kind() == state.getValue(DUNGEON)
                && key.recoverPortal(keyStack, player, portal)) {
            data.removePortal(level, pos);
            level.levelEvent(2001, pos, Block.getId(state));
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            level.playSound(
                    null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 0.9F, 1.35F);
            player.displayClientMessage(
                    Component.translatable("message.confect.dungeon.portal_recovered"), true);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void onRemove(
            BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock())
                && !level.isClientSide
                && level instanceof ServerLevel serverLevel) {
            DungeonProgressData.get(serverLevel.getServer()).removePortal(serverLevel, pos);
        }

        super.onRemove(state, level, pos, newState, moving);
    }

    private static void useEntrancePortal(
            BlockState state, ServerLevel level, BlockPos pos, ServerPlayer player) {
        DungeonProgressData data = DungeonProgressData.get(player.server);
        DungeonProgressData.PortalRecord portal = data.getPortal(level, pos);
        if (portal == null || portal.kind() != state.getValue(DUNGEON)) {
            shatterCompletedPortal(level, pos, player);
        } else if (!portal.owner().equals(player.getUUID())) {
            player.displayClientMessage(
                    Component.translatable("message.confect.dungeon.portal_not_owner"), true);
        } else {
            DungeonProgressData.Instance instance = data.getActive(portal.owner(), portal.kind());
            if (instance != null && instance.id() == portal.instanceId()) {
                enterDungeon(player, level, pos, portal.owner(), portal.kind(), instance, data);
            } else {
                data.removePortal(level, pos);
                shatterCompletedPortal(level, pos, player);
            }
        }
    }

    private static void useInsideDungeon(
            BlockState state, ServerLevel level, BlockPos pos, ServerPlayer player) {
        DungeonTeleporterBlock.DungeonKind kind = state.getValue(DUNGEON);
        CompoundTag playerData = player.getPersistentData();
        UUID owner =
                playerData.hasUUID("ConfectDungeonOwner")
                        ? playerData.getUUID("ConfectDungeonOwner")
                        : player.getUUID();
        long instanceId = playerData.getLong("ConfectDungeonInstance");
        DungeonProgressData data = DungeonProgressData.get(player.server);
        DungeonProgressData.Instance instance = data.getActive(owner, kind);
        if (instance != null && instance.id() == instanceId) {
            DungeonTeleporterBlock.PortalRole role = state.getValue(ROLE);
            if (role == DungeonTeleporterBlock.PortalRole.ENTRY) {
                returnFromDungeon(player);
            } else if (role == DungeonTeleporterBlock.PortalRole.RETURN) {
                teleportToDungeonEntry(player, level, kind, instance.origin());
            } else if (!instance.bossDefeated()) {
                player.displayClientMessage(
                        Component.translatable("message.confect.dungeon.not_complete"), true);
            } else {
                finishDungeon(level, player, owner, kind, instance, data);
            }
        } else {
            returnFromDungeon(player);
        }
    }

    private static void enterDungeon(
            ServerPlayer player,
            ServerLevel source,
            BlockPos sourcePos,
            UUID owner,
            DungeonTeleporterBlock.DungeonKind kind,
            DungeonProgressData.Instance instance,
            DungeonProgressData data) {
        ServerLevel target = player.server.getLevel(dimensionFor(kind));
        if (target != null) {
            CompoundTag playerData = player.getPersistentData();
            playerData.putString(
                    "ConfectDungeonReturnDim", source.dimension().location().toString());
            playerData.putInt("ConfectDungeonReturnX", sourcePos.getX());
            playerData.putInt("ConfectDungeonReturnY", sourcePos.getY());
            playerData.putInt("ConfectDungeonReturnZ", sourcePos.getZ());
            playerData.putUUID("ConfectDungeonOwner", owner);
            playerData.putString("ConfectDungeonKind", kind.getSerializedName());
            playerData.putLong("ConfectDungeonInstance", instance.id());
            source.playSound(
                    null,
                    player.blockPosition(),
                    SoundEvents.PORTAL_TRAVEL,
                    SoundSource.PLAYERS,
                    0.8F,
                    1.0F);
            if (!instance.generated()) {
                BlockPos origin = instance.origin();
                boolean recoveringInterruptedBuild = instance.generationStarted();
                if (!recoveringInterruptedBuild) {
                    data.markGenerationStarted(owner, kind, instance.id());
                }

                boolean started;
                if (kind == DungeonTeleporterBlock.DungeonKind.JELLY) {
                    started =
                            recoveringInterruptedBuild
                                    ? JellyDungeonFeature.beginPrepare(target, origin)
                                    : JellyDungeonFeature.beginGenerate(target, origin);
                } else {
                    started =
                            recoveringInterruptedBuild
                                    ? SuguardDungeonFeature.beginPrepare(target, origin)
                                    : SuguardDungeonFeature.beginGenerate(target, origin);
                }

                if (started) {
                    DungeonResetManager.onPrepared(
                            target, origin, () -> data.markGenerated(owner, kind, instance.id()));
                }

                player.displayClientMessage(Component.translatable("chat.generating"), true);
                DungeonResetManager.onPrepared(
                        target,
                        origin,
                        () -> {
                            if (player.server.getPlayerList().getPlayer(player.getUUID())
                                    == player) {
                                teleportToDungeonEntry(player, target, kind, origin);
                            }
                        });
            } else {
                teleportToDungeonEntry(player, target, kind, instance.origin());
            }
        }
    }

    private static void teleportToDungeonEntry(
            ServerPlayer player,
            ServerLevel target,
            DungeonTeleporterBlock.DungeonKind kind,
            BlockPos origin) {
        BlockPos entry = entryFor(kind, origin);
        player.setPortalCooldown(80);
        player.teleportTo(
                target,
                entry.getX() + 0.5,
                entry.getY(),
                entry.getZ() + 0.5,
                kind == DungeonTeleporterBlock.DungeonKind.JELLY ? -90.0F : player.getYRot(),
                0.0F);
        target.playSound(null, entry, SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.8F, 1.0F);
    }

    private static void finishDungeon(
            ServerLevel dungeonLevel,
            ServerPlayer player,
            UUID owner,
            DungeonTeleporterBlock.DungeonKind kind,
            DungeonProgressData.Instance instance,
            DungeonProgressData data) {
        long instanceId = instance.id();
        BlockPos origin = instance.origin();
        if (data.finish(owner, kind, instanceId)) {
            List<ServerPlayer> playersInside = new ArrayList<>();
            AABB bounds = bounds(kind, origin);

            for (ServerPlayer candidate : dungeonLevel.players()) {
                if (bounds.contains(candidate.position())) {
                    playersInside.add(candidate);
                }
            }

            for (ServerPlayer candidatex : playersInside) {
                returnAfterCompletion(candidatex);
                candidatex.displayClientMessage(
                        Component.translatable(
                                "message.confect.dungeon.finished." + kind.getSerializedName()),
                        false);
            }

            shatterLoadedEntrancePortals(player.server, data, owner, kind, instanceId);
            if (kind == DungeonTeleporterBlock.DungeonKind.JELLY) {
                JellyDungeonFeature.clearDungeonInstance(dungeonLevel, origin);
            } else {
                SuguardDungeonFeature.clearDungeonInstance(dungeonLevel, origin);
            }
        }
    }

    private static void shatterLoadedEntrancePortals(
            MinecraftServer server,
            DungeonProgressData data,
            UUID owner,
            DungeonTeleporterBlock.DungeonKind kind,
            long instanceId) {
        for (DungeonProgressData.LocatedPortal portal : data.getPortals(owner, kind, instanceId)) {
            ResourceLocation dimensionId = ResourceLocation.tryParse(portal.dimension());
            if (dimensionId != null) {
                ServerLevel level =
                        server.getLevel(ResourceKey.create(Registries.DIMENSION, dimensionId));
                if (level != null && level.hasChunkAt(portal.pos())) {
                    if (level.getBlockState(portal.pos()).getBlock()
                            instanceof DungeonTeleporterBlock) {
                        level.levelEvent(
                                2001, portal.pos(), Block.getId(level.getBlockState(portal.pos())));
                        level.setBlock(portal.pos(), Blocks.AIR.defaultBlockState(), 3);
                    }

                    data.removePortal(portal.dimension(), portal.pos());
                }
            }
        }
    }

    private static void shatterCompletedPortal(
            ServerLevel level, BlockPos pos, ServerPlayer player) {
        player.displayClientMessage(
                Component.translatable("message.confect.dungeon.already_completed"), true);
        level.levelEvent(2001, pos, Block.getId(level.getBlockState(pos)));
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
    }

    private static void returnFromDungeon(ServerPlayer player) {
        teleportOutOfDungeon(player, false);
    }

    private static void returnAfterCompletion(ServerPlayer player) {
        teleportOutOfDungeon(player, true);
    }

    private static void teleportOutOfDungeon(ServerPlayer player, boolean completed) {
        CompoundTag data = player.getPersistentData();
        ResourceLocation dimId =
                completed
                        ? Level.OVERWORLD.location()
                        : ResourceLocation.tryParse(data.getString("ConfectDungeonReturnDim"));
        ResourceKey<Level> returnKey =
                dimId == null
                        ? CCDimensions.CANDY_WORLD
                        : ResourceKey.create(Registries.DIMENSION, dimId);
        ServerLevel target = player.server.getLevel(returnKey);
        if (target == null) {
            target = player.server.getLevel(CCDimensions.CANDY_WORLD);
        }

        if (target == null) {
            target = player.server.getLevel(Level.OVERWORLD);
        }

        if (target != null) {
            int x =
                    !completed && data.contains("ConfectDungeonReturnX")
                            ? data.getInt("ConfectDungeonReturnX")
                            : target.getSharedSpawnPos().getX();
            int y =
                    !completed && data.contains("ConfectDungeonReturnY")
                            ? data.getInt("ConfectDungeonReturnY") + 1
                            : target.getSharedSpawnPos().getY();
            int z =
                    !completed && data.contains("ConfectDungeonReturnZ")
                            ? data.getInt("ConfectDungeonReturnZ")
                            : target.getSharedSpawnPos().getZ();
            y =
                    Math.max(
                            target.getMinBuildHeight() + 2,
                            Math.min(y, target.getMaxBuildHeight() - 2));
            player.setPortalCooldown(80);
            player.serverLevel()
                    .playSound(
                            null,
                            player.blockPosition(),
                            SoundEvents.PORTAL_TRAVEL,
                            SoundSource.PLAYERS,
                            0.8F,
                            1.0F);
            player.teleportTo(target, x + 0.5, y, z + 0.5, player.getYRot(), player.getXRot());
            target.playSound(
                    null,
                    new BlockPos(x, y, z),
                    SoundEvents.PORTAL_TRAVEL,
                    SoundSource.PLAYERS,
                    0.8F,
                    1.0F);
            data.remove("ConfectDungeonOwner");
            data.remove("ConfectDungeonKind");
            data.remove("ConfectDungeonInstance");
        }
    }

    private static BlockPos entryFor(DungeonTeleporterBlock.DungeonKind kind, BlockPos origin) {
        return kind == DungeonTeleporterBlock.DungeonKind.JELLY
                ? origin.offset(1, 1, 1)
                : origin.offset(0, 1, 0);
    }

    private static AABB bounds(DungeonTeleporterBlock.DungeonKind kind, BlockPos origin) {
        return kind == DungeonTeleporterBlock.DungeonKind.JELLY
                ? new AABB(origin.offset(-36, -7, -430), origin.offset(37, 57, 25))
                : new AABB(origin.offset(-132, -63, -160), origin.offset(65, 191, 161));
    }

    private static ResourceKey<Level> dimensionFor(DungeonTeleporterBlock.DungeonKind kind) {
        return kind == DungeonTeleporterBlock.DungeonKind.JELLY
                ? CCDimensions.JELLY_DUNGEON
                : CCDimensions.SUGUARD_DUNGEON;
    }

    private static boolean isDungeonLevel(Level level) {
        return level.dimension() == CCDimensions.JELLY_DUNGEON
                || level.dimension() == CCDimensions.SUGUARD_DUNGEON;
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        builder.add(DUNGEON, ROLE);
    }

    public static enum DungeonKind implements StringRepresentable {
        JELLY("jelly"),
        SUGUARD("suguard");

        private final String name;

        private DungeonKind(String name) {
            this.name = name;
        }

        public static DungeonTeleporterBlock.DungeonKind byName(String name) {
            return SUGUARD.name.equals(name) ? SUGUARD : JELLY;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public static enum PortalRole implements StringRepresentable {
        ENTRY("entry"),
        RETURN("return"),
        END("end");

        private final String name;

        private PortalRole(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
}
