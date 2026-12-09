package settingdust.mod_sets.minecraft.v20_1.game

import settingdust.mod_sets.minecraft.TickBoxBoolean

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

    override var badgeInModMenu = TickBoxBoolean(true)
    override var developerMode = TickBoxBoolean(true)
    override var editMode = TickBoxBoolean(true)
    override var showInternalIds = TickBoxBoolean(true)
    override var showMissingTargets = TickBoxBoolean(true)
    override fun fileType(): FileType = FileType.JSON
    override fun onUpdateClient() = refreshRulesConfigsAfterClientUpdate()
}
