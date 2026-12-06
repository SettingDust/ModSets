// Adapted from settingdust/cloche-template; Apache-2.0. See buildSrc/LICENSE.
package cloche.standard

import earth.terrarium.cloche.api.attributes.MinecraftModLoader

fun loaderArtifactOverrides(vararg artifacts: Pair<MinecraftModLoader, String>): MultiversionResolver = { loader, _ ->
    artifacts.firstOrNull { it.first == loader }
        ?.second
}

fun versionLoaderMcVersionPattern(version: String): MultiversionResolver = { loader, mcVersion ->
    "$version-${loader.name.lowercase()},${mcVersion}"
}
