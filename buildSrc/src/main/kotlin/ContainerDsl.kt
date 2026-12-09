// Adapted from settingdust/cloche-template; Apache-2.0. See buildSrc/LICENSE.
package cloche.standard

import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import earth.terrarium.cloche.api.attributes.*
import earth.terrarium.cloche.util.fromJars
import net.msrandom.minecraftcodev.fabric.task.JarInJar
import net.msrandom.minecraftcodev.forge.task.JarJar
import net.msrandom.minecraftcodev.includes.IncludedJarInfo
import net.msrandom.minecraftcodev.includes.IncludesJar
import org.gradle.api.Project
import org.gradle.api.artifacts.Configuration
import org.gradle.api.artifacts.Dependency
import org.gradle.api.artifacts.ModuleDependency
import org.gradle.api.artifacts.type.ArtifactTypeDefinition
import org.gradle.api.attributes.*
import org.gradle.api.file.CopySpec
import org.gradle.api.file.RegularFile
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.TaskProvider
import org.gradle.kotlin.dsl.*
import org.gradle.kotlin.dsl.support.serviceOf

/** A part selects its development producer after native inputs have been connected. */
class ContainerScope internal constructor(
    internal val project: Project,
    val name: String,
    val loader: MinecraftModLoader,
    val devEnabled: Boolean,
) {
    init { project.pluginManager.apply("com.gradleup.shadow") }
    internal val releaseInputs = mutableListOf<Any>()
    internal var compatibility: MinecraftRange? = null
    // A dispatching bundle may be run only on a version actually present among its inputs.
    private var dispatchedVersions: Set<String>? = null
    fun dispatchesByMinecraftVersion(vararg versions: String) {
        require(versions.isNotEmpty()) { "A dispatching bundle must name its supported Minecraft versions" }
        dispatchedVersions = versions.toSet()
    }
    internal fun acceptsMemberVersion(versions: Set<String>, minecraft: String): Boolean {
        val supported = dispatchedVersions ?: return versions.all { it == minecraft }
        return supported == versions && minecraft in supported
    }
    val capabilitySuffix = "packaging-$name"
    val include = configuration("${name}Include", false)
    val includeDev = if (devEnabled) configuration("${name}IncludeDev", true) else null
    val jarTask = contentTask("${name}ContentJar", false)
    private val devOutput = if (devEnabled) project.objects.fileProperty() else null
    private val devActions = mutableListOf<() -> Unit>()
    private var devConnected = false
    private var sharedOutput = false
    internal val includedParts = mutableListOf<ContainerScope>()
    var devJarTask: TaskProvider<ShadowJar>? = null
        private set
    val includeJarTask = packageTask("${name}IncludeJar", false, jarTask, include)
    var includeDevJarTask: TaskProvider<out IncludesJar>? = null
        private set
    val release: Provider<RegularFile> = includeJarTask.flatMap { it.archiveFile }
    val dev: Provider<RegularFile>? get() = if (sharedOutput) release else devOutput

    internal fun connectDev(unobfuscated: Boolean) {
        if (!devEnabled || devConnected) return
        sharedOutput = unobfuscated
        if (sharedOutput) {
            devJarTask = jarTask
            includeDevJarTask = includeJarTask
            devOutput!!.set(release)
        } else {
            devJarTask = contentTask("${name}DevContentJar", true)
            includeDevJarTask = packageTask("${name}IncludeDevJar", true, devJarTask!!, includeDev!!)
            devOutput!!.set(includeDevJarTask!!.flatMap { it.archiveFile })
            devActions.forEach { it() }
        }
        devActions.clear()
        devConnected = true
        project.tasks.named("assemble") { dependsOn(includeDevJarTask!!) }
    }

    private fun configureDev(action: () -> Unit) {
        if (!devEnabled || sharedOutput) return
        if (devConnected) action() else devActions.add(action)
    }

    init {
        runtimeVariant(false)
        if (devEnabled) runtimeVariant(true)
        project.tasks.named("assemble") { dependsOn(includeJarTask) }
        project.afterEvaluate { project.afterEvaluate {
            if (devEnabled && !sharedOutput) {
                require(include.get().allDependencies.size == includeDev!!.get().allDependencies.size) {
                    "${project.path}: part '$name' needs explicit release/dev include pairs (include/includeDev); no release fallback"
                }
            }
        } }
    }

    private fun configuration(name: String, dev: Boolean) = project.configurations.register(name) {
        isCanBeResolved = true
        isCanBeConsumed = false
        isTransitive = false
        attributes {
            attribute(ArtifactTypeDefinition.ARTIFACT_TYPE_ATTRIBUTE, ArtifactTypeDefinition.JAR_TYPE)
            ClocheAbi.packagingAttributes(this, dev, true)
            attribute(IncludeTransformationStateAttribute.ATTRIBUTE, IncludeTransformationStateAttribute.None)
        }
    }

    private fun contentTask(taskName: String, dev: Boolean) = project.tasks.register<ShadowJar>(taskName) {
        group = "build"
        archiveClassifier.set("$name-content" + if (dev) "-dev" else "")
        destinationDirectory.set(project.layout.buildDirectory.dir("libs/intermediates"))
        checkedMerge()
    }

    private fun packageTask(taskName: String, dev: Boolean, content: TaskProvider<ShadowJar>, configuration: Provider<Configuration>): TaskProvider<out IncludesJar> {
        val type = if (loader == MinecraftModLoader.fabric) JarInJar::class.java else JarJar::class.java
        return project.tasks.register(taskName, type) {
            group = "build"
            archiveClassifier.set(this@ContainerScope.name + if (dev) "-dev" else "")
            if (dev) destinationDirectory.set(project.layout.buildDirectory.dir("libs/intermediates"))
            input.set(content.flatMap { it.archiveFile })
            manifest.fromJars(project.serviceOf(), input)
            fromResolutionResults(configuration)
            dependsOn(configuration)
        }
    }

    private fun runtimeVariant(dev: Boolean) {
        project.configurations.register(name + if (dev) "DevRuntimeElements" else "RuntimeElements") {
            isCanBeResolved = false
            isCanBeConsumed = true
            attributes {
                attribute(Usage.USAGE_ATTRIBUTE, project.objects.named(Usage.JAVA_RUNTIME))
                attribute(Category.CATEGORY_ATTRIBUTE, project.objects.named(Category.LIBRARY))
                attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, project.objects.named(LibraryElements.JAR))
                attribute(TargetAttributes.MOD_LOADER, loader)
                ClocheAbi.packagingAttributes(this, dev, true)
                attribute(IncludeTransformationStateAttribute.ATTRIBUTE, IncludeTransformationStateAttribute.None)
            }
            outgoing.artifact(if (dev) devOutput!! else release)
            outgoing.capability("${project.group}:${project.name}-$capabilitySuffix${if (dev) "-dev" else ""}:${project.version}")
        }
    }

    /** Executed on each content task, so transformers must be created inside this callback. */
    fun contents(configure: ShadowJar.() -> Unit) {
        jarTask.configure(configure)
        configureDev { devJarTask!!.configure(configure) }
    }
    fun releaseContents(configure: ShadowJar.() -> Unit) = jarTask.configure(configure)
    fun devContents(configure: ShadowJar.() -> Unit) { configureDev { devJarTask!!.configure(configure) } }

    fun includeTarget(reference: Any) {
        val target = project.namedProducers.target(reference)
        val release = project.namedProducers.release(target)
        val dev = if (devEnabled) project.namedProducers.named(target) else null
        val identity = project.provider {
            val caps = project.configurations.getByName(target.sourceSet.runtimeElementsConfigurationName).outgoing.capabilities
            val cap = caps.firstOrNull { it.name != project.name } ?: caps.singleOrNull()
            Triple(cap?.group ?: project.group.toString(), cap?.name ?: project.name, cap?.version ?: project.version.toString())
        }
        includePair(identity.map { it.first }, identity.map { it.second }, identity.map { it.third }, release, dev)
    }

    fun embedTarget(reference: Any, files: CopySpec.() -> Unit = {}) {
        val target = project.namedProducers.target(reference)
        val release = project.namedProducers.release(target)
        val dev = if (devEnabled) project.namedProducers.named(target) else null
        embed(target.name, release, dev, files)
        jarTask.configure { manifest.fromJars(project.serviceOf(), release) }
        configureDev { devJarTask!!.configure { manifest.fromJars(project.serviceOf(), dev!!) } }
    }

    fun include(group: String, module: String, version: String, release: Provider<RegularFile>, dev: Provider<RegularFile>? = null) {
        require(group.isNotBlank() && module.isNotBlank() && version.isNotBlank()) { "${project.path}: part '$name' include requires group/module/version" }
        includePair(project.provider { group }, project.provider { module }, project.provider { version }, release, dev, project.provider { "[$version]" })
    }

    private fun includePair(group: Provider<String>, module: Provider<String>, version: Provider<String>, release: Provider<RegularFile>, dev: Provider<RegularFile>?, range: Provider<String> = version.map { "[$it,)" }) {
        require(!devEnabled || dev != null) { "${project.path}: part '$name' include is missing its dev input" }
        releaseInputs.add(release)
        fun info(file: Provider<RegularFile>) = project.objects.newInstance<IncludedJarInfo>().apply {
            this.group.set(group); moduleName.set(module); artifactVersion.set(version)
            versionRange.set(range); this.file.set(file)
        }
        includeJarTask.configure { includedJarInfo.add(info(release)) }
        configureDev { includeDevJarTask!!.configure { includedJarInfo.add(info(dev!!)) } }
    }

    fun includePart(part: ContainerScope, group: String, module: String, version: String) {
        require(part.project === project && part !== this) { "${project.path}: part '$name' must include a different local part" }
        require(group.isNotBlank() && module.isNotBlank() && version.isNotBlank()) { "${project.path}: part '$name' include requires group/module/version" }
        includedParts.add(part)
        includePair(project.provider { group }, project.provider { module }, project.provider { version }, part.release, part.dev, project.provider { "[$version]" })
    }

    fun embed(name: String, release: Any, dev: Any? = null, files: CopySpec.() -> Unit = {}) {
        require(!devEnabled || dev != null) { "${project.path}: part '${this.name}' embed '$name' is missing its dev input" }
        releaseInputs.add(release)
        fun wire(task: TaskProvider<ShadowJar>, input: Any) {
            val inputs = project.files(input)
            task.configure {
                dependsOn(inputs)
                from(inputs.elements.map { entries -> entries.map { project.zipTree(it.asFile) } }) { files() }
            }
        }
        wire(jarTask, release)
        configureDev { wire(devJarTask!!, dev!!) }
    }

    fun embedShared(name: String, input: Any, files: CopySpec.() -> Unit = {}) = embed(name, input, input, files)

    inner class DependenciesScope {
        private fun add(configuration: Provider<Configuration>, notation: Any, configure: ModuleDependency.() -> Unit): Dependency? {
            val dependency = project.dependencies.add(configuration.get().name, notation)
            if (dependency is ModuleDependency) dependency.configure()
            return dependency
        }
        fun include(notation: Any, configure: ModuleDependency.() -> Unit = {}): Dependency? = add(this@ContainerScope.include, notation, configure)
        fun includeDev(notation: Any, configure: ModuleDependency.() -> Unit = {}): Dependency? =
            this@ContainerScope.includeDev?.let { add(it, notation, configure) }
    }
    fun dependencies(configure: DependenciesScope.() -> Unit) { DependenciesScope().configure() }
}
