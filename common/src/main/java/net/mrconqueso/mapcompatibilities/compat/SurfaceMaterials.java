package net.mrconqueso.mapcompatibilities.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

final class SurfaceMaterials {
    private SurfaceMaterials() {}

    static boolean supports(ResourceLocation id, boolean oritechReframed) {
        return switch (id.getNamespace()) {
            // The addon stores facades on Oritech's own blocks, including machine connections.
            case "oritech" -> oritechReframed && switch (id.getPath()) {
                case "framed_item_pipe", "framed_item_pipe_connection",
                     "framed_fluid_pipe", "framed_fluid_pipe_connection",
                     "framed_energy_pipe", "framed_energy_pipe_connection",
                     "framed_superconductor", "framed_superconductor_connection" -> true;
                default -> false;
            };
            case "create" -> id.getPath().startsWith("copycat_");
            case "copycats", "framedblocks", "framedblocks_fabric", "reframed" -> true;
            default -> false;
        };
    }

    @Nullable
    static BlockState resolve(ResourceLocation id, @Nullable CompoundTag tag) {
        if (tag == null) {
            return null;
        }
        if (id.getNamespace().equals("oritech")) {
            // An empty current compound explicitly clears a previous facade.
            String key = tag.contains("oritech_reframed:pipe_facade", Tag.TAG_COMPOUND)
                    ? "oritech_reframed:pipe_facade" : "eotf_space:pipe_facade";
            return read(tag.getCompound(key).getCompound("Material"));
        }
        if (id.getNamespace().equals("reframed")) {
            // ReFramedDoubleEntity adds a second theme to the single-theme format.
            BlockState first = read(tag.getCompound("s1"));
            return first != null ? first : read(tag.getCompound("s2"));
        }
        if (id.getNamespace().equals("framedblocks") || id.getNamespace().equals("framedblocks_fabric")) {
            BlockState first = read(tag.getCompound("camo").getCompound("state"));
            return first != null ? first : read(tag.getCompound("camo_two").getCompound("state"));
        }

        BlockState single = read(tag.getCompound("Material"));
        if (single != null || !id.getNamespace().equals("copycats")) {
            return single;
        }
        // Multipart Copycats++ has no universal top face. Prefer a named top,
        // then use stable part order so reloading a chunk cannot change its color.
        CompoundTag parts = tag.getCompound("material_data");
        BlockState top = read(parts.getCompound("top").getCompound("material"));
        if (top != null) {
            return top;
        }
        for (String part : parts.getAllKeys().stream().sorted().toList()) {
            BlockState material = read(parts.getCompound(part).getCompound("material"));
            if (material != null) {
                return material;
            }
        }
        return null;
    }

    @Nullable
    private static BlockState read(CompoundTag state) {
        String name = state.getString("Name");
        if (name.isEmpty() || name.equals("create:copycat_base") || name.equals("copycats:copycat_base")) {
            return null;
        }
        return BlockState.CODEC.parse(NbtOps.INSTANCE, state).result().filter(value -> !value.isAir()).orElse(null);
    }
}
