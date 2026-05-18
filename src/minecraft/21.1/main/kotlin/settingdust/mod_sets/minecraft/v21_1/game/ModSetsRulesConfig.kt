package settingdust.mod_sets.minecraft.v21_1.game

import me.fzzyhmstrs.fzzy_config.api.FileType
import me.fzzyhmstrs.fzzy_config.config.Config
import net.minecraft.resources.ResourceLocation
import settingdust.mod_sets.ModSets
import settingdust.mod_sets.minecraft.ModSetsRulesConfig as CommonModSetsRulesConfig
import settingdust.mod_sets.minecraft.ModSetsRulesEntryCreator
import settingdust.mod_sets.util.MinecraftVersion

class ModSetsRulesConfig : Config(ResourceLocation.fromNamespaceAndPath(ModSets.ID, "rules")), CommonModSetsRulesConfig {
    init {
        MinecraftVersion.V1211.requireCurrent()
    }

    var rules = ModSetsRulesEntryCreator()
    override fun fileType(): FileType = FileType.JSON
}