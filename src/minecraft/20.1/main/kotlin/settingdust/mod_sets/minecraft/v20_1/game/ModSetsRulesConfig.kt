package settingdust.mod_sets.minecraft.v20_1.game

import me.fzzyhmstrs.fzzy_config.api.FileType
import me.fzzyhmstrs.fzzy_config.config.Config
import net.minecraft.resources.ResourceLocation
import settingdust.mod_sets.ModSets
import settingdust.mod_sets.minecraft.ModSetsRulesEntryCreator
import settingdust.mod_sets.util.MinecraftVersion

class ModSetsRulesConfig : Config(ResourceLocation(ModSets.ID, "rules")), settingdust.mod_sets.minecraft.ModSetsRulesConfig {
    init {
        MinecraftVersion.V1201.requireCurrent()
    }

    var rules = ModSetsRulesEntryCreator()
    override fun fileType(): FileType = FileType.JSON
}