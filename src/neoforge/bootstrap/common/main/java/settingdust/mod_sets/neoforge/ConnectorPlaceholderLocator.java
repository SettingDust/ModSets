package settingdust.mod_sets.neoforge;

import net.neoforged.neoforgespi.ILaunchContext;
import net.neoforged.neoforgespi.locating.IDiscoveryPipeline;
import net.neoforged.neoforgespi.locating.IModFile;
import net.neoforged.neoforgespi.locating.IModFileCandidateLocator;
import settingdust.preloading_tricks.api.PreloadingTricksCallbacks;

public final class ConnectorPlaceholderLocator implements IModFileCandidateLocator {
    @Override
    public void findCandidates(ILaunchContext context, IDiscoveryPipeline pipeline) {
        // FML discovers this service on both sides before Preloading Tricks fires SETUP_MODS.
        if (getClass().getClassLoader().getResource("settingdust/preloading_tricks/api/PreloadingTricksCallbacks.class") == null) return;
        PreloadingTricksCallbacks.SETUP_MODS.register(manager -> manager.removeIf(candidate -> {
            if (!(candidate instanceof IModFile file)) return false;
            var info = file.getModFileInfo();
            return info != null && info.getFileProperties().containsKey("connector:placeholder");
        }));
    }
}
