package net.mrconqueso.mapcompatibilities.mixin.minimap;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.mrconqueso.mapcompatibilities.compat.MaterialSnapshot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "xaero.common.minimap.write.MinimapWriter", remap = false)
abstract class MinimapWriterMixin {
    // The standalone minimap skips unpackFramedBlocks unless its native integration is active.
    @WrapOperation(method = "findBlock", require = 0, at = @At(value = "INVOKE", remap = true, target =
            "Lnet/minecraft/world/level/chunk/LevelChunk;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState mapcompatibilities$mapState(LevelChunk chunk, BlockPos pos, Operation<BlockState> original) {
        return MaterialSnapshot.mapState(chunk, pos, original.call(chunk, pos));
    }
}
