package net.mrconqueso.mapcompatibilities.compat;

import appeng.api.parts.IPartHost;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

final class Ae2Materials {
    private static final ResourceLocation CABLE_BUS = new ResourceLocation("ae2", "cable_bus");

    private Ae2Materials() {}

    static boolean supports(Block block) {
        return CABLE_BUS.equals(BuiltInRegistries.BLOCK.getKey(block));
    }

    @Nullable
    static BlockState resolve(@Nullable BlockEntity entity, @Nullable CompoundTag tag) {
        // A side-only facade should never turn a cable into a solid roof on a map.
        if (entity instanceof IPartHost host) {
            var top = host.getFacadeContainer().getFacade(Direction.UP);
            return top == null ? null : top.getBlockState();
        }
        return tag == null ? null : fromTag(tag);
    }

    @Nullable
    static BlockState fromTag(CompoundTag tag) {
        // AE2 15 stores the facade ItemStack, whose tag names the material item.
        var id = ResourceLocation.tryParse(tag.getCompound("facadeUp").getCompound("tag").getString("item"));
        return id != null && BuiltInRegistries.ITEM.get(id) instanceof BlockItem item
                ? item.getBlock().defaultBlockState() : null;
    }
}
