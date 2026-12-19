package net.mrconqueso.mapcompatibilities.compat;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.jetbrains.annotations.Nullable;

public final class ChunkMaterials {
    private static final boolean DOMUM = CompatMods.domum();
    private static final boolean STORAGE = CompatMods.functionalStorage();
    private static final boolean AE2 = CompatMods.ae2();

    private ChunkMaterials() {}

    public static boolean supports(Block block) {
        return (DOMUM && DomumMaterials.isArchitecture(block))
                || (STORAGE && StorageMaterials.supports(block))
                || (AE2 && Ae2Materials.supports(block))
                || SurfaceMaterials.supports(BuiltInRegistries.BLOCK.getKey(block));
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

    public static MaterialSnapshot fromChunkTag(LevelChunkSection[] sections, int minSection, ChunkPos chunkPos,
                                                CompoundTag chunkTag, HolderLookup.Provider registries) {
        Map<Long, MaterialSnapshot.Entry> entries = new HashMap<>();
        ListTag entities = chunkTag.getList("block_entities", Tag.TAG_COMPOUND);
        for (int i = 0; i < entities.size(); i++) {
            CompoundTag tag = entities.getCompound(i);
            BlockPos pos = BlockEntity.getPosFromTag(tag);
            int index = (pos.getY() >> 4) - minSection;
            if ((pos.getX() >> 4) == chunkPos.x && (pos.getZ() >> 4) == chunkPos.z
                    && index >= 0 && index < sections.length && sections[index] != null) {
                BlockState state = sections[index].getBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15);
                add(entries, pos, state, null, tag, registries);
            }
        }
        return MaterialSnapshot.of(entries);
    }

    private static void add(Map<Long, MaterialSnapshot.Entry> entries, BlockPos pos, BlockState state,
                            @Nullable BlockEntity entity, @Nullable CompoundTag tag, HolderLookup.Provider registries) {
        Block block = state.getBlock();
        BlockState material;
        if (DOMUM && DomumMaterials.isArchitecture(block)) {
            material = DomumMaterials.resolve(block, entity, tag, registries);
        } else if (STORAGE && StorageMaterials.supports(block)) {
            material = StorageMaterials.resolve(state, entity, tag);
        } else if (AE2 && Ae2Materials.supports(block)) {
            material = Ae2Materials.resolve(entity, tag);
        } else {
            var id = BuiltInRegistries.BLOCK.getKey(block);
            if (!SurfaceMaterials.supports(id)) {
                return;
            }
            // Use the same format for live entities and DH's offline chunk reads.
            material = SurfaceMaterials.resolve(id, entity == null ? tag : entity.saveCustomOnly(registries));
        }
        if (material != null && !material.isAir() && !material.is(block)) {
            entries.put(pos.asLong(), new MaterialSnapshot.Entry(block, material));
        }
    }
}
