package settingdust.mod_sets.fabric;

import net.fabricmc.api.ClientModInitializer;
import settingdust.mod_sets.util.Entrypoint;

public class ModSetsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Entrypoint.clientInit();
    }
}
