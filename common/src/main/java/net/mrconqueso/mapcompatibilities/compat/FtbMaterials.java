package net.mrconqueso.mapcompatibilities.compat;

import dev.ftb.mods.ftbchunks.client.FTBChunksClient;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.LevelChunk;

final class FtbMaterials {
    private FtbMaterials() {}

    static void invalidate(LevelChunk chunk, MaterialSnapshot before, MaterialSnapshot after) {
        if (Minecraft.getInstance().level != chunk.getLevel()) {
            return;
        }
        // FTB deduplicates columns. Include newly uncovered positions as well as additions.
        before.entries().forEach((pos, old) -> {
            if (!old.equals(after.entries().get(pos))) {
                FTBChunksClient.INSTANCE.rerender(BlockPos.of(pos));
            }
        });
        after.entries().keySet().forEach(pos -> {
            if (!before.entries().containsKey(pos)) {
                FTBChunksClient.INSTANCE.rerender(BlockPos.of(pos));
            }
        });
    }
}
