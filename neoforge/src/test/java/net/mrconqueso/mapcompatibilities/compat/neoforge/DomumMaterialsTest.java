package net.mrconqueso.mapcompatibilities.compat.neoforge;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.ldtteam.domumornamentum.block.IMateriallyTexturedBlock;
import com.ldtteam.domumornamentum.block.IMateriallyTexturedBlockComponent;
import com.ldtteam.domumornamentum.block.components.SimpleRetexturableComponent;
import com.ldtteam.domumornamentum.client.model.data.MaterialTextureData;
import java.util.List;
import java.util.Map;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

class DomumMaterialsTest extends MinecraftTest {
    private final SimpleRetexturableComponent center = new SimpleRetexturableComponent(
            ResourceLocation.parse("minecraft:block/dark_oak_planks"), BlockTags.PLANKS, Blocks.DARK_OAK_PLANKS);
    private final SimpleRetexturableComponent frame = new SimpleRetexturableComponent(
            ResourceLocation.parse("minecraft:block/oak_planks"), BlockTags.PLANKS, Blocks.OAK_PLANKS);

    private final IMateriallyTexturedBlock block = new IMateriallyTexturedBlock() {
        public List<IMateriallyTexturedBlockComponent> getComponents() {
            return List.of(frame, center);
        }

        public IMateriallyTexturedBlockComponent getMainComponent() {
            return center;
        }

        public void buildRecipes(RecipeOutput output) {}
    };

    @Test
    void liveTexturesPreferMainOverFirstComponent() {
        var data = new MaterialTextureData(Map.of(frame.getId(), Blocks.BRICKS, center.getId(), Blocks.STONE));
        assertSame(Blocks.STONE.defaultBlockState(), DomumMaterials.select(block, data));
    }

    @Test
    void savedAndLegacyTexturesUseTheSameMaterial() throws Exception {
        var registries = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        for (String key : List.of("textureData", "originalTextureData")) {
            var tag = TagParser.parseTag("{" + key + ":{'minecraft:block/dark_oak_planks':'minecraft:gold_block'}}");
            var data = DomumMaterials.readTextures(tag, registries);
            assertSame(Blocks.GOLD_BLOCK.defaultBlockState(), DomumMaterials.select(block, data));
        }
    }

    @Test
    void missingOrAirMainFallsBackOnlyToAnAppliedComponent() {
        var data = new MaterialTextureData(Map.of(center.getId(), Blocks.AIR, frame.getId(), Blocks.BRICKS));
        assertSame(Blocks.BRICKS.defaultBlockState(), DomumMaterials.select(block, data));
        assertNull(DomumMaterials.select(block, new MaterialTextureData(
                Map.of(ResourceLocation.parse("test:stale"), Blocks.STONE))));
        assertNull(DomumMaterials.select(block, MaterialTextureData.EMPTY));
    }
}
