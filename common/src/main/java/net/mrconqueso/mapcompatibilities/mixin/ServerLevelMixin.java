package net.mrconqueso.mapcompatibilities.mixin;

import net.minecraft.server.level.ServerLevel;
import net.mrconqueso.mapcompatibilities.compat.MaterialUpdates;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
abstract class ServerLevelMixin {
    @Inject(method = "tick", at = @At("RETURN"))
    private void mapcompatibilities$processUpdates(CallbackInfo ci) {
        MaterialUpdates.tick((ServerLevel) (Object) this);
    }
}
