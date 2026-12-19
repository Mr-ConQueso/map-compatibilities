package net.mrconqueso.mapcompatibilities.forge;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.mrconqueso.mapcompatibilities.compat.ChunkMaterials;
import net.mrconqueso.mapcompatibilities.compat.CompatMods;
import net.mrconqueso.mapcompatibilities.compat.MaterialUpdates;

@Mod("mapcompatibilities")
public final class MapCompatibilitiesForge {
    public MapCompatibilitiesForge() {
        if (!CompatMods.enabled()) {
            return;
        }
        if (CompatMods.domum()) {
            ChunkMaterials.registerDomum(new DomumProvider());
        }
        MinecraftForge.EVENT_BUS.addListener((LevelEvent.Load event) -> {
            if (event.getLevel() instanceof Level level) {
                MaterialUpdates.levelLoaded(level);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((LevelEvent.Unload event) -> {
            if (event.getLevel() instanceof Level level) {
                MaterialUpdates.levelUnloaded(level);
            }
        });
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (ChunkEvent.Load event) -> {
            if (event.getChunk() instanceof LevelChunk chunk) {
                MaterialUpdates.chunkLoaded(chunk);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((ChunkEvent.Unload event) -> {
            if (event.getChunk() instanceof LevelChunk chunk) {
                MaterialUpdates.chunkUnloaded(chunk);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((TickEvent.LevelTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                MaterialUpdates.tick(event.level);
            }
        });
    }
}
