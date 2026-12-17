package settingdust.mod_sets.neoforge.v21_1.util;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLLoader;
import cpw.mods.jarhandling.JarContents;
public class NeoForgeAdapter implements settingdust.mod_sets.neoforge.util.NeoForgeAdapter {
    public NeoForgeAdapter() {
        // Probe the loader API before Minecraft version metadata is available.
        java.util.Objects.requireNonNull(JarContents.class);
    }
    @Override
    public Dist getDist() {
        return FMLLoader.getDist();
    }

    @Override
    public String serviceModuleName(java.nio.file.Path file) throws java.io.IOException {
        try (var jar = JarContents.of(file)) {
            return cpw.mods.jarhandling.JarMetadata.from(jar).name();
        }
    }
}
