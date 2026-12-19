package net.mrconqueso.mapcompatibilities.compat;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;
import java.util.Map;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

class DomumMaterialsTest extends MinecraftTest {
    private final ResourceLocation center = new ResourceLocation("minecraft:block/dark_oak_planks");
    private final ResourceLocation frame = new ResourceLocation("minecraft:block/oak_planks");
    private final List<ResourceLocation> components = List.of(frame, center);

    @Test
    void liveTexturesPreferMainOverFirstComponent() {
        var data = Map.of(frame, Blocks.BRICKS, center, Blocks.STONE);
        assertSame(Blocks.STONE, DomumMaterials.select(center, components, data));
    }

    @Test
    void savedAndLegacyTexturesUseTheSameMaterial() throws Exception {
        for (String key : List.of("textureData", "originalTextureData")) {
            var tag = TagParser.parseTag("{" + key + ":{'minecraft:block/dark_oak_planks':'minecraft:gold_block'}}");
            var data = DomumMaterials.readTextures(tag);
            assertSame(Blocks.GOLD_BLOCK, DomumMaterials.select(center, components, data));
        }
    }

    @Test
    void missingOrAirMainFallsBackOnlyToAnAppliedComponent() {
        assertSame(Blocks.BRICKS, DomumMaterials.select(center, components, Map.of(center, Blocks.AIR, frame, Blocks.BRICKS)));
        assertNull(DomumMaterials.select(center, components, Map.of(new ResourceLocation("test:stale"), Blocks.STONE)));
        assertNull(DomumMaterials.select(center, components, Map.of()));
    }
}
