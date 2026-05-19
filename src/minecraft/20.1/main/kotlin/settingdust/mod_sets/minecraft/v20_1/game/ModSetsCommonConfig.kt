package settingdust.mod_sets.minecraft.v20_1.game

import me.fzzyhmstrs.fzzy_config.api.FileType
import me.fzzyhmstrs.fzzy_config.config.Config
import net.minecraft.resources.ResourceLocation
import settingdust.mod_sets.ModSets
import settingdust.mod_sets.minecraft.ModSetsCommonConfig
import settingdust.mod_sets.util.MinecraftVersion

class ModSetsCommonConfig : Config(ResourceLocation(ModSets.ID, "common")), ModSetsCommonConfig {
    init {
        MinecraftVersion.V1201.requireCurrent()
    }

    override var badgeInModMenu = true
    override var developerMode = true
    override var editMode = true
    override var showInternalIds = true
    override var showMissingTargets = true
    override fun fileType(): FileType = FileType.JSON
    override fun onUpdateClient() = refreshRulesConfigsAfterClientUpdate()
}
