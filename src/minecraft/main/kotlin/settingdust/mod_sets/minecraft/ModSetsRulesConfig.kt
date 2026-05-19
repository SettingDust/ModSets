package settingdust.mod_sets.minecraft

import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.api.RegisterType
import me.fzzyhmstrs.fzzy_config.config.Config
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import settingdust.mod_sets.util.ServiceLoaderUtil

interface ModSetsRulesConfig {
    fun create(ruleId: String): ModSetsRulesConfig

    companion object {
        private val unsafePathCharacters = Regex("[^a-z0-9/._-]")

        @JvmStatic
        fun load(ruleIds: Iterable<String>): List<ModSetsRulesConfig> {
            val factory = ServiceLoaderUtil.findService(ModSetsRulesConfig::class.java)
            return ruleIds.map { ruleId ->
                val configFactory = { factory.create(ruleId) as Config }
                if (ModSetsCommonConfig.instance.editMode) {
                    ConfigApi.registerAndLoadConfig(configFactory, RegisterType.CLIENT)
                } else {
                    ConfigApi.registerConfig(configFactory(), configFactory, RegisterType.CLIENT)
                } as ModSetsRulesConfig
            }
        }

        @JvmStatic
        fun configPath(ruleId: String): String =
            "rules/" + ruleId.lowercase().replace(unsafePathCharacters, "_")

        @JvmStatic
        fun ruleText(ruleId: String): MutableComponent =
            ModSetsIngameConfig.rules()[ruleId]?.text?.copy() ?: Component.literal(ruleId)

        @JvmStatic
        fun ruleDescription(ruleId: String): MutableComponent =
            ModSetsIngameConfig.rules()[ruleId]?.description?.copy() ?: Component.empty()
    }
}
