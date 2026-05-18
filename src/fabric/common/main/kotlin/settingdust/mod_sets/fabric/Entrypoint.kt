package settingdust.mod_sets.fabric

import settingdust.mod_sets.ModSets
import settingdust.mod_sets.minecraft.ModSetsCommonConfig
import settingdust.mod_sets.minecraft.ModSetsIngameConfig
import settingdust.mod_sets.util.Entrypoint

object ModSetsFabric {
    init {
        requireNotNull(ModSets.ID)
        Entrypoint.construct()
    }

    fun init() {
        ModSetsCommonConfig.register()
        Entrypoint.init()
    }

    fun clientInit() {
        ModSetsIngameConfig.load()
        Entrypoint.clientInit()
    }
}
