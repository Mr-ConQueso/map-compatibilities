package net.mrconqueso.mapcompatibilities.compat;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.junit.jupiter.api.Test;

class SurfaceMaterialsTest extends MinecraftTest {
    private static BlockState resolve(String block, String tag) throws Exception {
        Identifier id = Identifier.parse(block);
        assertTrue(SurfaceMaterials.supports(id));
        return SurfaceMaterials.resolve(id, TagParser.parseCompoundFully(tag));
    }

    @Test
    void singleCopycatsPreserveProperties() throws Exception {
        String tag = "{Material:{Name:'minecraft:redstone_lamp',Properties:{lit:'true'}}}";
        BlockState lit = Blocks.REDSTONE_LAMP.defaultBlockState().setValue(BlockStateProperties.LIT, true);
        assertSame(lit, resolve("create:copycat_panel", tag));
        assertSame(lit, resolve("copycats:copycat_block", tag));
        assertFalse(SurfaceMaterials.supports(Identifier.parse("create:depot")));
    }

    @Test
    void multipartUsesTopThenFirstPopulatedPart() throws Exception {
        String tag = "{material_data:{bottom:{material:{Name:'minecraft:stone'}},top:{material:{Name:'minecraft:glass'}}}}";
        assertSame(Blocks.GLASS.defaultBlockState(), resolve("copycats:copycat_slab", tag));
        assertSame(Blocks.STONE.defaultBlockState(), resolve("copycats:copycat_slab", tag.replace("minecraft:glass", "create:copycat_base")));
    }

    @Test
    void framesUsePrimaryThenSecondaryCamo() throws Exception {
        String tag = "{camo:{state:{Name:'minecraft:bricks'}},camo_two:{state:{Name:'minecraft:dirt'}}}";
        assertSame(Blocks.BRICKS.defaultBlockState(), resolve("framedblocks:framed_double_slab", tag));
        assertSame(Blocks.DIRT.defaultBlockState(), resolve("framedblocks:framed_double_slab", tag.replace("bricks", "air")));
    }

    @Test
    void fabricFramesSupportDirectAndDoublePanelStates() throws Exception {
        String single = "{Camo:{Name:'minecraft:gold_block'}}";
        String panel = "{CamoFront:{Name:'minecraft:stone'},CamoBack:{Name:'minecraft:bricks'}}";
        assertSame(Blocks.GOLD_BLOCK.defaultBlockState(), resolve("framedblocks:framed_block", single));
        assertSame(Blocks.STONE.defaultBlockState(), resolve("framedblocks:framed_panel", panel));
        assertSame(Blocks.BRICKS.defaultBlockState(),
                resolve("framedblocks:framed_panel", panel.replace("stone", "air")));
    }

    @Test
    void invalidAndEmptyMaterialsLeaveOriginalAlone() throws Exception {
        assertNull(resolve("create:copycat_step", "{Material:{Name:'create:copycat_base'}}"));
        assertNull(resolve("copycats:copycat_block", "{Material:{Name:'missing:block'}}"));
        assertNull(resolve("framedblocks:framed_cube", "{camo:{}}"));
    }

    @Test
    void snapshotGuardsReplacedBlocksAndHashesStateChanges() {
        BlockState lamp = Blocks.REDSTONE_LAMP.defaultBlockState();
        var first = MaterialSnapshot.of(Map.of(1L, new MaterialSnapshot.Entry(Blocks.STONE, lamp)));
        var second = MaterialSnapshot.of(Map.of(1L, new MaterialSnapshot.Entry(Blocks.STONE, lamp.cycle(BlockStateProperties.LIT))));
        assertNull(first.materialAt(1L, Blocks.DIRT));
        assertNotEquals(first.addToChunkHash(42), second.addToChunkHash(42));
    }

    @Test
    void journeySnapshotCopiesOnlyAffectedSectionsAndHandlesNegativeCoordinates() {
        var states = new PalettedContainer<>(Blocks.AIR.defaultBlockState(),
                net.minecraft.world.level.chunk.Strategy.createForBlockStates(Block.BLOCK_STATE_REGISTRY));
        var live = new LevelChunkSection(states, null);
        live.setBlockState(15, 15, 2, Blocks.STONE.defaultBlockState());
        LevelChunkSection[] sections = {live, live};
        var entry = new MaterialSnapshot.Entry(Blocks.STONE, Blocks.BRICKS.defaultBlockState());
        var snapshot = MaterialSnapshot.of(Map.of(BlockPos.asLong(-17, -1, 34), entry));
        snapshot.applyToMapSections(sections, -2);
        assertSame(live, sections[0]);
        assertSame(Blocks.STONE.defaultBlockState(), live.getBlockState(15, 15, 2));
        assertSame(Blocks.BRICKS.defaultBlockState(), sections[1].getBlockState(15, 15, 2));
    }
}
