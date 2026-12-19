package net.mrconqueso.mapcompatibilities.mixin.dh;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.seibel.distanthorizons.common.wrappers.block.BlockStateWrapper_neoforge;
import com.seibel.distanthorizons.common.wrappers.chunk.ChunkWrapper_neoforge;
import com.seibel.distanthorizons.core.dataObjects.fullData.sources.FullDataSourceV2;
import com.seibel.distanthorizons.core.dataObjects.transformers.LodDataBuilder;
import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.IChunkWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.misc.IMutableBlockPosWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.mrconqueso.mapcompatibilities.compat.DhMaterials;
import net.mrconqueso.mapcompatibilities.compat.DomumMaterials;
import net.mrconqueso.mapcompatibilities.compat.MaterialSnapshot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LodDataBuilder.class, remap = false)
abstract class LodDataBuilderMixin {
    @Inject(method = "createFromChunk", at = @At("HEAD"))
    private static void mapcompatibilities$captureSnapshot(ILevelWrapper level, IChunkWrapper chunk,
                                                           CallbackInfoReturnable<FullDataSourceV2> cir,
                                                           @Share("materials") LocalRef<MaterialSnapshot> materials) {
        materials.set(DhMaterials.buildSnapshot(chunk));
    }

    // The first two reads locate the top of the column. The third feeds the vertical run comparison.
    @WrapOperation(method = "createFromChunk", at = @At(value = "INVOKE", ordinal = 2, target =
            "Lcom/seibel/distanthorizons/core/wrapperInterfaces/chunk/IChunkWrapper;getBlockState(IIILcom/seibel/distanthorizons/core/wrapperInterfaces/misc/IMutableBlockPosWrapper;Lcom/seibel/distanthorizons/core/wrapperInterfaces/block/IBlockStateWrapper;)Lcom/seibel/distanthorizons/core/wrapperInterfaces/block/IBlockStateWrapper;"))
    private static IBlockStateWrapper mapcompatibilities$materialBeforeGrouping(
            IChunkWrapper chunk, int x, int y, int z, IMutableBlockPosWrapper mutablePos, IBlockStateWrapper guess,
            Operation<IBlockStateWrapper> original, @Local(argsOnly = true) ILevelWrapper level,
            @Share("materials") LocalRef<MaterialSnapshot> materials) {
        IBlockStateWrapper state = original.call(chunk, x, y, z, mutablePos, guess);
        MaterialSnapshot snapshot = materials.get();
        if (snapshot.entries().isEmpty() || !(chunk instanceof ChunkWrapper_neoforge wrapped)
                || !(state.getWrappedMcObject() instanceof BlockState architecture)
                || !DomumMaterials.isArchitecture(architecture.getBlock())) {
            return state;
        }
        ChunkPos pos = wrapped.getChunk().getPos();
        long blockPos = BlockPos.asLong(pos.getMinBlockX() + x, y, pos.getMinBlockZ() + z);
        BlockState material = snapshot.materialAt(blockPos, architecture.getBlock());
        return material == null ? state : BlockStateWrapper_neoforge.fromBlockState(material, level);
    }
}
