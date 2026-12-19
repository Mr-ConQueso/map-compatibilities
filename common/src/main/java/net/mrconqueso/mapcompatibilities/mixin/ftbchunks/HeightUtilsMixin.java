package net.mrconqueso.mapcompatibilities.mixin.ftbchunks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ftb.mods.ftbchunks.util.HeightUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.mrconqueso.mapcompatibilities.compat.MaterialSnapshot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = HeightUtils.class, remap = false)
abstract class HeightUtilsMixin {
    // The integrated server also calls this for teleport destinations. Only alter client scans.
    @WrapOperation(method = "getHeight", require = 0, at = @At(value = "INVOKE", remap = true, target =
            "Lnet/minecraft/world/level/chunk/ChunkAccess;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private static BlockState mapcompatibilities$surface(ChunkAccess access, BlockPos pos, Operation<BlockState> original) {
        BlockState state = original.call(access, pos);
        return access instanceof LevelChunk chunk && chunk.getLevel().isClientSide()
                ? MaterialSnapshot.mapState(chunk, pos, state) : state;
    }
}
