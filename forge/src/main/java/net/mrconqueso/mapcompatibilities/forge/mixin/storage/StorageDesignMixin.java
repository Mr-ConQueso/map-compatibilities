package net.mrconqueso.mapcompatibilities.forge.mixin.storage;

import com.buuz135.functionalstorage.block.tile.CompactingFramedDrawerTile;
import com.buuz135.functionalstorage.block.tile.FramedControllerExtensionTile;
import com.buuz135.functionalstorage.block.tile.FramedDrawerControllerTile;
import com.buuz135.functionalstorage.block.tile.FramedDrawerTile;
import com.buuz135.functionalstorage.block.tile.FramedSimpleCompactingDrawerTile;
import com.buuz135.functionalstorage.client.model.FramedDrawerModelData;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.mrconqueso.mapcompatibilities.compat.StorageMaterials;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

// Before Functional Storage added FramedTile, each tile exposed the same public getter independently.
@Mixin(value = {
        FramedDrawerTile.class,
        FramedSimpleCompactingDrawerTile.class,
        CompactingFramedDrawerTile.class,
        FramedDrawerControllerTile.class,
        FramedControllerExtensionTile.class
}, remap = false)
abstract class StorageDesignMixin implements StorageMaterials.Design {
    @Shadow(remap = false)
    public abstract FramedDrawerModelData getFramedDrawerModelData();

    @Override
    public @Nullable Map<String, Item> mapcompatibilities$getDesign() {
        var model = getFramedDrawerModelData();
        return model == null ? null : model.getDesign();
    }
}
