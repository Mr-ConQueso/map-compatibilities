package net.mrconqueso.mapcompatibilities.compat;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

public final class ChunkMaterials {
    private static final boolean DOMUM = CompatMods.domum();

    private ChunkMaterials() {}

    public static boolean supports(Block block) {
        return DOMUM && DomumMaterials.isArchitecture(block);
    }

    public static MaterialSnapshot fromLoadedChunk(LevelChunk chunk) {
        Map<Long, MaterialSnapshot.Entry> entries = new HashMap<>();
        HolderLookup.Provider registries = chunk.getLevel().registryAccess();
        for (BlockPos pos : chunk.getBlockEntitiesPos()) {
            BlockState state = chunk.getBlockState(pos);
            if (!supports(state.getBlock())) {
                continue;
            }
            BlockEntity entity = chunk.getBlockEntities().get(pos);
            if (entity != null && (entity.isRemoved() || !entity.getBlockState().is(state.getBlock()))) {
                entity = null;
            }
            add(entries, pos, state, entity, entity == null ? chunk.getBlockEntityNbt(pos) : null, registries);
        }
        return MaterialSnapshot.of(entries);
    }

    public static MaterialSnapshot fromChunkTag(LevelChunk chunk, ChunkPos chunkPos, CompoundTag chunkTag, HolderLookup.Provider registries) {
        Map<Long, MaterialSnapshot.Entry> entries = new HashMap<>();
        ListTag entities = chunkTag.getList("block_entities", Tag.TAG_COMPOUND);
        for (int i = 0; i < entities.size(); i++) {
            CompoundTag tag = entities.getCompound(i);
            BlockPos pos = BlockEntity.getPosFromTag(tag);
            if ((pos.getX() >> 4) == chunkPos.x && (pos.getZ() >> 4) == chunkPos.z && !chunk.isOutsideBuildHeight(pos)) {
                add(entries, pos, chunk.getBlockState(pos), null, tag, registries);
            }
        }
        return MaterialSnapshot.of(entries);
    }

    private static void add(Map<Long, MaterialSnapshot.Entry> entries, BlockPos pos, BlockState state,
                            @Nullable BlockEntity entity, @Nullable CompoundTag tag, HolderLookup.Provider registries) {
        Block block = state.getBlock();
        BlockState material = DOMUM && DomumMaterials.isArchitecture(block)
                ? DomumMaterials.resolve(block, entity, tag, registries) : null;
        if (material != null && !material.isAir() && !material.is(block)) {
            entries.put(pos.asLong(), new MaterialSnapshot.Entry(block, material));
        }
    }
}
