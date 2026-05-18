package settingdust.mod_sets.minecraft.v21_1.util

import com.mojang.serialization.Codec
import settingdust.mod_sets.minecraft.util.CodecAdapter
import settingdust.mod_sets.util.MinecraftVersion
import java.util.function.Supplier

class CodecAdapter : CodecAdapter {
    init {
        MinecraftVersion.V1211.requireCurrent()
    }

    override fun <T> lazyInitialized(codec: Supplier<Codec<T>>): Codec<T> = Codec.lazyInitialized(codec)
}
