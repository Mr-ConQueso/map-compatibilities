package net.mrconqueso.mapcompatibilities.compat;

import dev.architectury.injectables.annotations.ExpectPlatform;

public final class CompatMods {
    private CompatMods() {}

    @ExpectPlatform
    public static boolean client() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static String version(String id) {
        throw new AssertionError();
    }

    public static boolean enabled() {
        return domum() || ae2() || loaded("framedblocks") || loaded("create") || loaded("copycats");
    }

    public static boolean clientRenderer() {
        return client() && (distantHorizons() || worldMap() || minimap() || journeyMap() || voxelMap());
    }

    public static boolean voxelMap() {
        return client() && version("voxelmap").equals("26.2-1.17.1");
    }

    public static boolean sharedWorldId() {
        return version("journeymap").equals("26.2-6.0.12") && version("voxelmap").equals("26.2-1.17.1");
    }

    public static boolean domum() {
        return version("domum_ornamentum").equals("1.0.0");
    }

    public static boolean ae2() {
        return loaded("ae2");
    }

    public static boolean distantHorizons() {
        return version("distanthorizons").equals("3.4.1");
    }

    public static boolean worldMap() {
        return client() && version("xaeroworldmap").equals("1.47.3");
    }

    public static boolean minimap() {
        return client() && loaded("xaerominimap");
    }

    public static boolean journeyMap() {
        return client() && loaded("journeymap");
    }

    public static boolean journeySnapshots() {
        return journeyMap() && version("journeymap").equals("26.2-6.0.12");
    }

    private static boolean loaded(String id) {
        return !version(id).isEmpty();
    }
}
