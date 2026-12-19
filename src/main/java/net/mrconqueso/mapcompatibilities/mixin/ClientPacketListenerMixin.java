package net.mrconqueso.mapcompatibilities.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.mrconqueso.mapcompatibilities.compat.ChunkMaterials;
import net.mrconqueso.mapcompatibilities.compat.MaterialUpdates;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin {
    // A block entity can accept a new design without a block state change or a render update.
    @Inject(method = "handleBlockEntityData", at = @At("RETURN"))
    private void mapcompatibilities$receivedMaterial(ClientboundBlockEntityDataPacket packet, CallbackInfo ci) {
        var level = ((ClientPacketListener) (Object) this).getLevel();
        var pos = packet.getPos();
        var chunk = level == null ? null : level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk != null && ChunkMaterials.supports(chunk.getBlockState(pos).getBlock())) {
            MaterialUpdates.markDirty(chunk);
        }
    }
}
