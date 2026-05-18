package settingdust.mod_sets.minecraft.v26_1.game

import me.fzzyhmstrs.fzzy_config.api.FileType
import me.fzzyhmstrs.fzzy_config.config.Config
import net.minecraft.resources.Identifier
import settingdust.mod_sets.ModSets
import settingdust.mod_sets.minecraft.ModSetsRulesConfig as CommonModSetsRulesConfig
import settingdust.mod_sets.minecraft.ModSetsRulesEntryCreator
import settingdust.mod_sets.util.MinecraftVersion

class ModSetsRulesConfig : Config(Identifier.fromNamespaceAndPath(ModSets.ID, "rules")), CommonModSetsRulesConfig {
    init {
        MinecraftVersion.V261.requireCurrent()
    }

    var rules = ModSetsRulesEntryCreator()
    override fun fileType(): FileType = FileType.JSON
}