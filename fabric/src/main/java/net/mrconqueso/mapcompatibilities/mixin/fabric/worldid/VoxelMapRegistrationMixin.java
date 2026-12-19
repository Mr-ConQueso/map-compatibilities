package net.mrconqueso.mapcompatibilities.mixin.fabric.worldid;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.mamiyaotaru.voxelmap.fabric.FabricPacketHandler", remap = false)
abstract class VoxelMapRegistrationMixin {
    // JourneyMap already registers this payload for both directions during configuration and play.
    @WrapOperation(method = "initCommon", at = @At(value = "INVOKE",
            target = "Lnet/fabricmc/fabric/api/networking/v1/PayloadTypeRegistry;register"
                    + "(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;"
                    + "Lnet/minecraft/network/codec/StreamCodec;)"
                    + "Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$TypeAndCodec;"))
    private static CustomPacketPayload.TypeAndCodec<?, ?> mapcompatibilities$shareWorldId(
            PayloadTypeRegistry<?> registry, CustomPacketPayload.Type<?> type, StreamCodec<?, ?> codec,
            Operation<CustomPacketPayload.TypeAndCodec<?, ?>> original) {
        if (type.id().equals(ResourceLocation.fromNamespaceAndPath("worldinfo", "world_id"))) {
            return null;
        }
        return original.call(registry, type, codec);
    }
}
