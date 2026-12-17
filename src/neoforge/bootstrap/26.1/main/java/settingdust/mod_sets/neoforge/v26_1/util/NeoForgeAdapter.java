package settingdust.mod_sets.neoforge.v26_1.util;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.jarcontents.JarContents;
public class NeoForgeAdapter implements settingdust.mod_sets.neoforge.util.NeoForgeAdapter {
    public NeoForgeAdapter() {
        // Probe the loader API before Minecraft version metadata is available.
        java.util.Objects.requireNonNull(JarContents.class);
    }
    @Override
    public Dist getDist() {
        return FMLLoader.getCurrent().getDist();
    }

    @Override
    public String serviceModuleName(java.nio.file.Path file) throws java.io.IOException {
        try (var jar = JarContents.ofPath(file)) {
            return net.neoforged.fml.jarmoduleinfo.JarModuleInfo.from(jar).name();
        }
    }
}
