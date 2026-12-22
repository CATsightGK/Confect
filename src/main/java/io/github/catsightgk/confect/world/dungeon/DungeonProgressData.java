package io.github.catsightgk.confect.world.dungeon;

import io.github.catsightgk.confect.block.DungeonTeleporterBlock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;

public final class DungeonProgressData extends SavedData {
    private static final String DATA_NAME = "confect_dungeon_progress";
    private final Map<DungeonProgressData.ProgressKey, DungeonProgressData.Progress> progress =
            new HashMap<>();
    private final Map<DungeonProgressData.PortalKey, DungeonProgressData.PortalRecord> portals =
            new HashMap<>();
    private long nextInstanceId = 1L;

    public static DungeonProgressData get(MinecraftServer server) {
        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        if (overworld == null) {
            throw new IllegalStateException("Confect dungeon progress requires the overworld");
        } else {
            return overworld
                    .getDataStorage()
                    .computeIfAbsent(
                            DungeonProgressData::load,
                            DungeonProgressData::new,
                            "confect_dungeon_progress");
        }
    }

    private static DungeonProgressData load(CompoundTag tag) {
        DungeonProgressData data = new DungeonProgressData();
        data.nextInstanceId = Math.max(1L, tag.getLong("NextInstanceId"));

        for (Tag raw : tag.getList("Progress", 10)) {
            CompoundTag entry = (CompoundTag) raw;
            if (entry.hasUUID("Owner")) {
                DungeonTeleporterBlock.DungeonKind kind =
                        DungeonTeleporterBlock.DungeonKind.byName(entry.getString("Kind"));
                DungeonProgressData.Progress value =
                        new DungeonProgressData.Progress(entry.getInt("Completions"));
                if (entry.contains("Active", 10)) {
                    CompoundTag active = entry.getCompound("Active");
                    value.active =
                            new DungeonProgressData.Instance(
                                    active.getLong("Id"),
                                    BlockPos.of(active.getLong("Origin")),
                                    active.getBoolean("GenerationStarted")
                                            || active.getBoolean("Generated"),
                                    active.getBoolean("Generated"),
                                    active.getBoolean("BossDefeated"));
                }

                data.progress.put(
                        new DungeonProgressData.ProgressKey(entry.getUUID("Owner"), kind), value);
            }
        }

        for (Tag rawx : tag.getList("Portals", 10)) {
            CompoundTag entry = (CompoundTag) rawx;
            if (entry.hasUUID("Owner")) {
                DungeonProgressData.PortalKey key =
                        new DungeonProgressData.PortalKey(
                                entry.getString("Dimension"), entry.getLong("Pos"));
                DungeonProgressData.PortalRecord value =
                        new DungeonProgressData.PortalRecord(
                                entry.getUUID("Owner"),
                                DungeonTeleporterBlock.DungeonKind.byName(entry.getString("Kind")),
                                entry.getLong("Instance"));
                data.portals.put(key, value);
            }
        }

        return data;
    }

    public DungeonProgressData.Instance getOrCreate(
            ServerPlayer player, DungeonTeleporterBlock.DungeonKind kind) {
        DungeonProgressData.Progress value =
                this.progress.computeIfAbsent(
                        new DungeonProgressData.ProgressKey(player.getUUID(), kind),
                        key -> new DungeonProgressData.Progress(0));
        if (value.active != null) {
            return value.active;
        } else {
            BlockPos origin = this.randomOrigin(player.server, kind);
            value.active =
                    new DungeonProgressData.Instance(
                            this.nextInstanceId++, origin, false, false, false);
            this.setDirty();
            return value.active;
        }
    }

    @Nullable
    public DungeonProgressData.Instance getActive(
            UUID owner, DungeonTeleporterBlock.DungeonKind kind) {
        DungeonProgressData.Progress value =
                this.progress.get(new DungeonProgressData.ProgressKey(owner, kind));
        return value == null ? null : value.active;
    }

    public int getCompletionCount(UUID owner, DungeonTeleporterBlock.DungeonKind kind) {
        DungeonProgressData.Progress value =
                this.progress.get(new DungeonProgressData.ProgressKey(owner, kind));
        return value == null ? 0 : value.completions;
    }

    public boolean isActive(UUID owner, DungeonTeleporterBlock.DungeonKind kind, long instanceId) {
        DungeonProgressData.Instance active = this.getActive(owner, kind);
        return active != null && active.id == instanceId;
    }

    public void markGenerated(
            UUID owner, DungeonTeleporterBlock.DungeonKind kind, long instanceId) {
        DungeonProgressData.Instance active = this.getActive(owner, kind);
        if (active != null && active.id == instanceId && !active.generated) {
            active.generationStarted = true;
            active.generated = true;
            this.setDirty();
        }
    }

    public void markGenerationStarted(
            UUID owner, DungeonTeleporterBlock.DungeonKind kind, long instanceId) {
        DungeonProgressData.Instance active = this.getActive(owner, kind);
        if (active != null && active.id == instanceId && !active.generationStarted) {
            active.generationStarted = true;
            this.setDirty();
        }
    }

    public boolean markBossDefeated(DungeonTeleporterBlock.DungeonKind kind, BlockPos bossPos) {
        for (Entry<DungeonProgressData.ProgressKey, DungeonProgressData.Progress> entry :
                this.progress.entrySet()) {
            DungeonProgressData.Instance active = entry.getValue().active;
            if (entry.getKey().kind == kind
                    && active != null
                    && contains(kind, active.origin, bossPos)) {
                if (!active.bossDefeated) {
                    active.bossDefeated = true;
                    this.setDirty();
                }

                return true;
            }
        }

        return false;
    }

    public boolean markCompleted(
            UUID owner, DungeonTeleporterBlock.DungeonKind kind, long instanceId) {
        DungeonProgressData.Instance active = this.getActive(owner, kind);
        if (active != null && active.id == instanceId) {
            if (!active.bossDefeated) {
                active.bossDefeated = true;
                this.setDirty();
            }

            return true;
        } else {
            return false;
        }
    }

    public boolean finish(UUID owner, DungeonTeleporterBlock.DungeonKind kind, long instanceId) {
        DungeonProgressData.Progress value =
                this.progress.get(new DungeonProgressData.ProgressKey(owner, kind));
        if (value != null
                && value.active != null
                && value.active.id == instanceId
                && value.active.bossDefeated) {
            value.completions++;
            value.active = null;
            this.setDirty();
            return true;
        } else {
            return false;
        }
    }

    public void registerPortal(
            ServerLevel level,
            BlockPos pos,
            UUID owner,
            DungeonTeleporterBlock.DungeonKind kind,
            long instanceId) {
        this.portals.put(
                portalKey(level, pos),
                new DungeonProgressData.PortalRecord(owner, kind, instanceId));
        this.setDirty();
    }

    @Nullable
    public DungeonProgressData.PortalRecord getPortal(ServerLevel level, BlockPos pos) {
        return this.portals.get(portalKey(level, pos));
    }

    public void removePortal(ServerLevel level, BlockPos pos) {
        if (this.portals.remove(portalKey(level, pos)) != null) {
            this.setDirty();
        }
    }

    public List<DungeonProgressData.LocatedPortal> getPortals(
            UUID owner, DungeonTeleporterBlock.DungeonKind kind, long instanceId) {
        List<DungeonProgressData.LocatedPortal> result = new ArrayList<>();

        for (Entry<DungeonProgressData.PortalKey, DungeonProgressData.PortalRecord> entry :
                this.portals.entrySet()) {
            DungeonProgressData.PortalRecord record = entry.getValue();
            if (record.owner.equals(owner)
                    && record.kind == kind
                    && record.instanceId == instanceId) {
                result.add(
                        new DungeonProgressData.LocatedPortal(
                                entry.getKey().dimension, BlockPos.of(entry.getKey().pos)));
            }
        }

        return result;
    }

    public boolean hasLiveEntrancePortal(
            MinecraftServer server,
            UUID owner,
            DungeonTeleporterBlock.DungeonKind kind,
            long instanceId) {
        boolean removedStaleRecord = false;
        Iterator<Entry<DungeonProgressData.PortalKey, DungeonProgressData.PortalRecord>> iterator =
                this.portals.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry<DungeonProgressData.PortalKey, DungeonProgressData.PortalRecord> entry =
                    iterator.next();
            DungeonProgressData.PortalRecord record = entry.getValue();
            if (record.owner.equals(owner)
                    && record.kind == kind
                    && record.instanceId == instanceId) {
                ResourceLocation dimensionId = ResourceLocation.tryParse(entry.getKey().dimension);
                ServerLevel level =
                        dimensionId == null
                                ? null
                                : server.getLevel(
                                        ResourceKey.create(Registries.DIMENSION, dimensionId));
                BlockPos pos = BlockPos.of(entry.getKey().pos);
                if (level != null && !level.hasChunkAt(pos)) {
                    if (removedStaleRecord) {
                        this.setDirty();
                    }

                    return true;
                }

                if (level != null) {
                    BlockState state = level.getBlockState(pos);
                    if (state.getBlock() instanceof DungeonTeleporterBlock
                            && state.getValue(DungeonTeleporterBlock.DUNGEON) == kind
                            && state.getValue(DungeonTeleporterBlock.ROLE)
                                    == DungeonTeleporterBlock.PortalRole.ENTRY) {
                        if (removedStaleRecord) {
                            this.setDirty();
                        }

                        return true;
                    }
                }

                iterator.remove();
                removedStaleRecord = true;
            }
        }

        if (removedStaleRecord) {
            this.setDirty();
        }

        return false;
    }

    public void removePortal(String dimension, BlockPos pos) {
        if (this.portals.remove(new DungeonProgressData.PortalKey(dimension, pos.asLong()))
                != null) {
            this.setDirty();
        }
    }

    private BlockPos randomOrigin(MinecraftServer server, DungeonTeleporterBlock.DungeonKind kind) {
        int spacing = kind == DungeonTeleporterBlock.DungeonKind.JELLY ? 1024 : 768;

        for (int attempt = 0; attempt < 256; attempt++) {
            int x = (server.overworld().getRandom().nextInt(2001) - 1000) * spacing;
            int z = (server.overworld().getRandom().nextInt(2001) - 1000) * spacing;
            BlockPos candidate = new BlockPos(x, 64, z);
            if (!this.isOriginClaimed(kind, candidate)) {
                return candidate;
            }
        }

        return new BlockPos(
                (int) (this.nextInstanceId * spacing), 64, (int) (this.nextInstanceId * spacing));
    }

    private boolean isOriginClaimed(DungeonTeleporterBlock.DungeonKind kind, BlockPos origin) {
        for (Entry<DungeonProgressData.ProgressKey, DungeonProgressData.Progress> entry :
                this.progress.entrySet()) {
            DungeonProgressData.Instance active = entry.getValue().active;
            if (entry.getKey().kind == kind
                    && active != null
                    && active.origin.distSqr(origin) < 360000.0) {
                return true;
            }
        }

        return false;
    }

    public static boolean contains(
            DungeonTeleporterBlock.DungeonKind kind, BlockPos origin, BlockPos pos) {
        return kind == DungeonTeleporterBlock.DungeonKind.JELLY
                ? pos.getX() >= origin.getX() - 36
                        && pos.getX() <= origin.getX() + 36
                        && pos.getY() >= origin.getY() - 7
                        && pos.getY() <= origin.getY() + 56
                        && pos.getZ() >= origin.getZ() - 430
                        && pos.getZ() <= origin.getZ() + 24
                : pos.getX() >= origin.getX() - 132
                        && pos.getX() <= origin.getX() + 64
                        && pos.getY() >= origin.getY() - 63
                        && pos.getY() <= origin.getY() + 190
                        && pos.getZ() >= origin.getZ() - 160
                        && pos.getZ() <= origin.getZ() + 160;
    }

    private static DungeonProgressData.PortalKey portalKey(ServerLevel level, BlockPos pos) {
        return new DungeonProgressData.PortalKey(
                level.dimension().location().toString(), pos.asLong());
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putLong("NextInstanceId", this.nextInstanceId);
        ListTag progressList = new ListTag();

        for (Entry<DungeonProgressData.ProgressKey, DungeonProgressData.Progress> mapEntry :
                this.progress.entrySet()) {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Owner", mapEntry.getKey().owner);
            entry.putString("Kind", mapEntry.getKey().kind.getSerializedName());
            DungeonProgressData.Progress value = mapEntry.getValue();
            entry.putInt("Completions", value.completions);
            if (value.active != null) {
                CompoundTag active = new CompoundTag();
                active.putLong("Id", value.active.id);
                active.putLong("Origin", value.active.origin.asLong());
                active.putBoolean("GenerationStarted", value.active.generationStarted);
                active.putBoolean("Generated", value.active.generated);
                active.putBoolean("BossDefeated", value.active.bossDefeated);
                entry.put("Active", active);
            }

            progressList.add(entry);
        }

        tag.put("Progress", progressList);
        ListTag portalList = new ListTag();

        for (Entry<DungeonProgressData.PortalKey, DungeonProgressData.PortalRecord> mapEntry :
                this.portals.entrySet()) {
            CompoundTag entry = new CompoundTag();
            entry.putString("Dimension", mapEntry.getKey().dimension);
            entry.putLong("Pos", mapEntry.getKey().pos);
            DungeonProgressData.PortalRecord value = mapEntry.getValue();
            entry.putUUID("Owner", value.owner);
            entry.putString("Kind", value.kind.getSerializedName());
            entry.putLong("Instance", value.instanceId);
            portalList.add(entry);
        }

        tag.put("Portals", portalList);
        return tag;
    }

    public static final class Instance {
        private final long id;
        private final BlockPos origin;
        private boolean generationStarted;
        private boolean generated;
        private boolean bossDefeated;

        private Instance(
                long id,
                BlockPos origin,
                boolean generationStarted,
                boolean generated,
                boolean bossDefeated) {
            this.id = id;
            this.origin = origin;
            this.generationStarted = generationStarted;
            this.generated = generated;
            this.bossDefeated = bossDefeated;
        }

        public long id() {
            return this.id;
        }

        public BlockPos origin() {
            return this.origin;
        }

        public boolean generated() {
            return this.generated;
        }

        public boolean generationStarted() {
            return this.generationStarted;
        }

        public boolean bossDefeated() {
            return this.bossDefeated;
        }
    }

    public record LocatedPortal(String dimension, BlockPos pos) {}

    private record PortalKey(String dimension, long pos) {}

    public record PortalRecord(
            UUID owner, DungeonTeleporterBlock.DungeonKind kind, long instanceId) {}

    private static final class Progress {
        private int completions;
        @Nullable private DungeonProgressData.Instance active;

        private Progress(int completions) {
            this.completions = completions;
        }
    }

    private record ProgressKey(UUID owner, DungeonTeleporterBlock.DungeonKind kind) {}
}
