package net.mrconqueso.mapcompatibilities.compat.fabric;

import com.seibel.distanthorizons.common.util.ProxyUtil;
import com.seibel.distanthorizons.common.wrappers.block.BlockStateWrapper;
import com.seibel.distanthorizons.common.wrappers.chunk.ChunkWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.IChunkWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

public final class DhMaterialsImpl {
    private DhMaterialsImpl() {}

    public static ChunkAccess unwrap(IChunkWrapper wrapper) {
        return wrapper instanceof ChunkWrapper chunk ? chunk.getChunk() : null;
    }

    public static ILevelWrapper wrapLevel(Level level) {
        return ProxyUtil.getLevelWrapper(level);
    }

    public static IBlockStateWrapper wrapState(BlockState state, ILevelWrapper level) {
        return BlockStateWrapper.fromBlockState(state, level);
    }
}
