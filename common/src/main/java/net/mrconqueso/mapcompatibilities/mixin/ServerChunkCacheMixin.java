package net.mrconqueso.mapcompatibilities.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.world.level.block.state.BlockState;
import net.mrconqueso.mapcompatibilities.compat.ChunkMaterials;
import net.mrconqueso.mapcompatibilities.compat.MaterialUpdates;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerChunkCache.class)
abstract class ServerChunkCacheMixin {
    // Create and ReFramed notify the chunk cache directly. Vanilla sendBlockUpdated delegates here too.
    @Inject(method = "blockChanged", at = @At("HEAD"))
    private void mapcompatibilities$updateSurface(BlockPos pos, CallbackInfo ci) {
        var cache = (ServerChunkCache) (Object) this;
        var chunk = cache.getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk == null) return;

        BlockState state = chunk.getBlockState(pos);
        if (state.hasBlockEntity() && ChunkMaterials.supports(state.getBlock())) {
            MaterialUpdates.markDirty(chunk);
        }
    }
}
