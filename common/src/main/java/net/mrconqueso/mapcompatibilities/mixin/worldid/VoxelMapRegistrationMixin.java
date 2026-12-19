package net.mrconqueso.mapcompatibilities.mixin.worldid;

import com.mamiyaotaru.voxelmap.packets.VoxelMapWorldIdPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = VoxelMapWorldIdPayload.class, remap = false)
abstract class VoxelMapRegistrationMixin {
    // The maps use incompatible payload classes for the same ID. Isolate VoxelMap's
    // optional registrations in both connection phases. JourneyMap owns the wire ID.
    @ModifyConstant(method = "<clinit>", constant = @Constant(stringValue = "worldinfo"))
    private static String mapcompatibilities$privateChannel(String namespace) {
        return "mapcompatibilities";
    }
}
