package settingdust.mod_sets.neoforge;

import net.neoforged.neoforgespi.earlywindow.GraphicsBootstrapper;
import settingdust.preloading_tricks.api.PreloadingTricksCallbacks;

import java.lang.reflect.InvocationTargetException;
import java.util.function.Predicate;

public class ModSetsBootstrapper implements GraphicsBootstrapper {
    public ModSetsBootstrapper() {
        PreloadingTricksCallbacks.SETUP_MODS.register(_manager -> {
            removeNeoForgePlaceholders(_manager);
        });
    }

    private static void removeNeoForgePlaceholders(final Object manager) {
        try {
            var removeIf = manager.getClass().getMethod("removeIf", Predicate.class);
            removeIf.invoke(manager, (Predicate<Object>) it -> {
                try {
                    var modFileInfo = it.getClass().getMethod("getModFileInfo").invoke(it);
                    if (modFileInfo == null) return false;
                    var properties = modFileInfo.getClass().getMethod("getFileProperties").invoke(modFileInfo);
                    return properties instanceof java.util.Map<?, ?> map && map.containsKey("connector:placeholder");
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException("Cannot inspect NeoForge mod file", e);
                }
            });
        } catch (NoSuchMethodException ignored) {
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("Cannot remove NeoForge placeholder mods", e);
        }
    }

    @Override
    public String name() {
        return "Mod Sets dummy";
    }

    @Override
    public void bootstrap(final String[] arguments) {

    }
}
