package cloche.standard

import earth.terrarium.cloche.api.target.ForgeLikeTarget
import earth.terrarium.cloche.api.target.MinecraftTarget
import org.gradle.api.Project
import org.gradle.kotlin.dsl.*

/** Uses the fixed Git plugin's native version, overrides, and error semantics. */
fun Project.gitVersionInput(): String {
    pluginManager.apply("com.palantir.git-version")
    return (extra["gitVersion"] as groovy.lang.Closure<*>).call().toString()
}
