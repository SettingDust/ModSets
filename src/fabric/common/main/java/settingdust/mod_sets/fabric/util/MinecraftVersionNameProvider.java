package settingdust.mod_sets.fabric.util;

import net.fabricmc.loader.api.FabricLoader;

public class MinecraftVersionNameProvider implements settingdust.mod_sets.util.MinecraftVersionNameProvider {
    @Override
    public String currentVersionName() {
        return FabricLoader.getInstance()
            .getModContainer("minecraft")
            .orElseThrow()
            .getMetadata()
            .getVersion()
            .getFriendlyString();
    }
}