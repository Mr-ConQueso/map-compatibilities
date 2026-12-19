package net.mrconqueso.mapcompatibilities.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.mrconqueso.mapcompatibilities.compat.ChunkMaterials;
import net.mrconqueso.mapcompatibilities.compat.MaterialUpdates;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
abstract class ServerLevelMixin {
    @Inject(method = "sendBlockUpdated", at = @At("HEAD"))
    private void mapcompatibilities$updateSurface(BlockPos pos, BlockState before, BlockState after, int flags, CallbackInfo ci) {
        if (after.hasBlockEntity() && ChunkMaterials.supports(after.getBlock())) {
            MaterialUpdates.markDirty((ServerLevel) (Object) this, pos);
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void mapcompatibilities$processUpdates(CallbackInfo ci) {
        MaterialUpdates.tick((ServerLevel) (Object) this);
    }
}
