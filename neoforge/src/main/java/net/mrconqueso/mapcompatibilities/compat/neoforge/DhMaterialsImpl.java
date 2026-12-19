package net.mrconqueso.mapcompatibilities.compat.neoforge;

import com.seibel.distanthorizons.common.util.ProxyUtil_neoforge;
import com.seibel.distanthorizons.common.wrappers.block.BlockStateWrapper_neoforge;
import com.seibel.distanthorizons.common.wrappers.chunk.ChunkWrapper_neoforge;
import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.IChunkWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

public final class DhMaterialsImpl {
    private DhMaterialsImpl() {}

    public static ChunkAccess unwrap(IChunkWrapper wrapper) {
        return wrapper instanceof ChunkWrapper_neoforge chunk ? chunk.getChunk() : null;
    }

    public static ILevelWrapper wrapLevel(Level level) {
        return ProxyUtil_neoforge.getLevelWrapper(level);
    }

    public static IBlockStateWrapper wrapState(BlockState state, ILevelWrapper level) {
        return BlockStateWrapper_neoforge.fromBlockState(state, level);
    }
}
