package cloche.standard

import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import earth.terrarium.cloche.ClocheExtension
import earth.terrarium.cloche.api.attributes.MinecraftModLoader
import earth.terrarium.cloche.api.target.FabricTarget
import earth.terrarium.cloche.api.target.ForgeLikeTarget
import org.gradle.api.Project
import org.gradle.api.file.CopySpec
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.TaskProvider
import org.gradle.jvm.tasks.Jar
import org.gradle.kotlin.dsl.*

class PackagingScope internal constructor(internal val project: Project, val devEnabled: Boolean) {
    internal val parts = linkedMapOf<String, ContainerScope>()
    internal var finalOutput: MergedArtifacts? = null
    internal val finalParts = linkedSetOf<ContainerScope>()

    private fun checkName(name: String) {
        require(name.isNotBlank()) { "${project.path}: packaging part name must not be blank" }
        require(name !in parts) { "${project.path}: packaging part '$name' already exists; configure the returned part" }
    }
    fun part(name: String): ContainerScope = parts[name]
        ?: error("${project.path}: unknown packaging part '$name'; declare it before referencing it")

    fun container(name: String, loader: MinecraftModLoader, configure: ContainerScope.() -> Unit = {}): ContainerScope {
        checkName(name)
        return ContainerScope(project, name, loader, devEnabled).also { parts[name] = it; it.configure() }
    }
    fun fabricContainer(name: String, configure: FabricContainerSpec.() -> Unit): ContainerScope {
        checkName(name)
        val spec = FabricContainerSpec(project, name).apply(configure)
        val members = project.metadataMembers(name, spec.selected, FabricTarget::class.java)
        require(spec.id.matches(Regex("[a-z][a-z0-9_]{1,63}")) && spec.minimumLoader.isNotBlank()) {
            "${project.path}: Fabric part '$name' requires a valid id and minimumLoader"
        }
        return container(name, MinecraftModLoader.fabric) {
            project.fabricPartMetadata(this, spec, members)
            members.forEach(::includeTarget)
            spec.content.forEach { contents(it) }
        }
    }
    fun mergeForgeTargets(name: String, configure: ForgeMergeSpec.() -> Unit): ContainerScope {
        checkName(name)
        val spec = ForgeMergeSpec(project, name).apply(configure)
        val members = project.metadataMembers(name, spec.selected, ForgeLikeTarget::class.java)
        val source = project.metadataMembers(name, listOf(spec.metadataSource?.let(project.namedProducers::target)), ForgeLikeTarget::class.java).single()
        require(members.any { it === source }) { "${project.path}: metadata output '$name' metadataSource '${source.name}' must be a merge member" }
        require(members.map { it.loaderName }.distinct().size == 1) { "${project.path}: metadata output '$name': merge Forge and NeoForge separately" }
        require(spec.compatibility != null && spec.minimumLoader.isNotBlank()) { "${project.path}: Forge part '$name' requires compatibility and minimumLoader" }
        val loader = if (source is earth.terrarium.cloche.api.target.NeoforgeTarget) MinecraftModLoader.neoforge else MinecraftModLoader.forge
        return container(name, loader) { compatibility = spec.compatibility; project.forgePartContents(this, spec, members, source) }
    }
    fun finalJar(configure: FinalJarSpec.() -> Unit): MergedArtifacts {
        require(finalOutput == null) { "${project.path}: packaging already declares finalJar" }
        val cloche = project.extensions.getByType<ClocheExtension>()
        require(!NativeProducerAccess.hasSingle(cloche)) { "${project.path}: singleTarget already owns the root JAR tasks/output; finalJar requires a named graph" }
        val spec = FinalJarSpec(this).apply(configure)
        require(spec.selected.isNotEmpty()) { "${project.path}: finalJar needs parts" }
        finalParts.addAll(spec.selected)
        return project.createFinalJar(spec, devEnabled).also { finalOutput = it }
    }
}

open class MembersSpec internal constructor(protected val project: Project, val name: String) {
    internal val selected = mutableListOf<earth.terrarium.cloche.api.target.MinecraftTarget>()
    fun members(vararg references: Any) { references.forEach { selected.add(project.namedProducers.target(it)) } }
}
class FabricContainerSpec internal constructor(project: Project, name: String) : MembersSpec(project, name) {
    var id: String = ""
    var modMenuParent: String? = null
    var minimumLoader: String = ""
    var minimumMinecraft: String? = null
    internal val content = mutableListOf<ShadowJar.() -> Unit>()
    fun contents(configure: ShadowJar.() -> Unit) { content.add(configure) }
}
class ForgeMergeSpec internal constructor(project: Project, name: String) : MembersSpec(project, name) {
    var metadataSource: Any? = null
    var compatibility: MinecraftRange? = null
    var minimumLoader: String = ""
    internal val metadataEdits = mutableListOf<ForgeOutputMetadata.() -> Unit>()
    internal val fileEdits = mutableListOf<CopySpec.(ForgeLikeTarget) -> Unit>()
    internal val content = mutableListOf<ShadowJar.() -> Unit>()
    fun metadata(configure: ForgeOutputMetadata.() -> Unit) { metadataEdits.add(configure) }
    fun files(configure: CopySpec.(ForgeLikeTarget) -> Unit) { fileEdits.add(configure) }
    fun contents(configure: ShadowJar.() -> Unit) { content.add(configure) }
}
class FinalJarSpec internal constructor(private val owner: PackagingScope) {
    internal val selected = linkedSetOf<ContainerScope>()
    internal val fileEdits = mutableListOf<CopySpec.(ContainerScope) -> Unit>()
    internal val content = mutableListOf<ShadowJar.() -> Unit>()
    fun parts(vararg references: Any) {
        references.forEach { reference ->
            val part = if (reference is String) owner.part(reference) else reference
            require(part is ContainerScope && owner.parts.values.any { it === part }) {
                "${owner.project.path}: finalJar part '$reference' must be a previously declared local packaging part"
            }
            selected.add(part)
        }
    }
    fun files(configure: CopySpec.(ContainerScope) -> Unit) { fileEdits.add(configure) }
    fun contents(configure: ShadowJar.() -> Unit) { content.add(configure) }
}

internal fun Project.packagingSources(taskName: String, classifier: String): TaskProvider<ShadowJar> {
    val task = tasks.register<ShadowJar>(taskName) {
        group = "build"
        archiveClassifier.set(classifier)
        checkedMerge()
    }
    // Observe actual source sets, including ones declared after packaging and task-backed generated sources.
    extensions.getByType<SourceSetContainer>().configureEach {
        val sourceSet = this
        if (!sourceSet.name.endsWith("test", ignoreCase = true)) {
            task.configure { from(sourceSet.allSource) }
        }
    }
    return task
}
