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
import org.jetbrains.annotations.Nullable;

public final class DhHooksImpl {
    private DhHooksImpl() {}

    @Nullable
    public static ChunkAccess chunk(IChunkWrapper wrapper) {
        return wrapper instanceof ChunkWrapper wrapped ? wrapped.getChunk() : null;
    }

    public static IBlockStateWrapper wrap(BlockState state, ILevelWrapper level) {
        return BlockStateWrapper.fromBlockState(state, level);
    }

    @Nullable
    public static ILevelWrapper level(Level level) {
        return ProxyUtil.getLevelWrapper(level);
    }
}
