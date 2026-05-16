package settingdust.mod_sets.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import settingdust.mod_sets.ModSets;
import settingdust.mod_sets.util.Entrypoint;

@Mod(ModSets.ID)
public class ModSetsNeoForge {
    public ModSetsNeoForge(IEventBus modEventBus) {
        @SuppressWarnings("unused")
        String id = ModSets.ID;
        Entrypoint.construct();

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::clientSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        Entrypoint.init();
    }

    private void clientSetup(FMLClientSetupEvent event) {
        Entrypoint.clientInit();
    }
}
