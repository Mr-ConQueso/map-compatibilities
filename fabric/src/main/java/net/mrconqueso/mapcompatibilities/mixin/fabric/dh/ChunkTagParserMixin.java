package net.mrconqueso.mapcompatibilities.mixin.fabric.dh;

import com.seibel.distanthorizons.common.wrappers.chunk.ChunkWrapper;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.chunkFileHandling.ChunkCompoundTagParser;
import com.seibel.distanthorizons.core.level.IDhServerLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.mrconqueso.mapcompatibilities.compat.ChunkMaterials;
import net.mrconqueso.mapcompatibilities.compat.MaterialChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ChunkCompoundTagParser.class, remap = false)
abstract class ChunkTagParserMixin {
    @Inject(method = "createFromTag", at = @At("RETURN"))
    private static void mapcompatibilities$readMaterials(WorldGenLevel level, IDhServerLevel dhLevel, ChunkPos pos,
                                                         CompoundTag tag, CallbackInfoReturnable<ChunkWrapper> cir) {
        ChunkWrapper wrapper = cir.getReturnValue();
        if (wrapper != null && wrapper.getChunk() instanceof LevelChunk chunk) {
            ((MaterialChunk) chunk).mapcompatibilities$setMaterials(
                    ChunkMaterials.fromChunkTag(chunk.getSections(), chunk.getMinSection(), pos, tag, level.registryAccess()));
        }
    }
}
