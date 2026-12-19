package net.mrconqueso.mapcompatibilities.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

final class SurfaceMaterials {
    private SurfaceMaterials() {}

    static boolean supports(Identifier id) {
        return switch (id.getNamespace()) {
            case "create" -> id.getPath().startsWith("copycat_");
            case "copycats", "framedblocks" -> true;
            default -> false;
        };
    }

    @Nullable
    static BlockState resolve(Identifier id, @Nullable CompoundTag tag) {
        if (tag == null) {
            return null;
        }
        if (id.getNamespace().equals("framedblocks")) {
            // Framed Blocks for Fabric stores direct states, including double panels.
            if (tag.contains("Camo")) {
                return read(tag.getCompoundOrEmpty("Camo"));
            }
            if (tag.contains("CamoFront") || tag.contains("CamoBack")) {
                BlockState front = read(tag.getCompoundOrEmpty("CamoFront"));
                return front != null ? front : read(tag.getCompoundOrEmpty("CamoBack"));
            }
            BlockState first = read(tag.getCompoundOrEmpty("camo").getCompoundOrEmpty("state"));
            return first != null ? first : read(tag.getCompoundOrEmpty("camo_two").getCompoundOrEmpty("state"));
        }

        BlockState single = read(tag.getCompoundOrEmpty("Material"));
        if (single != null || !id.getNamespace().equals("copycats")) {
            return single;
        }
        // Multipart Copycats++ has no universal top face. Prefer a named top,
        // then use stable part order so reloading a chunk cannot change its color.
        CompoundTag parts = tag.getCompoundOrEmpty("material_data");
        BlockState top = read(parts.getCompoundOrEmpty("top").getCompoundOrEmpty("material"));
        if (top != null) {
            return top;
        }
        for (String part : parts.keySet().stream().sorted().toList()) {
            BlockState material = read(parts.getCompoundOrEmpty(part).getCompoundOrEmpty("material"));
            if (material != null) {
                return material;
            }
        }
        return null;
    }

    @Nullable
    private static BlockState read(CompoundTag state) {
        String name = state.getStringOr("Name", "");
        if (name.isEmpty() || name.equals("create:copycat_base") || name.equals("copycats:copycat_base")) {
            return null;
        }
        return BlockState.CODEC.parse(NbtOps.INSTANCE, state).result().filter(value -> !value.isAir()).orElse(null);
    }
}
