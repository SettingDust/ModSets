package settingdust.mod_sets.minecraft.v21_1.util

import com.mojang.serialization.Codec
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.ComponentSerialization
import settingdust.mod_sets.minecraft.util.ComponentAdapter
import settingdust.mod_sets.util.MinecraftVersion

class ComponentAdapter : ComponentAdapter {
    init {
        MinecraftVersion.V1211.requireCurrent()
    }

    override fun codec(): Codec<Component> = ComponentSerialization.CODEC
}
