package net.mrconqueso.mapcompatibilities.compat.forge;

import com.seibel.distanthorizons.common.util.ProxyUtil_forge;
import com.seibel.distanthorizons.common.wrappers.block.BlockStateWrapper_forge;
import com.seibel.distanthorizons.common.wrappers.chunk.ChunkWrapper_forge;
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
        return wrapper instanceof ChunkWrapper_forge wrapped ? wrapped.getChunk() : null;
    }

    public static IBlockStateWrapper wrap(BlockState state, ILevelWrapper level) {
        return BlockStateWrapper_forge.fromBlockState(state, level);
    }

    @Nullable
    public static ILevelWrapper level(Level level) {
        return ProxyUtil_forge.getLevelWrapper(level);
    }
}
