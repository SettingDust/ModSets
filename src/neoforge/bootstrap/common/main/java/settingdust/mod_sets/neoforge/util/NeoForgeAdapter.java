package settingdust.mod_sets.neoforge.util;
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import net.neoforged.api.distmarker.Dist;
import settingdust.mod_sets.util.ServiceLoaderUtil;
public interface NeoForgeAdapter {
    Supplier<NeoForgeAdapter> INSTANCE = Suppliers.memoize(
        () -> ServiceLoaderUtil.findService(NeoForgeAdapter.class)
    );
    static NeoForgeAdapter getInstance() {
        return INSTANCE.get();
    }
    static NeoForgeAdapter get() {
        return getInstance();
    }
    Dist getDist();
    String serviceModuleName(java.nio.file.Path file) throws java.io.IOException;
}
