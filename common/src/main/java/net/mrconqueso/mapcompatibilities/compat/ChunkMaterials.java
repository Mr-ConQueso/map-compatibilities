package net.mrconqueso.mapcompatibilities.compat;

import dev.architectury.injectables.annotations.ExpectPlatform;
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
    private static final boolean AE2 = CompatMods.loaded("ae2");
    private static final boolean ORITECH_REFRAMED = CompatMods.loaded("oritech_reframed");

    private ChunkMaterials() {}

    public static boolean supports(Block block) {
        return (AE2 && Ae2Materials.supports(block)) || supportsPlatformBlock(block)
                || SurfaceMaterials.supports(BuiltInRegistries.BLOCK.getKey(block), ORITECH_REFRAMED);
    }

    @ExpectPlatform
    public static boolean supportsPlatformBlock(Block block) {
        throw new AssertionError();
    }

    @ExpectPlatform
    @Nullable
    public static BlockState platformMaterial(BlockState state, @Nullable BlockEntity entity, @Nullable CompoundTag tag,
                                              HolderLookup.Provider registries) {
        throw new AssertionError();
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
        if (AE2 && Ae2Materials.supports(block)) {
            material = Ae2Materials.resolve(entity, tag);
        } else if (supportsPlatformBlock(block)) {
            material = platformMaterial(state, entity, tag, registries);
        } else {
            var id = BuiltInRegistries.BLOCK.getKey(block);
            if (!SurfaceMaterials.supports(id, ORITECH_REFRAMED)) {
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
