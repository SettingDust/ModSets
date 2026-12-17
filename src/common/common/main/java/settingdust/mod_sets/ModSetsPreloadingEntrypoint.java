package settingdust.mod_sets;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import settingdust.mod_sets.data.ModSetsDisabledMods;
import settingdust.mod_sets.util.LoaderAdapter;
import settingdust.preloading_tricks.api.PreloadingEntrypoint;
import settingdust.preloading_tricks.api.PreloadingTricksCallbacks;
import settingdust.preloading_tricks.api.modlauncher.ModLauncherPreloadingCallbacks;
import settingdust.preloading_tricks.forgelike.ForgeLikePreloadingCallbacks;
import settingdust.preloading_tricks.util.LoaderPredicates;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public class ModSetsPreloadingEntrypoint implements PreloadingEntrypoint {

    public static final Logger LOGGER = LogManager.getLogger();

    public ModSetsPreloadingEntrypoint() {
        var oldClassLoader = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(ModSets.class.getClassLoader());
            ModSetsDisabledMods.load();
        } finally {
            Thread.currentThread().setContextClassLoader(oldClassLoader);
        }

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

        if (LoaderPredicates.Forge.test() || LoaderPredicates.NeoForgeModLauncher.test() || LoaderPredicates.NeoForge.test()) {
            var spis = LoaderPredicates.Forge.test() ? SubfolderMods.FORGE
                : LoaderPredicates.NeoForgeModLauncher.test() ? SubfolderMods.NEOFORGE_MODLAUNCHER
                : SubfolderMods.NEOFORGE;
            var mods = scan(spis);
            ForgeLikePreloadingCallbacks.ADD_EARLY_SERVICES.register(manager -> mods.services().forEach(manager::add));
            if (LoaderPredicates.Forge.test() || LoaderPredicates.NeoForgeModLauncher.test()) {
                // Newer FML already includes early service JARs in dependency discovery.
                ModLauncherPreloadingCallbacks.COLLECT_ADDITIONAL_DEPENDENCY_SOURCES.register(manager ->
                    manager.addAll(mods.services(), ModSets.ID + "_subfolder_service"));
            }
            PreloadingTricksCallbacks.COLLECT_MOD_CANDIDATES.register(manager -> manager.addAll(mods.candidates()));
            // Passing a whole directory would let Connector rediscover disabled services.
            var key = "connector.additionalModLocations";
            var locations = mods.candidates().stream().map(Path::toString).collect(Collectors.joining(","));
            if (!locations.isEmpty()) {
                var previous = System.getProperty(key, "");
                System.setProperty(key, previous.isBlank() ? locations : previous + "," + locations);
            }
        } else {
            PreloadingTricksCallbacks.COLLECT_MOD_CANDIDATES.register(manager -> manager.addAll(scan(List.of()).candidates()));
        }
        PreloadingTricksCallbacks.SETUP_MODS.register(manager -> manager.removeByIds(
            ModSetsDisabledMods.disabledMods().stream().filter(id -> !id.startsWith("module:")).collect(Collectors.toSet())
        ));
    }

    private static SubfolderMods scan(List<String> spis) {
        var disabled = ModSetsDisabledMods.disabledMods();
        var loader = LoaderAdapter.get();
        return SubfolderMods.scan(loader.getModsDirectory(), spis, disabled, loader::serviceModuleName, (file, target) ->
            LOGGER.info("{} early service {} (disable with {})", disabled.contains(target) ? "Skipping disabled" : "Discovered", file, target));
    }
}
