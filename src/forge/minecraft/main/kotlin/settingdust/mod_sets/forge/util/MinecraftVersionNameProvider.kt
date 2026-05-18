package settingdust.mod_sets.forge.util

import net.minecraftforge.fml.loading.LoadingModList
import settingdust.mod_sets.util.MinecraftVersionNameProvider as CommonMinecraftVersionNameProvider

class MinecraftVersionNameProvider : CommonMinecraftVersionNameProvider {
    init {
        requireNotNull(LoadingModList::class)
    }

    override fun currentVersionName(): String = LoadingModList.get()
        .getModFileById("minecraft")
        .versionString()
}