package net.mrconqueso.mapcompatibilities.compat;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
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
    private static DomumProvider domum;
    private static final boolean STORAGE = CompatMods.functionalStorage();
    private static final boolean AE2 = CompatMods.ae2();

    private ChunkMaterials() {}

    // Domum is Forge-only on 1.20.1. Install the adapter once during mod initialization.
    public interface DomumProvider {
        boolean isArchitecture(Block block);

        @Nullable BlockState resolve(Block block, @Nullable BlockEntity entity, @Nullable CompoundTag tag);
    }

    public static void registerDomum(DomumProvider provider) {
        domum = provider;
    }

    public static boolean supports(Block block) {
        return (domum != null && domum.isArchitecture(block))
                || (STORAGE && StorageMaterials.supports(block))
                || (AE2 && Ae2Materials.supports(block))
                || SurfaceMaterials.supports(BuiltInRegistries.BLOCK.getKey(block));
    }

    public static MaterialSnapshot fromLoadedChunk(LevelChunk chunk) {
        Map<Long, MaterialSnapshot.Entry> entries = new HashMap<>();
        for (BlockPos pos : chunk.getBlockEntitiesPos()) {
            BlockState state = chunk.getBlockState(pos);
            if (!supports(state.getBlock())) {
                continue;
            }
            BlockEntity entity = chunk.getBlockEntities().get(pos);
            if (entity != null && (entity.isRemoved() || !entity.getBlockState().is(state.getBlock()))) {
                entity = null;
            }
            add(entries, pos, state, entity, entity == null ? chunk.getBlockEntityNbt(pos) : null);
        }
        return MaterialSnapshot.of(entries);
    }

    public static MaterialSnapshot fromChunkTag(LevelChunkSection[] sections, int minSection, ChunkPos chunkPos,
                                                CompoundTag chunkTag) {
        Map<Long, MaterialSnapshot.Entry> entries = new HashMap<>();
        ListTag entities = chunkTag.getList("block_entities", Tag.TAG_COMPOUND);
        for (int i = 0; i < entities.size(); i++) {
            CompoundTag tag = entities.getCompound(i);
            BlockPos pos = BlockEntity.getPosFromTag(tag);
            int index = (pos.getY() >> 4) - minSection;
            if ((pos.getX() >> 4) == chunkPos.x && (pos.getZ() >> 4) == chunkPos.z
                    && index >= 0 && index < sections.length && sections[index] != null) {
                BlockState state = sections[index].getBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15);
                add(entries, pos, state, null, tag);
            }
        }
        return MaterialSnapshot.of(entries);
    }

    private static void add(Map<Long, MaterialSnapshot.Entry> entries, BlockPos pos, BlockState state,
                            @Nullable BlockEntity entity, @Nullable CompoundTag tag) {
        Block block = state.getBlock();
        BlockState material;
        if (domum != null && domum.isArchitecture(block)) {
            material = domum.resolve(block, entity, tag);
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
            material = SurfaceMaterials.resolve(id, entity == null ? tag : entity.saveWithoutMetadata());
        }
        if (material != null && !material.isAir() && !material.is(block)) {
            entries.put(pos.asLong(), new MaterialSnapshot.Entry(block, material));
        }
    }
}
