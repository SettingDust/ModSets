package settingdust.mod_sets.minecraft.v26_1.util

import com.mojang.serialization.DataResult
import settingdust.mod_sets.minecraft.util.DataResultAdapter
import settingdust.mod_sets.util.MinecraftVersion

class DataResultAdapter : DataResultAdapter {
    init {
        MinecraftVersion.V261.requireCurrent()
    }

    override fun <R, E : Throwable> getOrThrow(result: DataResult<R>, exceptionFactory: (String) -> E): R =
        result.getOrThrow(exceptionFactory)
}