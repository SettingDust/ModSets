package settingdust.mod_sets.minecraft.v26_1.game

import me.fzzyhmstrs.fzzy_config.api.FileType
import me.fzzyhmstrs.fzzy_config.config.Config
import net.minecraft.resources.Identifier
import settingdust.mod_sets.ModSets

class ModSetsCommonConfig : Config(Identifier.fromNamespaceAndPath(ModSets.ID, "common")), settingdust.mod_sets.minecraft.ModSetsCommonConfig {
    override var badgeInModMenu = true
    override var developerMode = true
    override var editMode = true
    override var showInternalIds = true
    override var showMissingTargets = true
    override var backupRulesBeforeSave = true
    override fun fileType(): FileType = FileType.JSON
}