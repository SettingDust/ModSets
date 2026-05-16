package settingdust.mod_sets.data;

import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava;
import me.fzzyhmstrs.fzzy_config.api.FileType;
import me.fzzyhmstrs.fzzy_config.api.RegisterType;
import me.fzzyhmstrs.fzzy_config.config.Config;
import net.minecraft.resources.ResourceLocation;
import settingdust.mod_sets.ModSets;
import settingdust.mod_sets.util.SavingData;

public class ModSetsCommonConfig extends Config implements SavingData {
    public static ModSetsCommonConfig data;

    public boolean badgeInModMenu = true;
    public boolean developerMode = true;
    public boolean editMode = true;
    public boolean showInternalIds = true;
    public boolean showMissingTargets = true;
    public boolean backupRulesBeforeSave = true;

    public ModSetsCommonConfig() {
        super((ResourceLocation) ModSets.id("common"));
    }

    @Override
    public FileType fileType() {
        return FileType.JSON;
    }

    @Override
    public void load() {
        data = ConfigApiJava.registerAndLoadConfig(ModSetsCommonConfig::new, RegisterType.CLIENT);
    }
}
