package settingdust.mod_sets.minecraft.util

import com.google.common.base.Suppliers
import com.mojang.serialization.Codec
import settingdust.mod_sets.util.ServiceLoaderUtil
import java.util.function.Supplier

interface CodecAdapter {
    fun <T> lazyInitialized(codec: Supplier<Codec<T>>): Codec<T>

    companion object {
        private val instance = Suppliers.memoize { ServiceLoaderUtil.findService(CodecAdapter::class.java) }
        @JvmStatic fun get(): CodecAdapter = instance.get()
    }
}
