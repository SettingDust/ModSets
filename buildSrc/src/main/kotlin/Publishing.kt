package cloche.standard

import earth.terrarium.cloche.ClocheExtension
import earth.terrarium.cloche.api.target.MinecraftTarget
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.jvm.tasks.Jar
import org.gradle.kotlin.dsl.*

/** Registers publications only; credentials/repositories and task invocation belong to the project. */
fun ClocheExtension.standardPublishing(configure: StandardPublishingScope.() -> Unit) {
    val owner = (this as ExtensionAware).extensions.getByType<StandardPackaging>()
    StandardPublishingScope(owner.project).configure()
}

class StandardPublishingScope internal constructor(private val project: Project) {
    private val cloche = project.extensions.getByType<ClocheExtension>()

    fun singleTarget(name: String = "mod", configure: MavenPublication.() -> Unit = {}): MavenPublication {
        val target = NativeProducerAccess.single(cloche)
            ?: error("${project.path}: publication '$name' requires singleTarget; use target(name, reference) for a named graph")
        return publish(name, target, configure)
    }

    fun target(name: String, reference: Any, configure: MavenPublication.() -> Unit = {}): MavenPublication {
        require(!NativeProducerAccess.hasSingle(cloche)) {
            "${project.path}: publication '$name' cannot select a named target in singleTarget mode; use singleTarget(name)"
        }
        val selected = if (reference is String) cloche.targets.findByName(reference) else reference
        require(selected is MinecraftTarget) {
            "${project.path}: publication '$name' reference '$reference' must select an existing MinecraftTarget; found ${selected?.javaClass?.simpleName ?: "unknown name"}"
        }
        return publish(name, project.namedProducers.target(selected), configure)
    }

    fun merged(name: String = "mod", configure: MavenPublication.() -> Unit = {}): MavenPublication {
        val artifacts = project.standardPackaging.scope?.finalOutput
            ?: error("${project.path}: publication '$name' requires packaging finalJar; declare cloche.packaging { finalJar { parts(…) } } before merged(name)")
        val publication = project.standardPublication(name, configure)
        project.standardPackaging.development.mergedPublication(name, artifacts) {
            publication.artifact(artifacts.jar)
            publication.artifact(artifacts.sources)
        }
        return publication
    }

    private fun publish(name: String, target: MinecraftTarget, configure: MavenPublication.() -> Unit): MavenPublication {
        val publication = project.standardPublication(name, configure)
        project.standardPackaging.development.publication(name, target) {
            // Own sources: native single variants can finalize before Cloche reads its sources flag.
            val sources = project.tasks.register<Jar>("${name}PublicationSourcesJar") {
                archiveClassifier.set("sources")
                destinationDirectory.set(project.layout.buildDirectory.dir("publication-sources/$name"))
                from(target.sourceSet.allSource)
                NativeProducerAccess.production(target) {
                    val source = sourceSet()
                    if (source !== target.sourceSet) from(source.allSource) { into(source.name) }
                }
            }
            publication.artifact(target.finalJar)
            publication.artifact(sources)
        }
        return publication
    }
}

internal fun Project.standardPublication(name: String, configure: MavenPublication.() -> Unit): MavenPublication {
    pluginManager.apply("maven-publish")
    val publications = extensions.getByType<PublishingExtension>().publications
    require(name.isNotBlank() && publications.findByName(name) == null) {
        "$path: publication '$name' must have a unique, nonblank registration name; configure the existing publication"
    }
    val metadata = extensions.getByType<ClocheExtension>().metadata
    return publications.create<MavenPublication>(name) {
        pom {
            this.name.convention(metadata.name)
            description.convention(metadata.description)
            url.convention(metadata.url)
        }
        val publication = this
        afterEvaluate {
            if (metadata.sources.isPresent) publication.pom.scm { url.convention(metadata.sources) }
            metadata.license.orNull?.let { value -> publication.pom.licenses { license { this.name.set(value) } } }
            metadata.authors.getOrElse(emptyList()).forEach { author ->
                publication.pom.developers { developer { this.name.set(author.name) } }
            }
        }
        configure()
    }
}
