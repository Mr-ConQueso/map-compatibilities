package net.mrconqueso.mapcompatibilities.compat;

public final class CompatMods {
    private CompatMods() {}

    public static boolean enabled() {
        // Vanilla filled maps sample the server world even without any map mod.
        return domum() || loaded("create") || loaded("copycats") || loaded("framedblocks")
                || loaded("reframed") || functionalStorage() || ae2();
    }

    public static boolean clientRenderer() {
        return distantHorizons() || worldMap() || minimap() || journeyMap() || ftbChunks() || voxelMap();
    }

    public static boolean voxelMap() {
        return Loader.client() && loaded("voxelmap");
    }

    public static boolean sharedWorldId() {
        return isVersion("journeymap", "1.20.1-6.0.9") && isVersion("voxelmap", "1.20.1-1.17.1");
    }

    public static boolean ftbChunks() {
        return Loader.client() && loaded("ftbchunks");
    }

    public static boolean ae2() {
        return loaded("ae2");
    }

    public static boolean functionalStorage() {
        return loaded("functionalstorage");
    }

    public static boolean domum() {
        return loaded("domum_ornamentum");
    }

    public static boolean distantHorizons() {
        return isVersion("distanthorizons", "3.3.3") || isVersion("distanthorizons", "3.4.1");
    }

    public static boolean worldMap() {
        return Loader.client() && isVersion("xaeroworldmap", "1.47.0");
    }

    public static boolean minimap() {
        return Loader.client() && loaded("xaerominimap");
    }

    public static boolean journeyMap() {
        return Loader.client() && loaded("journeymap");
    }

    public static boolean journeySnapshots() {
        return journeyMap() && isVersion("journeymap", "1.20.1-6.0.9");
    }

    private static boolean loaded(String id) {
        return Loader.version(id) != null;
    }

    private static boolean isVersion(String id, String version) {
        return version.equals(Loader.version(id));
    }
}
