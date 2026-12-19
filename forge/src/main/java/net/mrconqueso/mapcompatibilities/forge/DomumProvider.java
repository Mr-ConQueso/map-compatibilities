package net.mrconqueso.mapcompatibilities.forge;

import com.ldtteam.domumornamentum.block.IMateriallyTexturedBlock;
import com.ldtteam.domumornamentum.block.IMateriallyTexturedBlockComponent;
import com.ldtteam.domumornamentum.block.decorative.DynamicTimberFrameBlock;
import com.ldtteam.domumornamentum.entity.block.DynamicTimberFrameBlockEntity;
import com.ldtteam.domumornamentum.entity.block.IMateriallyTexturedBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.mrconqueso.mapcompatibilities.compat.ChunkMaterials;
import net.mrconqueso.mapcompatibilities.compat.DomumMaterials;
import org.jetbrains.annotations.Nullable;

final class DomumProvider implements ChunkMaterials.DomumProvider {

    @Override
    public boolean isArchitecture(Block block) {
        return block instanceof IMateriallyTexturedBlock;
    }

    @Override
    @Nullable
    public BlockState resolve(Block block, @Nullable BlockEntity entity, @Nullable CompoundTag tag) {
        if (!(block instanceof IMateriallyTexturedBlock textured)) {
            return null;
        }
        var data = entity instanceof IMateriallyTexturedBlockEntity live ? live.getTextureData() : null;
        var textures = data == null ? DomumMaterials.readTextures(tag) : data.getTexturedComponents();
        var primary = textured.getMainComponent();
        var components = textured.getComponents().stream().map(IMateriallyTexturedBlockComponent::getId).toList();
        BlockState main = usable(DomumMaterials.select(primary == null ? null : primary.getId(), components, textures));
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
    private static BlockState namedBlock(String name) {
        ResourceLocation id = ResourceLocation.tryParse(name);
        return id == null ? null : usable(BuiltInRegistries.BLOCK.get(id));
    }

    @Nullable
    private static BlockState usable(@Nullable Block material) {
        if (material == null || material instanceof IMateriallyTexturedBlock || BuiltInRegistries.BLOCK.getResourceKey(material).isEmpty()) {
            return null;
        }
        BlockState state = material.defaultBlockState();
        return state.isAir() ? null : state;
    }
}
