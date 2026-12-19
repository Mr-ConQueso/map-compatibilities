# Map Compatibilities for Minecraft 1.20.1

Maps and distant terrain use a block's applied material for its color. Use branch `1.21.1` or `26.2` for newer versions of Minecraft on NeoForge or Fabric.

Use Java 17 and install the jar for your loader. The Architectury build includes the shared code in each jar. Map Compatibilities itself does not require Architectury API. Each optional mod still needs its own dependencies.

| Loader | Build target | Jar |
| --- | --- | --- |
| Fabric | Fabric Loader 0.16.14 and Fabric API 0.92.6+1.20.1 | `mapcompatibilities-1.20.1-fabric-1.1.0.jar` |
| Forge | Forge 47.4.32 | `mapcompatibilities-1.20.1-forge-1.1.0.jar` |

Install on the client for modded maps and local LOD generation. Install on the server for vanilla filled maps and server-generated Distant Horizons LODs. Existing tiles and LODs may need rebuilding. Material tracking stays off when no supported block mod is installed.

## Renderers

| Renderer | Target version | Coverage |
| --- | --- | --- |
| Vanilla filled maps | 1.20.1 | Server-side surface and pixel colors, including singleplayer |
| FTB Chunks | 2001.3.9 | Minimap and large map surface selection and color cache |
| VoxelMap-Updated | 1.17.1 | Live minimap and persistent world map |
| Xaero’s World Map | 1.47.0 | Accurate and Vanilla block colors |
| Xaero’s Minimap | 26.6.0 | Standalone minimap and setups with World Map |
| JourneyMap | 1.20.1-6.0.9 | Live reads and client snapshots built from chunks or Minecraft NBT |
| Distant Horizons | 3.3.3 and 3.4.1 | Loaded and saved chunks used to build LODs |

The World Map, Distant Horizons and JourneyMap snapshot hooks check for the exact versions listed here. JourneyMap snapshots received without block entity data cannot recover missing materials.

JourneyMap 1.20.1-6.0.9 and VoxelMap-Updated 1.17.1 both register the same world ID channel. If you install both on a client or server, install Map Compatibilities there too. It lets JourneyMap handle the channel and shares incoming world IDs with VoxelMap, even without any block mods.

## How a material is chosen

| Block mod | Target version | Material |
| --- | --- | --- |
| Create | 6.0.8 | Copycat panel or step’s applied block state |
| Create Copycats+ | 3.0.10 | Single material, or the top part followed by the first populated part in key order |
| FramedBlocks (Forge) | 9.4.3 | Primary block camouflage, falling back to the second slot |
| ReFramed (Fabric) | 1.6.6 | First theme, falling back to the second slot |
| Functional Storage (Forge) | 1.2.14 | Framed drawers and controllers use the side material, or the front when facing up |
| Applied Energistics 2 | 15.4.12 | Upward-facing cable facade. Side-only facades leave the cable unchanged. |
| Domum Ornamentum (Forge) | 1.0.304-snapshot | Main crafting component, then another applied component if the main one is missing |

All supported block mods feed the same material snapshots to every renderer. Domum Ornamentum dynamic timber frames also support legacy texture data and saved center and frame materials. Create and Copycats+ share a common NBT reader. The target versions above are the Forge releases.

Each position contributes one representative block state. Thin, transparent and multipart shapes can look different at map scale. Empty or unknown materials keep the renderer’s normal behavior.

## Development

Run `bash gradlew clean build` with JDK 17. The build runs common tests and places the two release jars in `forge/build/libs/` and `fabric/build/libs/`. The common jar is an intermediate artifact.

Use `bash gradlew :forge:runClient` or `bash gradlew :fabric:runClient` to launch a development client. Each loader has its own `run/` directory. Optional integrations are compile-only. Use Loom's `modRuntimeOnly` configuration to remap test mods for the development environment.

The project uses Mojang’s [official mappings](https://github.com/NeoForged/NeoForm/blob/main/Mojang.md). See the [integration notes](docs/compatibility-research.md) for regression checks.
