package net.mrconqueso.mapcompatibilities.compat;

import dev.architectury.injectables.annotations.ExpectPlatform;
import org.jetbrains.annotations.Nullable;

// Mixin selection happens before mod constructors, so use loader metadata only.
public final class Loader {
    private Loader() {}

    @ExpectPlatform
    public static boolean client() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean forge() {
        throw new AssertionError();
    }

    @Nullable
    @ExpectPlatform
    public static String version(String id) {
        throw new AssertionError();
    }
}
