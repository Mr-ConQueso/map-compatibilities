package net.mrconqueso.mapcompatibilities.compat;

import com.ldtteam.domumornamentum.block.IMateriallyTexturedBlock;
import com.ldtteam.domumornamentum.block.IMateriallyTexturedBlockComponent;
import com.ldtteam.domumornamentum.client.model.data.MaterialTextureData;
import com.ldtteam.domumornamentum.entity.block.IMateriallyTexturedBlockEntity;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

public final class DomumMaterials {
    private DomumMaterials() {}

    public static boolean isArchitecture(Block block) {
        return block instanceof IMateriallyTexturedBlock;
    }

    public static MaterialSnapshot fromLoadedChunk(LevelChunk chunk) {
        Map<Long, MaterialSnapshot.Entry> entries = new HashMap<>();
        HolderLookup.Provider registries = chunk.getLevel().registryAccess();
        for (BlockPos pos : chunk.getBlockEntitiesPos()) {
            BlockState state = chunk.getBlockState(pos);
            if (!isArchitecture(state.getBlock())) {
                continue;
            }
            BlockEntity entity = chunk.getBlockEntities().get(pos);
            if (entity instanceof IMateriallyTexturedBlockEntity textured && !entity.isRemoved() && entity.getBlockState().is(state.getBlock())) {
                add(entries, pos, state, textured.getTextureData());
            } else {
                addFromTag(entries, pos, state, chunk.getBlockEntityNbt(pos), registries);
            }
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
                addFromTag(entries, pos, chunk.getBlockState(pos), tag, registries);
            }
        }
        return MaterialSnapshot.of(entries);
    }

    private static void addFromTag(Map<Long, MaterialSnapshot.Entry> entries, BlockPos pos, BlockState state,
                                   @Nullable CompoundTag tag, HolderLookup.Provider registries) {
        if (isArchitecture(state.getBlock()) && tag != null && tag.contains("textureData", Tag.TAG_COMPOUND)) {
            MaterialTextureData.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.getCompound("textureData"))
                    .resultOrPartial().ifPresent(data -> add(entries, pos, state, data));
        }
    }

    private static void add(Map<Long, MaterialSnapshot.Entry> entries, BlockPos pos, BlockState state,
                            @Nullable MaterialTextureData data) {
        if (data == null || !(state.getBlock() instanceof IMateriallyTexturedBlock textured)) {
            return;
        }
        IMateriallyTexturedBlockComponent main = textured.getMainComponent();
        Block material = main == null ? null : data.getTexturedComponents().get(main.getId());
        if (material == null || isArchitecture(material) || BuiltInRegistries.BLOCK.getResourceKey(material).isEmpty()) {
            return;
        }
        BlockState materialState = material.defaultBlockState();
        if (!materialState.isAir()) {
            entries.put(pos.asLong(), new MaterialSnapshot.Entry(state.getBlock(), materialState));
        }
    }
}
