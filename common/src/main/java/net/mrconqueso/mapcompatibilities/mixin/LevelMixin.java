package net.mrconqueso.mapcompatibilities.mixin;

import net.minecraft.world.level.Level;
import net.mrconqueso.mapcompatibilities.compat.MaterialUpdates;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Level.class)
abstract class LevelMixin implements MaterialUpdates.Owner {
    @Unique
    private final MaterialUpdates mapcompatibilities$pending = new MaterialUpdates();

    @Override
    public MaterialUpdates mapcompatibilities$updates() {
        return mapcompatibilities$pending;
    }
}
