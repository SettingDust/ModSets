package settingdust.mod_sets.util;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import settingdust.mod_sets.ModSets;

import java.nio.file.Path;

public interface LoaderAdapter {
    Supplier<LoaderAdapter> INSTANCE = Suppliers.memoize(() -> ServiceLoaderUtil.findService(LoaderAdapter.class));

    static LoaderAdapter getInstance() {
        return INSTANCE.get();
    }

    static LoaderAdapter get() {
        return getInstance();
    }

    boolean isClient();

    default Path gameDir() {
        return getModsDirectory().getParent();
    }

    default String serviceModuleName(Path file) throws java.io.IOException {
        throw new UnsupportedOperationException("This loader does not support early service JARs");
    }

    default Path getConfigDirectory() {
        return gameDir().resolve("config").resolve(ModSets.ID);
    }

    default Path getModsDirectory() {
        return gameDir().resolve("mods");
    }

    default boolean isInGame() {
        return true;
    }

    boolean isModLoaded(String modId);

    /** Loader-reported version, or null when the mod is absent. */
    String modVersion(String modId);
}
