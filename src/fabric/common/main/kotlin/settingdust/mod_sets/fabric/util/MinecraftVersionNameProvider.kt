package settingdust.mod_sets.fabric.util

import net.fabricmc.loader.api.FabricLoader
import settingdust.mod_sets.util.MinecraftVersionNameProvider as CommonMinecraftVersionNameProvider

class MinecraftVersionNameProvider : CommonMinecraftVersionNameProvider {
    init {
        requireNotNull(FabricLoader::class)
    }

    override fun currentVersionName(): String = FabricLoader.getInstance()
        .getModContainer("minecraft")
        .orElseThrow()
        .metadata
        .version
        .friendlyString
}