package settingdust.mod_sets.neoforge.util;

import net.neoforged.fml.loading.LoadingModList;

public class MinecraftVersionNameProvider implements settingdust.mod_sets.util.MinecraftVersionNameProvider {
    @Override
    public String currentVersionName() {
        return LoadingModList.get()
            .getModFileById("minecraft")
            .versionString();
    }
}