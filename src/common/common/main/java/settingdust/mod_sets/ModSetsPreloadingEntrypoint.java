package settingdust.mod_sets;

import com.google.common.collect.Lists;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import settingdust.mod_sets.data.ModSetsDisabledMods;
import settingdust.mod_sets.util.LoaderAdapter;
import settingdust.preloading_tricks.api.PreloadingEntrypoint;
import settingdust.preloading_tricks.api.PreloadingTricksCallbacks;
import settingdust.preloading_tricks.api.modlauncher.ModLauncherPreloadingCallbacks;
import settingdust.preloading_tricks.util.LoaderPredicates;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModSetsPreloadingEntrypoint implements PreloadingEntrypoint {

    public static final Logger LOGGER = LogManager.getLogger();

    public ModSetsPreloadingEntrypoint() {
        var oldClassLoader = Thread.currentThread().getContextClassLoader();
        Thread.currentThread().setContextClassLoader(ModSets.class.getClassLoader());
        ModSetsDisabledMods.load();
        Thread.currentThread().setContextClassLoader(oldClassLoader);

        if (LoaderPredicates.NeoForgeModLauncher.test()) {
            var source = ModSetsPreloadingEntrypoint.class.getProtectionDomain().getCodeSource().getLocation();
            if (source.getProtocol().equals("union")) {
                ModLauncherPreloadingCallbacks.COLLECT_ADDITIONAL_DEPENDENCY_SOURCES.register(manager -> {
                    try {
                        manager.add(Path.of(source.toURI()), ModSets.ID + "_service");
                    } catch (URISyntaxException e) {
                        throw new IllegalStateException("Invalid ModSets distribution URL " + source, e);
                    }
                });
            }
        }

        PreloadingTricksCallbacks.COLLECT_MOD_CANDIDATES.register(manager -> {
            try {
                var subDirectories = Lists.newArrayList(Files.newDirectoryStream(
                    LoaderAdapter.get().getModsDirectory(),
                    it -> Files.isDirectory(it) && it.getFileName().toString().charAt(0) != '.'
                ));
                System.setProperty(
                    "connector.additionalModLocations",
                    System.getProperty("connectoModuleClassLoaderr.additionalModLocations") + "," +
                    String.join(
                        ",",
                        Lists.transform(subDirectories, Path::toString)
                    )
                );

                LOGGER.info("Loading mods from {} sub-folders in 'mods' folder", subDirectories.size());
                LOGGER.debug(String.join(
                    ", ",
                    Lists.transform(subDirectories, it -> it.getFileName().toString())
                ));
                for (final var directory : subDirectories) {
                    try (var files = Files.newDirectoryStream(directory, "*.jar")) {
                        files.forEach(manager::add);
                    }
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        PreloadingTricksCallbacks.SETUP_MODS.register(manager -> manager.removeByIds(ModSetsDisabledMods.disabledMods()));
    }
}
