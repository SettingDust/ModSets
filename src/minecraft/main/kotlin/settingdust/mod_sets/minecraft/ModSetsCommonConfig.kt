package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava
import me.fzzyhmstrs.fzzy_config.api.RegisterType
import me.fzzyhmstrs.fzzy_config.config.Config
import settingdust.mod_sets.util.ServiceLoaderUtil

interface ModSetsCommonConfig {
    var badgeInModMenu: Boolean
    var developerMode: Boolean
    var editMode: Boolean
    var showInternalIds: Boolean
    var showMissingTargets: Boolean
    fun save()

    companion object {
        private var INSTANCE: ModSetsCommonConfig? = null

        val instance: ModSetsCommonConfig get() = INSTANCE
            ?: (ConfigApiJava.readOrCreateAndValidate(::create) as ModSetsCommonConfig).also { INSTANCE = it }

        fun register() {
            INSTANCE = ConfigApiJava.registerAndLoadConfig(
                ::create,
                RegisterType.CLIENT,
            ) as ModSetsCommonConfig
        }

        fun refresh() {
            INSTANCE = ConfigApiJava.readOrCreateAndValidate(::create) as ModSetsCommonConfig
        }

        private fun create() = ServiceLoaderUtil.findService(ModSetsCommonConfig::class.java) as Config
    }
}
