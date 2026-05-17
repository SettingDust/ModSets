package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava
import me.fzzyhmstrs.fzzy_config.api.RegisterType
import me.fzzyhmstrs.fzzy_config.config.Config
import settingdust.mod_sets.util.ServiceLoaderUtil

private object ModSetsCommonConfigHolder {
    val config: Config = ConfigApiJava.registerAndLoadConfig(
        { ServiceLoaderUtil.findService(ModSetsCommonConfig::class.java) as Config },
        RegisterType.CLIENT,
    )
    val data = config as ModSetsCommonConfig
}

interface ModSetsCommonConfig {
    var badgeInModMenu: Boolean
    var developerMode: Boolean
    var editMode: Boolean
    var showInternalIds: Boolean
    var showMissingTargets: Boolean
    var backupRulesBeforeSave: Boolean
    fun save()

    companion object : ModSetsCommonConfig by ModSetsCommonConfigHolder.data {
        @JvmStatic fun load() {}
    }
}