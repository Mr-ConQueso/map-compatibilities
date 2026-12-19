package net.mrconqueso.mapcompatibilities.mixin.journeymap;

import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "journeymap.common.chunk.JMChunkSnapshot", remap = false)
public interface SnapshotAccessor {
    @Accessor(value = "sections", remap = false)
    LevelChunkSection[] mapcompatibilities$getSections();
}
