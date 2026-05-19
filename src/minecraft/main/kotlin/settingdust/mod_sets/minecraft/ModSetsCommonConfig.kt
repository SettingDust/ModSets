package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.api.RegisterType
import me.fzzyhmstrs.fzzy_config.config.Config
import settingdust.mod_sets.util.ServiceLoaderUtil
import java.util.function.Supplier

interface ModSetsCommonConfig {
    var badgeInModMenu: Boolean
    var developerMode: Boolean
    var editMode: Boolean
    var showInternalIds: Boolean
    var showMissingTargets: Boolean
    fun save()
    fun refreshRulesConfigsAfterClientUpdate() {
        INSTANCE = this
        ModSetsIngameConfig.refreshRulesConfigsIfNeeded(false)
    }

    companion object {
        private var INSTANCE: ModSetsCommonConfig? = null

        val instance: ModSetsCommonConfig get() = INSTANCE
            ?: (ConfigApi.readOrCreateAndValidate(::create) as ModSetsCommonConfig).also { INSTANCE = it }

        fun register() {
            val persisted = ConfigApi.readOrCreateAndValidate(::create) as ModSetsCommonConfig
            INSTANCE = if (persisted.developerMode) {
                ConfigApi.registerAndLoadConfig(::create, RegisterType.CLIENT)
            } else {
                ConfigApi.registerAndLoadNoGuiConfig(Supplier { create() }, RegisterType.CLIENT)
            } as ModSetsCommonConfig
        }

        fun refresh() {
            INSTANCE = ConfigApi.readOrCreateAndValidate(::create) as ModSetsCommonConfig
        }

        private fun create() = ServiceLoaderUtil.findService(ModSetsCommonConfig::class.java) as Config
    }
}
