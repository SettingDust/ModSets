package settingdust.mod_sets.util;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;

public interface MinecraftAdapter {
    Supplier<MinecraftAdapter> INSTANCE = Suppliers.memoize(() -> ServiceLoaderUtil.findService(MinecraftAdapter.class));

    static MinecraftAdapter get() {
        return INSTANCE.get();
    }

    default CommonIdentifier id(String namespace, String path) {
        return CommonIdentifier.of(namespace, path);
    }
}
