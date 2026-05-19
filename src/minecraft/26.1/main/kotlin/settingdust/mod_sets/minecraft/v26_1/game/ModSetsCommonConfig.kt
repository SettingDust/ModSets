package settingdust.mod_sets.minecraft.v26_1.game

import me.fzzyhmstrs.fzzy_config.api.FileType
import me.fzzyhmstrs.fzzy_config.config.Config
import net.minecraft.resources.Identifier
import settingdust.mod_sets.ModSets
import settingdust.mod_sets.minecraft.ModSetsCommonConfig as CommonModSetsCommonConfig
import settingdust.mod_sets.util.MinecraftVersion

class ModSetsCommonConfig : Config(Identifier.fromNamespaceAndPath(ModSets.ID, "common")), CommonModSetsCommonConfig {
    init {
        MinecraftVersion.V261.requireCurrent()
    }

    override var badgeInModMenu = true
    override var developerMode = true
    override var editMode = true
    override var showInternalIds = true
    override var showMissingTargets = true
    override fun fileType(): FileType = FileType.JSON
    override fun onUpdateClient() = refreshRulesConfigsAfterClientUpdate()
}