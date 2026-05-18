package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava
import me.fzzyhmstrs.fzzy_config.api.RegisterType
import me.fzzyhmstrs.fzzy_config.config.Config
import settingdust.mod_sets.util.ServiceLoaderUtil

interface ModSetsRulesConfig {
    fun create(ruleId: String): ModSetsRulesConfig

    companion object {
        private val unsafePathCharacters = Regex("[^a-z0-9/._-]")

        @JvmStatic
        fun load(ruleIds: Iterable<String>): List<ModSetsRulesConfig> {
            val factory = ServiceLoaderUtil.findService(ModSetsRulesConfig::class.java)
            return ruleIds.map { ruleId ->
                ConfigApiJava.registerAndLoadConfig(
                    { factory.create(ruleId) as Config },
                    RegisterType.CLIENT,
                ) as ModSetsRulesConfig
            }
        }

        @JvmStatic
        fun configPath(ruleId: String): String = "rules/" + ruleId.lowercase().replace(unsafePathCharacters, "_")
    }
}