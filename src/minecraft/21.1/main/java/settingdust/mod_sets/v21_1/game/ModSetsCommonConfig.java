package settingdust.mod_sets.v21_1.game;
import me.fzzyhmstrs.fzzy_config.api.FileType;
import me.fzzyhmstrs.fzzy_config.config.Config;
import net.minecraft.resources.ResourceLocation;
import settingdust.mod_sets.ModSets;
public class ModSetsCommonConfig extends Config implements settingdust.mod_sets.game.ModSetsCommonConfig {
    public boolean badgeInModMenu = true;
    public boolean developerMode = true;
    public boolean editMode = true;
    public boolean showInternalIds = true;
    public boolean showMissingTargets = true;
    public boolean backupRulesBeforeSave = true;
    public ModSetsCommonConfig() {
        super(ResourceLocation.fromNamespaceAndPath(ModSets.ID, "common"));
    }
    @Override
    public FileType fileType() {
        return FileType.JSON;
    }
    @Override public boolean badgeInModMenu() { return badgeInModMenu; }
    @Override public void badgeInModMenu(boolean value) { badgeInModMenu = value; }
    @Override public boolean developerMode() { return developerMode; }
    @Override public void developerMode(boolean value) { developerMode = value; }
    @Override public boolean editMode() { return editMode; }
    @Override public void editMode(boolean value) { editMode = value; }
    @Override public boolean showInternalIds() { return showInternalIds; }
    @Override public void showInternalIds(boolean value) { showInternalIds = value; }
    @Override public boolean showMissingTargets() { return showMissingTargets; }
    @Override public void showMissingTargets(boolean value) { showMissingTargets = value; }
    @Override public boolean backupRulesBeforeSave() { return backupRulesBeforeSave; }
    @Override public void backupRulesBeforeSave(boolean value) { backupRulesBeforeSave = value; }
}
