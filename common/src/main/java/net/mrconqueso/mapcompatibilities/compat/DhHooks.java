package net.mrconqueso.mapcompatibilities.compat;

import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.IChunkWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;
import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.jetbrains.annotations.Nullable;

// The universal Distant Horizons jar uses different Minecraft wrapper classes on each loader.
public final class DhHooks {
    private DhHooks() {}

    @Nullable
    @ExpectPlatform
    public static ChunkAccess chunk(IChunkWrapper wrapper) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static IBlockStateWrapper wrap(BlockState state, ILevelWrapper level) {
        throw new AssertionError();
    }

    @Nullable
    @ExpectPlatform
    public static ILevelWrapper level(Level level) {
        throw new AssertionError();
    }
}
