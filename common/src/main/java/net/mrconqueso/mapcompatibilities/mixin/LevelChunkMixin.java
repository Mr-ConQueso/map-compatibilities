package net.mrconqueso.mapcompatibilities.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.mrconqueso.mapcompatibilities.compat.ChunkMaterials;
import net.mrconqueso.mapcompatibilities.compat.MaterialChunk;
import net.mrconqueso.mapcompatibilities.compat.MaterialSnapshot;
import net.mrconqueso.mapcompatibilities.compat.MaterialUpdates;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelChunk.class)
abstract class LevelChunkMixin implements MaterialChunk {
    @Unique
    private volatile MaterialSnapshot mapcompatibilities$materials = MaterialSnapshot.EMPTY;

    @Unique
    private volatile boolean mapcompatibilities$builtDhMaterials;

    @Override
    public MaterialSnapshot mapcompatibilities$getMaterials() {
        return mapcompatibilities$materials;
    }

    @Override
    public void mapcompatibilities$setMaterials(MaterialSnapshot snapshot) {
        mapcompatibilities$materials = snapshot;
    }

    @Override
    public boolean mapcompatibilities$needsDhMaterialRecheck() {
        return !mapcompatibilities$builtDhMaterials && !mapcompatibilities$materials.entries().isEmpty();
    }

    @Override
    public void mapcompatibilities$markDhMaterialsBuilt() {
        mapcompatibilities$builtDhMaterials = true;
    }

    @Inject(method = "setBlockEntity", at = @At("RETURN"))
    private void mapcompatibilities$entitySet(BlockEntity entity, CallbackInfo ci) {
        if (ChunkMaterials.supports(entity.getBlockState().getBlock())
                || mapcompatibilities$materials.entries().containsKey(entity.getBlockPos().asLong())) {
            MaterialUpdates.markDirty((LevelChunk) (Object) this);
        }
    }

    @Inject(method = "removeBlockEntity", at = @At("RETURN"))
    private void mapcompatibilities$entityRemoved(BlockPos pos, CallbackInfo ci) {
        if (mapcompatibilities$materials.entries().containsKey(pos.asLong())) {
            MaterialUpdates.markDirty((LevelChunk) (Object) this);
        }
    }

    @Inject(method = "clearAllBlockEntities", at = @At("RETURN"))
    private void mapcompatibilities$entitiesCleared(CallbackInfo ci) {
        if (!mapcompatibilities$materials.entries().isEmpty()) {
            MaterialUpdates.markDirty((LevelChunk) (Object) this);
        }
    }

    @Inject(method = {"runPostLoad", "replaceWithPacketData"}, at = @At("RETURN"))
    private void mapcompatibilities$chunkLoaded(CallbackInfo ci) {
        MaterialUpdates.capture((LevelChunk) (Object) this);
    }
}
