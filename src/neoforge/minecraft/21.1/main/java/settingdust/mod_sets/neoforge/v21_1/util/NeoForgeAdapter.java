package settingdust.mod_sets.neoforge.v21_1.util;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLLoader;
import settingdust.mod_sets.util.MinecraftVersion;

public class NeoForgeAdapter implements settingdust.mod_sets.neoforge.util.NeoForgeAdapter {
    public NeoForgeAdapter() {
        MinecraftVersion.V1211.requireCurrent();
    }

    @Override
    public Dist getDist() {
        return FMLLoader.getDist();
    }
}
