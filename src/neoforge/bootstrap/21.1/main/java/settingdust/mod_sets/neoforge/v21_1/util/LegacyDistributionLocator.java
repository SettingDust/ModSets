package settingdust.mod_sets.neoforge.v21_1.util;

import cpw.mods.jarhandling.JarContents;
import cpw.mods.niofs.union.UnionFileSystem;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.List;
import net.neoforged.fml.loading.moddiscovery.locators.JarInJarDependencyLocator;
import net.neoforged.neoforgespi.ILaunchContext;
import net.neoforged.neoforgespi.locating.IDiscoveryPipeline;
import net.neoforged.neoforgespi.locating.IModFileCandidateLocator;
import net.neoforged.neoforgespi.locating.ModFileDiscoveryAttributes;

public final class LegacyDistributionLocator implements IModFileCandidateLocator {
    @Override
    public void findCandidates(ILaunchContext context, IDiscoveryPipeline pipeline) {
        var source = getClass().getProtectionDomain().getCodeSource().getLocation();
        if (!source.getProtocol().equals("union")) return;
        try {
            var fs = (UnionFileSystem) Path.of(source.toURI()).getFileSystem();
            var distribution = fs.getPrimaryPath();
            if (!context.isLocated(distribution)) return;
            // ModLauncher already owns the service jar. Discover only its JarJar members.
            var parent = pipeline.readModFile(JarContents.of(distribution), ModFileDiscoveryAttributes.DEFAULT);
            if (parent != null) new JarInJarDependencyLocator().scanMods(List.of(parent), pipeline);
        } catch (URISyntaxException e) {
            throw new IllegalStateException("Invalid ModSets distribution URL " + source, e);
        }
    }
}
