package settingdust.mod_sets.minecraft.util

import com.mojang.serialization.DataResult
import settingdust.mod_sets.util.ServiceLoaderUtil

interface DataResultAdapter {
    fun <R, E : Throwable> getOrThrow(result: DataResult<R>, exceptionFactory: (String) -> E): R

    companion object : DataResultAdapter by ServiceLoaderUtil.findService(DataResultAdapter::class.java)
}