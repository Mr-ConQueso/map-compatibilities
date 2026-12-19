package net.mrconqueso.mapcompatibilities.compat.neoforge;

import com.ldtteam.domumornamentum.block.IMateriallyTexturedBlock;
import com.ldtteam.domumornamentum.block.IMateriallyTexturedBlockComponent;
import com.ldtteam.domumornamentum.block.decorative.DynamicTimberFrameBlock;
import com.ldtteam.domumornamentum.client.model.data.MaterialTextureData;
import com.ldtteam.domumornamentum.entity.block.DynamicTimberFrameBlockEntity;
import com.ldtteam.domumornamentum.entity.block.IMateriallyTexturedBlockEntity;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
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
    public static BlockState resolve(Block block, @Nullable BlockEntity entity, @Nullable CompoundTag tag,
                              HolderLookup.Provider registries) {
        if (!(block instanceof IMateriallyTexturedBlock textured)) {
            return null;
        }
        MaterialTextureData data = entity instanceof IMateriallyTexturedBlockEntity live
                ? live.getTextureData() : readTextures(tag, registries);
        BlockState main = select(textured, data);
        if (main != null || !(block instanceof DynamicTimberFrameBlock)) {
            return main;
        }

        // Dynamic frames also persist their center and frame separately.
        if (entity instanceof DynamicTimberFrameBlockEntity frame) {
            BlockState center = usable(frame.getCenterBlock());
            return center != null ? center : usable(frame.getFrameBlock());
        }
        if (tag == null) {
            return null;
        }
        BlockState center = namedBlock(tag.getString("primaryBlock"));
        return center != null ? center : namedBlock(tag.getString("secondaryBlock"));
    }

    @Nullable
    static MaterialTextureData readTextures(@Nullable CompoundTag tag, HolderLookup.Provider registries) {
        if (tag == null) {
            return null;
        }
        String key = tag.contains("textureData", Tag.TAG_COMPOUND) ? "textureData" : "originalTextureData";
        if (!tag.contains(key, Tag.TAG_COMPOUND)) {
            return null;
        }
        return MaterialTextureData.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE),
                tag.getCompound(key)).resultOrPartial().orElse(null);
    }

    @Nullable
    static BlockState select(IMateriallyTexturedBlock textured, @Nullable MaterialTextureData data) {
        if (data == null || data.isEmpty()) {
            return null;
        }
        var materials = data.getTexturedComponents();
        IMateriallyTexturedBlockComponent main = textured.getMainComponent();
        BlockState primary = main == null ? null : usable(materials.get(main.getId()));
        if (primary != null) {
            return primary;
        }
        // Only use components declared by this block, never arbitrary stale NBT entries.
        for (var component : textured.getComponents()) {
            BlockState fallback = usable(materials.get(component.getId()));
            if (fallback != null) {
                return fallback;
            }
        }
        return null;
    }

    @Nullable
    private static BlockState namedBlock(String name) {
        ResourceLocation id = ResourceLocation.tryParse(name);
        return id == null ? null : usable(BuiltInRegistries.BLOCK.get(id));
    }

    @Nullable
    private static BlockState usable(@Nullable Block material) {
        if (material == null || isArchitecture(material) || BuiltInRegistries.BLOCK.getResourceKey(material).isEmpty()) {
            return null;
        }
        BlockState state = material.defaultBlockState();
        return state.isAir() ? null : state;
    }
}
