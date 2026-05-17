package settingdust.mod_sets.forge.util

import net.minecraftforge.fml.loading.LoadingModList

class MinecraftVersionNameProvider : settingdust.mod_sets.util.MinecraftVersionNameProvider {
    override fun currentVersionName(): String = LoadingModList.get()
        .getModFileById("minecraft")
        .versionString()
}