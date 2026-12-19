package net.mrconqueso.mapcompatibilities.mixin.voxelmap;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mamiyaotaru.voxelmap.Map;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.mrconqueso.mapcompatibilities.compat.VoxelMapMaterials;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = Map.class, remap = false)
abstract class MapMixin {
    // Resolve the state before VoxelMap stores its ID or chooses a transparent layer.
    @WrapOperation(method = {"getPixelColor", "getNetherHeight"}, require = 0, at = @At(value = "INVOKE", remap = true, target =
            "Lnet/minecraft/client/multiplayer/ClientLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState mapcompatibilities$pixel(ClientLevel level, BlockPos pos, Operation<BlockState> original) {
        return VoxelMapMaterials.mapState(level, pos, original.call(level, pos));
    }

    @WrapOperation(method = {"getBlockHeight", "getSeafloorHeight", "getTransparentHeight", "applyHeight"},
            require = 0, at = @At(value = "INVOKE", remap = true, target =
            "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState mapcompatibilities$height(Level level, BlockPos pos, Operation<BlockState> original) {
        return VoxelMapMaterials.mapState(level, pos, original.call(level, pos));
    }
}
