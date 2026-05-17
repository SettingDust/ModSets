package settingdust.mod_sets.minecraft.util

import settingdust.mod_sets.util.Event

fun interface ModSetLoadCallback {
    fun onLoad()

    companion object {
        @JvmField
        val EVENT = Event<ModSetLoadCallback> { listeners ->
            ModSetLoadCallback { listeners.forEach { it.onLoad() } }
        }
    }
}