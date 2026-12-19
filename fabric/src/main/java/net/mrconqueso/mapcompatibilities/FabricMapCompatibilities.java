package net.mrconqueso.mapcompatibilities;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.mrconqueso.mapcompatibilities.compat.CompatMods;
import net.mrconqueso.mapcompatibilities.compat.MaterialUpdates;

public final class FabricMapCompatibilities implements ModInitializer {
    @Override
    public void onInitialize() {
        if (!CompatMods.enabled()) return;

        MaterialUpdates.initialize();
        ServerWorldEvents.LOAD.register((server, level) -> MaterialUpdates.levelLoaded(level));
        ServerWorldEvents.UNLOAD.register((server, level) -> MaterialUpdates.levelUnloaded(level));
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk) -> MaterialUpdates.chunkLoaded(chunk));
        ServerChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> MaterialUpdates.chunkUnloaded(chunk));
        ServerTickEvents.END_WORLD_TICK.register(MaterialUpdates::tick);
    }
}
