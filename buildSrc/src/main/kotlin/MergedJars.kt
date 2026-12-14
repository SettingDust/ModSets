// Adapted from settingdust/cloche-template; Apache-2.0. See buildSrc/LICENSE.
package cloche.standard

import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import com.github.jengelman.gradle.plugins.shadow.transformers.ResourceTransformer
import com.github.jengelman.gradle.plugins.shadow.transformers.TransformerContext
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import earth.terrarium.cloche.ClocheExtension
import earth.terrarium.cloche.api.attributes.MinecraftModLoader
import earth.terrarium.cloche.api.metadata.FabricMetadata
import earth.terrarium.cloche.api.metadata.ForgeMetadata
import earth.terrarium.cloche.api.target.*
import earth.terrarium.cloche.tasks.GenerateFabricModJson
import earth.terrarium.cloche.tasks.GenerateForgeModsToml
import earth.terrarium.cloche.util.fromJars
import org.apache.tools.zip.ZipEntry
import org.apache.tools.zip.ZipOutputStream
import org.gradle.api.Project
import org.gradle.api.file.CopySpec
import org.gradle.api.file.DuplicatesStrategy
import org.gradle.api.file.FileTreeElement
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.jvm.tasks.Jar
import org.gradle.kotlin.dsl.*
import org.gradle.kotlin.dsl.support.serviceOf

/** Merge identical files, but never conceal conflicting classes or metadata. */
class CheckedResources : ResourceTransformer {
    private val resources = linkedMapOf<String, ByteArray>()
    override fun canTransformResource(element: FileTreeElement) = element.path != "META-INF/MANIFEST.MF"
    override fun transform(context: TransformerContext) {
        val path = context.path
        val bytes = context.inputStream.readBytes()
        val previous = resources[path]
        resources[path] = when {
            previous == null || previous.contentEquals(bytes) -> bytes
            path.startsWith("META-INF/services/") || path == "META-INF/accesstransformer.cfg" ->
                (previous.toString(Charsets.UTF_8).lineSequence() + bytes.toString(Charsets.UTF_8).lineSequence())
                    .filter { it.isNotBlank() }.distinct().joinToString("\n", postfix = "\n").toByteArray(Charsets.UTF_8)
            path == "META-INF/jarjar/metadata.json" -> mergeJarJar(previous, bytes)
            else -> error("Conflicting merged resource: $path. Exclude/relocate it explicitly in the project input.")
        }
    }
    private fun mergeJarJar(first: ByteArray, second: ByteArray): ByteArray {
        val jars = linkedMapOf<com.google.gson.JsonObject, com.google.gson.JsonElement>()
        for (bytes in listOf(first, second)) {
            val json = JsonParser.parseString(bytes.toString(Charsets.UTF_8)).asJsonObject
            for (jar in json.getAsJsonArray("jars")) {
                val key = jar.asJsonObject.getAsJsonObject("identifier")
                val previous = jars.putIfAbsent(key, jar)
                require(previous == null || previous == jar) { "Conflicting JarJar dependency $key" }
            }
        }
        val result = JsonObject()
        result.add("jars", com.google.gson.JsonArray().apply { jars.values.forEach(::add) })
        return GsonBuilder().setPrettyPrinting().create().toJson(result).toByteArray(Charsets.UTF_8)
    }
    override fun hasTransformedResource() = resources.isNotEmpty()
    override fun modifyOutputStream(os: ZipOutputStream, preserveFileTimestamps: Boolean) {
        resources.forEach { (path, bytes) ->
            os.putNextEntry(ZipEntry(path).apply { if (!preserveFileTimestamps) time = 0L })
            os.write(bytes)
            os.closeEntry()
        }
        resources.clear()
    }
}

internal fun ShadowJar.checkedMerge() {
    configurations = emptyList()
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
    exclude("META-INF/*.SF", "META-INF/*.RSA", "META-INF/*.DSA")
    // Shadow bypasses ResourceTransformer for classes and otherwise silently keeps the first entry.
    val classes = mutableMapOf<String, ByteArray>()
    eachFile {
        if (path.endsWith(".class")) {
            val bytes = file.readBytes()
            val previous = classes.putIfAbsent(path, bytes)
            require(previous == null || previous.contentEquals(bytes)) {
                "Conflicting merged resource: $path. Exclude/relocate it explicitly in the project input."
            }
            if (previous != null) exclude()
        }
    }
    transform(CheckedResources::class.java)
}

internal fun Project.fabricPartMetadata(part: ContainerScope, spec: FabricContainerSpec, members: List<FabricTarget>) {
    val metadataTask = tasks.register<GenerateFabricModJson>("${part.name}GenerateModJson") {
        modId.set(spec.id)
        loaderDependencyVersion.set(spec.minimumLoader)
        output.set(layout.buildDirectory.file("generated/metadata/${part.name}/fabric.mod.json"))
    }
    afterEvaluate { afterEvaluate {
        val output = objects.newInstance(FabricMetadata::class.java, members.first()).apply {
            val source = members.first().metadata
            name.set(source.name.orNull)
            description.set(source.description.orNull)
            icon.set(source.icon.orNull)
            license.set(source.license.orNull)
            spec.modMenuParent?.let { parent ->
                custom("modmenu", mapOf("parent" to parent, "badges" to listOf("library")))
            }
            spec.minimumMinecraft?.let { minimum -> dependency { modId.set("minecraft"); version { start.set(minimum) } } }
        }
        metadataTask.configure { metadata.set(output) }
    } }
    part.contents { from(metadataTask.flatMap { it.output }) }
}

class MergedArtifacts(val jar: TaskProvider<ShadowJar>, val sources: TaskProvider<out Jar>, dev: TaskProvider<ShadowJar>?) {
    var dev: TaskProvider<ShadowJar>? = dev
        internal set
}

internal fun Project.forgePartContents(part: ContainerScope, spec: ForgeMergeSpec, members: List<ForgeLikeTarget>, metadataSource: ForgeLikeTarget) {
    val name = part.name
    val neo = metadataSource is NeoforgeTarget
    val metadataPath = if (neo) "META-INF/neoforge.mods.toml" else "META-INF/mods.toml"
    val metadataTask = tasks.register<GenerateForgeModsToml>("${name}GenerateModsToml") {
        loaderName.set(metadataSource.loaderName)
        neoforge.set(neo)
        mixinConfigs.from(members.map { it.mixins })
        output.set(layout.buildDirectory.file("generated/metadata/$name/$metadataPath"))
    }
    afterEvaluate { afterEvaluate {
        val merged = objects.newInstance(ForgeMetadata::class.java, metadataSource)
        objects.copyForgeMetadata(metadataSource.metadata, merged)
        merged.loaderVersion.set(objects.newInstance<earth.terrarium.cloche.api.metadata.CommonMetadata.VersionRange>().apply {
            start.set(spec.minimumLoader)
        })
        merged.dependencies.set(merged.dependencies.get().filter { it.modId.get() != "minecraft" })
        merged.dependency { modId.set("minecraft"); version { spec.compatibility!!.applyTo(this) } }
        metadataTask.configure { metadata.set(merged); loaderDependencyVersion.set(merged.loaderVersion) }
        val output = ForgeOutputMetadata(merged, metadataTask)
        spec.metadataEdits.forEach { output.it() }
    } }
    part.contents { from(metadataTask.flatMap { it.output }) { into("META-INF") } }
    members.forEach { target ->
        part.embedTarget(target) { exclude(metadataPath); spec.fileEdits.forEach { it(target) } }
    }
    spec.content.forEach { part.contents(it) }
}

internal fun Project.createFinalJar(spec: FinalJarSpec, devEnabled: Boolean): MergedArtifacts {
    pluginManager.apply("com.gradleup.shadow")
    fun register(name: String, dev: Boolean) = tasks.register<ShadowJar>(name) {
        group = "build"
        archiveClassifier.set(if (dev) "dev" else "")
        if (dev) destinationDirectory.set(layout.buildDirectory.dir("libs/intermediates"))
        checkedMerge()
        spec.selected.forEach { part ->
            val output = if (dev) requireNotNull(part.dev) { "$path: finalJar part '${part.name}' is missing its dev input" } else part.release
            from(zipTree(output)) { spec.fileEdits.forEach { it(part) } }
            manifest.fromJars(serviceOf(), output)
        }
        spec.content.forEach { it() }
    }
    val jar = register("finalJar", false)
    val sources = packagingSources("finalSourcesJar", "sources")
    val artifacts = MergedArtifacts(jar, sources, null)
    val devOutput = if (devEnabled) objects.fileProperty() else null
    if (devOutput != null) configurations.register("packagingFinalDevRuntimeElements") {
        isCanBeResolved = false
        isCanBeConsumed = true
        attributes {
            attribute(org.gradle.api.attributes.Usage.USAGE_ATTRIBUTE, objects.named(org.gradle.api.attributes.Usage.JAVA_RUNTIME))
            attribute(org.gradle.api.attributes.Category.CATEGORY_ATTRIBUTE, objects.named(org.gradle.api.attributes.Category.LIBRARY))
            attribute(org.gradle.api.attributes.LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(org.gradle.api.attributes.LibraryElements.JAR))
            ClocheAbi.packagingAttributes(this, true, true)
            attribute(earth.terrarium.cloche.api.attributes.IncludeTransformationStateAttribute.ATTRIBUTE, earth.terrarium.cloche.api.attributes.IncludeTransformationStateAttribute.None)
        }
        outgoing.capability("$group:${project.name}-packaging-final-dev:$version")
        outgoing.artifact(devOutput)
    }
    tasks.named("assemble") { dependsOn(jar, sources) }
    tasks.named<Jar>("jar") { enabled = false }
    tasks.named<ShadowJar>("shadowJar") { enabled = false }
    afterEvaluate {
        val component = components.getByName("java") as org.gradle.api.component.AdhocComponentWithVariants
        component.withVariantsFromConfiguration(configurations.getByName("shadowRuntimeElements")) { skip() }
        val runtime = configurations.getByName("runtimeElements")
        runtime.outgoing.artifacts.clear()
        runtime.outgoing.artifact(jar)
        if (devOutput != null) runtime.outgoing.variants.create("remapped") {
            ClocheAbi.packagingAttributes(attributes, true, false)
            attributes.attribute(earth.terrarium.cloche.api.attributes.IncludeTransformationStateAttribute.ATTRIBUTE, earth.terrarium.cloche.api.attributes.IncludeTransformationStateAttribute.None)
            artifact(devOutput)
        }
    }
    // K26 connects the part producers after native configuration; consume that decision unchanged.
    afterEvaluate { afterEvaluate {
        if (devOutput != null) {
            val dev = if (spec.selected.all { it.dev === it.release }) jar else register("finalDevJar", true)
            artifacts.dev = dev
            devOutput.set(dev.flatMap { it.archiveFile })
            tasks.named("assemble") { dependsOn(dev) }
        }
    } }
    return artifacts
}
