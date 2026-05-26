package settingdust.mod_sets.minecraft.util

import settingdust.mod_sets.util.ServiceLoaderUtil

interface MinecraftAdapter {
    fun id(namespace: String, path: String): CommonIdentifier = CommonIdentifier.of(namespace, path)

    companion object : MinecraftAdapter by ServiceLoaderUtil.findService(MinecraftAdapter::class.java)
}