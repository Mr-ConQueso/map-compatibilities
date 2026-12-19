package net.mrconqueso.mapcompatibilities.compat;

import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLLoader;

public final class CompatMods {
    private CompatMods() {}

    public static boolean enabled() {
        // Vanilla filled maps sample the server world even without any map mod.
        return domum() || loaded("create") || loaded("copycats") || loaded("framedblocks")
                || functionalStorage() || ae2();
    }

    public static boolean clientRenderer() {
        return distantHorizons() || worldMap() || minimap() || journeyMap() || ftbChunks() || voxelMap();
    }

    public static boolean voxelMap() {
        return FMLEnvironment.dist.isClient() && loaded("voxelmap");
    }

    public static boolean sharedWorldId() {
        return isVersion("journeymap", "1.21.1-6.0.11") && isVersion("voxelmap", "1.21-1.17.1");
    }

    public static boolean ftbChunks() {
        return FMLEnvironment.dist.isClient() && loaded("ftbchunks");
    }

    public static boolean ae2() {
        return loaded("ae2");
    }

    public static boolean functionalStorage() {
        return loaded("functionalstorage");
    }

    public static boolean domum() {
        return isVersion("domum_ornamentum", "1.0.231")
                || isVersion("domum_ornamentum", "1.0.237-snapshot");
    }

    public static boolean distantHorizons() {
        return isVersion("distanthorizons", "3.3.3");
    }

    public static boolean worldMap() {
        return FMLEnvironment.dist.isClient() && isVersion("xaeroworldmap", "1.47.0");
    }

    public static boolean minimap() {
        return FMLEnvironment.dist.isClient() && loaded("xaerominimap");
    }

    public static boolean journeyMap() {
        return FMLEnvironment.dist.isClient() && loaded("journeymap");
    }

    public static boolean journeySnapshots() {
        return journeyMap() && isVersion("journeymap", "1.21.1-6.0.11");
    }

    private static boolean loaded(String id) {
        return FMLLoader.getLoadingModList().getModFileById(id) != null;
    }

    private static boolean isVersion(String id, String version) {
        return FMLLoader.getLoadingModList().getMods().stream()
                .anyMatch(mod -> mod.getModId().equals(id) && mod.getVersion().toString().equals(version));
    }
}
