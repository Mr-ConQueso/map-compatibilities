package net.mrconqueso.mapcompatibilities.mixin.neoforge.worldid;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mamiyaotaru.voxelmap.neoforge.NeoForgePacketHandler;
import com.mamiyaotaru.voxelmap.packets.VoxelMapWorldIdPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = NeoForgePacketHandler.class, remap = false)
abstract class VoxelMapRegistrationMixin {
    // JourneyMap also handles serverbound requests. VoxelMap only consumes the response.
    @WrapOperation(method = "initCommon", at = @At(value = "INVOKE", target =
            "Lnet/neoforged/neoforge/network/registration/PayloadRegistrar;commonBidirectional("
                    + "Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;"
                    + "Lnet/minecraft/network/codec/StreamCodec;"
                    + "Lnet/neoforged/neoforge/network/handling/IPayloadHandler;)"
                    + "Lnet/neoforged/neoforge/network/registration/PayloadRegistrar;"))
    private static PayloadRegistrar mapcompatibilities$shareWorldId(PayloadRegistrar registrar,
            CustomPacketPayload.Type<?> type, StreamCodec<?, ?> codec, IPayloadHandler<?> handler,
            Operation<PayloadRegistrar> original) {
        if (VoxelMapWorldIdPayload.PACKET_ID.equals(type)) {
            return registrar;
        }
        return original.call(registrar, type, codec, handler);
    }
}
