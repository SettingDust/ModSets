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
    var backupRulesBeforeSave: Boolean
    fun save()

    companion object : ModSetsCommonConfig by ConfigApiJava.registerAndLoadConfig(
        { ServiceLoaderUtil.findService(ModSetsCommonConfig::class.java) as Config }
    ) as ModSetsCommonConfig
}
