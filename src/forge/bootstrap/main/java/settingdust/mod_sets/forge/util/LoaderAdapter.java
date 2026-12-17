package settingdust.mod_sets.forge.util;

import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.loading.LoadingModList;

import java.nio.file.Path;
import java.util.Objects;

public class LoaderAdapter implements settingdust.mod_sets.util.LoaderAdapter {
    public LoaderAdapter() {
        Objects.requireNonNull(FMLLoader.class);
    }

    @Override
    public boolean isClient() {
        return FMLLoader.getDist().isClient();
    }

    @Override
    public Path gameDir() {
        return FMLPaths.GAMEDIR.get();
    }

    @Override
    public String serviceModuleName(Path file) {
        return cpw.mods.jarhandling.JarMetadata.fromFileName(file, java.util.Set.of(), java.util.List.of()).name();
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
