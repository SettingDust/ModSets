package settingdust.mod_sets.neoforge.util;

import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.LoadingModList;

import java.nio.file.Path;
import java.util.Objects;

public class LoaderAdapter implements settingdust.mod_sets.util.LoaderAdapter {
    public LoaderAdapter() {
        Objects.requireNonNull(FMLLoader.class);
    }

    @Override
    public boolean isClient() {
        return NeoForgeAdapter.get().getDist().isClient();
    }

    @Override
    public Path gameDir() {
        return FMLPaths.GAMEDIR.get();
    }

    @Override
    public String serviceModuleName(Path file) throws java.io.IOException {
        return NeoForgeAdapter.get().serviceModuleName(file);
    }

    @Override
    public boolean isModLoaded(String modId) {
        return LoadingModList.get().getModFileById(modId) != null;
    }

    @Override
    public String modVersion(String modId) {
        return LoadingModList.get().getMods().stream()
            .filter(mod -> modId.equals(mod.getModId()))
            .map(mod -> mod.getVersion().toString()).findFirst().orElse(null);
    }
}
