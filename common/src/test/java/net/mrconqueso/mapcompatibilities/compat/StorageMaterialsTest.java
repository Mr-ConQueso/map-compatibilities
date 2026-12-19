package net.mrconqueso.mapcompatibilities.compat;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import net.minecraft.core.Direction;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.Test;

class StorageMaterialsTest extends MinecraftTest {
    @Test
    void topSurfaceDependsOnDrawerOrientation() throws Exception {
        var tag = TagParser.parseTag("{framedDrawerModelData:{side:'minecraft:stone',front:'minecraft:bricks'}}");
        var state = Blocks.DISPENSER.defaultBlockState();
        for (Direction direction : Direction.values()) {
            var expected = direction == Direction.UP ? Blocks.BRICKS : Blocks.STONE;
            assertSame(expected.defaultBlockState(),
                    StorageMaterials.fromTag(state.setValue(BlockStateProperties.FACING, direction), tag));
        }
    }

    @Test
    void fabricStyleUsesTheSameOrientationRule() throws Exception {
        var tag = TagParser.parseTag("{Style:{side:'minecraft:stone',front:'minecraft:bricks'}}");
        var state = Blocks.DISPENSER.defaultBlockState();
        assertSame(Blocks.STONE.defaultBlockState(), StorageMaterials.fromTag(state, tag));
        assertSame(Blocks.BRICKS.defaultBlockState(),
                StorageMaterials.fromTag(state.setValue(BlockStateProperties.FACING, Direction.UP), tag));
    }

    @Test
    void ignoresInventoryAndInvalidDesignItems() throws Exception {
        var state = Blocks.CHEST.defaultBlockState();
        var tag = TagParser.parseTag("{framedDrawerModelData:{side:'minecraft:stick',front:'minecraft:gold_block'}}");
        assertSame(Blocks.GOLD_BLOCK.defaultBlockState(), StorageMaterials.fromTag(state, tag));
        assertNull(StorageMaterials.fromTag(state, TagParser.parseTag(
                "{framedDrawerModelData:{side:'missing:item'},front:'minecraft:bricks'}")));
    }
}
