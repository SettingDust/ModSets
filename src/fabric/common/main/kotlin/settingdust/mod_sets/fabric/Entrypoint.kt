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
        Entrypoint.init()
    }

    fun clientInit() {
        ModSetsCommonConfig.load()
        ModSetsIngameConfig.load()
        Entrypoint.clientInit()
    }
}
