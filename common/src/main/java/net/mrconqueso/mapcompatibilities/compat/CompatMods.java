package net.mrconqueso.mapcompatibilities.compat;

import dev.architectury.injectables.annotations.ExpectPlatform;

public final class CompatMods {
    private CompatMods() {}

    public static boolean enabled() {
        // Vanilla filled maps sample the server world even without any map mod.
        return loaded("create") || loaded("copycats") || loaded("framedblocks") || loaded("framedblocks_fabric")
                || loaded("reframed") || domum() || loaded("functionalstorage") || loaded("ae2")
                || loaded("oritech_reframed");
    }

    public static boolean clientRenderer() {
        return distantHorizons() || worldMap() || minimap() || journeyMap() || ftbChunks() || voxelMap();
    }

    public static boolean voxelMap() {
        return isClient() && loaded("voxelmap");
    }

    public static boolean sharedWorldId() {
        return isVersion("journeymap", "1.21.1-6.0.11") && isVersion("voxelmap", "1.21-1.17.1");
    }

    public static boolean ftbChunks() {
        return isClient() && loaded("ftbchunks");
    }

    public static boolean domum() {
        return isVersion("domum_ornamentum", "1.0.231")
                || isVersion("domum_ornamentum", "1.0.237-snapshot");
    }

    public static boolean distantHorizons() {
        return switch (version("distanthorizons")) {
            case "3.3.3", "3.4.0", "3.4.1" -> true;
            case null, default -> false;
        };
    }

    public static boolean worldMap() {
        return isClient() && isVersion("xaeroworldmap", "1.47.0");
    }

    public static boolean minimap() {
        return isClient() && loaded("xaerominimap");
    }

    public static boolean journeyMap() {
        return isClient() && loaded("journeymap");
    }

    public static boolean journeySnapshots() {
        return journeyMap() && isVersion("journeymap", "1.21.1-6.0.11");
    }

    @ExpectPlatform
    public static boolean isClient() {
        throw new AssertionError();
    }

    public static boolean loaded(String id) {
        return version(id) != null;
    }

    private static boolean isVersion(String id, String expected) {
        return expected.equals(version(id));
    }

    @ExpectPlatform
    public static String version(String id) {
        throw new AssertionError();
    }
}
