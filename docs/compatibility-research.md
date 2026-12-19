# Integration notes for Forge and Fabric 1.20.1

The [README](../README.md) lists supported versions and installation instructions. Material readers publish one immutable snapshot per chunk. Map and LOD workers read those snapshots without querying live block entities.

## Implemented integrations

| Integration | Where the material is applied | Regression check |
| --- | --- | --- |
| Vanilla filled maps | `MapItem.update` uses the snapshot for the transparent-surface check and final color. Vanilla still samples fluid depth. | On a server with no map mod, hold an unlocked scale-zero map and change a textured slab from gold to red wool. Compare its pixel to a full block of the same material. |
| FTB Chunks 2001.3.9 | The client height scan and `ChunkUpdateTask.runMapTask` use the same material. Changes queue affected columns via `FTBChunksClient.rerender`. Server teleport calculations keep the real block. | Compare the region's cached block index to `MapManager.getBlockColorIndex` for the expected material before and after a material-only update. |
| VoxelMap-Updated 1.17.1 | Minimap height and pixel reads resolve materials before the state ID is stored. `PersistentMap.getAndStoreData` resolves chunk reads separately. | Check both the minimap's `FullMapData` and the persistent map. Recheck after changing a material without replacing the host. |
| JourneyMap 1.20.1-6.0.9 with VoxelMap-Updated 1.17.1 | Both register `worldinfo:world_id` with different payload classes. JourneyMap owns registration and requests when this pair is present. Its client handler forwards decoded IDs to VoxelMap. | Launch with only the two maps and this mod. Check that a world ID response reaches both clients once. Repeat on a dedicated server to check registration. |
| Functional Storage 1.2.14 | Five Forge tile classes expose `getFramedDrawerModelData().getDesign()` through a mixin. Saved drawers use Titanium's `framedDrawerModelData` compound. | Assign gold to the side and red wool to the front. Rotate the drawer upward and check the map changes to red. Titanium defines its own `facing` property. |
| Applied Energistics 2 15.4.12 | The material is the cable facade returned by `getFacade(Direction.UP)` or the saved `facadeUp.tag.item` material. | Place different facades on the top and north faces. Remove the top facade and confirm that the snapshot no longer substitutes a block at this position. |

## Loader-specific regression checks

- Replace a Create copycat material on Forge and a ReFramed theme on Fabric. Both can call `ServerChunkCache.blockChanged` directly. Confirm the held map changes without replacing the host or reloading the chunk.
- Load a saved ReFramed double slab with an empty first theme. Confirm its second theme supplies the color.
- Compare a live Domum dynamic timber frame and a saved one with the same center and frame. Repeat with legacy `originalTextureData`.
- Test Distant Horizons on both loaders. Its universal jar exposes a separate set of Forge wrapper classes with the `_forge` suffix. Check both the live chunk path and the saved chunk parser.

### Forge development checks

The 3.4.1 universal jar advertises a multi-release layout but lacks `META-INF/versions`. Forge 47.4.32 rejected the remapped development jar before loading any mixins. The prelaunch check used a local test copy with that manifest flag removed. The Forge hooks applied in that check. A full launch with the original jar is still unverified.

The Forge FTB Chunks 2001.3.9 jar uses an SRG method name in its own packet listener mixin. The development runtime uses Mojang names, so test its renderer classes separately from the Minecraft packet listener. A production game is needed for an end-to-end rendering check.

## Candidates for future work

| Candidate | Integration point | What to verify |
| --- | --- | --- |
| [BlueMap](https://bluemap.bluecolored.de/wiki/customization/Mods.html) | Lower priority. BlueMap parses mod resources and supports model overrides. Its documentation explains the limit for runtime-generated models. | Establish whether the server renderer can consume per-position block entity data. Static resource packs alone cannot distinguish two identical block states with different skins. The standalone CLI cannot use a live chunk snapshot. |
| LittleTiles (candidate from the original 1.21.1 branch) | `BETiles.allTiles()` exposes pieces with `getState()`, `getVolume()` and an independent color. A first approximation could group by block state and sum volume. | A thin roof can cover a larger hidden piece. A top-surface area calculation would be more accurate for maps. Custom paint needs a tint channel beyond the current block state snapshot. Benchmark dense builds before adopting it. |

## Validation for a new integration

1. Place two identical host blocks with different materials in the same chunk, including a negative world coordinate. Check the original terrain and both map colors.
2. Change a material without replacing the host. Check that the client snapshot updates even when a block entity packet arrives without a block state change. Put test blocks in separate chunks so refreshing one cannot hide a missed update to the other. Clear the materials, unload the chunks, reopen the world and compare the cached map with a fresh render.
3. For block providers, compare live block entities with saved chunk data. For renderers, check that worker threads only read immutable snapshots.
4. Launch with the candidate alone, with an existing compatible pair and with the candidate absent. Keep client renderer classes off dedicated servers.
