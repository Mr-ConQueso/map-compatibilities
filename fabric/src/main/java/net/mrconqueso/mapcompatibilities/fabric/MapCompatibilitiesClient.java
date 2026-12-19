package net.mrconqueso.mapcompatibilities.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.multiplayer.ClientLevel;
import net.mrconqueso.mapcompatibilities.compat.CompatMods;
import org.jetbrains.annotations.Nullable;
import net.mrconqueso.mapcompatibilities.compat.MaterialUpdates;

public final class MapCompatibilitiesClient implements ClientModInitializer {
    private ClientLevel current;

    private void changeLevel(@Nullable ClientLevel level) {
        if (current != level) {
            if (current != null) {
                MaterialUpdates.levelUnloaded(current);
            }
            current = level;
            if (level != null) {
                MaterialUpdates.levelLoaded(level);
            }
        }
    }

    @Override
    public void onInitializeClient() {
        if (!CompatMods.enabled() || !CompatMods.clientRenderer()) {
            return;
        }
        ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> {
            changeLevel(level);
            MaterialUpdates.chunkLoaded(chunk);
        });
        ClientChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> MaterialUpdates.chunkUnloaded(chunk));
        ClientTickEvents.END_WORLD_TICK.register(MaterialUpdates::tick);
        ClientTickEvents.START_WORLD_TICK.register(this::changeLevel);
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> changeLevel(null));
    }
}
