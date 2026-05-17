package settingdust.mod_sets.v26_1.util

import settingdust.mod_sets.game.util.MinecraftAdapter
import settingdust.mod_sets.util.MinecraftVersion

class MinecraftAdapter : MinecraftAdapter {
    init {
        MinecraftVersion.V261.requireCurrent()
    }
}
