package net.mrconqueso.mapcompatibilities.mixin.xaero;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.mrconqueso.mapcompatibilities.compat.DomumMaterials;
import net.mrconqueso.mapcompatibilities.compat.MaterialChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xaero.map.MapWriter;

@Mixin(value = MapWriter.class, remap = false)
abstract class MapWriterMixin {
    @Inject(method = "unpackFramedBlocks", at = @At("RETURN"), cancellable = true)
    private void mapcompatibilities$unpackDomum(BlockState original, Level level, BlockPos pos, CallbackInfoReturnable<BlockState> cir) {
        if (cir.getReturnValue() != original || !DomumMaterials.isArchitecture(original.getBlock())) {
            return;
        }
        LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk != null) {
            BlockState material = ((MaterialChunk) chunk).mapcompatibilities$getMaterials().materialAt(pos.asLong(), original.getBlock());
            if (material != null) {
                cir.setReturnValue(material);
            }
        }
    }
}
