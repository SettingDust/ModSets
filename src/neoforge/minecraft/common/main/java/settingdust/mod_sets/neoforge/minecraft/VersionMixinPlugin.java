package settingdust.mod_sets.neoforge.minecraft;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import settingdust.mod_sets.util.MinecraftVersion;

public abstract class VersionMixinPlugin implements IMixinConfigPlugin {
    public static final class Legacy extends VersionMixinPlugin {
        public Legacy() { super(MinecraftVersion.V1211.getRange()); }
    }

    public static final class Modern extends VersionMixinPlugin {
        public Modern() { super(MinecraftVersion.V26); }
    }

    private final boolean enabled;

    private VersionMixinPlugin(MinecraftVersion.Range range) {
        enabled = range.matches(LoadingModList.get().getModFileById("minecraft").versionString());
    }

    @Override public boolean shouldApplyMixin(String target, String mixin) { return enabled; }
    @Override public List<String> getMixins() { return List.of(); }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
