package net.mrconqueso.mapcompatibilities;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.mrconqueso.mapcompatibilities.compat.CompatMods;
import net.mrconqueso.mapcompatibilities.compat.MaterialUpdates;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@Mod("mapcompatibilities")
public final class MapCompatibilities {
    public MapCompatibilities() {
        if (!CompatMods.enabled()) return;

        MaterialUpdates.initialize();
        NeoForge.EVENT_BUS.addListener((LevelEvent.Load event) -> {
            if (event.getLevel() instanceof Level level) MaterialUpdates.levelLoaded(level);
        });
        NeoForge.EVENT_BUS.addListener((LevelEvent.Unload event) -> {
            if (event.getLevel() instanceof Level level) MaterialUpdates.levelUnloaded(level);
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (ChunkEvent.Load event) -> {
            if (event.getChunk() instanceof LevelChunk chunk) MaterialUpdates.chunkLoaded(chunk);
        });
        NeoForge.EVENT_BUS.addListener((ChunkEvent.Unload event) -> {
            if (event.getChunk() instanceof LevelChunk chunk) MaterialUpdates.chunkUnloaded(chunk);
        });
        NeoForge.EVENT_BUS.addListener((LevelTickEvent.Post event) -> MaterialUpdates.tick(event.getLevel()));
    }
}
