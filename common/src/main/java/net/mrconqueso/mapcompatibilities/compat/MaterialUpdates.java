package net.mrconqueso.mapcompatibilities.compat;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

// Queues belong to their level, so unloading a dimension releases all pending updates.
public final class MaterialUpdates {
    private static final boolean CLIENT = CompatMods.clientRenderer();
    private static final boolean DH = CompatMods.distantHorizons();
    private static final boolean WORLD_MAP = CompatMods.worldMap();
    private static final boolean VOXEL_MAP = CompatMods.voxelMap();

    private final Set<Long> dirty = ConcurrentHashMap.newKeySet();
    private final Set<LevelChunk> waiting = ConcurrentHashMap.newKeySet();

    public interface Owner {
        MaterialUpdates mapcompatibilities$updates();
    }

    private static MaterialUpdates of(Level level) {
        return ((Owner) level).mapcompatibilities$updates();
    }

    public static void markDirtyIfSupported(ChunkSource source, BlockPos pos) {
        LevelChunk chunk = source.getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk != null) {
            var state = chunk.getBlockState(pos);
            if (state.hasBlockEntity() && ChunkMaterials.supports(state.getBlock())) {
                markDirty(chunk);
            }
        }
    }

    public static void markDirty(LevelChunk chunk) {
        Level level = chunk.getLevel();
        if (!level.isClientSide() || CLIENT) {
            of(level).dirty.add(chunk.getPos().pack());
        }
    }

    public static void markDirty(@Nullable Level level, BlockPos pos) {
        if (level != null && (!level.isClientSide() || CLIENT)) {
            of(level).dirty.add(ChunkPos.pack(pos));
        }
    }

    public static void retryDhUpdate(LevelChunk chunk) {
        of(chunk.getLevel()).waiting.add(chunk);
    }

    public static void capture(LevelChunk chunk) {
        if (chunk.getLevel().isClientSide() && !CLIENT) {
            return;
        }
        MaterialChunk materials = (MaterialChunk) chunk;
        MaterialSnapshot after = ChunkMaterials.fromLoadedChunk(chunk);
        if (materials.mapcompatibilities$getMaterials().equals(after)) {
            return;
        }
        materials.mapcompatibilities$setMaterials(after);
        if (chunk.getLevel().isClientSide()) {
            if (WORLD_MAP) {
                XaeroMaterials.invalidate(chunk);
            }
            if (VOXEL_MAP) {
                VoxelMapMaterials.invalidate(chunk);
            }
        }
        if (DH) {
            retryDhUpdate(chunk);
        }
    }

    public static void tick(Level level) {
        MaterialUpdates updates = of(level);
        for (long pos : updates.dirty) {
            if (updates.dirty.remove(pos)) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(ChunkPos.getX(pos), ChunkPos.getZ(pos));
                if (chunk != null) {
                    capture(chunk);
                }
            }
        }
        if (DH) {
            updates.waiting.removeIf(chunk ->
                    level.getChunkSource().getChunkNow(chunk.getPos().x(), chunk.getPos().z()) != chunk
                            || DhMaterials.requestUpdate(chunk));
        }
    }
}
