package net.mrconqueso.mapcompatibilities.fabric.mixin.worldid;

import com.mamiyaotaru.voxelmap.packets.StreamCodec;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.mamiyaotaru.voxelmap.fabric.FabricPacketHandler", remap = false)
abstract class FabricRegistrationMixin {
    @Inject(method = "registerClientReceiver", at = @At("HEAD"), cancellable = true)
    private static void mapcompatibilities$shareReceiver(ResourceLocation id, StreamCodec<?, ?> codec,
                                                         Consumer<?> receiver, CallbackInfo ci) {
        if ("worldinfo:world_id".equals(id.toString())) {
            ci.cancel();
        }
    }
}
