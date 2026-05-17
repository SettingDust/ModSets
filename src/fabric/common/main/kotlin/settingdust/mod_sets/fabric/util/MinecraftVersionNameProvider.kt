package settingdust.mod_sets.fabric.util

import net.fabricmc.loader.api.FabricLoader

class MinecraftVersionNameProvider : settingdust.mod_sets.util.MinecraftVersionNameProvider {
    override fun currentVersionName(): String = FabricLoader.getInstance()
        .getModContainer("minecraft")
        .orElseThrow()
        .metadata
        .version
        .friendlyString
}