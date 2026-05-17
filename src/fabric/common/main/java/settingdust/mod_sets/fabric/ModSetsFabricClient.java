package settingdust.mod_sets.fabric;

import net.fabricmc.api.ClientModInitializer;
import settingdust.mod_sets.game.ModSetsCommonConfig;
import settingdust.mod_sets.game.ModSetsIngameConfig;
import settingdust.mod_sets.util.Entrypoint;

public class ModSetsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModSetsCommonConfig.load();
        ModSetsIngameConfig.load();
        Entrypoint.clientInit();
    }
}
