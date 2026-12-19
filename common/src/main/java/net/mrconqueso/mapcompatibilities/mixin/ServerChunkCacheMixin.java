package net.mrconqueso.mapcompatibilities.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerChunkCache;
import net.mrconqueso.mapcompatibilities.compat.MaterialUpdates;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerChunkCache.class)
abstract class ServerChunkCacheMixin {
    // Both Create ports sync copycats here directly. ServerLevel.sendBlockUpdated also reaches this hook.
    @Inject(method = "blockChanged", at = @At("HEAD"))
    private void mapcompatibilities$updateSurface(BlockPos pos, CallbackInfo ci) {
        MaterialUpdates.markDirtyIfSupported((ServerChunkCache) (Object) this, pos);
    }
}
