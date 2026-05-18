package settingdust.mod_sets.forge.util

import net.minecraftforge.fml.loading.LoadingModList

class MinecraftVersionNameProvider : settingdust.mod_sets.util.MinecraftVersionNameProvider {
    init {
        requireNotNull(LoadingModList::class)
    }

    override fun currentVersionName(): String = LoadingModList.get()
        .getModFileById("minecraft")
        .versionString()
}