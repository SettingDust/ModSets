package settingdust.mod_sets.neoforge.util;

import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.LoadingModList;

public class LoaderAdapter implements settingdust.mod_sets.util.LoaderAdapter {
    @Override
    public boolean isClient() {
        return NeoForgeAdapter.get().getDist().isClient();
    }

    @Override
    public java.nio.file.Path gameDir() {
        return net.neoforged.fml.loading.FMLPaths.GAMEDIR.get();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return LoadingModList.get().getModFileById(modId) != null;
    }
}
