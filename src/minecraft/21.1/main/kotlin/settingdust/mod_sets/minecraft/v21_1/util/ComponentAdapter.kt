package settingdust.mod_sets.minecraft.v21_1.util

import com.mojang.serialization.Codec
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.ComponentSerialization
import settingdust.mod_sets.minecraft.util.ComponentAdapter

class ComponentAdapter : ComponentAdapter {
    override fun codec(): Codec<Component> = ComponentSerialization.CODEC
}