package net.mrconqueso.mapcompatibilities.compat;

import com.seibel.distanthorizons.api.DhApi;
import com.seibel.distanthorizons.core.api.internal.SharedApi;
import com.seibel.distanthorizons.core.api.internal.chunkUpdating.WorldChunkUpdateManager;
import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.IChunkWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;
import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;

public final class DhMaterials {
    private static final ThreadLocal<BuildScope> ACTIVE = new ThreadLocal<>();

    private DhMaterials() {}

    @ExpectPlatform
    public static ChunkAccess unwrap(IChunkWrapper wrapper) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static ILevelWrapper wrapLevel(Level level) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static IBlockStateWrapper wrapState(BlockState state, ILevelWrapper level) {
        throw new AssertionError();
    }

    public static MaterialSnapshot snapshot(IChunkWrapper wrapper) {
        if (unwrap(wrapper) instanceof MaterialChunk chunk) {
            return chunk.mapcompatibilities$getMaterials();
        }
        return MaterialSnapshot.EMPTY;
    }

    public static boolean needsMaterialRecheck(IChunkWrapper wrapper) {
        return unwrap(wrapper) instanceof MaterialChunk chunk
                && chunk.mapcompatibilities$needsDhMaterialRecheck();
    }

    public static MaterialSnapshot buildSnapshot(IChunkWrapper wrapper) {
        BuildScope scope = ACTIVE.get();
        return scope != null && scope.wrapper() == wrapper ? scope.snapshot() : snapshot(wrapper);
    }

    public static void processUpdate(IChunkWrapper wrapper, Runnable process) {
        BuildScope previous = ACTIVE.get();
        MaterialSnapshot snapshot = snapshot(wrapper);
        ACTIVE.set(new BuildScope(wrapper, snapshot));
        try {
            process.run();
            if (!snapshot.entries().isEmpty() && unwrap(wrapper) instanceof MaterialChunk chunk) {
                chunk.mapcompatibilities$markDhMaterialsBuilt();
            }
        } finally {
            if (previous == null) {
                ACTIVE.remove();
            } else {
                ACTIVE.set(previous);
            }
            // A newer snapshot may have been published while this worker was building the LOD.
            if (unwrap(wrapper) instanceof LevelChunk chunk
                    && !snapshot.equals(snapshot(wrapper))) {
                MaterialUpdates.retryDhUpdate(chunk);
            }
        }
    }

    static boolean requestUpdate(LevelChunk chunk) {
        ILevelWrapper level = wrapLevel(chunk.getLevel());
        if (DhApi.Delayed.terrainRepo == null || level == null || level.getDhLevel() == null
                || WorldChunkUpdateManager.INSTANCE.getByLevelWrapper(level) == null) {
            return true;
        }
        if (SharedApi.isChunkAtChunkPosAlreadyUpdating(level, chunk.getPos().x, chunk.getPos().z)) {
            return false;
        }
        DhApi.Delayed.terrainRepo.overwriteChunkDataAsync(level, new Object[]{chunk, chunk.getLevel()});
        return true;
    }

    private record BuildScope(IChunkWrapper wrapper, MaterialSnapshot snapshot) {}
}
