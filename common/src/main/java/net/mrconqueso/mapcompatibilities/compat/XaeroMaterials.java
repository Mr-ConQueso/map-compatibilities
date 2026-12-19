package net.mrconqueso.mapcompatibilities.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.chunk.LevelChunk;
import xaero.map.core.XaeroWorldMapCore;

final class XaeroMaterials {
    private XaeroMaterials() {}

    static void invalidate(LevelChunk chunk) {
        if (Minecraft.getInstance().level == chunk.getLevel()) {
            XaeroWorldMapCore.chunkUpdateCallback(chunk.getPos().x(), chunk.getPos().z());
        }
    }
}
