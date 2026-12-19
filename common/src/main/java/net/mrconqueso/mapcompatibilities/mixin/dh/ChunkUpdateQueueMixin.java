package net.mrconqueso.mapcompatibilities.mixin.dh;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.seibel.distanthorizons.core.api.internal.chunkUpdating.ChunkUpdateData;
import com.seibel.distanthorizons.core.api.internal.chunkUpdating.ChunkUpdateQueueManager;
import com.seibel.distanthorizons.core.config.types.ConfigEntry;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.IChunkWrapper;
import net.mrconqueso.mapcompatibilities.compat.DhMaterials;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ChunkUpdateQueueManager.class, remap = false)
abstract class ChunkUpdateQueueMixin {
    @WrapMethod(method = "processChunkUpdate")
    private void mapcompatibilities$useSameSnapshotForHashAndBuild(ChunkUpdateData update, Operation<Void> original) {
        DhMaterials.processUpdate(update.chunkWrapper, () -> original.call(update));
    }

    // DH can finish saving an older section after recording the hash of a newer queued update.
    @WrapOperation(method = "processQueuedChunkPreUpdate", at = @At(value = "INVOKE",
            target = "Lcom/seibel/distanthorizons/core/config/types/ConfigEntry;get()Ljava/lang/Object;"))
    private Object mapcompatibilities$recheckCachedMaterials(ConfigEntry<?> option, Operation<Object> original,
                                                            @Local IChunkWrapper chunk) {
        return (Boolean) original.call(option) || DhMaterials.needsMaterialRecheck(chunk);
    }

    @WrapOperation(method = {"processQueuedChunkPreUpdate", "processChunkUpdate"}, require = 2, at = @At(value = "INVOKE",
            target = "Lcom/seibel/distanthorizons/core/wrapperInterfaces/chunk/IChunkWrapper;getBlockBiomeHashCode()I"))
    private int mapcompatibilities$includeMaterialsInHash(IChunkWrapper chunk, Operation<Integer> original) {
        return DhMaterials.buildSnapshot(chunk).addToChunkHash(original.call(chunk));
    }
}
