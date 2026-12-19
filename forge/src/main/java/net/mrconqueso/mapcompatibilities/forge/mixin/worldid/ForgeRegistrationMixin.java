package net.mrconqueso.mapcompatibilities.forge.mixin.worldid;

import com.mamiyaotaru.voxelmap.packets.StreamCodec;
import com.mamiyaotaru.voxelmap.packets.VoxelMapWorldIdPayload;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.event.EventNetworkChannel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.mamiyaotaru.voxelmap.forge.ForgePacketHandler", remap = false)
abstract class ForgeRegistrationMixin {
    // Forge permits one channel owner. JourneyMap handles both directions.
    @Inject(method = "channel", at = @At("HEAD"), cancellable = true)
    private static void mapcompatibilities$shareChannel(ResourceLocation id,
                                                        CallbackInfoReturnable<EventNetworkChannel> cir) {
        if (VoxelMapWorldIdPayload.PACKET_ID.id().equals(id)) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "clientReceiver", at = @At("HEAD"), cancellable = true)
    private static void mapcompatibilities$skipReceiver(EventNetworkChannel channel, StreamCodec<?, ?> codec,
                                                        Consumer<?> receiver, CallbackInfo ci) {
        if (channel == null && codec == VoxelMapWorldIdPayload.PACKET_CODEC) {
            ci.cancel();
        }
    }
}
