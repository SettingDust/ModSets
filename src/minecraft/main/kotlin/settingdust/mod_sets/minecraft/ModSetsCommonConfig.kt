package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava
import me.fzzyhmstrs.fzzy_config.api.RegisterType
import me.fzzyhmstrs.fzzy_config.config.Config
import settingdust.mod_sets.util.ServiceLoaderUtil

interface ModSetsCommonConfig {
    fun badgeInModMenu(): Boolean
    fun badgeInModMenu(value: Boolean)
    fun developerMode(): Boolean
    fun developerMode(value: Boolean)
    fun editMode(): Boolean
    fun editMode(value: Boolean)
    fun showInternalIds(): Boolean
    fun showInternalIds(value: Boolean)
    fun showMissingTargets(): Boolean
    fun showMissingTargets(value: Boolean)
    fun backupRulesBeforeSave(): Boolean
    fun backupRulesBeforeSave(value: Boolean)
    fun save()

    companion object {
        private val config: Config = ConfigApiJava.registerAndLoadConfig(
            { ServiceLoaderUtil.findService(ModSetsCommonConfig::class.java) as Config },
            RegisterType.CLIENT,
        )
        private val data = config as ModSetsCommonConfig

        @JvmStatic fun data(): ModSetsCommonConfig = data
        @JvmStatic fun load() {}
    }
}