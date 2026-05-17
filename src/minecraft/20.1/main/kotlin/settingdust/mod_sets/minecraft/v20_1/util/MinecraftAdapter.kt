package settingdust.mod_sets.minecraft.v20_1.util

import settingdust.mod_sets.minecraft.util.MinecraftAdapter
import settingdust.mod_sets.util.MinecraftVersion

class MinecraftAdapter : MinecraftAdapter {
    init {
        MinecraftVersion.V1201.requireCurrent()
    }
}