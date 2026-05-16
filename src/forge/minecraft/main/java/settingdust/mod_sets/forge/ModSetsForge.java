package settingdust.mod_sets.forge;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import settingdust.mod_sets.ModSets;
import settingdust.mod_sets.util.Entrypoint;

@Mod(ModSets.ID)
public class ModSetsForge {
    public ModSetsForge() {
        @SuppressWarnings("unused")
        String id = ModSets.ID;
        Entrypoint.construct();

        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::commonSetup);
        modBus.addListener(this::clientSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        Entrypoint.init();
    }

    private void clientSetup(FMLClientSetupEvent event) {
        Entrypoint.clientInit();
    }
}
