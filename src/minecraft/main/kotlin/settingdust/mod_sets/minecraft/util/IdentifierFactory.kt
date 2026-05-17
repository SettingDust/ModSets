package settingdust.mod_sets.minecraft.util

import com.google.common.base.Suppliers
import settingdust.mod_sets.util.ServiceLoaderUtil

interface IdentifierFactory {
    fun create(namespace: String, path: String): CommonIdentifier
    fun parse(value: String): CommonIdentifier

    companion object {
        private val instance = Suppliers.memoize { ServiceLoaderUtil.findService(IdentifierFactory::class.java) }
        @JvmStatic fun getInstance(): IdentifierFactory = instance.get()
    }
}