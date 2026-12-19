package net.mrconqueso.mapcompatibilities.compat.neoforge;

import com.buuz135.functionalstorage.block.FramedBlock;
import com.buuz135.functionalstorage.block.tile.FramedTile;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.mrconqueso.mapcompatibilities.compat.CompatMods;
import net.mrconqueso.mapcompatibilities.compat.StorageMaterials;
import org.jetbrains.annotations.Nullable;

public final class ChunkMaterialsImpl {
    private static final boolean DOMUM = CompatMods.domum();
    private static final boolean STORAGE = CompatMods.loaded("functionalstorage");

    private ChunkMaterialsImpl() {}

    public static boolean supportsPlatformBlock(Block block) {
        return (DOMUM && DomumMaterials.isArchitecture(block))
                || (STORAGE && block instanceof FramedBlock);
    }

    @Nullable
    public static BlockState platformMaterial(BlockState state, @Nullable BlockEntity entity, @Nullable CompoundTag tag,
                                              HolderLookup.Provider registries) {
        Block block = state.getBlock();
        if (DOMUM && DomumMaterials.isArchitecture(block)) {
            return DomumMaterials.resolve(block, entity, tag, registries);
        }
        if (STORAGE && entity instanceof FramedTile tile) {
            var model = tile.getFramedDrawerModelData();
            if (model == null) return null;
            var design = model.getDesign();
            return StorageMaterials.select(state, design.get("side"), design.get("front"));
        }
        return tag == null ? null : StorageMaterials.fromTag(state, tag);
    }
}
