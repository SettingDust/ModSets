package settingdust.mod_sets.v26_1.game;
import me.fzzyhmstrs.fzzy_config.api.FileType;
import me.fzzyhmstrs.fzzy_config.config.Config;
import net.minecraft.resources.Identifier;
import settingdust.mod_sets.ModSets;
import settingdust.mod_sets.game.ModSetsRulesEntryCreator;
public class ModSetsRulesConfig extends Config implements settingdust.mod_sets.game.ModSetsRulesConfig {
    public ModSetsRulesEntryCreator rules = new ModSetsRulesEntryCreator();
    public ModSetsRulesConfig() {
        super(Identifier.fromNamespaceAndPath(ModSets.ID, "rules"));
    }
    @Override
    public FileType fileType() {
        return FileType.JSON;
    }
}
