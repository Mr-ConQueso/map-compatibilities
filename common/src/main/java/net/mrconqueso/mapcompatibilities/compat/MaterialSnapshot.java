package net.mrconqueso.mapcompatibilities.compat;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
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
            hash = 31 * hash + entry.material().toString().hashCode();
        }
        return new MaterialSnapshot(Map.copyOf(entries), hash);
    }

    @Nullable
    public BlockState materialAt(long position, Block original) {
        Entry entry = entries.get(position);
        return entry != null && entry.original() == original ? entry.material() : null;
    }

    // Map writers can pass either local or world X/Z to LevelChunk.getBlockState.
    public static BlockState mapState(LevelChunk chunk, BlockPos pos, BlockState original) {
        if (original == null || !original.hasBlockEntity()) {
            return original;
        }
        ChunkPos origin = chunk.getPos();
        long key = BlockPos.asLong(origin.getMinBlockX() + (pos.getX() & 15), pos.getY(),
                origin.getMinBlockZ() + (pos.getZ() & 15));
        BlockState material = ((MaterialChunk) chunk).mapcompatibilities$getMaterials().materialAt(key, original.getBlock());
        return material == null ? original : material;
    }

    // JourneyMap copies the section array, but shares its elements with the live chunk.
    public void applyToMapSections(LevelChunkSection[] sections, int minSection) {
        if (entries.isEmpty()) {
            return;
        }
        boolean[] copied = new boolean[sections.length];
        entries.forEach((key, entry) -> {
            int index = (BlockPos.getY(key) >> 4) - minSection;
            if (index < 0 || index >= sections.length || sections[index] == null) {
                return;
            }
            int x = BlockPos.getX(key) & 15;
            int y = BlockPos.getY(key) & 15;
            int z = BlockPos.getZ(key) & 15;
            LevelChunkSection section = sections[index];
            if (!section.getBlockState(x, y, z).is(entry.original())) {
                return;
            }
            if (!copied[index]) {
                sections[index] = new LevelChunkSection(section.getStates().copy(), section.getBiomes());
                copied[index] = true;
            }
            sections[index].setBlockState(x, y, z, entry.material());
        });
    }

    public int addToChunkHash(int chunkHash) {
        return entries.isEmpty() ? chunkHash : 31 * chunkHash + fingerprint;
    }

    public record Entry(Block original, BlockState material) {}
}
