package net.mrconqueso.mapcompatibilities.compat;

import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLLoader;

public final class CompatMods {
    private CompatMods() {}

    public static boolean enabled() {
        return domum() && (distantHorizons() || xaero());
    }

    public static boolean domum() {
        return isVersion("domum_ornamentum", "1.0.231");
    }

    public static boolean distantHorizons() {
        return isVersion("distanthorizons", "3.3.3");
    }

    public static boolean xaero() {
        return FMLEnvironment.dist.isClient() && isVersion("xaeroworldmap", "1.47.0");
    }

    private static boolean isVersion(String id, String version) {
        return FMLLoader.getLoadingModList().getMods().stream()
                .anyMatch(mod -> mod.getModId().equals(id) && mod.getVersion().toString().equals(version));
    }
}
