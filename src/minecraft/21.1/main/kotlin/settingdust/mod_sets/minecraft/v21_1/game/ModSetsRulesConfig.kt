package settingdust.mod_sets.minecraft.v21_1.game

import me.fzzyhmstrs.fzzy_config.api.FileType
import me.fzzyhmstrs.fzzy_config.config.Config
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import settingdust.mod_sets.ModSets
import settingdust.mod_sets.minecraft.ModSetsRulesConfig as CommonModSetsRulesConfig
import settingdust.mod_sets.minecraft.ModSetsRulesEntryCreator
import settingdust.mod_sets.util.MinecraftVersion

class ModSetsRulesConfig @JvmOverloads constructor(private val ruleId: String = "") :
    Config(ResourceLocation.fromNamespaceAndPath(ModSets.ID, CommonModSetsRulesConfig.configPath(ruleId.ifEmpty { "rules" }))),
    CommonModSetsRulesConfig {
    init {
        MinecraftVersion.V1211.requireCurrent()
    }

    var rule = ModSetsRulesEntryCreator(ruleId)
    override fun onUpdateClient() = rule.saveChanges()
    override fun fileType(): FileType = FileType.JSON
    override fun create(ruleId: String): CommonModSetsRulesConfig = ModSetsRulesConfig(ruleId)
    override fun hasTranslation(): Boolean = true
    override fun hasDescription(): Boolean = true
    override fun translation(fallback: String?): MutableComponent = CommonModSetsRulesConfig.ruleText(ruleId)
    override fun description(fallback: String?): MutableComponent = CommonModSetsRulesConfig.ruleDescription(ruleId)
}