package cloche.standard

import earth.terrarium.cloche.ClocheExtension
import earth.terrarium.cloche.api.attributes.MinecraftModLoader
import org.gradle.api.Project
import org.gradle.api.attributes.AttributeCompatibilityRule
import org.gradle.api.attributes.CompatibilityCheckDetails
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.*

open class StandardPackaging(internal val project: Project) {
    internal val development = DevelopmentRoles(project)
    internal val namedProducers = NamedProducers(project)
    internal var scope: PackagingScope? = null
}
val Project.standardPackaging: StandardPackaging get() = extensions.getByType()
fun Project.createStandardPackaging() {
    val owner = extensions.create<StandardPackaging>("standardPackaging", this)
    (extensions.getByType<ClocheExtension>() as ExtensionAware).extensions.add("standardPackaging", owner)
}

fun ClocheExtension.packaging(dev: Boolean = false, configure: PackagingScope.() -> Unit) {
    val owner = (this as ExtensionAware).extensions.getByType<StandardPackaging>()
    val scope = owner.scope ?: PackagingScope(owner.project, dev).also { owner.scope = it }
    require(scope.devEnabled == dev) { "${owner.project.path}: packaging dev mode is already ${scope.devEnabled}" }
    scope.configure()
}

class CommonLoaderCompatibility : AttributeCompatibilityRule<MinecraftModLoader> {
    override fun execute(details: CompatibilityCheckDetails<MinecraftModLoader>) {
        if (details.producerValue == MinecraftModLoader.common) details.compatible()
    }
}
