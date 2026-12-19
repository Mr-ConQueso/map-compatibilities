# Integration checks for Minecraft 26.2

The [README](../README.md) lists the versions examined on each loader. The common module uses the public 26.2 class names and Architectury Loom without remapping. Each loader supplies the mod list and physical side through its implementation of `CompatMods`. The loader jars contain the transformed common classes.

## Snapshot lifecycle

1. Loading a chunk or replacing its packet data captures an immutable snapshot. The snapshot contains one entry per supported block position with a usable material.
2. On the server, both Create ports can call `ServerChunkCache.blockChanged` directly when changing a copycat material. The hook checks the currently loaded chunk without loading a new one. On the client, the block update and block entity packet handlers queue changes even when the host state stays the same.
3. At the end of each level tick, dirty chunks publish new snapshots. Map and LOD workers read those snapshots without querying live block entities. Each level owns its pending work.
4. Saved chunk reads in JourneyMap and Distant Horizons use block entity NBT. JourneyMap copies the affected sections before substituting states, leaving live sections unchanged.

## Regression checklist

| Target | Check |
| --- | --- |
| Loader startup | Launch each client and dedicated server with no integrations, then with a supported material provider. Verify optional classes remain unloaded when their mod is absent. |
| Vanilla maps | On a server without a map mod, hold an unlocked scale-zero map and change a copycat from gold to red wool. Compare its pixel to a full block of the same material. |
| VoxelMap and JourneyMap | Launch both maps together, including without a provider. JourneyMap keeps `worldinfo:world_id`, VoxelMap registers its payload under `mapcompatibilities:world_id`, and the JourneyMap handler forwards the result. Check both maps receive the same world ID. |
| VoxelMap | Compare minimap and persistent map colors after changing a material without replacing the host. |
| JourneyMap | Compare live reads with snapshots from loaded chunks and Minecraft NBT. Check negative coordinates and two modified sections. |
| Xaero’s maps | Compare the standalone Minimap with the World Map combination. Check both Accurate and Vanilla colors after a material-only change. |
| Distant Horizons | Compare fresh and cached LODs from loaded and saved chunks. Change material during a rebuild and verify the latest snapshot wins. |
| Applied Energistics 2 | Place different facades on the top and north faces. Remove the top facade and confirm that the snapshot leaves the cable alone. |
| Framed blocks | Check primary and secondary camouflage, including front and back materials on Fabric double panels. |
| Copycats++ and Domum Ornamentum | Change a secondary part, then remove the preferred material. Compare the resulting fallback before and after a reload. |

Test changes in separate chunks as well as neighboring positions. Clearing the material, unloading the chunk and reopening the world should restore ordinary rendering.
