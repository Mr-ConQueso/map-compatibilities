package net.mrconqueso.mapcompatibilities.compat;

import com.mamiyaotaru.voxelmap.VoxelConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

public final class VoxelMapMaterials {
    private VoxelMapMaterials() {}

    public static BlockState mapState(Level level, BlockPos pos, BlockState state) {
        if (!state.hasBlockEntity()) {
            return state;
        }
        // Minimap workers may be reading a chunk just as the client unloads it.
        LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        return chunk == null ? state : MaterialSnapshot.mapState(chunk, pos, state);
    }

    static void invalidate(LevelChunk chunk) {
        var level = Minecraft.getInstance().level;
        var pos = chunk.getPos();
        if (level != chunk.getLevel() || level.getChunkSource().getChunkNow(pos.x(), pos.z()) != chunk) {
            return;
        }
        var map = VoxelConstants.getVoxelMapInstance();
        if (map != null && map.getWorldUpdateListener() != null) {
            map.getWorldUpdateListener().notifyObservers(pos.x(), pos.z());
        }
    }
}
