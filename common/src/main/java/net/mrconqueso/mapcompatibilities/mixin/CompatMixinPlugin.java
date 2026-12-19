package net.mrconqueso.mapcompatibilities.mixin;

import java.util.List;
import java.util.Set;
import net.mrconqueso.mapcompatibilities.compat.CompatMods;
import net.mrconqueso.mapcompatibilities.compat.Loader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class CompatMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        // The two maps register the same channel even when no material providers are installed.
        if (mixinClassName.contains(".mixin.worldid.")) {
            return CompatMods.sharedWorldId();
        }
        if (!CompatMods.enabled()) {
            return false;
        }
        if (mixinClassName.endsWith(".ClientLevelMixin") || mixinClassName.endsWith(".ClientPacketListenerMixin")) {
            return CompatMods.clientRenderer();
        }
        if (mixinClassName.contains(".mixin.storage.")) {
            return CompatMods.functionalStorage();
        }
        if (mixinClassName.contains(".mixin.voxelmap.")) {
            return CompatMods.voxelMap();
        }
        if (mixinClassName.contains(".mixin.ftbchunks.")) {
            return CompatMods.ftbChunks();
        }
        if (mixinClassName.contains(".mixin.dh.")) {
            // The universal jar contains both the Fabric and Forge implementations.
            if (mixinClassName.endsWith(".ChunkTagParserMixin") && targetClassName.endsWith("_forge") != Loader.forge()) {
                return false;
            }
            return CompatMods.distantHorizons();
        }
        if (mixinClassName.contains(".mixin.journeymap.")) {
            if (mixinClassName.endsWith("SnapshotMixin") || mixinClassName.endsWith("SnapshotAccessor")) {
                return CompatMods.journeySnapshots();
            }
            return CompatMods.journeyMap();
        }
        if (mixinClassName.contains(".mixin.minimap.")) {
            return CompatMods.minimap();
        }
        if (mixinClassName.contains(".mixin.xaero.")) {
            return CompatMods.worldMap();
        }
        return !mixinClassName.contains(".mixin.domum.") || CompatMods.domum();
    }

    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
