@file:Suppress("UnstableApiUsage")

import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import com.github.jengelman.gradle.plugins.shadow.transformers.PreserveFirstFoundResourceTransformer
import earth.terrarium.cloche.INCLUDE_TRANSFORMED_OUTPUT_ATTRIBUTE
import earth.terrarium.cloche.REMAPPED_ATTRIBUTE
import earth.terrarium.cloche.api.attributes.DependencyNamespaceAttribute
import earth.terrarium.cloche.api.attributes.IncludeTransformationStateAttribute
import earth.terrarium.cloche.api.attributes.MinecraftModLoader
import earth.terrarium.cloche.api.attributes.TargetAttributes
import earth.terrarium.cloche.api.metadata.CommonMetadata
import earth.terrarium.cloche.api.metadata.FabricMetadata
import earth.terrarium.cloche.api.metadata.ForgeMetadata
import earth.terrarium.cloche.api.target.FabricTarget
import earth.terrarium.cloche.api.target.ForgeLikeTarget
import earth.terrarium.cloche.api.target.MinecraftTarget
import earth.terrarium.cloche.api.target.NeoforgeTarget
import earth.terrarium.cloche.tasks.GenerateFabricModJson
import earth.terrarium.cloche.tasks.GenerateForgeModsToml
import earth.terrarium.cloche.util.fromJars
import earth.terrarium.cloche.util.target
import net.msrandom.minecraftcodev.core.utils.lowerCamelCaseGradleName
import org.gradle.jvm.tasks.Jar
import org.gradle.kotlin.dsl.support.serviceOf
import settingdust.cloche_template.buildsrc.MinecraftVersion
import settingdust.cloche_template.buildsrc.MultiversionDependencies
import settingdust.cloche_template.buildsrc.MultiversionDependencySpec
import settingdust.cloche_template.buildsrc.bootstrapDefaults
import settingdust.cloche_template.buildsrc.configureFinalJar
import settingdust.cloche_template.buildsrc.container
import settingdust.cloche_template.buildsrc.includeJarTaskName
import settingdust.cloche_template.buildsrc.isVersionTarget
import settingdust.cloche_template.buildsrc.jarTaskName
import settingdust.cloche_template.buildsrc.klf
import settingdust.cloche_template.buildsrc.maven
import settingdust.cloche_template.buildsrc.minecraftVersionEnum
import settingdust.cloche_template.buildsrc.mixinextras
import settingdust.cloche_template.buildsrc.multiversionDependencies
import settingdust.cloche_template.buildsrc.preloadingTricks
import settingdust.cloche_template.buildsrc.resolve

plugins {
    id("clocheTemplate.base")
    id("clocheTemplate.language.kotlin")
}

// region Project Properties

val id: String by rootProject.properties

group = "settingdust.mod_sets"

val MultiversionDependencies.fzzyConfig by maven(
    group = "me.fzzyhmstrs",
    artifact = "fzzy_config",
    version = "0.7.6",
) {
    resolve(version = { loader, mcVersion ->
        when (loader to mcVersion) {
            MinecraftModLoader.fabric to MinecraftVersion.`20_1` -> "$version+1.20.1"
            MinecraftModLoader.forge to MinecraftVersion.`20_1` -> "$version+1.20.1+forge"
            MinecraftModLoader.fabric to MinecraftVersion.`21_1` -> "$version+1.21"
            MinecraftModLoader.fabric to MinecraftVersion.`26_1` -> "$version+26.1"
            MinecraftModLoader.neoforge to MinecraftVersion.`21_1` -> "$version+1.21+neoforge"
            MinecraftModLoader.neoforge to MinecraftVersion.`26_1` -> "$version+26.1+neoforge"
            else -> error("No Fzzy Config variant for $loader / $mcVersion")
        }
    })
}

val MultiversionDependencies.modmenu by maven(
    group = "com.terraformersmc",
    artifact = "modmenu",
    version = ""
) {
    resolve { _, mcVersion ->
        when (mcVersion) {
            MinecraftVersion.`20_1` -> "7.2.2"
            MinecraftVersion.`21_1` -> "11.0.4"
            MinecraftVersion.`26_1` -> "18.0.0-beta.1"
        }
    }
}

// endregion

repositories {
    maven("https://maven.terraformersmc.com/") {
        content {
            includeGroup("com.terraformersmc")
        }
    }
    maven("https://maven.fzzyhmstrs.me/") {
        name = "FzzyMaven"

        content {
            includeGroup("me.fzzyhmstrs")
        }
    }
    maven("https://thedarkcolour.github.io/KotlinForForge/")
}

cloche {
    fun MinecraftTarget.isCommonDependencyTarget(): Boolean = this !is FabricTarget && this !is ForgeLikeTarget

    // region Common Targets

    val commonMain = common("common:common") {
        // mixins.from(file("src/common/common/main/resources/$id.mixins.json"))
        // accessWideners.from(file("src/common/common/main/resources/$id.accessWidener"))

        dependencies {
            compileOnly("org.spongepowered:mixin:0.8.7")
        }
    }

    val common201 = common("common:20.1") {
        dependsOn(commonMain)
        // mixins.from("src/common/20.1/main/resources/$id.20_1.mixins.json")
    }
    val common211 = common("common:21.1") {
        dependsOn(commonMain)
        // mixins.from("src/common/21.1/main/resources/$id.21_1.mixins.json")
    }
    val common261 = common("common:26.1") {
        dependsOn(commonMain)
        // mixins.from("src/common/26.1/main/resources/$id.26_1.mixins.json")
    }

    // endregion

    // region Minecraft Targets
    val minecraft = common("minecraft") {
        // mixins.from(files("src/minecraft/main/resources/$id.minecraft.mixins.json"))
        // accessWideners.from(file("src/minecraft/main/resources/$id.minecraft.accessWidener"))

        dependencies {
            implementation(target(commonMain))
        }
    }

    val minecraft201 = common("minecraft:20.1") {
        dependsOn(minecraft)
        mixins.from("src/minecraft/20.1/main/resources/$id.minecraft.21_1.mixins.json")
    }
    val minecraft211 = common("minecraft:21.1") {
        dependsOn(minecraft)
        mixins.from("src/minecraft/21.1/main/resources/$id.minecraft.21_1.mixins.json")
    }
    val minecraft261 = common("minecraft:26.1") {
        dependsOn(minecraft)
        mixins.from("src/minecraft/26.1/main/resources/$id.minecraft.26_1.mixins.json")
    }
    // endregion

    // region Main Targets - Fabric

    val fabricCommon = common("fabric:common") {
        dependsOn(commonMain, minecraft)
        // mixins.from(file("src/fabric/common/main/resources/$id.fabric.mixins.json"))
    }

    val fabric201 = fabric("fabric:20.1") {
        dependsOn(common201, minecraft201, fabricCommon)
        minecraftVersion = "1.20.1"

        metadata {
            dependency {
                modId = "minecraft"
                type = CommonMetadata.Dependency.Type.Required
                version {
                    start = "1.20.1"
                    end = "1.21"
                }
            }
        }
    }

    val fabric211 = fabric("fabric:21.1") {
        dependsOn(common211, minecraft211, fabricCommon)
        minecraftVersion = "1.21.1"

        metadata {
            dependency {
                modId = "minecraft"
                type = CommonMetadata.Dependency.Type.Required
                version {
                    start = "1.21"
                    end = "1.22"
                }
            }
        }

    }

    val fabric261 = fabric("fabric:26.1") {
        dependsOn(common261, minecraft261, fabricCommon)
        minecraftVersion = "26.1.2"

        metadata {
            dependency {
                modId = "minecraft"
                type = CommonMetadata.Dependency.Type.Required
                version {
                    start = "26.1"
                }
            }
        }

    }

    // endregion

    // region Main Targets - Forge

    val forgeBootstrap = forge("forge:bootstrap") {
        dependsOn(common201)
        minecraftVersion = "1.20.1"
        bootstrapDefaults(project)

    }
    val forgeMinecraft = forge("forge:minecraft") {
        dependsOn(minecraft201)
        minecraftVersion = "1.20.1"

        metadata {
            dependency {
                modId = "minecraft"
                type = CommonMetadata.Dependency.Type.Required
                version {
                    start = "1.20.1"
                    end = "1.21"
                }
            }
        }

        repositories {
            maven("https://repo.spongepowered.org/maven") {
                content {
                    includeGroup("org.spongepowered")
                }
            }
        }

        dependencies {
            implementation("org.spongepowered:mixin:0.8.7")
            compileOnly(
                multiversionDependencies.mixinextras.resolve(
                    MinecraftModLoader.common,
                    MinecraftVersion.`20_1`,
                    project
                )
            )
            implementation(
                multiversionDependencies.mixinextras.resolve(this@forge, project)
            )
            modImplementation(
                multiversionDependencies.klf.resolve(this@forge, project)
            )
            implementation(target(forgeBootstrap))
        }

        tasks {
            named<Jar>(lowerCamelCaseGradleName(featureName, "jar")) {
                manifest {
                    attributes(
                        "ForgeVariant" to "LexForge"
                    )
                }
            }
        }
    }

    // endregion

    // region Main Targets - NeoForge

    val neoforgeBootstrapCommon = common("neoforge:bootstrap:common") {
        dependsOn(commonMain)
    }

    val neoforgeBootstrap211 = neoforge("neoforge:bootstrap:21.1") {
        dependsOn(common211, neoforgeBootstrapCommon)
        minecraftVersion = "1.21.1"
        bootstrapDefaults(project)

    }

    val neoforgeBootstrap261 = neoforge("neoforge:bootstrap:26.1") {
        dependsOn(common261, neoforgeBootstrapCommon)
        minecraftVersion = "26.1.2"
        bootstrapDefaults(project)

    }

    val neoforgeMinecraftCommon = common("neoforge:minecraft:common") {
        dependsOn(minecraft)

        mixins.from(file("src/neoforge/minecraft/common/main/resources/$id.neoforge.mixins.json"))
    }

    val neoforgeMinecraft211 = neoforge("neoforge:minecraft:21.1") {
        dependsOn(minecraft211, neoforgeMinecraftCommon)
        minecraftVersion = "1.21.1"

        metadata {
            dependency {
                modId = "minecraft"
                type = CommonMetadata.Dependency.Type.Required
                version {
                    start = "1.21"
                }
            }
        }

        dependencies {
            modImplementation(
                multiversionDependencies.klf.resolve(this@neoforge, project)
            )
            implementation(target(neoforgeBootstrap211))
        }

        tasks {
            named<Jar>(lowerCamelCaseGradleName(featureName, "jar")) {
                manifest {
                    attributes(
                        "ForgeVariant" to "NeoForge"
                    )
                }
            }
        }
    }

    val neoforgeMinecraft261 = neoforge("neoforge:minecraft:26.1") {
        dependsOn(minecraft261, neoforgeMinecraftCommon)
        minecraftVersion = "26.1.2"

        metadata {
            dependency {
                modId = "minecraft"
                type = CommonMetadata.Dependency.Type.Required
                version {
                    start = "26.1"
                }
            }
        }

        dependencies {
            modImplementation(
                multiversionDependencies.klf.resolve(this@neoforge, project)
            )
            implementation(target(neoforgeBootstrap261))
        }

        tasks {
            named<Jar>(lowerCamelCaseGradleName(featureName, "jar")) {
                manifest {
                    attributes(
                        "ForgeVariant" to "NeoForge"
                    )
                }
            }
        }
    }

    // endregion

    // region Containers

    // region Fabric Container

    val fabricContainer = project.container(loader = MinecraftModLoader.fabric) {
        val metadataDirectory = project.layout.buildDirectory.dir("generated")
            .map { it.dir("metadata").dir(featureName) }
        val generateModJson =
            tasks.register<GenerateFabricModJson>(lowerCamelCaseGradleName(featureName, "generateModJson")) {
                modId = "${id}_container"
                metadata = objects.newInstance(FabricMetadata::class.java, fabric201).apply {
                    license.value(cloche.metadata.license)
                    dependencies.value(cloche.metadata.dependencies)
                }
                loaderDependencyVersion = "0.18"
                output.set(metadataDirectory.map { it.file("fabric.mod.json") })
            }

        dependencies {
            includeTarget(fabric261)
            includeTarget(fabric211)
            includeTarget(fabric201)
        }

        jar {
            dependsOn(generateModJson)
            from(metadataDirectory)
        }
    }

    // endregion

    // region Forge Container

    val forgeContainer = project.container(loader = MinecraftModLoader.forge) {
        embed()
        dependencies {
            includeTarget(forgeMinecraft)
            embed(target(forgeBootstrap))
        }

        jar {
            manifest {
                attributes(
                    "FMLModType" to "GAMELIBRARY"
                )
            }
        }
    }

    // endregion

    // region NeoForge Container

    val neoforgeContainer = project.container(loader = MinecraftModLoader.neoforge) {
        embed()

        val metadataDirectory = project.layout.buildDirectory.dir("generated")
            .map { it.dir("metadata").dir(featureName) }
        val generateModToml =
            tasks.register<GenerateForgeModsToml>(lowerCamelCaseGradleName(featureName, "generateModsToml")) {
                modId = cloche.metadata.modId
                metadata = objects.newInstance(ForgeMetadata::class.java, neoforgeMinecraft211).apply {
                    modLoader = neoforgeMinecraft211.metadata.modLoader
                    name = cloche.metadata.name
                    description = cloche.metadata.description
                    icon = cloche.metadata.icon
                    authors = cloche.metadata.authors
                    license = cloche.metadata.license
                    issues = cloche.metadata.issues
                    custom = neoforgeMinecraft211.metadata.custom
                    dependencies = neoforgeMinecraft211.metadata.dependencies.map { dependencies ->
                        dependencies.filter { it.modId.get() != "minecraft" }
                    }
                    dependency {
                        modId = "minecraft"
                        version {
                            start = "1.21"
                            end = "26.2"
                        }
                    }
                }
                loaderDependencyVersion = neoforgeMinecraft211.metadata.loaderVersion
                loaderName = neoforgeMinecraft211.loaderName
                neoforge = true
                mixinConfigs = files(neoforgeMinecraft211.mixins, neoforgeMinecraft261.mixins)

                output.set(metadataDirectory.map { it.file("META-INF/neoforge.mods.toml") })
            }

        val neoforgeMergedJar = tasks.register<ShadowJar>(lowerCamelCaseGradleName(featureName, "mergedJar")) {
            dependsOn(generateModToml)

            group = "build"
            archiveClassifier = "${loader.toString().lowercase()}-merged"
            destinationDirectory = intermediateOutputsDirectory
            configurations = emptyList()

            from(metadataDirectory)

            for (target in listOf(neoforgeMinecraft211, neoforgeMinecraft261)) {
                val output = tasks.named<Jar>(target.includeJarTaskName).flatMap { it.archiveFile }
                from(project.zipTree(output)) {
                    exclude("META-INF/neoforge.mods.toml")
                }

                manifest.fromJars(serviceOf(), output)
            }

            mergeServiceFiles()
            append("META-INF/accesstransformer.cfg")
            transform<PreserveFirstFoundResourceTransformer>()
            filesMatching("**/*.class") { duplicatesStrategy = DuplicatesStrategy.EXCLUDE }
        }

        val neoforgeMergedDevJar = tasks.register<ShadowJar>(lowerCamelCaseGradleName(featureName, "mergedDevJar")) {
            dependsOn(generateModToml)

            group = "build"
            archiveClassifier = "${loader.toString().lowercase()}-merged-dev"
            destinationDirectory = intermediateOutputsDirectory
            configurations = emptyList()

            from(metadataDirectory)

            for (target in listOf(neoforgeMinecraft211, neoforgeMinecraft261)) {
                val output = tasks.named<Jar>(target.jarTaskName).flatMap { it.archiveFile }
                from(project.zipTree(output)) {
                    exclude("META-INF/neoforge.mods.toml")
                }

                manifest.fromJars(serviceOf(), output)
            }

            mergeServiceFiles()
            append("META-INF/accesstransformer.cfg")
            transform<PreserveFirstFoundResourceTransformer>()
            filesMatching("**/*.class") { duplicatesStrategy = DuplicatesStrategy.EXCLUDE }
        }

        val mergedRuntimeElements =
            configurations.register(lowerCamelCaseGradleName(featureName, "mergedRuntimeElements")) {
                isCanBeResolved = false
                isCanBeConsumed = true

                attributes {
                    attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
                    attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.LIBRARY))
                    attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(LibraryElements.JAR))
                    attribute(TargetAttributes.MOD_LOADER, loader)
                    attribute(INCLUDE_TRANSFORMED_OUTPUT_ATTRIBUTE, false)
                    attribute(IncludeTransformationStateAttribute.ATTRIBUTE, IncludeTransformationStateAttribute.None)
                    attribute(REMAPPED_ATTRIBUTE, false)
                }

                outgoing.artifact(neoforgeMergedJar)
            }

        val mergedDevRuntimeElements =
            configurations.register(lowerCamelCaseGradleName(featureName, "mergedDevRuntimeElements")) {
                isCanBeResolved = false
                isCanBeConsumed = true

                attributes {
                    attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
                    attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.LIBRARY))
                    attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(LibraryElements.JAR))
                    attribute(TargetAttributes.MOD_LOADER, loader)
                    attribute(INCLUDE_TRANSFORMED_OUTPUT_ATTRIBUTE, false)
                    attribute(IncludeTransformationStateAttribute.ATTRIBUTE, IncludeTransformationStateAttribute.None)
                    attribute(REMAPPED_ATTRIBUTE, true)
                    attribute(DependencyNamespaceAttribute.ARTIFACT, DependencyNamespaceAttribute.NAMED)
                }

                outgoing.artifact(neoforgeMergedDevJar)
            }

        dependencies {
            include(project(":", mergedRuntimeElements.name))
            includeDev(project(":", mergedDevRuntimeElements.name))
            embed(target(neoforgeBootstrap211))
            embed(target(neoforgeBootstrap261))
        }

        jar {
            manifest {
                attributes(
                    "FMLModType" to "GAMELIBRARY"
                )
            }
        }
    }

    // endregion

    // endregion

    // region Version Targets

    // region Fabric Version Targets

    fabric("version:fabric:20.1") {
        minecraftVersion = "1.20.1"
    }

    fabric("version:fabric:21.1") {
        minecraftVersion = "1.21.1"
    }

    fabric("version:fabric:26.1") {
        minecraftVersion = "26.1.2"
    }

    // endregion

    // region Forge Version Targets

    forge("version:forge:20.1") {
        minecraftVersion = "1.20.1"

        configurations.named(lowerCamelCaseGradleName(featureName, "legacyClasspath")) {
            exclude("org.jetbrains.kotlin")
        }

    }

    // endregion

    // region NeoForge Version Targets

    neoforge("version:neoforge:21.1") {
        minecraftVersion = "1.21.1"
    }

    neoforge("version:neoforge:26.1") {
        minecraftVersion = "26.1.2"
    }

    // endregion

    // endregion

    targets.all {
        if (isCommonDependencyTarget()) return@all

        dependencies {
            operator fun DependencyCollector.invoke(
                spec: MultiversionDependencySpec,
                configure: ExternalModuleDependency.() -> Unit = {},
            ) {
                add(spec.resolve(this@all, project).apply(configure))
            }

            when {
                isVersionTarget() && this@all is FabricTarget -> {
                    modRuntimeOnly(skipIncludeTransformation(project(":"))) { isTransitive = false }
                    modRuntimeOnly(multiversionDependencies.fzzyConfig)
                    modRuntimeOnly(multiversionDependencies.preloadingTricks)
                    modRuntimeOnly(multiversionDependencies.modmenu)
                }

                isVersionTarget() && this@all is ForgeLikeTarget -> {
                    modRuntimeOnly(project(":")) { isTransitive = false }
                    modRuntimeOnly(multiversionDependencies.fzzyConfig)
                    when {
                        this@all is NeoforgeTarget && minecraftVersionEnum() == MinecraftVersion.`26_1` -> {
                            runtimeOnly(multiversionDependencies.klf)
                            runtimeOnly(multiversionDependencies.preloadingTricks) { isTransitive = false }
                        }

                        else -> {
                            legacyClasspath(multiversionDependencies.klf)
                            legacyClasspath(multiversionDependencies.preloadingTricks) {
                                isTransitive = false
                            }
                        }
                    }
                }

                this@all is FabricTarget && !isVersionTarget() -> {
                    modImplementation(multiversionDependencies.fzzyConfig)
                    implementation(multiversionDependencies.preloadingTricks)
                }

                name.contains(":bootstrap") && !name.contains(":common") ->
                    implementation(multiversionDependencies.preloadingTricks)

                name.contains(":minecraft") && !name.contains(":common") ->
                    modImplementation(multiversionDependencies.fzzyConfig)
            }
        }
    }

    project.configureFinalJar(
        containers = listOf(fabricContainer, forgeContainer, neoforgeContainer),
        allTargets = targets,
    )
}

