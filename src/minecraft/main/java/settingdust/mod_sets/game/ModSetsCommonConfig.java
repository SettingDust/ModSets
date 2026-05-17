package settingdust.mod_sets.game;

import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava;
import me.fzzyhmstrs.fzzy_config.api.RegisterType;
import me.fzzyhmstrs.fzzy_config.config.Config;
import settingdust.mod_sets.util.ServiceLoaderUtil;

public interface ModSetsCommonConfig {
    Config CONFIG = ConfigApiJava.registerAndLoadConfig(
        () -> (Config) ServiceLoaderUtil.findService(ModSetsCommonConfig.class),
        RegisterType.CLIENT
    );
    ModSetsCommonConfig DATA = (ModSetsCommonConfig) CONFIG;

    static ModSetsCommonConfig data() {
        return DATA;
    }

    static void load() {}

    boolean badgeInModMenu();

    void badgeInModMenu(boolean value);

    boolean developerMode();

    void developerMode(boolean value);

    boolean editMode();

    void editMode(boolean value);

    boolean showInternalIds();

    void showInternalIds(boolean value);

    boolean showMissingTargets();

    void showMissingTargets(boolean value);

    boolean backupRulesBeforeSave();

    void backupRulesBeforeSave(boolean value);

    void save();
}
