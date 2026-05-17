package settingdust.mod_sets.game.util;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import settingdust.mod_sets.util.ServiceLoaderUtil;

public interface MinecraftAdapter {
    Supplier<MinecraftAdapter> INSTANCE = Suppliers.memoize(() -> ServiceLoaderUtil.findService(MinecraftAdapter.class));

    static MinecraftAdapter get() {
        return INSTANCE.get();
    }

    default CommonIdentifier id(String namespace, String path) {
        return CommonIdentifier.of(namespace, path);
    }
}
