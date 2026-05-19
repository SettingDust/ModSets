package settingdust.mod_sets.minecraft.util

import com.mojang.serialization.Codec
import settingdust.mod_sets.util.ServiceLoaderUtil
import java.util.function.Supplier

interface CodecAdapter {
    fun <T> lazyInitialized(codec: Supplier<Codec<T>>): Codec<T>

    companion object : CodecAdapter by ServiceLoaderUtil.findService(CodecAdapter::class.java)
}
