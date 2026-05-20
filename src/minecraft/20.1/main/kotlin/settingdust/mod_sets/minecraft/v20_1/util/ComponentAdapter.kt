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

    override val codec: Codec<Component> = Codec.PASSTHROUGH.xmap(
        { Component.Serializer.fromJson(it.convert(JsonOps.INSTANCE).value) },
        { Dynamic(JsonOps.INSTANCE, Component.Serializer.toJsonTree(it)) },
    )
}
