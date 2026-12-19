# Further integrations for NeoForge 1.21.1

These are research candidates. The [README](../README.md) lists implemented support. I inspected the published jars for the versions below, except BlueMap, where the assessment is based on its documentation. None of these candidates has been tested in-game with Map Compatibilities.

## Recommended first pair

**FTB Chunks and Functional Storage** would extend both sides of the existing design. FTB Chunks could use the material snapshots already produced for Domum Ornamentum, Create, Copycats++ and FramedBlocks. Resolving a framed drawer's design once would make that material available to every supported renderer.

## Map renderers

| Candidate | Integration point | What to verify |
| --- | --- | --- |
| [FTB Chunks 2101.1.25](https://www.curseforge.com/minecraft/mc-mods/ftb-chunks-forge/files/10122163) | In `ChunkUpdateTask.runMapTask`, the result of `ChunkAccess.getBlockState` supplies the block ID for `MapManager.getBlockColorIndex`. A loaded `LevelChunk` can use `MaterialSnapshot.mapState`. | `HeightUtils.getHeight` can skip a block before the color lookup. Check panels, glass and empty frames, then change only the material and verify the tile refreshes. Leave other chunk types untouched. |
| [VoxelMap-Updated 1.17.1](https://modrinth.com/mod/voxelmap-updated/version/x8PhdsvZ) | The minimap's `Map.getPixelColor` stores block state IDs in `FullMapData`. The world map's `PersistentMap.getAndStoreData` reads a `LevelChunk` and stores states in `AbstractMapData`. Resolve materials before either cache is written. | Check both maps independently, including water, the seafloor, transparency and reopening cached regions. Changing a global block color would incorrectly merge differently skinned copies of the same block. |
| [BlueMap](https://bluemap.bluecolored.de/wiki/customization/Mods.html) | Lower priority. BlueMap parses mod resources and supports model overrides. Its documentation explains the limit for runtime-generated models. | Establish whether the server renderer can consume per-position block entity data. Static resource packs alone cannot distinguish two identical block states with different skins. The standalone CLI cannot use a live NeoForge chunk snapshot. |

**Vanilla filled maps** are another small candidate. In the 1.21.1 Minecraft sources, `MapItem.update` checks for `MapColor.NONE` during the surface scan and then samples the final color. Both calls matter. This would require server-side activation even when no map mod is present. Keep the change local to filled maps so other gameplay queries keep their original colors.

## Blocks with custom rendering

| Candidate | How to choose the material | Remaining work |
| --- | --- | --- |
| [Functional Storage 1.5.7](https://modrinth.com/mod/functional-storage/version/1.21-1.5.7) | `FramedTile.getFramedDrawerModelData().getDesign()` maps model parts to items. The framed drawer model uses the `side` texture for its upward face. Prefer that block item for a horizontal drawer. | Check vertical orientations, controllers and fluid drawers separately. Confirm Titanium's saved `framedDrawerModelData` layout and handle designs with missing or non-block items. |
| [Applied Energistics 2 19.2.20](https://modrinth.com/mod/ae2/version/19.2.20) | For [cable facades](https://guide.appliedenergistics.org/1.21.1/items-blocks-machines/facades/), query `IPartHost.getFacadeContainer().getFacade(Direction.UP)` and use the facade's `getBlockState()`. | Leave uncovered cables alone. A side-only facade should not become a solid roof. Check removal and saved facade data in `FacadeContainer.writeToNBT`. DH's one-state approximation may make thin covers look solid. |
| [LittleTiles 1.6.0-pre247](https://modrinth.com/mod/littletiles/version/Kwvg9OLW) | `BETiles.allTiles()` exposes pieces with `getState()`, `getVolume()` and an independent color. A first approximation could group by block state and sum volume. | A thin roof can cover a larger hidden piece. A top-surface area calculation would be more accurate for maps. Custom paint needs a tint channel beyond the current block state snapshot. Benchmark dense builds before adopting it. |

## Validation for a new integration

1. Place two identical host blocks with different materials in the same chunk, including a negative world coordinate. Check the original terrain and both map colors.
2. Change a material without replacing the host. Clear it, unload the chunk, reopen the world and compare the cached map with a fresh render.
3. For block providers, compare live block entities with saved chunk data. For renderers, check that worker threads only read immutable snapshots.
4. Launch with the candidate alone, with an existing compatible pair and with the candidate absent. Keep client renderer classes off dedicated servers.
