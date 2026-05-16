package settingdust.mod_sets;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import settingdust.mod_sets.util.CommonIdentifier;
import settingdust.mod_sets.util.SavingData;

public final class ModSets {
    public static final String ID = "mod_sets";
    public static final Logger LOGGER = LogManager.getLogger();

    private ModSets() {}

    public static CommonIdentifier id(String path) {
        return CommonIdentifier.of(ID, path);
    }

    public static void load() {
        SavingData.invoker.load();
    }

    public static void save() {
        SavingData.invoker.save();
    }
}
