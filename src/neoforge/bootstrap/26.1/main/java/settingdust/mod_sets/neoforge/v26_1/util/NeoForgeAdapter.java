package settingdust.mod_sets.neoforge.v26_1.util;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLLoader;
import settingdust.mod_sets.util.MinecraftVersion;
public class NeoForgeAdapter implements settingdust.mod_sets.neoforge.util.NeoForgeAdapter {
    public NeoForgeAdapter() {
        MinecraftVersion.V261.requireCurrent();
    }
    @Override
    public Dist getDist() {
        return FMLLoader.getCurrent().getDist();
    }
}
