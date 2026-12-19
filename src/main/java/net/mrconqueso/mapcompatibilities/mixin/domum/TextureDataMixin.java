package net.mrconqueso.mapcompatibilities.mixin.domum;

import com.ldtteam.domumornamentum.client.model.data.MaterialTextureData;
import com.ldtteam.domumornamentum.entity.block.DynamicTimberFrameBlockEntity;
import com.ldtteam.domumornamentum.entity.block.MateriallyTexturedBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.mrconqueso.mapcompatibilities.compat.MaterialUpdates;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {MateriallyTexturedBlockEntity.class, DynamicTimberFrameBlockEntity.class}, remap = false)
abstract class TextureDataMixin {
    @Inject(method = "updateTextureDataWith", at = @At("RETURN"))
    private void mapcompatibilities$materialsUpdated(MaterialTextureData data, CallbackInfo ci) {
        BlockEntity entity = (BlockEntity) (Object) this;
        MaterialUpdates.markDirty(entity.getLevel(), entity.getBlockPos());
    }
}
