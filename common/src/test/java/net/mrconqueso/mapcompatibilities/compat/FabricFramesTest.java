package net.mrconqueso.mapcompatibilities.compat;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.core.Direction;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.Test;

class FabricFramesTest extends MinecraftTest {
    private static BlockState resolve(String block, String tag) throws Exception {
        var id = ResourceLocation.parse(block);
        assertTrue(SurfaceMaterials.supports(id, false));
        return SurfaceMaterials.resolve(id, TagParser.parseTag(tag));
    }

    @Test
    void reFramedPreservesPropertiesAndFallsBackToSecondTheme() throws Exception {
        String tag = "{s1:{Name:'minecraft:oak_log',Properties:{axis:'z'}},s2:{Name:'minecraft:gold_block'},b:4b}";
        var log = Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z);
        assertSame(log, resolve("reframed:slabs_cube", tag));
        assertSame(Blocks.GOLD_BLOCK.defaultBlockState(), resolve("reframed:slabs_cube", tag.replace("oak_log", "air")));
        assertNull(resolve("reframed:slab", "{s1:{Name:'minecraft:air'},b:4b}"));
    }

    @Test
    void framedBlocksFabricUsesBothCamoSlots() throws Exception {
        String tag = "{camo:{state:{Name:'minecraft:bricks'}},camo_two:{state:{Name:'minecraft:dirt'}}}";
        assertSame(Blocks.BRICKS.defaultBlockState(), resolve("framedblocks_fabric:framed_double_slab", tag));
        assertSame(Blocks.DIRT.defaultBlockState(),
                resolve("framedblocks_fabric:framed_double_slab", tag.replace("bricks", "air")));
    }
}
