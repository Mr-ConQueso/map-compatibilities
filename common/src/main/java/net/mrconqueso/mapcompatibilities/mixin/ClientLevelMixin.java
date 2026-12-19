package net.mrconqueso.mapcompatibilities.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.mrconqueso.mapcompatibilities.compat.ChunkMaterials;
import net.mrconqueso.mapcompatibilities.compat.MaterialUpdates;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
abstract class ClientLevelMixin {
    @Inject(method = "sendBlockUpdated", at = @At("HEAD"))
    private void mapcompatibilities$updateSurface(BlockPos pos, BlockState before, BlockState after, int flags, CallbackInfo ci) {
        if (after.hasBlockEntity() && ChunkMaterials.supports(after.getBlock())) {
            MaterialUpdates.markDirty((ClientLevel) (Object) this, pos);
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void mapcompatibilities$processUpdates(CallbackInfo ci) {
        MaterialUpdates.tick((ClientLevel) (Object) this);
    }
}
