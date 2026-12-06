// Adapted from settingdust/cloche-template; Apache-2.0. See buildSrc/LICENSE.
package cloche.standard

import earth.terrarium.cloche.api.attributes.MinecraftModLoader
import earth.terrarium.cloche.api.target.FabricTarget
import earth.terrarium.cloche.api.target.ForgeTarget
import earth.terrarium.cloche.api.target.MinecraftTarget
import earth.terrarium.cloche.api.target.NeoforgeTarget
import org.gradle.api.Project
import org.gradle.api.artifacts.ExternalModuleDependency
import org.gradle.api.artifacts.dsl.DependencyCollector

fun MinecraftTarget.multiversionLoader(): MinecraftModLoader = when (this) {
    is FabricTarget -> MinecraftModLoader.fabric
    is ForgeTarget -> MinecraftModLoader.forge
    is NeoforgeTarget -> MinecraftModLoader.neoforge
    else -> error("Unsupported dependency target ${name}: ${javaClass.name}")
}

fun MultiversionDependencySpec.resolve(target: MinecraftTarget, project: Project): ExternalModuleDependency =
    resolve(target.multiversionLoader(), target.minecraftVersion.get(), project)

operator fun DependencyCollector.invoke(target: MinecraftTarget, project: Project, spec: MultiversionDependencySpec) {
    add(spec.resolve(target, project))
}
