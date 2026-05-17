package settingdust.mod_sets.neoforge.v26_1

import dev.nyon.klf.MOD_BUS
import settingdust.mod_sets.minecraft.ModSetsCommonConfig
import settingdust.mod_sets.minecraft.ModSetsIngameConfig
import settingdust.mod_sets.util.Entrypoint
import settingdust.mod_sets.util.MinecraftVersion

class ModSetsNeoForgeEntrypoint : Entrypoint {
    init {
        MinecraftVersion.V261.requireCurrent()
        @Suppress("RedundantRequireNotNullCall")
        requireNotNull(MOD_BUS)
    }

    override fun onConstruct() {
        ModSetsCommonConfig.load()
        ModSetsIngameConfig.load()
    }
}
