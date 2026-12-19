package net.mrconqueso.mapcompatibilities.compat;

import com.ldtteam.domumornamentum.block.IMateriallyTexturedBlock;
import com.ldtteam.domumornamentum.block.IMateriallyTexturedBlockComponent;
import com.ldtteam.domumornamentum.client.model.data.MaterialTextureData;
import com.ldtteam.domumornamentum.entity.block.IMateriallyTexturedBlockEntity;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class DomumMaterials {
    private DomumMaterials() {}

    public static boolean isArchitecture(Block block) {
        return block instanceof IMateriallyTexturedBlock;
    }

    @Nullable
    static BlockState resolve(Block block, @Nullable BlockEntity entity, @Nullable CompoundTag tag,
                              HolderLookup.Provider registries) {
        MaterialTextureData data = null;
        if (entity instanceof IMateriallyTexturedBlockEntity textured) {
            data = textured.getTextureData();
        } else if (tag != null && tag.contains("textureData", Tag.TAG_COMPOUND)) {
            data = MaterialTextureData.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE),
                    tag.getCompound("textureData")).resultOrPartial().orElse(null);
        }
        if (data == null || !(block instanceof IMateriallyTexturedBlock textured)) {
            return null;
        }
        IMateriallyTexturedBlockComponent main = textured.getMainComponent();
        Block material = main == null ? null : data.getTexturedComponents().get(main.getId());
        if (material == null || isArchitecture(material) || BuiltInRegistries.BLOCK.getResourceKey(material).isEmpty()) {
            return null;
        }
        return material.defaultBlockState();
    }
}
