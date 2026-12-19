package net.mrconqueso.mapcompatibilities.mixin.voxelmap;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mamiyaotaru.voxelmap.persistent.PersistentMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.mrconqueso.mapcompatibilities.compat.MaterialSnapshot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = PersistentMap.class, remap = false)
abstract class PersistentMapMixin {
    @WrapOperation(method = {"getAndStoreData", "getNetherHeight"}, require = 0, at = @At(value = "INVOKE", remap = true, target =
            "Lnet/minecraft/world/level/chunk/LevelChunk;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState mapcompatibilities$storedState(LevelChunk chunk, BlockPos pos, Operation<BlockState> original) {
        return MaterialSnapshot.mapState(chunk, pos, original.call(chunk, pos));
    }
}
