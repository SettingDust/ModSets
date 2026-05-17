package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava
import me.fzzyhmstrs.fzzy_config.api.RegisterType
import me.fzzyhmstrs.fzzy_config.config.Config
import settingdust.mod_sets.util.ServiceLoaderUtil

interface ModSetsRulesConfig {
    companion object {
        @JvmStatic
        fun load(): ModSetsRulesConfig = ConfigApiJava.registerAndLoadConfig(
            { ServiceLoaderUtil.findService(ModSetsRulesConfig::class.java) as Config },
            RegisterType.CLIENT,
        ) as ModSetsRulesConfig
    }
}