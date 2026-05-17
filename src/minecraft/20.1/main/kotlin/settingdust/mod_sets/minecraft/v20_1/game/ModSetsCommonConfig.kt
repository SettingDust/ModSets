package settingdust.mod_sets.minecraft.v20_1.game

import me.fzzyhmstrs.fzzy_config.api.FileType
import me.fzzyhmstrs.fzzy_config.config.Config
import net.minecraft.resources.ResourceLocation
import settingdust.mod_sets.ModSets
import settingdust.mod_sets.minecraft.ModSetsCommonConfig

class ModSetsCommonConfig : Config(ResourceLocation(ModSets.ID, "common")), ModSetsCommonConfig {
    var badgeInModMenu = true
    var developerMode = true
    var editMode = true
    var showInternalIds = true
    var showMissingTargets = true
    var backupRulesBeforeSave = true
    override fun fileType(): FileType = FileType.JSON
    override fun badgeInModMenu() = badgeInModMenu
    override fun badgeInModMenu(value: Boolean) { badgeInModMenu = value }
    override fun developerMode() = developerMode
    override fun developerMode(value: Boolean) { developerMode = value }
    override fun editMode() = editMode
    override fun editMode(value: Boolean) { editMode = value }
    override fun showInternalIds() = showInternalIds
    override fun showInternalIds(value: Boolean) { showInternalIds = value }
    override fun showMissingTargets() = showMissingTargets
    override fun showMissingTargets(value: Boolean) { showMissingTargets = value }
    override fun backupRulesBeforeSave() = backupRulesBeforeSave
    override fun backupRulesBeforeSave(value: Boolean) { backupRulesBeforeSave = value }
}