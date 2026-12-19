package net.mrconqueso.mapcompatibilities.compat;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

public final class MaterialUpdates {
    private static final Map<Level, PendingUpdates> LEVELS = new ConcurrentHashMap<>();
    private static boolean clientEnabled;
    private static boolean dhEnabled;
    private static boolean worldMapEnabled;
    private static boolean ftbEnabled;
    private static boolean voxelMapEnabled;

    private MaterialUpdates() {}

    public static void initialize() {
        clientEnabled = CompatMods.clientRenderer();
        dhEnabled = CompatMods.distantHorizons();
        worldMapEnabled = CompatMods.worldMap();
        ftbEnabled = CompatMods.ftbChunks();
        voxelMapEnabled = CompatMods.voxelMap();
    }

    public static void markDirty(LevelChunk chunk) {
        PendingUpdates updates = LEVELS.get(chunk.getLevel());
        if (updates != null) {
            updates.dirty.add(chunk.getPos().toLong());
        }
    }

    public static void markDirty(@Nullable Level level, BlockPos pos) {
        PendingUpdates updates = level == null ? null : LEVELS.get(level);
        if (updates != null) {
            updates.dirty.add(ChunkPos.asLong(pos));
        }
    }

    public static void retryDhUpdate(LevelChunk chunk) {
        PendingUpdates updates = LEVELS.get(chunk.getLevel());
        if (updates != null) {
            updates.retries.add(chunk);
        }
    }

    public static void levelLoaded(Level level) {
        if (!level.isClientSide() || clientEnabled) {
            LEVELS.computeIfAbsent(level, ignored -> new PendingUpdates());
        }
    }

    public static void levelUnloaded(Level level) {
        LEVELS.remove(level);
    }

    public static void chunkLoaded(LevelChunk chunk) {
        Level level = chunk.getLevel();
        if (level.isClientSide() && !clientEnabled) {
            return;
        }
        if (level instanceof ServerLevel server && !server.getServer().isSameThread()) {
            markDirty(chunk);
        } else if (capture(chunk) && dhEnabled) {
            retryDhUpdate(chunk);
        }
    }

    public static void chunkUnloaded(LevelChunk chunk) {
        PendingUpdates updates = LEVELS.get(chunk.getLevel());
        if (updates != null) {
            updates.dirty.remove(chunk.getPos().toLong());
            updates.retries.remove(chunk);
            updates.waiting.remove(chunk.getPos().toLong(), chunk);
        }
    }

    private static boolean capture(LevelChunk chunk) {
        MaterialChunk materials = (MaterialChunk) chunk;
        MaterialSnapshot before = materials.mapcompatibilities$getMaterials();
        MaterialSnapshot after = ChunkMaterials.fromLoadedChunk(chunk);
        if (before.equals(after)) {
            return false;
        }
        materials.mapcompatibilities$setMaterials(after);
        if (chunk.getLevel().isClientSide()) {
            if (worldMapEnabled) {
                XaeroMaterials.invalidate(chunk);
            }
            if (voxelMapEnabled) {
                VoxelMapMaterials.invalidate(chunk);
            }
            if (ftbEnabled) {
                FtbMaterials.invalidate(chunk, before, after);
            }
        }
        return true;
    }

    public static void tick(Level level) {
        PendingUpdates updates = LEVELS.get(level);
        if (updates == null) {
            return;
        }

        for (long pos : updates.dirty) {
            if (!updates.dirty.remove(pos)) {
                continue;
            }
            LevelChunk chunk = level.getChunkSource().getChunkNow(ChunkPos.getX(pos), ChunkPos.getZ(pos));
            if (chunk != null && capture(chunk) && dhEnabled) {
                updates.waiting.put(pos, chunk);
            }
        }

        if (!dhEnabled) {
            return;
        }
        for (LevelChunk chunk : updates.retries) {
            if (updates.retries.remove(chunk)
                    && level.getChunkSource().getChunkNow(chunk.getPos().x, chunk.getPos().z) == chunk) {
                updates.waiting.put(chunk.getPos().toLong(), chunk);
            }
        }

        updates.waiting.values().removeIf(chunk ->
                level.getChunkSource().getChunkNow(chunk.getPos().x, chunk.getPos().z) != chunk
                        || DhMaterials.requestUpdate(chunk));
    }

    private static final class PendingUpdates {
        private final Set<Long> dirty = ConcurrentHashMap.newKeySet();
        private final Set<LevelChunk> retries = ConcurrentHashMap.newKeySet();
        private final Map<Long, LevelChunk> waiting = new ConcurrentHashMap<>();
    }
}
