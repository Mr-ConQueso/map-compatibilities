package net.mrconqueso.mapcompatibilities.compat.forge;

import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLLoader;
import org.jetbrains.annotations.Nullable;

public final class LoaderImpl {
    private LoaderImpl() {}

    public static boolean client() {
        return FMLEnvironment.dist.isClient();
    }

    public static boolean forge() {
        return true;
    }

    @Nullable
    public static String version(String id) {
        return FMLLoader.getLoadingModList().getMods().stream()
                .filter(mod -> mod.getModId().equals(id))
                .map(mod -> mod.getVersion().toString()).findFirst().orElse(null);
    }
}
