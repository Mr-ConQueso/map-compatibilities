# Map Compatibilities for Minecraft 26.2

Maps and distant terrain use a block's applied material for its color. Choose the **Fabric** or **NeoForge** jar for Minecraft 26.2. Both require Java 25. Install the mod on the client for modded maps and local terrain generation, and on the server for vanilla filled maps and server-generated terrain. Singleplayer uses the client installation for both.

The loaders share the same Architectury code. The built jars include that code and work without a separate Architectury API installation. All integrations are optional. Install each map and block mod's own dependencies, including Fabric API where required. Material tracking stays off until a supported block mod is present.

## Renderers

| Renderer | Version checked on both loaders | Coverage |
| --- | --- | --- |
| Vanilla filled maps | 26.2 | Server surface and pixel colors |
| VoxelMap-Updated | 26.2-1.17.1 | Live minimap and persistent world map |
| Xaero’s World Map | 1.47.3 | Accurate and Vanilla block colors |
| Xaero’s Minimap | 26.6.3 | Standalone minimap and setups with World Map |
| JourneyMap | 26.2-6.0.12 | Live map reads and snapshots built from chunks or Minecraft NBT |
| Distant Horizons | 3.4.1 | Loaded and saved chunks used to build LODs |

The VoxelMap, World Map, Distant Horizons and JourneyMap snapshot hooks check these exact versions. Existing tiles and LODs may need rebuilding. A JourneyMap snapshot received without block entity data cannot recover missing materials.

When using both JourneyMap and VoxelMap versions above, install Map Compatibilities wherever the pair is present. It lets JourneyMap handle their shared world ID channel and forwards incoming IDs to VoxelMap, even without a block mod.

## Material providers

| Material | Fabric version checked | NeoForge version checked | Selection |
| --- | --- | --- | --- |
| Create copycats | Create Fly 6.0.9-3 | Create Adapted 6.0.11-adapted-1.26 | Applied block state of the panel or step |
| Copycats++ | Create Fly port 3.0.7-createfly+mc.26.2-v1.22 | — | Single material or the top part, then the first populated part in key order |
| Framed blocks | Framed Blocks for Fabric 1.1.58 | FramedBlocks 11.4.0-26.2-dev | Primary camouflage, then secondary. Fabric double panels prefer the front. |
| Applied Energistics 2 | AE2 Fabricated 26.2.1-alpha.1+fabric | AE2 26.2.1-alpha | Upward-facing cable facade only |
| Domum Ornamentum | [Fabric port 1.0.0](https://github.com/unknown-wq/Domum-Ornamentum/releases/tag/26.2) | — | Main crafting component, then another applied component. Dynamic timber frames also support saved center and frame materials. |

Each position contributes one block state. Thin, transparent and multipart shapes can look different at map scale. Empty or unknown materials keep the renderer’s normal behavior.

This branch omits [FTB Chunks](https://www.curseforge.com/minecraft/mc-mods/ftb-chunks-forge/files/all) and [Functional Storage](https://www.curseforge.com/minecraft/mc-mods/functional-storage/files/all?page=1). Neither project listed a matching 26.2 build when this port was checked.

## Development

Use **JDK 25** and run `bash gradlew clean build` from the repository root. The build runs the shared material and snapshot tests and produces these installable jars.

| Loader | Output |
| --- | --- |
| Fabric Loader 0.19.5 | `fabric/build/libs/mapcompatibilities-26.2-fabric-1.1.0.jar` |
| NeoForge 26.2.0.95 | `neoforge/build/libs/mapcompatibilities-26.2-neoforge-1.1.0.jar` |

For a development client, place optional integrations and their dependencies in `fabric/run/mods` or `neoforge/run/mods`. Run `bash gradlew :fabric:runClient` or `bash gradlew :neoforge:runClient`. Use `runServer` in the same module for a dedicated server.

See [integration notes](docs/compatibility-research.md) for the regression checks.
