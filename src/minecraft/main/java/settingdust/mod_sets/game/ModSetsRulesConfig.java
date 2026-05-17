package settingdust.mod_sets.game;

import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava;
import me.fzzyhmstrs.fzzy_config.api.RegisterType;
import me.fzzyhmstrs.fzzy_config.config.Config;
import settingdust.mod_sets.util.ServiceLoaderUtil;

public interface ModSetsRulesConfig {
	static ModSetsRulesConfig load() {
		return (ModSetsRulesConfig) ConfigApiJava.registerAndLoadConfig(
			() -> (Config) ServiceLoaderUtil.findService(ModSetsRulesConfig.class),
			RegisterType.CLIENT
		);
	}
}