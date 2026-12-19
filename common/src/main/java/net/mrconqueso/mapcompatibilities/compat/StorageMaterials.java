package net.mrconqueso.mapcompatibilities.compat;

import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import org.jetbrains.annotations.Nullable;

public final class StorageMaterials {
    public interface Design {
        @Nullable Map<String, Item> mapcompatibilities$getDesign();
    }

    private StorageMaterials() {}

    static boolean supports(Block block) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        return id.getNamespace().equals("functionalstorage") && id.getPath().contains("framed_");
    }

    @Nullable
    static BlockState resolve(BlockState state, @Nullable BlockEntity entity, @Nullable CompoundTag tag) {
        // Read only the design. Saving a live drawer would also serialize its inventory.
        if (entity instanceof Design tile) {
            var design = tile.mapcompatibilities$getDesign();
            if (design == null) {
                return null;
            }
            return select(state, design.get("side"), design.get("front"));
        }
        return tag == null ? null : fromTag(state, tag);
    }

    @Nullable
    static BlockState fromTag(BlockState state, CompoundTag tag) {
        CompoundTag design = tag.getCompound("framedDrawerModelData");
        return select(state, item(design.getString("side")), item(design.getString("front")));
    }

    @Nullable
    private static Item item(String name) {
        ResourceLocation id = ResourceLocation.tryParse(name);
        return id == null ? null : BuiltInRegistries.ITEM.get(id);
    }

    @Nullable
    private static BlockState select(BlockState state, @Nullable Item side, @Nullable Item front) {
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
