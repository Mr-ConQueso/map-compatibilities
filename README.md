# Map Compatibilities

Maps and distant terrain use a block’s applied material for its color. This branch targets **Minecraft 1.21.1** on Java 21. Use branch `1.20.1` for Forge or Fabric on 1.20.1 and `26.2` for NeoForge or Fabric on 26.2.

Install one jar for your loader. The Architectury build includes the shared code in each jar. Map Compatibilities itself does not require Architectury API.

| Loader | Requirements | Jar |
| --- | --- | --- |
| Fabric | Fabric Loader 0.19.5 or later and Fabric API (tested with 0.116.11+1.21.1) | `mapcompatibilities-1.21.1-fabric-1.1.0.jar` |
| NeoForge | NeoForge 21.1.267 or later for 1.21.1 | `mapcompatibilities-1.21.1-neoforge-1.1.0.jar` |

Install any combination of the renderers and block mods below. Material tracking stays off when no supported block mod is installed. Each mod’s own dependencies still apply, including Create for Copycats++.

## Renderers

| Renderer | Version checked | Coverage |
| --- | --- | --- |
| Vanilla filled maps | 1.21.1 | Server-side surface and pixel colors, including singleplayer |
| FTB Chunks | 2101.1.25 | Minimap and large map surface selection and color cache |
| VoxelMap-Updated | 1.17.1 | Live minimap and persistent world map |
| Xaero’s World Map | 1.47.0 | Accurate and Vanilla block colors |
| Xaero’s Minimap | 26.6.0 | Standalone minimap and setups with World Map |
| JourneyMap | 1.21.1-6.0.11 | Live map reads and client snapshots built from chunks or Minecraft NBT |
| Distant Horizons | 3.3.3, 3.4.0, 3.4.1 | Loaded chunks and saved chunk data used to build LODs |

Install on the client for modded maps and local LOD generation. Install on the server for vanilla filled maps or server-generated Distant Horizons LODs. Existing tiles and LODs may need to be rebuilt. A JourneyMap snapshot received without block entity data cannot recover missing materials.

The World Map, Distant Horizons, JourneyMap snapshot and Domum hooks target the exact versions listed here. Minimap and JourneyMap live reads can also work on versions with the same block lookup methods.

JourneyMap 1.21.1-6.0.11 and VoxelMap-Updated 1.17.1 both register the same world ID channel. If you install both on a client or server, install Map Compatibilities there too. It lets JourneyMap handle the channel and shares incoming world IDs with VoxelMap, even without any block mods.

## How a material is chosen

| Block mod | NeoForge | Fabric | Material |
| --- | --- | --- | --- |
| Create | 6.0.10 | 6.0.10.4 | Copycat panel or step’s applied block state |
| Create Copycats++ | 3.0.11 | Unverified | Single material, or the top part followed by the first populated part in key order |
| FramedBlocks | 10.6.3 | FramedBlocks Fabric 1.1.6 | Primary block camouflage, falling back to the second slot |
| ReFramed | — | 1.6.6.3 | First theme, then the second if the first is empty |
| Oritech ReFramed | 1.0.0 with Oritech 1.2.14 | — | Facade on a framed item, fluid or energy pipe or superconductor, including machine connections |
| Functional Storage | 1.5.7 | 2.0.1 | Framed drawers and controllers use the side material, or the front when facing up |
| Applied Energistics 2 | 19.2.20 | 19.2.18-alpha.1 | Upward-facing cable facade. Side-only facades leave the cable unchanged. |
| Domum Ornamentum | 1.0.231 and 1.0.237-snapshot | — | Main crafting component, then another applied component if the main one is missing |

All supported block mods feed the same material snapshots to every renderer. Domum Ornamentum dynamic timber frames also support legacy texture data and saved center and frame materials.

Each position contributes one representative block state. Thin, transparent and multipart shapes can look different at map scale. Empty or unknown materials keep the renderer’s normal behavior.

## Development

Run `bash gradlew build` with JDK 21 to run the material and snapshot tests and build both loaders. The installable jars go to `fabric/build/libs/` and `neoforge/build/libs/`. The `common` project contains the shared logic and mixins. The platform projects provide lifecycle events, loader metadata and adapters for loader-specific APIs.

Use `bash gradlew :fabric:runClient` or `bash gradlew :neoforge:runClient` for development. Optional integrations are compile-only. Add compatible development mods and their dependencies to the corresponding module’s `run/mods/` directory. The project uses Mojang’s [official mappings](https://github.com/NeoForged/NeoForm/blob/main/Mojang.md).

See [integration notes](docs/compatibility-research.md) for regression checks and future candidates.
