package settingdust.mod_sets.neoforge.v26_1;

import net.neoforged.fml.loading.FMLLoader;
import settingdust.mod_sets.game.ModSetsCommonConfig;
import settingdust.mod_sets.game.ModSetsIngameConfig;
import settingdust.mod_sets.util.Entrypoint;
import settingdust.mod_sets.util.MinecraftVersion;

public class ModSetsNeoForgeEntrypoint implements Entrypoint {
    public ModSetsNeoForgeEntrypoint() {
        MinecraftVersion.V261.requireCurrent();
    }

    @Override
    public void onConstruct() {
        ModSetsCommonConfig.load();
        ModSetsIngameConfig.load();
    }
}
