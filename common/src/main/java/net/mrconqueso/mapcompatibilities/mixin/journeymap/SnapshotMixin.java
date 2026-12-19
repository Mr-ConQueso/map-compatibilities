package net.mrconqueso.mapcompatibilities.mixin.journeymap;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.mrconqueso.mapcompatibilities.compat.ChunkMaterials;
import net.mrconqueso.mapcompatibilities.compat.MaterialChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "journeymap.common.chunk.JMChunkSnapshot", remap = false)
abstract class SnapshotMixin {
    @Inject(method = "fromLevelChunk", at = @At("RETURN"))
    private static void mapcompatibilities$capture(LevelChunk chunk, DataLayer light, CallbackInfoReturnable<?> cir) {
        if (cir.getReturnValue() instanceof SnapshotAccessor snapshot) {
            ((MaterialChunk) chunk).mapcompatibilities$getMaterials()
                    .applyToMapSections(snapshot.mapcompatibilities$getSections(), chunk.getMinSectionY());
        }
    }

    @Inject(method = "fromMinecraftNbt", at = @At("RETURN"))
    private static void mapcompatibilities$readTag(ClientLevel level, ChunkPos pos, CompoundTag tag, CallbackInfoReturnable<?> cir) {
        if (cir.getReturnValue() instanceof SnapshotAccessor snapshot) {
            LevelChunkSection[] sections = snapshot.mapcompatibilities$getSections();
            ChunkMaterials.fromChunkTag(sections, level.getMinSectionY(), pos, tag, level.registryAccess())
                    .applyToMapSections(sections, level.getMinSectionY());
        }
    }
}
