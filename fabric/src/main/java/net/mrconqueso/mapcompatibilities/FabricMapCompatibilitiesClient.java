package net.mrconqueso.mapcompatibilities;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.multiplayer.ClientLevel;
import net.mrconqueso.mapcompatibilities.compat.CompatMods;
import net.mrconqueso.mapcompatibilities.compat.MaterialUpdates;

public final class FabricMapCompatibilitiesClient implements ClientModInitializer {
    private ClientLevel current;

    private void changeLevel(ClientLevel next) {
        if (current != null) MaterialUpdates.levelUnloaded(current);
        current = next;
        if (next != null) MaterialUpdates.levelLoaded(next);
    }

    @Override
    public void onInitializeClient() {
        if (!CompatMods.enabled() || !CompatMods.clientRenderer()) return;

        ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register((client, level) -> changeLevel(level));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> changeLevel(null));
        ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> MaterialUpdates.chunkLoaded(chunk));
        ClientChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> MaterialUpdates.chunkUnloaded(chunk));
        ClientTickEvents.END_WORLD_TICK.register(MaterialUpdates::tick);
    }
}
