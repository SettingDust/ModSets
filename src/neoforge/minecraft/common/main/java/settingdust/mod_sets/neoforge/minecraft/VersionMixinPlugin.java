package settingdust.mod_sets.neoforge.minecraft;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import settingdust.mod_sets.util.MinecraftVersion;

public final class VersionMixinPlugin implements IMixinConfigPlugin {
    @Override
    public List<String> getMixins() {
        String version = LoadingModList.get().getModFileById("minecraft").versionString();
        String config = switch (MinecraftVersion.of(version)) {
            case V1211 -> "21_1";
            case V261, V262 -> "26_1";
            default -> throw new IllegalStateException("Unsupported NeoForge Minecraft version " + version);
        };
        // Selection has finished iterating the configuration set when Mixin calls getMixins.
        Mixins.addConfiguration("mod_sets.minecraft." + config + ".mixins.json");
        return List.of();
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String target, String mixin) { return true; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
