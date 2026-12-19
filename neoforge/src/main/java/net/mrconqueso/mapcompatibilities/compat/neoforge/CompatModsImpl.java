package net.mrconqueso.mapcompatibilities.compat.neoforge;

import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLLoader;

public final class CompatModsImpl {
    private CompatModsImpl() {}

    public static boolean isClient() {
        return FMLEnvironment.dist.isClient();
    }

    // Mixin selection happens before ModList has finished loading.
    public static String version(String id) {
        return FMLLoader.getLoadingModList().getMods().stream()
                .filter(mod -> mod.getModId().equals(id))
                .map(mod -> mod.getVersion().toString()).findFirst().orElse(null);
    }
}
