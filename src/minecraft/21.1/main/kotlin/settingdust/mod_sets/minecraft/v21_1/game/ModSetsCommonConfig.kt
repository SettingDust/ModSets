package settingdust.mod_sets.minecraft.v21_1.game

import me.fzzyhmstrs.fzzy_config.api.FileType
import me.fzzyhmstrs.fzzy_config.config.Config
import net.minecraft.resources.ResourceLocation
import settingdust.mod_sets.ModSets

class ModSetsCommonConfig : Config(ResourceLocation.fromNamespaceAndPath(ModSets.ID, "common")), settingdust.mod_sets.minecraft.ModSetsCommonConfig {
    override var badgeInModMenu = true
    override var developerMode = true
    override var editMode = true
    override var showInternalIds = true
    override var showMissingTargets = true
    override var backupRulesBeforeSave = true
    override fun fileType(): FileType = FileType.JSON
}