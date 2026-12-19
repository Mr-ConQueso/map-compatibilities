package net.mrconqueso.mapcompatibilities.compat;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import org.jetbrains.annotations.Nullable;

public final class StorageMaterials {
    private StorageMaterials() {}

    @Nullable
    public static BlockState fromTag(BlockState state, CompoundTag tag) {
        CompoundTag design = tag.getCompound(tag.contains("Style") ? "Style" : "framedDrawerModelData");
        return select(state, item(design.getString("side")), item(design.getString("front")));
    }

    @Nullable
    private static Item item(String name) {
        ResourceLocation id = ResourceLocation.tryParse(name);
        return id == null ? null : BuiltInRegistries.ITEM.get(id);
    }

    @Nullable
    public static BlockState select(BlockState state, @Nullable Item side, @Nullable Item front) {
        // Titanium defines its own facing property and drawers also have a subfacing.
        boolean facingUp = state.getBlock().getStateDefinition().getProperty("facing") instanceof DirectionProperty facing
                && state.getValue(facing) == Direction.UP;
        Item material = facingUp ? front : side;
        if (!(material instanceof BlockItem)) {
            material = facingUp ? side : front;
        }
        return material instanceof BlockItem blockItem ? blockItem.getBlock().defaultBlockState() : null;
    }
}
