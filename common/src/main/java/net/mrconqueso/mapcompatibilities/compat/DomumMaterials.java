package net.mrconqueso.mapcompatibilities.compat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public final class DomumMaterials {
    private DomumMaterials() {}

    public static Map<ResourceLocation, Block> readTextures(@Nullable CompoundTag tag) {
        if (tag == null) {
            return Map.of();
        }
        String key = tag.contains("textureData", Tag.TAG_COMPOUND) ? "textureData" : "originalTextureData";
        var textures = tag.getCompound(key);
        Map<ResourceLocation, Block> result = new HashMap<>();
        for (String part : textures.getAllKeys()) {
            var id = ResourceLocation.tryParse(part);
            var material = ResourceLocation.tryParse(textures.getString(part));
            if (id != null && material != null) {
                BuiltInRegistries.BLOCK.getOptional(material).ifPresent(block -> result.put(id, block));
            }
        }
        return result;
    }

    @Nullable
    public static Block select(@Nullable ResourceLocation main, List<ResourceLocation> components,
                        Map<ResourceLocation, Block> textures) {
        Block primary = main == null ? null : textures.get(main);
        if (primary != null && !primary.defaultBlockState().isAir()) {
            return primary;
        }
        for (var component : components) {
            Block fallback = textures.get(component);
            if (fallback != null && !fallback.defaultBlockState().isAir()) {
                return fallback;
            }
        }
        return null;
    }
}
