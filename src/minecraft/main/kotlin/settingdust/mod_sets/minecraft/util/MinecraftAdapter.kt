package settingdust.mod_sets.minecraft.util

import com.google.common.base.Suppliers
import settingdust.mod_sets.util.ServiceLoaderUtil

interface MinecraftAdapter {
    fun id(namespace: String, path: String): CommonIdentifier = CommonIdentifier.of(namespace, path)

    companion object {
        private val instance = Suppliers.memoize { ServiceLoaderUtil.findService(MinecraftAdapter::class.java) }
        @JvmStatic fun get(): MinecraftAdapter = instance.get()
    }
}