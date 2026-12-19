package net.mrconqueso.mapcompatibilities.compat.neoforge;

import net.neoforged.fml.loading.FMLLoader;

public final class CompatModsImpl {
    private CompatModsImpl() {}

    public static boolean client() {
        return FMLLoader.getCurrent().getDist().isClient();
    }

    public static String version(String id) {
        return FMLLoader.getCurrent().getLoadingModList().getMods().stream()
                .filter(mod -> mod.getModId().equals(id))
                .map(mod -> mod.getVersion().toString()).findFirst().orElse("");
    }
}
