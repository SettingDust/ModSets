package settingdust.mod_sets.minecraft.util

import com.mojang.serialization.Codec
import net.minecraft.network.chat.Component
import settingdust.mod_sets.util.ServiceLoaderUtil

interface ComponentAdapter {
    val codec: Codec<Component>

    companion object : ComponentAdapter by ServiceLoaderUtil.findService(ComponentAdapter::class.java)
}
