# Integration notes for Fabric and NeoForge 1.21.1

The [README](../README.md) lists supported versions and installation instructions. Material readers publish one immutable snapshot per chunk. Map and LOD workers read those snapshots without querying live block entities.

## Loader-specific checks

- Change a Create copycat material on either loader or a ReFramed theme on Fabric. Keep the chunk loaded and verify that an unlocked vanilla map updates. Both mods can call `ServerChunkCache.blockChanged` directly without going through `ServerLevel.sendBlockUpdated`.
- On Fabric check the second ReFramed theme (`s2`) with an empty first theme (`s1`). Repeat with the second camouflage slot of a `framedblocks_fabric` block.
- Fabric Functional Storage exposes its live design via the render attachment and saves it in `Style`. NeoForge uses the Titanium data described below. Verify the same orientation rule on both loaders.
- With both world ID mods installed, Fabric skips VoxelMap’s duplicate payload registrations and receivers. NeoForge skips its duplicate channel registration. Check that the other VoxelMap channels still work.

## Implemented integrations

| Integration | Where the material is applied | Regression check |
| --- | --- | --- |
| Vanilla filled maps | `MapItem.update` uses the snapshot for the transparent-surface check and final color. Vanilla still samples fluid depth. | On a server with no map mod, hold an unlocked scale-zero map and change a textured slab from gold to red wool. Compare its pixel to a full block of the same material. |
| [FTB Chunks 2101.1.25](https://www.curseforge.com/minecraft/mc-mods/ftb-chunks-forge/files/10122163) | The client height scan and `ChunkUpdateTask.runMapTask` use the same material. Changes queue affected columns via `FTBChunksClient.rerender`. Server teleport calculations keep the real block. | Compare the region's cached block index to `MapManager.getBlockColorIndex` for the expected material before and after a material-only update. |
| [VoxelMap-Updated 1.17.1](https://modrinth.com/mod/voxelmap-updated/version/x8PhdsvZ) | Minimap height and pixel reads resolve materials before the state ID is stored. `PersistentMap.getAndStoreData` resolves chunk reads separately. | Check both the minimap's `FullMapData` and the persistent map. Recheck after changing a material without replacing the host. |
| JourneyMap 1.21.1-6.0.11 with VoxelMap-Updated 1.17.1 | Both register `worldinfo:world_id` with different payload classes. JourneyMap owns registration and requests when this pair is present. Its client handler forwards decoded IDs to VoxelMap. | Launch with only the two maps and this mod. Check that a world ID response reaches both clients once. Repeat on a dedicated server to check registration. |
| [Functional Storage 1.5.7](https://modrinth.com/mod/functional-storage/version/1.21-1.5.7) | Live drawers use `FramedTile.getFramedDrawerModelData().getDesign()`. Saved drawers use Titanium's `framedDrawerModelData` compound. | Assign gold to the side and red wool to the front. Rotate the drawer upward and check the map changes to red. Titanium defines its own `facing` property. |
| [Applied Energistics 2 19.2.20](https://modrinth.com/mod/ae2/version/19.2.20) | The material is the [cable facade](https://guide.appliedenergistics.org/1.21.1/items-blocks-machines/facades/) returned by `getFacade(Direction.UP)` or the saved `facadeUp` state. | Place different facades on the top and north faces. Remove the top facade and confirm that the snapshot no longer substitutes a block at this position. |

## Candidates for future work

| Candidate | Integration point | What to verify |
| --- | --- | --- |
| [BlueMap](https://bluemap.bluecolored.de/wiki/customization/Mods.html) | Lower priority. BlueMap parses mod resources and supports model overrides. Its documentation explains the limit for runtime-generated models. | Establish whether the server renderer can consume per-position block entity data. Static resource packs alone cannot distinguish two identical block states with different skins. The standalone CLI cannot use a live NeoForge chunk snapshot. |
| [LittleTiles 1.6.0-pre247](https://modrinth.com/mod/littletiles/version/Kwvg9OLW) | `BETiles.allTiles()` exposes pieces with `getState()`, `getVolume()` and an independent color. A first approximation could group by block state and sum volume. | A thin roof can cover a larger hidden piece. A top-surface area calculation would be more accurate for maps. Custom paint needs a tint channel beyond the current block state snapshot. Benchmark dense builds before adopting it. |

## Validation for a new integration

1. Place two identical host blocks with different materials in the same chunk, including a negative world coordinate. Check the original terrain and both map colors.
2. Change a material without replacing the host. Check that the client snapshot updates even when a block entity packet arrives without a block state change. Put test blocks in separate chunks so refreshing one cannot hide a missed update to the other. Clear the materials, unload the chunks, reopen the world and compare the cached map with a fresh render.
3. For block providers, compare live block entities with saved chunk data. For renderers, check that worker threads only read immutable snapshots.
4. Launch with the candidate alone, with an existing compatible pair and with the candidate absent. Keep client renderer classes off dedicated servers.
