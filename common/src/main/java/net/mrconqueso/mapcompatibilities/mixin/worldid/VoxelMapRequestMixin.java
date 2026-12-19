package net.mrconqueso.mapcompatibilities.mixin.worldid;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mamiyaotaru.voxelmap.VoxelMap;
import com.mamiyaotaru.voxelmap.multiloader.PacketBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = VoxelMap.class, remap = false)
abstract class VoxelMapRequestMixin {
    // Only JourneyMap should request the ID. Its response is shared with both maps.
    @WrapWithCondition(method = "onTick", at = @At(value = "INVOKE", target =
            "Lcom/mamiyaotaru/voxelmap/multiloader/PacketBridge;sendWorldIDPacket(Ljava/lang/String;)V"))
    private boolean mapcompatibilities$useJourneyMapRequest(PacketBridge bridge, String name) {
        return false;
    }
}
