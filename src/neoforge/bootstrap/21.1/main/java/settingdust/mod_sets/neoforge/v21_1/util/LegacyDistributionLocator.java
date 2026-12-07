package settingdust.mod_sets.neoforge.v21_1.util;

import cpw.mods.niofs.union.UnionFileSystem;
import java.net.URISyntaxException;
import java.nio.file.Path;
import net.neoforged.neoforgespi.ILaunchContext;
import net.neoforged.neoforgespi.locating.IDiscoveryPipeline;
import net.neoforged.neoforgespi.locating.IModFileCandidateLocator;
import settingdust.preloading_tricks.api.modlauncher.ModLauncherPreloadingCallbacks;

public final class LegacyDistributionLocator implements IModFileCandidateLocator {
    @Override
    public void findCandidates(ILaunchContext context, IDiscoveryPipeline pipeline) {
        var source = getClass().getProtectionDomain().getCodeSource().getLocation();
        if (!source.getProtocol().equals("union")) return;
        try {
            var fs = (UnionFileSystem) Path.of(source.toURI()).getFileSystem();
            var distribution = fs.getPrimaryPath();
            if (!context.isLocated(distribution)) return;
            ModLauncherPreloadingCallbacks.COLLECT_ADDITIONAL_DEPENDENCY_SOURCES.register(
                manager -> manager.add(distribution, "mod_sets_service"));
        } catch (URISyntaxException e) {
            throw new IllegalStateException("Invalid ModSets distribution URL " + source, e);
        }
    }
}
