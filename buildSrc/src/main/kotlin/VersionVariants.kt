package cloche.standard

import java.lang.module.ModuleDescriptor.Version
import java.util.NavigableMap
import java.util.TreeMap

/** Each group contributes its latest applicable implementation, or none before its first version. */
class VersionVariants<T : Any> internal constructor(
    private val groups: List<NavigableMap<Version, T>>,
) {
    operator fun plus(other: VersionVariants<T>) = VersionVariants(groups + other.groups)

    fun forVersion(version: String): List<T> {
        val target = Version.parse(version)
        return groups.mapNotNull { it.floorEntry(target)?.value }.distinct()
    }
}

/** Declare the first Minecraft release for each mutually exclusive implementation. */
fun <T : Any> variantsOf(vararg changes: Pair<String, T>): VersionVariants<T> {
    require(changes.isNotEmpty()) { "Expected at least one version change" }
    val group = TreeMap<Version, T>()
    for ((start, implementation) in changes) {
        require(group.put(Version.parse(start), implementation) == null) { "Duplicate version change at $start" }
    }
    return VersionVariants(listOf(group))
}
