package cloche.standard

import earth.terrarium.cloche.api.metadata.CommonMetadata
import earth.terrarium.cloche.api.target.*
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.Project
import org.gradle.kotlin.dsl.*

// These helpers configure the supplied native objects; none creates a target or owns mod identity.
data class MinecraftRange(
    val start: String,
    val end: String,
    val startInclusive: Boolean = true,
    val endExclusive: Boolean = false,
) {
    init {
        require(start.isNotBlank() && end.isNotBlank()) { "Both Minecraft compatibility bounds are required" }
        require(start != end || (startInclusive && !endExclusive)) { "Empty Minecraft range" }
    }
    internal fun applyTo(range: CommonMetadata.VersionRange) {
        range.start.set(start)
        range.end.set(end)
        range.startInclusive.set(startInclusive)
        range.endExclusive.set(endExclusive)
    }
}

/** Install once, then remove only our contribution if native inheritance supplies an explicit value. */
fun MinecraftTarget.minecraftDefaults(project: Project) {
    defaultMetadataDependency(project, "minecraft") {
        version {
            start.set(minecraftVersion)
            end.set(minecraftVersion)
            startInclusive.set(true)
            endExclusive.set(false)
        }
    }
}

/** Optional loader/runtime defaults. Entrypoints and client layout are separate choices. */
fun MinecraftTarget.languageSupport(
    project: Project,
    kotlinRuntime: String? = null,
    languageLoaderVersion: String? = null,
) {
    val kotlin = project.plugins.hasPlugin("org.jetbrains.kotlin.jvm")
    if (this is FabricTarget && kotlin) {
        metadata.languageAdapters.convention(mapOf("kotlin" to "net.fabricmc.language.kotlin.KotlinAdapter"))
    }
    if (this is ForgeLikeTarget) {
        metadata.modLoader.convention(if (kotlin) "klf" else "javafml")
        metadata.loaderVersion.convention(project.provider {
            project.objects.newInstance<CommonMetadata.VersionRange>().apply {
                start.set(languageLoaderVersion ?: if (kotlin) "1" else when (this@languageSupport) {
                    is ForgeTarget -> this@languageSupport.loaderVersion.get().substringBefore('.')
                    else -> when (minecraftVersion.get()) {
                        "1.21.1", "26.1.2" -> "4"
                        else -> error("${project.path}: $name has no NeoForge languageLoaderVersion mapping for ${minecraftVersion.get()}; supply languageLoaderVersion or native metadata.loaderVersion")
                    }
                })
            }
        })
    }
    if (!kotlin) return
    when (this) {
        is FabricTarget -> {
            defaultMetadataDependency(project, "fabric-language-kotlin")
            dependencies {
                modImplementation.add(kotlinRuntime ?: "net.fabricmc:fabric-language-kotlin:1.13.11+kotlin.2.3.21")
            }
        }
        is ForgeLikeTarget -> dependencies {
            modImplementation.add(project.provider {
                project.dependencies.create(kotlinRuntime ?: kotlinLangForge(loaderName, minecraftVersion.get()))
            })
        }
    }
}

fun FabricTarget.fabricApi(project: Project, version: String) {
    require(version.isNotBlank()) { "${project.path}: $name Fabric API version is required" }
    defaultMetadataDependency(project, "fabric-api")
    dependencies {
        // Cloche's fabricApi overload appends +minecraftVersion; this API takes a complete version.
        modImplementation.add("net.fabricmc.fabric-api:fabric-api:$version")
    }
}

fun MinecraftTarget.mixinExtras(project: Project, version: String) {
    require(version.isNotBlank()) { "${project.path}: $name MixinExtras version is required" }
    dependencies {
        compileOnly.add("io.github.llamalad7:mixinextras-common:$version")
        implementation.add("io.github.llamalad7:mixinextras-$loaderName:$version")
        include.add("io.github.llamalad7:mixinextras-$loaderName:$version")
        if (this@mixinExtras is ForgeTarget) {
            implementation.add("org.spongepowered:mixin:0.8.7")
        }
    }
}

private fun MinecraftTarget.defaultMetadataDependency(
    project: Project,
    id: String,
    configure: CommonMetadata.Dependency.() -> Unit = {},
) {
    // Track only metadata defaults so replacing/clearing the collection never restores them.
    val extra = (this as ExtensionAware).extensions.extraProperties
    val key = "cloche.standard.metadata.$id"
    if (extra.has(key)) return
    extra.set(key, true)
    if (metadata.dependencies.get().any { it.modId.orNull == id }) return
    val contribution = project.objects.newInstance<CommonMetadata.Dependency>().apply {
        modId.set(id)
        configure()
    }
    metadata.dependencies.add(contribution)
    project.afterEvaluate {
        val effective = metadata.dependencies.get()
        if (contribution in effective && effective.any { it !== contribution && it.modId.orNull == contribution.modId.orNull }) {
            metadata.dependencies.set(effective.filter { it !== contribution })
        }
    }
}

internal fun kotlinLangForge(loader: String, minecraft: String): String =
    "dev.nyon:KotlinLangForge:2.12.1-k2.3.21-" + when (loader to minecraft) {
        "forge" to "1.20.1" -> "2.0+forge"
        "neoforge" to "1.21.1" -> "3.0+neoforge"
        "neoforge" to "26.1.2" -> "3.1+neoforge"
        else -> error("No KotlinLangForge mapping for $loader / $minecraft; supply kotlinRuntime or configure native runtime dependencies without languageSupport")
    }
