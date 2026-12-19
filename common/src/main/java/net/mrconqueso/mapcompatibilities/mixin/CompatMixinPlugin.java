package net.mrconqueso.mapcompatibilities.mixin;

import java.util.List;
import java.util.Set;
import net.mrconqueso.mapcompatibilities.compat.CompatMods;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class CompatMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        // The two maps register the same channel even when no material providers are installed.
        if (mixinClassName.contains(".worldid.")) {
            return CompatMods.sharedWorldId();
        }
        if (!CompatMods.enabled()) {
            return false;
        }
        if (mixinClassName.endsWith(".ClientLevelMixin") || mixinClassName.endsWith(".ClientPacketListenerMixin")) {
            return CompatMods.clientRenderer();
        }
        if (mixinClassName.contains(".voxelmap.")) {
            return CompatMods.voxelMap();
        }
        if (mixinClassName.contains(".ftbchunks.")) {
            return CompatMods.ftbChunks();
        }
        if (mixinClassName.contains(".dh.")) {
            return CompatMods.distantHorizons();
        }
        if (mixinClassName.contains(".journeymap.")) {
            if (mixinClassName.endsWith("SnapshotMixin") || mixinClassName.endsWith("SnapshotAccessor")) {
                return CompatMods.journeySnapshots();
            }
            return CompatMods.journeyMap();
        }
        if (mixinClassName.contains(".minimap.")) {
            return CompatMods.minimap();
        }
        if (mixinClassName.contains(".xaero.")) {
            return CompatMods.worldMap();
        }
        return !mixinClassName.contains(".domum.") || CompatMods.domum();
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
