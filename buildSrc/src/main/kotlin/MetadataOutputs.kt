package cloche.standard

import earth.terrarium.cloche.ClocheExtension
import earth.terrarium.cloche.api.metadata.CommonMetadata
import earth.terrarium.cloche.api.metadata.ForgeMetadata
import earth.terrarium.cloche.api.metadata.custom.JsonSerializable
import earth.terrarium.cloche.api.target.MinecraftTarget
import earth.terrarium.cloche.tasks.GenerateForgeModsToml
import earth.terrarium.cloche.tasks.data.MetadataFileProvider
import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.model.ObjectFactory
import org.gradle.api.tasks.TaskProvider
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.newInstance

/** The editable output has no native target raw hook. Both archives consume its one generated file. */
class ForgeOutputMetadata internal constructor(
    private val model: ForgeMetadata,
    private val task: TaskProvider<GenerateForgeModsToml>,
) : CommonMetadata by model {
    val modLoader get() = model.modLoader
    val loaderVersion get() = model.loaderVersion
    val showAsResourcePack get() = model.showAsResourcePack
    val showAsDataPack get() = model.showAsDataPack
    val services get() = model.services
    val blurLogo get() = model.blurLogo
    val modProperties get() = model.modProperties

    fun loaderVersion(version: String) = model.loaderVersion(version)
    fun loaderVersion(action: Action<CommonMetadata.VersionRange>) = model.loaderVersion(action)
    fun modProperty(name: String, value: Any) = model.modProperty(name, value)
    fun withToml(action: Action<MetadataFileProvider<*>>) {
        task.configure { NativeMetadataAccess.withToml(this, action) }
    }
}

internal fun <T : MinecraftTarget> Project.metadataMembers(
    output: String, members: List<*>, type: Class<T>,
): List<T> {
    require(members.isNotEmpty()) { "$path: metadata output '$output' needs members" }
    val registered = mutableListOf<MinecraftTarget>()
    NativeProducerAccess.discover(extensions.getByType<ClocheExtension>()) { registered.add(this) }
    return members.map { member ->
        require(type.isInstance(member)) {
            "$path: metadata output '$output' member '$member' must be an existing ${type.simpleName}"
        }
        type.cast(member).also { target ->
            require(NativeProducerAccess.project(target) === this) {
                "$path: metadata output '$output' member '${target.name}' belongs to Project ${NativeProducerAccess.project(target).path}"
            }
            require(registered.any { it === target }) {
                "$path: metadata output '$output' member '${target.name}' is not a registered native target"
            }
        }
    }
}

internal fun ObjectFactory.copyRange(source: CommonMetadata.VersionRange) =
    newInstance<CommonMetadata.VersionRange>().apply {
        start.set(source.start.orNull)
        end.set(source.end.orNull)
        startInclusive.set(source.startInclusive.orNull)
        endExclusive.set(source.endExclusive.orNull)
    }

private fun ObjectFactory.copyPerson(source: CommonMetadata.Person) =
    newInstance<CommonMetadata.Person>().apply {
        name.set(source.name.orNull)
        contact.set(source.contact.orNull)
    }

private fun ObjectFactory.copyDependency(source: CommonMetadata.Dependency) =
    newInstance<CommonMetadata.Dependency>().apply {
        modId.set(source.modId.orNull)
        source.version.orNull?.let { version.set(copyRange(it)) }
        type.set(source.type.orNull)
        reason.set(source.reason.orNull)
        ordering.set(source.ordering.orNull)
        environment.set(source.environment.orNull)
    }

// JsonSerializable is a managed tree, not a value: copy every node, including nested lists/maps.
private fun ObjectFactory.copyJson(source: JsonSerializable): JsonSerializable =
    newInstance<JsonSerializable>().apply {
        type.set(source.type.orNull)
        objectValues.set(source.objectValues.getOrElse(emptyMap()).mapValues { copyJson(it.value) })
        listValues.set(source.listValues.getOrElse(emptyList()).map { copyJson(it) })
        stringValue.set(source.stringValue.orNull)
        booleanValue.set(source.booleanValue.orNull)
        intValue.set(source.intValue.orNull)
        floatValue.set(source.floatValue.orNull)
    }

internal fun ObjectFactory.copyMetadata(source: CommonMetadata, output: CommonMetadata) {
    output.name.set(source.name.orNull)
    output.description.set(source.description.orNull)
    output.license.set(source.license.orNull)
    output.icon.set(source.icon.orNull)
    output.url.set(source.url.orNull)
    output.issues.set(source.issues.orNull)
    output.sources.set(source.sources.orNull)
    output.authors.set(source.authors.getOrElse(emptyList()).map { copyPerson(it) })
    output.contributors.set(source.contributors.getOrElse(emptyList()).map { copyPerson(it) })
    output.dependencies.set(source.dependencies.getOrElse(emptyList()).map { copyDependency(it) })
    output.custom.set(source.custom.getOrElse(emptyMap()).mapValues { copyJson(it.value) })
}

internal fun ObjectFactory.copyForgeMetadata(source: ForgeMetadata, output: ForgeMetadata) {
    copyMetadata(source, output)
    output.modLoader.set(source.modLoader.orNull)
    source.loaderVersion.orNull?.let { output.loaderVersion.set(copyRange(it)) }
    output.modProperties.set(source.modProperties.getOrElse(emptyMap()).mapValues { copyJson(it.value) })
    output.services.set(source.services.getOrElse(emptyList()).toList())
    output.blurLogo.set(source.blurLogo.orNull)
    output.showAsResourcePack.set(source.showAsResourcePack.orNull)
    output.showAsDataPack.set(source.showAsDataPack.orNull)
}
