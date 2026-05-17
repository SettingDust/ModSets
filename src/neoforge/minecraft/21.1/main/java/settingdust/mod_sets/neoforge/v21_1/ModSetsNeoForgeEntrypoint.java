package settingdust.mod_sets.neoforge.v21_1;

import settingdust.mod_sets.game.ModSetsCommonConfig;
import settingdust.mod_sets.game.ModSetsIngameConfig;
import settingdust.mod_sets.util.Entrypoint;
import settingdust.mod_sets.util.MinecraftVersion;

public class ModSetsNeoForgeEntrypoint implements Entrypoint {
    public ModSetsNeoForgeEntrypoint() {
        MinecraftVersion.V1211.requireCurrent();
    }

    @Override
    public void onConstruct() {
        ModSetsCommonConfig.load();
        ModSetsIngameConfig.load();
    }
}
