package net.mrconqueso.mapcompatibilities.mixin.fabric.worldid;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.mamiyaotaru.voxelmap.fabric.FabricPacketHandler", remap = false)
abstract class VoxelMapReceiverMixin {
    // JourneyMap decodes the response and forwards the world ID to VoxelMap on both paths.
    @WrapOperation(method = "initClient", at = @At(value = "INVOKE",
            target = "Lnet/fabricmc/fabric/api/client/networking/v1/ClientPlayNetworking;registerGlobalReceiver"
                    + "(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;"
                    + "Lnet/fabricmc/fabric/api/client/networking/v1/ClientPlayNetworking$PlayPayloadHandler;)Z"))
    private static boolean mapcompatibilities$sharePlayReceiver(CustomPacketPayload.Type<?> type,
            ClientPlayNetworking.PlayPayloadHandler<?> handler, Operation<Boolean> original) {
        return !type.id().equals(ResourceLocation.fromNamespaceAndPath("worldinfo", "world_id"))
                && original.call(type, handler);
    }

    @WrapOperation(method = "initClient", at = @At(value = "INVOKE",
            target = "Lnet/fabricmc/fabric/api/client/networking/v1/ClientConfigurationNetworking;registerGlobalReceiver"
                    + "(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;"
                    + "Lnet/fabricmc/fabric/api/client/networking/v1/ClientConfigurationNetworking$ConfigurationPayloadHandler;)Z"))
    private static boolean mapcompatibilities$shareConfigurationReceiver(CustomPacketPayload.Type<?> type,
            ClientConfigurationNetworking.ConfigurationPayloadHandler<?> handler, Operation<Boolean> original) {
        return !type.id().equals(ResourceLocation.fromNamespaceAndPath("worldinfo", "world_id"))
                && original.call(type, handler);
    }
}
