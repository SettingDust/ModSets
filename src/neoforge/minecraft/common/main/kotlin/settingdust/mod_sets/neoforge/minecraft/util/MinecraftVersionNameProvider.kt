package settingdust.mod_sets.neoforge.minecraft.util

import net.neoforged.fml.loading.LoadingModList
import settingdust.mod_sets.util.MinecraftVersionNameProvider

class MinecraftVersionNameProvider : MinecraftVersionNameProvider {
    init {
        requireNotNull(LoadingModList::class)
    }

    override fun currentVersionName(): String = LoadingModList.get()
        .getModFileById("minecraft")
        .versionString()
}
