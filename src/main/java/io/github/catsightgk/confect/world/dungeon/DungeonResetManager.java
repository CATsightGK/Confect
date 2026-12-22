package io.github.catsightgk.confect.world.dungeon;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.Logger;

public final class DungeonResetManager {
    private static final long TIME_BUDGET_NANOS = 8000000L;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ConcurrentLinkedDeque<DungeonResetManager.Job> JOBS =
            new ConcurrentLinkedDeque<>();
    private static final ConcurrentLinkedQueue<Runnable> IDLE_CALLBACKS =
            new ConcurrentLinkedQueue<>();
    private static final Map<DungeonResetManager.PrepareKey, List<Runnable>> ACTIVE_PREPARES =
            new ConcurrentHashMap<>();

    private DungeonResetManager() {}

    public static boolean beginPrepare(
            ServerLevel level,
            BlockPos origin,
            int minX,
            int maxX,
            int minY,
            int maxY,
            int minZ,
            int maxZ,
            Runnable buildStep) {
        return beginPrepareSteps(
                level,
                origin,
                minX,
                maxX,
                minY,
                maxY,
                minZ,
                maxZ,
                buildStep == null ? List.of() : List.of(buildStep));
    }

    public static boolean beginPrepareSteps(
            ServerLevel level,
            BlockPos origin,
            int minX,
            int maxX,
            int minY,
            int maxY,
            int minZ,
            int maxZ,
            List<Runnable> buildSteps) {
        DungeonResetManager.PrepareKey key =
                new DungeonResetManager.PrepareKey(level.dimension(), origin);
        if (ACTIVE_PREPARES.containsKey(key)) {
            return false;
        } else {
            ACTIVE_PREPARES.put(key, new ArrayList<>());
            LOGGER.info(
                    "Recovering dungeon build in {} at {} with {} generation steps",
                    new Object[] {
                        level.dimension().location(), origin.toShortString(), buildSteps.size()
                    });
            JOBS.addLast(
                    new DungeonResetManager.ClearRegionJob(
                            level, origin, minX, maxX, minY, maxY, minZ, maxZ));

            for (Runnable buildStep : buildSteps) {
                JOBS.addLast(new DungeonResetManager.UnitJob(buildStep));
            }

            JOBS.addLast(new DungeonResetManager.PrepareCompletionJob(key));
            return true;
        }
    }

    public static boolean beginBuild(
            ServerLevel level, BlockPos origin, List<Runnable> buildSteps) {
        DungeonResetManager.PrepareKey key =
                new DungeonResetManager.PrepareKey(level.dimension(), origin);
        if (ACTIVE_PREPARES.containsKey(key)) {
            return false;
        } else {
            ACTIVE_PREPARES.put(key, new ArrayList<>());
            LOGGER.info(
                    "Starting fresh dungeon build in {} at {} with {} generation steps",
                    new Object[] {
                        level.dimension().location(), origin.toShortString(), buildSteps.size()
                    });

            for (Runnable buildStep : buildSteps) {
                JOBS.addLast(new DungeonResetManager.UnitJob(buildStep));
            }

            JOBS.addLast(new DungeonResetManager.PrepareCompletionJob(key));
            return true;
        }
    }

    public static void onPrepared(ServerLevel level, BlockPos origin, Runnable callback) {
        DungeonResetManager.PrepareKey key =
                new DungeonResetManager.PrepareKey(level.dimension(), origin);
        List<Runnable> callbacks = ACTIVE_PREPARES.get(key);
        if (callbacks == null) {
            callback.run();
        } else {
            callbacks.add(callback);
        }
    }

    public static void enqueueClear(
            ServerLevel level,
            BlockPos origin,
            int minX,
            int maxX,
            int minY,
            int maxY,
            int minZ,
            int maxZ) {
        JOBS.addLast(
                new DungeonResetManager.ClearRegionJob(
                        level, origin, minX, maxX, minY, maxY, minZ, maxZ));
    }

    public static void enqueueUnit(Runnable step) {
        JOBS.addLast(new DungeonResetManager.UnitJob(step));
    }

    public static void tickServer() {
        if (!JOBS.isEmpty() || !IDLE_CALLBACKS.isEmpty()) {
            long deadline = System.nanoTime() + 8000000L;

            while (!JOBS.isEmpty()) {
                DungeonResetManager.Job job = JOBS.peekFirst();
                if (!job.advance()) {
                    JOBS.pollFirst();
                    if (job instanceof DungeonResetManager.PrepareFinalizer finalizer) {
                        finishPrepare(finalizer);
                    }
                } else if (System.nanoTime() >= deadline) {
                    return;
                }
            }

            if (!IDLE_CALLBACKS.isEmpty()) {
                Runnable callback;
                while ((callback = IDLE_CALLBACKS.poll()) != null) {
                    callback.run();
                }
            }
        }
    }

    private static void finishPrepare(DungeonResetManager.PrepareFinalizer finalizer) {
        List<Runnable> callbacks = ACTIVE_PREPARES.remove(finalizer.key());
        LOGGER.info(
                "Dungeon build complete in {} at {}",
                finalizer.key().dimension().location(),
                finalizer.key().origin().toShortString());
        if (callbacks != null) {
            callbacks.forEach(Runnable::run);
        }
    }

    private static final class ClearRegionJob implements DungeonResetManager.Job {
        private final ServerLevel level;
        private final BlockPos origin;
        private final int minX;
        private final int maxX;
        private final int minY;
        private final int maxY;
        private final int minZ;
        private final int maxZ;
        private int cursorX;
        private int cursorY;
        private int cursorZ;

        ClearRegionJob(
                ServerLevel level,
                BlockPos origin,
                int minX,
                int maxX,
                int minY,
                int maxY,
                int minZ,
                int maxZ) {
            this.level = level;
            this.origin = origin;
            this.minX = minX;
            this.maxX = maxX;
            this.minY = minY;
            this.maxY = maxY;
            this.minZ = minZ;
            this.maxZ = maxZ;
            this.cursorX = minX;
            this.cursorY = minY;
            this.cursorZ = minZ;
        }

        @Override
        public boolean advance() {
            long deadline = System.nanoTime() + 8000000L;

            while (this.cursorX <= this.maxX) {
                while (this.cursorZ <= this.maxZ) {
                    while (this.cursorY <= this.maxY) {
                        BlockPos pos = this.origin.offset(this.cursorX, this.cursorY, this.cursorZ);
                        if (!this.level.getBlockState(pos).isAir()) {
                            this.level.setBlock(pos, Blocks.AIR.defaultBlockState(), 50);
                        }

                        this.cursorY++;
                        if (System.nanoTime() >= deadline) {
                            return true;
                        }
                    }

                    this.cursorY = this.minY;
                    this.cursorZ++;
                }

                this.cursorZ = this.minZ;
                this.cursorX++;
            }

            return false;
        }
    }

    private interface Job {
        boolean advance();
    }

    private static final class PrepareCompletionJob
            implements DungeonResetManager.Job, DungeonResetManager.PrepareFinalizer {
        private final DungeonResetManager.PrepareKey key;

        PrepareCompletionJob(DungeonResetManager.PrepareKey key) {
            this.key = key;
        }

        @Override
        public DungeonResetManager.PrepareKey key() {
            return this.key;
        }

        @Override
        public boolean advance() {
            return false;
        }
    }

    private interface PrepareFinalizer {
        DungeonResetManager.PrepareKey key();
    }

    private record PrepareKey(ResourceKey<Level> dimension, BlockPos origin) {}

    private static final class UnitJob implements DungeonResetManager.Job {
        private final Runnable step;

        UnitJob(Runnable step) {
            this.step = step;
        }

        @Override
        public boolean advance() {
            this.step.run();
            return false;
        }
    }
}
