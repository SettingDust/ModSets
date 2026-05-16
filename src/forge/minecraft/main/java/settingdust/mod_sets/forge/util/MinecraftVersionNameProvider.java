package settingdust.mod_sets.forge.util;

import net.minecraftforge.fml.loading.LoadingModList;

public class MinecraftVersionNameProvider implements settingdust.mod_sets.util.MinecraftVersionNameProvider {
    @Override
    public String currentVersionName() {
        return LoadingModList.get()
            .getModFileById("minecraft")
            .versionString();
    }
}