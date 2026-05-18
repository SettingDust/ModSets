package settingdust.mod_sets.minecraft.v20_1.util

import com.mojang.serialization.Codec
import com.mojang.serialization.Dynamic
import com.mojang.serialization.JsonOps
import net.minecraft.network.chat.Component
import settingdust.mod_sets.minecraft.util.ComponentAdapter
import settingdust.mod_sets.util.MinecraftVersion

class ComponentAdapter : ComponentAdapter {
    init {
        MinecraftVersion.V1201.requireCurrent()
    }

    override fun codec(): Codec<Component> = CODEC

    companion object {
        private val SERIALIZER = Component.Serializer()
        private val CODEC: Codec<Component> = Codec.PASSTHROUGH.xmap(
            { SERIALIZER.deserialize(it.convert(JsonOps.INSTANCE).value, Component::class.java, null) },
            { Dynamic(JsonOps.INSTANCE, SERIALIZER.serialize(it, Component::class.java, null)) },
        )
    }
}
