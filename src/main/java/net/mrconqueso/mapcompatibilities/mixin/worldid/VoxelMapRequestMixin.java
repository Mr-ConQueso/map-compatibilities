package net.mrconqueso.mapcompatibilities.mixin.worldid;

import com.mamiyaotaru.voxelmap.neoforge.NeoForgePacketBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = NeoForgePacketBridge.class, remap = false)
abstract class VoxelMapRequestMixin {
    // JourneyMap requests the ID on multiplayer login. Its codec cannot encode VoxelMap's payload class.
    @Inject(method = "sendWorldIDPacket", at = @At("HEAD"), cancellable = true)
    private void mapcompatibilities$useJourneyMapRequest(String name, CallbackInfo ci) {
        ci.cancel();
    }
}
