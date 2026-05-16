package settingdust.mod_sets.game;

import me.fzzyhmstrs.fzzy_config.api.FileType;
import me.fzzyhmstrs.fzzy_config.config.Config;
import net.minecraft.resources.ResourceLocation;
import settingdust.mod_sets.ModSets;

public class ModSetsRulesConfig extends Config {
    public ModSetsRulesEntryCreator rules = new ModSetsRulesEntryCreator();

    public ModSetsRulesConfig() {
        super((ResourceLocation) ModSets.id("rules"));
    }

    @Override
    public FileType fileType() {
        return FileType.JSON;
    }
}