package net.mrconqueso.mapcompatibilities.compat;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import net.minecraft.core.Direction;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.Test;

class Ae2MaterialsTest extends MinecraftTest {
    @Test
    void savedFacadeKeepsStateAndIgnoresOtherFaces() throws Exception {
        var tag = TagParser.parseCompoundFully("""
                {facadeUp:{Name:'minecraft:oak_log',Properties:{axis:'x'}},
                 facadeNorth:{Name:'minecraft:bricks'},facadeDown:{Name:'minecraft:stone'}}
                """);
        var expected = Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X);
        assertSame(expected, Ae2Materials.fromTag(tag));
        tag.remove("facadeUp");
        assertNull(Ae2Materials.fromTag(tag));
    }

    @Test
    void unknownFacadeLeavesCableAlone() throws Exception {
        assertNull(Ae2Materials.fromTag(TagParser.parseCompoundFully("{facadeUp:{Name:'missing:block'}}")));
    }
}
