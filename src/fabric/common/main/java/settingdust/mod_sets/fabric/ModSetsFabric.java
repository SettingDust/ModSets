package settingdust.mod_sets.fabric;

import net.fabricmc.api.ModInitializer;
import settingdust.mod_sets.ModSets;
import settingdust.mod_sets.util.Entrypoint;

public class ModSetsFabric implements ModInitializer {
    static {
        @SuppressWarnings("unused")
        String id = ModSets.ID;
        Entrypoint.construct();
    }

    @Override
    public void onInitialize() {
        Entrypoint.init();
    }
}
