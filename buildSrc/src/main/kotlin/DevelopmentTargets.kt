package cloche.standard

import earth.terrarium.cloche.api.attributes.*
import earth.terrarium.cloche.api.target.ForgeLikeTarget
import earth.terrarium.cloche.api.target.MinecraftTarget
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.api.component.AdhocComponentWithVariants
import org.gradle.kotlin.dsl.*
import java.util.IdentityHashMap

/** This role belongs to the actual native target. Runs and compilations remain project declarations. */
fun MinecraftTarget.developmentTarget(
    project: Project,
    preloadingTricks: String? = null,
    legacyPreloading: Boolean = true,
    legacyKotlinRuntime: String? = null,
    configure: DevelopmentTargetScope.() -> Unit = {},
) {
    val owner = project.standardPackaging.development
    owner.declare(this).configure()
    val decompileTaskName = decompileMinecraftTaskName
    project.tasks.matching { it.name == decompileTaskName }.configureEach { enabled = false }
    if (this is ForgeLikeTarget) {
        NativeProducerAccess.configureRuns(this) { env("MOD_CLASSES", "") }
        preloadingTricks?.let {
            val dependency = project.dependencies.create(it) as org.gradle.api.artifacts.ExternalModuleDependency
            dependency.isTransitive = false
            if (legacyPreloading) legacyClasspath.add(dependency) else dependencies { runtimeOnly.add(dependency) }
        }
        legacyKotlinRuntime?.let { legacyClasspath.add(it) }
    } else require(preloadingTricks == null && legacyKotlinRuntime == null) {
        "${project.path}: development target '$name': legacy runtime helpers require a Forge-like target"
    }
}

class DevelopmentTargetScope internal constructor(
    private val owner: DevelopmentRoles,
    internal val target: MinecraftTarget,
    internal val declaration: String,
) {
    internal data class Input(val name: String, val capability: String, val parts: List<ContainerScope>)
    internal val runtimeSelections = mutableListOf<Input>()
    private fun packaging(output: String): PackagingScope {
        val scope = owner.project.standardPackaging.scope
        require(scope?.devEnabled == true) {
            "${owner.project.path}: development target '${target.name}' -> $output requires cloche.packaging(dev = true); no release fallback"
        }
        return scope
    }
    fun runtimePart(name: String) {
        val part = packaging("part '$name'").part(name)
        runtimeSelections.add(Input("part '$name'", "${part.capabilitySuffix}-dev", listOf(part)))
    }
    fun runtimeFinal() {
        val scope = packaging("finalJar")
        require(scope.finalOutput != null) { "${owner.project.path}: development target '${target.name}': declare finalJar before runtimeFinal()" }
        runtimeSelections.add(Input("finalJar", "packaging-final-dev", scope.finalParts.toList()))
    }
}

/** One identity-based collection owns consumption, pruning and every publication guard. */
internal class DevelopmentRoles(internal val project: Project) {
    private val roles = IdentityHashMap<MinecraftTarget, DevelopmentTargetScope>()
    private val publicationActions = mutableListOf<() -> Unit>()
    private var connected = false
    val isEmpty get() = roles.isEmpty()
    fun contains(target: MinecraftTarget) = roles.containsKey(target)
    fun declare(target: MinecraftTarget): DevelopmentTargetScope {
        check(!connected) { "${project.path}: development roles must be declared before packaging connection" }
        project.namedProducers.target(target)
        return roles.getOrPut(target) {
            val location = Throwable().stackTrace.firstOrNull { it.fileName?.endsWith(".gradle.kts") == true }
            DevelopmentTargetScope(this, target, location?.toString() ?: "target '${target.name}'.developmentTarget(project)")
        }
    }
    fun requireRelease(target: MinecraftTarget, path: String) {
        val role = roles[target] ?: return
        val reverse = role.runtimeSelections.joinToString { "${target.name} --runtime--> ${it.name}" }
        error("${project.path}: $path -> development target '${target.name}' is forbidden in a release closure; declared at ${role.declaration}" +
            if (reverse.isEmpty()) "" else "; reverse runtime consumption: $reverse")
    }
    fun publication(name: String, target: Any, attach: () -> Unit) {
        val selected = project.namedProducers.target(target)
        requireRelease(selected, "publication '$name'")
        val action = { requireRelease(selected, "publication '$name'"); attach() }
        if (connected) action() else publicationActions.add(action)
    }
    fun mergedPublication(name: String, artifacts: MergedArtifacts, attach: () -> Unit) {
        require(project.standardPackaging.scope?.finalOutput === artifacts) {
            "${project.path}: publication '$name' must select this Project's packaging finalJar"
        }
        if (connected) attach() else publicationActions.add(attach)
    }
    fun finish(checkInputs: (MinecraftTarget, List<ContainerScope>) -> Unit) {
        roles.values.forEach { role -> role.runtimeSelections.forEach { checkInputs(role.target, it.parts) } }
        roles.values.forEach { role ->
            val runtime = NativeProducerAccess.runtime(role.target)
            role.runtimeSelections.forEach { (_, capability) ->
                val dependency = project.dependencies.project(mapOf("path" to project.path)) as ProjectDependency
                dependency.capabilities { requireCapability("${project.group}:${project.name}-$capability") }
                dependency.attributes {
                    ClocheAbi.packagingAttributes(this, true, true)
                    attribute(IncludeTransformationStateAttribute.ATTRIBUTE, IncludeTransformationStateAttribute.None)
                }
                runtime.runtime(dependency)
            }
            NativeProducerAccess.production(role.target) {
                disableRelease()
                val source = sourceSet()
                project.tasks.matching { it.name == source.sourcesJarTaskName }.configureEach { enabled = false }
                val variants = setOf(source.apiElementsConfigurationName, source.runtimeElementsConfigurationName, source.sourcesElementsConfigurationName)
                val component = project.components.getByName("java") as AdhocComponentWithVariants
                project.configurations.matching { it.name in variants }.all {
                    component.withVariantsFromConfiguration(this) { skip() }
                }
            }
        }
        connected = true
        publicationActions.forEach { it() }
        publicationActions.clear()
    }
}
