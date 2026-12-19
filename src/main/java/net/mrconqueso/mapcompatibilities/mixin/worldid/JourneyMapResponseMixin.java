package net.mrconqueso.mapcompatibilities.mixin.worldid;

import com.mamiyaotaru.voxelmap.packets.VoxelMapWorldIdPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "journeymap.common.network.handler.ClientPacketHandler", remap = false)
abstract class JourneyMapResponseMixin {
    @Inject(method = "onWorldIdReceived", at = @At("RETURN"))
    private void mapcompatibilities$notifyVoxelMap(String id, CallbackInfo ci) {
        if (id != null && !id.isEmpty()) {
            VoxelMapWorldIdPayload.parse(new VoxelMapWorldIdPayload(id));
        }
    }
}
