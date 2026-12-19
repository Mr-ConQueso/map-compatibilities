package net.mrconqueso.mapcompatibilities.compat;

import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public record MaterialSnapshot(Map<Long, Entry> entries, int fingerprint) {
    public static final MaterialSnapshot EMPTY = new MaterialSnapshot(Map.of(), 0);

    static MaterialSnapshot of(Map<Long, Entry> entries) {
        if (entries.isEmpty()) {
            return EMPTY;
        }
        int hash = 1;
        for (long position : entries.keySet().stream().sorted().toList()) {
            Entry entry = entries.get(position);
            hash = 31 * hash + Long.hashCode(position);
            hash = 31 * hash + BuiltInRegistries.BLOCK.getKey(entry.original()).hashCode();
            hash = 31 * hash + BuiltInRegistries.BLOCK.getKey(entry.material().getBlock()).hashCode();
        }
        return new MaterialSnapshot(Map.copyOf(entries), hash);
    }

    @Nullable
    public BlockState materialAt(long position, Block original) {
        Entry entry = entries.get(position);
        return entry != null && entry.original() == original ? entry.material() : null;
    }

    public int addToChunkHash(int chunkHash) {
        return entries.isEmpty() ? chunkHash : 31 * chunkHash + fingerprint;
    }

    public record Entry(Block original, BlockState material) {}
}
