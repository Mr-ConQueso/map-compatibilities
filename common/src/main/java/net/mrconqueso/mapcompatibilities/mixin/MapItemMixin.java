package net.mrconqueso.mapcompatibilities.mixin;

import com.llamalad7.mixinextras.injector.ModifyReceiver;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.mrconqueso.mapcompatibilities.compat.MaterialSnapshot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MapItem.class)
abstract class MapItemMixin {
    // Change the transparent-surface check and the final color, preserving vanilla fluid depth.
    @ModifyReceiver(method = "update", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/level/block/state/BlockState;getMapColor(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/MapColor;"))
    private BlockState mapcompatibilities$mapColor(BlockState state, BlockGetter level, BlockPos pos,
                                                   @Local LevelChunk chunk) {
        return MaterialSnapshot.mapState(chunk, pos, state);
    }
}
