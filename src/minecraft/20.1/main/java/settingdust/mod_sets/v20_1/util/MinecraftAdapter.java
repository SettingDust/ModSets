package settingdust.mod_sets.v20_1.util;

import settingdust.mod_sets.util.MinecraftVersion;

public class MinecraftAdapter implements settingdust.mod_sets.game.util.MinecraftAdapter {
    public MinecraftAdapter() {
        MinecraftVersion.V1201.requireCurrent();
    }
}
