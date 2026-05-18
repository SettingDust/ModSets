package settingdust.mod_sets.minecraft.util

import com.mojang.serialization.DataResult

fun <R, E : Throwable> DataResult<R>.getOrThrow(exceptionFactory: (String) -> E): R =
    DataResultAdapter.getOrThrow(this, exceptionFactory)