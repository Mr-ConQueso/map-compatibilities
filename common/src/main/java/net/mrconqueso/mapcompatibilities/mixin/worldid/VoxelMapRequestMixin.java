package net.mrconqueso.mapcompatibilities.mixin.worldid;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {
        "com.mamiyaotaru.voxelmap.neoforge.NeoForgePacketBridge",
        "com.mamiyaotaru.voxelmap.fabric.FabricPacketBridge"
}, remap = false)
abstract class VoxelMapRequestMixin {
    // JourneyMap requests the ID on multiplayer login. Its codec cannot encode VoxelMap's payload class.
    @Inject(method = "sendWorldIDPacket", at = @At("HEAD"), cancellable = true)
    private void mapcompatibilities$useJourneyMapRequest(String name, CallbackInfo ci) {
        ci.cancel();
    }
}
