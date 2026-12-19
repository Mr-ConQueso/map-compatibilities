package net.mrconqueso.mapcompatibilities.compat;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import net.minecraft.nbt.TagParser;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

class Ae2MaterialsTest extends MinecraftTest {
    @Test
    void savedFacadeUsesTextureItemAndIgnoresOtherFaces() throws Exception {
        var tag = TagParser.parseTag("""
                {facadeUp:{id:'ae2:facade',Count:1b,tag:{item:'minecraft:oak_log'}},
                 facadeNorth:{tag:{item:'minecraft:bricks'}},facadeDown:{tag:{item:'minecraft:stone'}}}
                """);
        var expected = Blocks.OAK_LOG.defaultBlockState();
        assertSame(expected, Ae2Materials.fromTag(tag));
        tag.remove("facadeUp");
        assertNull(Ae2Materials.fromTag(tag));
    }

    @Test
    void unknownFacadeLeavesCableAlone() throws Exception {
        assertNull(Ae2Materials.fromTag(TagParser.parseTag("{facadeUp:{tag:{item:'missing:block'}}}")));
    }
}
