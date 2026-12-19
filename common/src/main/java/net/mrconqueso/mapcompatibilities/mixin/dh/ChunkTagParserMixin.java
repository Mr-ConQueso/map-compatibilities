package net.mrconqueso.mapcompatibilities.mixin.dh;

import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.IChunkWrapper;
import com.seibel.distanthorizons.core.level.IDhServerLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.mrconqueso.mapcompatibilities.compat.ChunkMaterials;
import net.mrconqueso.mapcompatibilities.compat.DhHooks;
import net.mrconqueso.mapcompatibilities.compat.MaterialChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = {
        "com.seibel.distanthorizons.common.wrappers.worldGeneration.chunkFileHandling.ChunkCompoundTagParser",
        "com.seibel.distanthorizons.common.wrappers.worldGeneration.chunkFileHandling.ChunkCompoundTagParser_forge"
}, remap = false)
abstract class ChunkTagParserMixin {
    @Inject(method = "createFromTag", at = @At("RETURN"))
    private static void mapcompatibilities$readMaterials(WorldGenLevel level, IDhServerLevel dhLevel, ChunkPos pos,
                                                         CompoundTag tag, CallbackInfoReturnable<IChunkWrapper> cir) {
        IChunkWrapper wrapper = cir.getReturnValue();
        if (wrapper != null && DhHooks.chunk(wrapper) instanceof LevelChunk chunk) {
            ((MaterialChunk) chunk).mapcompatibilities$setMaterials(
                    ChunkMaterials.fromChunkTag(chunk.getSections(), chunk.getMinSection(), pos, tag));
        }
    }
}
