package net.mrconqueso.mapcompatibilities.compat.fabric;

import com.koudesuk.functionalstorage.block.FramedBlock;
import com.koudesuk.functionalstorage.client.model.FramedDrawerModelData;
import net.fabricmc.fabric.api.rendering.data.v1.RenderAttachmentBlockEntity;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.mrconqueso.mapcompatibilities.compat.CompatMods;
import net.mrconqueso.mapcompatibilities.compat.StorageMaterials;
import org.jetbrains.annotations.Nullable;

public final class ChunkMaterialsImpl {
    private static final boolean STORAGE = CompatMods.loaded("functionalstorage");

    private ChunkMaterialsImpl() {}

    public static boolean supportsPlatformBlock(Block block) {
        return STORAGE && block instanceof FramedBlock;
    }

    // These six drawer types expose their design through Fabric's legacy attachment API.
    @SuppressWarnings("deprecation")
    @Nullable
    public static BlockState platformMaterial(BlockState state, @Nullable BlockEntity entity, @Nullable CompoundTag tag,
                                              HolderLookup.Provider registries) {
        // Read the attached design without serializing drawer contents.
        if (entity instanceof RenderAttachmentBlockEntity tile
                && tile.getRenderAttachmentData() instanceof FramedDrawerModelData model) {
            var design = model.getDesign();
            return StorageMaterials.select(state, design.get("side"), design.get("front"));
        }
        return tag == null ? null : StorageMaterials.fromTag(state, tag);
    }
}
