package settingdust.mod_sets.minecraft.v20_1.util

import com.mojang.datafixers.util.Pair
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.DynamicOps
import net.minecraft.util.ExtraCodecs
import settingdust.mod_sets.minecraft.util.CodecAdapter
import settingdust.mod_sets.util.MinecraftVersion
import java.util.function.Supplier

class CodecAdapter : CodecAdapter {
    init {
        MinecraftVersion.V1201.requireCurrent()
    }

    override fun <T> lazyInitialized(codec: Supplier<Codec<T>>): Codec<T> = ExtraCodecs.lazyInitializedCodec(codec)
}
