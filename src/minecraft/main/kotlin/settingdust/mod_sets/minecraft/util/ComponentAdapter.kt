package settingdust.mod_sets.minecraft.util

import com.google.common.base.Suppliers
import com.mojang.serialization.Codec
import net.minecraft.network.chat.Component
import settingdust.mod_sets.util.ServiceLoaderUtil

interface ComponentAdapter {
    fun codec(): Codec<Component>

    companion object {
        private val instance = Suppliers.memoize { ServiceLoaderUtil.findService(ComponentAdapter::class.java) }
        @JvmStatic fun get(): ComponentAdapter = instance.get()
    }
}