package settingdust.mod_sets.minecraft.util

object ExtraCollectors {
    fun <T> singleOrNull(): java.util.stream.Collector<T, *, T?> {
        class Box { var value: T? = null; var tooMany = false }
        return java.util.stream.Collector.of(
            { Box() },
            { box, elem -> if (box.value == null) box.value = elem else box.tooMany = true },
            { left, right ->
                if (left.tooMany || right.tooMany) {
                    left.tooMany = true
                    left.value = null
                } else if (left.value == null) {
                    left.value = right.value
                } else {
                    left.tooMany = true
                }
                left
            },
            { box -> if (box.tooMany) null else box.value },
        )
    }
}