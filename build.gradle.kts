@file:Suppress("UnstableApiUsage")

import cloche.standard.*
import earth.terrarium.cloche.api.attributes.MinecraftModLoader
import earth.terrarium.cloche.api.metadata.CommonMetadata
import earth.terrarium.cloche.api.target.*
import net.msrandom.minecraftcodev.core.utils.lowerCamelCaseGradleName
import org.gradle.api.artifacts.ExternalModuleDependency
import org.gradle.jvm.tasks.Jar
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("cloche.standard")
    kotlin("jvm")
    kotlin("plugin.serialization")
}

val id = providers.gradleProperty("id").get()
group = "settingdust.mod_sets"
base { archivesName.set(providers.gradleProperty("archive_name")) }

repositories {
    exclusiveContent {
        // The published aggregate contains the Java-17 API and all loader bootstraps.
        // Its common Gradle variant advertises JVM 25; use the actual distribution, not that variant.
        forRepository { maven("https://raw.githubusercontent.com/SettingDust/preloading-tricks/maven/") { metadataSources { artifact() } } }
        filter { includeModule("settingdust.preloading_tricks", "PreloadingTricks") }
    }
    maven("https://maven.terraformersmc.com/") { content { includeGroup("com.terraformersmc") } }
    maven("https://maven.fzzyhmstrs.me/") { content { includeGroup("me.fzzyhmstrs") } }
    maven("https://maven.lenni0451.net/snapshots/") { content { includeGroupAndSubgroups("net.lenni0451") } }
    maven("https://maven.su5ed.dev/releases") { content { includeGroupAndSubgroups("dev.su5ed.sinytra"); includeGroupAndSubgroups("org.sinytra") } }
    maven("https://maven.sinytra.org/") { content { includeGroupAndSubgroups("org.sinytra") } }
    maven("https://thedarkcolour.github.io/KotlinForForge/")
}

val fzzy = multiversionDependencies.create("fzzyConfig") {
    group = "me.fzzyhmstrs"
    artifact = "fzzy_config"
    version = "0.7.7"
    resolve(version = { loader, mc ->
        val minecraft = when (mc) { "1.20.1" -> "1.20.1"; "1.21.1" -> "1.21"; "26.1.2" -> "26.1"; "26.3" -> "fix3+26.3"; else -> error("Unknown MC $mc") }
        val platform = if (loader == MinecraftModLoader.fabric) "" else "+${loader.name}"
        "$version+$minecraft$platform"
    })
}

val fancyMenu = multiversionDependencies.create("fancymenu") {
    group = "maven.modrinth"
    version = "3.11.2"
    resolve(version = { loader, mc -> "$version-$mc-${loader.name}" })
}

val forgeKff = multiversionDependencies.create("forgeKff") {
    group = "thedarkcolour"
    artifact = "kotlinforforge"
    version = "4.11.0"
}

fun ExternalModuleDependency.excludeNeoForgeKff() = apply {
    exclude(group = "thedarkcolour", module = "kotlinforforge-neoforge")
}

fun ExternalModuleDependency.coordinate() = "$group:$name:$version"

val preloading = multiversionDependencies.create("PreloadingTricks") {
    group = "settingdust.preloading_tricks"
    version = "4.0.0"
}.resolve(project).coordinate()
// Fabric must see the published distribution with its nested libraries intact; its
// normal mod classpath strips includes. Let Fabric Loader discover this one JAR directly.
val fabricPreloadingDistribution = configurations.detachedConfiguration(dependencies.create("$preloading@jar"))

val platformLoader = multiversionDependencies.create("platformLoader") {
    resolve(
        group = { loader, _ -> when (loader) {
            MinecraftModLoader.fabric -> "net.fabricmc"
            MinecraftModLoader.forge -> "net.minecraftforge"
            MinecraftModLoader.neoforge -> "net.neoforged"
            else -> null
        } },
        artifact = { loader, _ -> if (loader == MinecraftModLoader.fabric) "fabric-loader" else loader.name },
        version = { loader, mc -> when (loader) {
            MinecraftModLoader.fabric -> "0.20.1"
            MinecraftModLoader.forge -> if (mc == "1.20.1") "$mc-47.4.29" else null
            MinecraftModLoader.neoforge -> when (mc) { "1.21.1" -> "21.1.268"; "26.1.2" -> "26.1.2.130"; "26.3" -> "26.3.0.119"; else -> null }
            else -> null
        } },
    )
}

val fabricApiDependency = multiversionDependencies.create("fabric-api") {
    group = "net.fabricmc.fabric-api"
    resolve(version = { _, mc -> when (mc) {
        "1.20.1" -> "0.92.13+$mc"
        "1.21.1" -> "0.116.19+$mc"
        "26.1.2" -> "0.155.4+$mc"
        "26.3" -> "0.169.0+$mc"
        else -> null
    } })
}

val fabricGameTest = multiversionDependencies.create("fabric-gametest-api-v1") {
    group = "net.fabricmc.fabric-api"
    resolve(version = { _, mc -> when (mc) {
        "1.20.1" -> "1.2.16+1802ada577"
        "1.21.1" -> "2.0.6+6fc22b9919"
        "26.1.2" -> "4.0.19+867b87624c"
        "26.3" -> "4.0.39+3434d6d95d"
        else -> null
    } })
}

val modMenu = multiversionDependencies.create("modmenu") {
    group = "com.terraformersmc"
    resolve(version = { _, mc -> when (mc) {
        "1.20.1" -> "7.2.2"
        "1.21.1" -> "11.0.5"
        "26.1.2" -> "18.0.2"
        "26.3" -> "21.0.2"
        else -> null
    } })
}

val fabricKotlin = multiversionDependencies.create("fabric-language-kotlin") {
    group = "net.fabricmc"
    version = "1.14.4+kotlin.2.5.0"
}

val kotlinForge = multiversionDependencies.create("KotlinLangForge") {
    version = "2.20.1-k2.5.0"
    resolve(
        group = { loader, _ -> if (loader == MinecraftModLoader.forge) "maven.modrinth" else "dev.nyon" },
        artifact = { loader, _ -> if (loader == MinecraftModLoader.forge) "kotlin-lang-forge" else "KotlinLangForge" },
        version = { loader, mc -> when (loader to mc) {
            MinecraftModLoader.forge to "1.20.1" -> "$version-2.0+forge"
            MinecraftModLoader.neoforge to "1.21.1" -> "$version-3.0+neoforge"
            MinecraftModLoader.neoforge to "26.1.2", MinecraftModLoader.neoforge to "26.3" -> "$version-3.1+neoforge"
            else -> null
        } },
    )
}

val spongeMixin = multiversionDependencies.create("mixin") {
    group = "org.spongepowered"
    version = "0.8.7"
}

val mixinExtrasVersion = "0.5.5"
val mixinExtrasCommon = multiversionDependencies.create("mixinextras-common") {
    group = "io.github.llamalad7"
    version = mixinExtrasVersion
}
val mixinExtrasForge = multiversionDependencies.create("mixinextras-forge") {
    group = "io.github.llamalad7"
    version = mixinExtrasVersion
}

// Cloche supplies these exact registered mixin configs both as generated copies and source resources.
// The same Preloading SPI line is present in both common and Fabric resources.
tasks.withType<ProcessResources>().configureEach {
    filesMatching(listOf("mod_sets.minecraft.*.mixins.json",
        "META-INF/services/settingdust.preloading_tricks.api.PreloadingEntrypoint")) {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}

fun MinecraftTarget.configurePlatform(mc: String) {
    minecraftVersion.set(mc)
    // Compile against the unmodified game API. Loader mixins still apply at runtime.
    if (this is FabricTarget || this is NeoforgeTarget) mixinPreapplication.set(false)
    val dev = name.startsWith("version:")
    val bootstrap = ":bootstrap" in name
    val java = when (mc) { "1.20.1" -> 17; "1.21.1" -> 21; "26.1.2", "26.3" -> 25; else -> error("Unknown MC $mc") }
    sourceSet.bytecode(java)
    if (java < 25) mappings {
        official()
        parchment(if (mc == "1.20.1") "2023.09.03" else "2024.11.17")
    }
    minecraftDefaults(project)
    when (this) {
        is FabricTarget -> {
            loaderVersion.set(requireNotNull(platformLoader.resolve(this, project).version))
            includedClient()
            fabricApi(project, requireNotNull(fabricApiDependency.resolve(this, project).version))
            languageSupport(project, kotlinRuntime = fabricKotlin.resolve(project).coordinate())
            if (!dev) metadata {
                entrypoint("main") { adapter.set("kotlin"); value.set("settingdust.mod_sets.fabric.ModSetsFabric::init") }
                entrypoint("client") { adapter.set("kotlin"); value.set("settingdust.mod_sets.fabric.ModSetsFabric::clientInit") }
                dependency {
                    modId = "fzzy_config"
                    type = CommonMetadata.Dependency.Type.Required
                }
            }
            dependencies {
                if (dev) {
                    modRuntimeOnly(fzzy.resolve(this@configurePlatform, project))
                    modRuntimeOnly(modMenu.resolve(this@configurePlatform, project))
                } else {
                    modImplementation(fzzy.resolve(this@configurePlatform, project))
                    modCompileOnly(fancyMenu.resolve(this@configurePlatform, project))
                    compileOnly("$preloading@jar")
                }
            }
        }
        is ForgeLikeTarget -> {
            val loader = requireNotNull(platformLoader.resolve(this, project).version)
            loaderVersion.set(if (this is ForgeTarget) loader.removePrefix("$mc-") else loader)
            val klf = kotlinForge.resolve(this, project).coordinate()
            val fzzyConfig = fzzy.resolve(this, project)
            if (this is ForgeTarget) fzzyConfig.excludeNeoForgeKff()
            if (!bootstrap && !dev) {
                languageSupport(project, kotlinRuntime = klf)
                metadata { dependency { modId.set("preloading_tricks"); type.set(CommonMetadata.Dependency.Type.Recommended) } }
                metadata { dependency {
                    modId.set("fzzy_config")
                    type.set(CommonMetadata.Dependency.Type.Required)
                } }
            }
            dependencies {
                when {
                    dev -> {
                        modRuntimeOnly(fzzyConfig)
                        if (this@configurePlatform is ForgeTarget) modRuntimeOnly(forgeKff.resolve(project))
                        if (java >= 25) { runtimeOnly(klf); runtimeOnly("$preloading@jar") }
                        else { legacyClasspath(klf); legacyClasspath("$preloading@jar") }
                    }
                    bootstrap -> compileOnly("$preloading@jar")
                    else -> {
                        compileOnly("$preloading@jar") // The shared entrypoint is compiled here but owned by the outer bootstrap.
                        // The Forge distribution nests the JAR that exposes MOD_BUS to the compiler.
                        if (this@configurePlatform is ForgeTarget) compileOnly("dev.nyon:KotlinLangForge:${kotlinForge.resolve(this@configurePlatform, project).version}@jar")
                        modImplementation(fzzyConfig)
                        modCompileOnly(fancyMenu.resolve(this@configurePlatform, project))
                        if (this@configurePlatform is ForgeTarget) modRuntimeOnly(forgeKff.resolve(project))
                    }
                }
            }
        }
    }
}

fun SourceSet.bytecode(level: Int) {
    tasks.named<JavaCompile>(compileJavaTaskName) {
        options.release.set(level)
        // Cloche’s class-extensions processor accesses javac internals in the compiler worker.
        options.isFork = true
        options.forkOptions.jvmArgs = options.forkOptions.jvmArgs.orEmpty() +
            listOf("api", "code", "processing", "tree", "util").map { "--add-exports=jdk.compiler/com.sun.tools.javac.$it=ALL-UNNAMED" }
    }
    val kotlinTask = getCompileTaskName("kotlin")
    tasks.withType<KotlinCompile>().matching { it.name == kotlinTask }.configureEach {
        compilerOptions.jvmTarget.set(JvmTarget.fromTarget(level.toString()))
    }
}

cloche {
    metadata {
        modId.set(id)
        name.set(providers.gradleProperty("name"))
        description.set(providers.gradleProperty("description"))
        license.set("Apache License 2.0")
        icon.set("assets/$id/icon.png")
        sources.set(providers.gradleProperty("source"))
        issues.set(providers.gradleProperty("source").map { "$it/issues" })
        author(providers.gradleProperty("author").get())
    }
    common { sourceSet.bytecode(17) }

    val commonMain = common("common:common") {
        sourceSet.bytecode(17)
        dependencies {
            compileOnly(spongeMixin.resolve(project))
        }
    }

    val common201 = common("common:20.1") {
        sourceSet.bytecode(17)
        dependsOn(commonMain)
    }
    val common211 = common("common:21.1") {
        sourceSet.bytecode(21)
        dependsOn(commonMain)
    }
    val common261 = common("common:26.1") {
        sourceSet.bytecode(25)
        dependsOn(commonMain)
    }

    val minecraft = common("minecraft") {
        sourceSet.bytecode(17)
        dependsOn(commonMain)
    }

    val minecraft201 = common("minecraft:20.1") {
        sourceSet.bytecode(17)
        dependsOn(minecraft)
        mixins.from("src/minecraft/20.1/main/resources/$id.minecraft.20_1.mixins.json")
    }
    val minecraft211 = common("minecraft:21.1") {
        sourceSet.bytecode(21)
        dependsOn(minecraft)
    }
    val minecraft261 = common("minecraft:26.1") {
        sourceSet.bytecode(25)
        dependsOn(minecraft)
    }

    val bootstrapSources = variantsOf("1.20.1" to common201, "1.21" to common211, "26.1" to common261)
    val minecraftSources = variantsOf("1.20.1" to minecraft201, "1.21" to minecraft211, "26.1" to minecraft261)
    val fabricSources = bootstrapSources + minecraftSources

    val fabricCommon = common("fabric:common") {
        sourceSet.bytecode(17)
        dependsOn(commonMain, minecraft)
    }

    val fabric201 = fabric("fabric:20.1") {
        val mc = "1.20.1"
        dependsOn(*fabricSources.forVersion(mc).toTypedArray(), fabricCommon)
        configurePlatform(mc)
    }

    val fabric211 = fabric("fabric:21.1") {
        val mc = "1.21.1"
        dependsOn(*fabricSources.forVersion(mc).toTypedArray(), fabricCommon)
        mixins.from("src/minecraft/21.1/main/resources/$id.minecraft.21_1.mixins.json")
        configurePlatform(mc)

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

    val fabric26Range = ">=26.1 <27"
    // Cloche does not track values captured by withJson as task inputs.
    tasks.matching { it.name == "generateFabric261ModJson" }.configureEach {
        inputs.property("modSetsMinecraftRange", fabric26Range)
    }
    val fabric261 = fabric("fabric:26.1") {
        val mc = "26.1.2"
        dependsOn(*fabricSources.forVersion(mc).toTypedArray(), fabricCommon)
        mixins.from("src/minecraft/26.1/main/resources/$id.minecraft.26_1.mixins.json")
        configurePlatform(mc)

        metadata {
            dependency {
                modId = "minecraft"
                type = CommonMetadata.Dependency.Type.Required
                version {
                    start = "26.1"
                }
            }
            withJson { withContents {
                @Suppress("UNCHECKED_CAST")
                val depends = getValue("depends") as MutableMap<String, Any?>
                depends["minecraft"] = fabric26Range
            } }
        }
    }

    val forgeBootstrap = forge("forge:bootstrap") {
        val mc = "1.20.1"
        dependsOn(*bootstrapSources.forVersion(mc).toTypedArray())
        configurePlatform(mc)
        tasks.named(generateModsTomlTaskName) { enabled = false }
    }
    val forgeMinecraft = forge("forge:minecraft") {
        val mc = "1.20.1"
        dependsOn(*minecraftSources.forVersion(mc).toTypedArray())
        configurePlatform(mc)

        // Forge 1.20.1 rejects equal Maven range endpoints; use the singleton syntax.
        val exactMinecraft = "[$mc]"
        tasks.named(generateModsTomlTaskName) { inputs.property("modSetsMinecraftRange", exactMinecraft) }
        metadata { withToml { withContents {
            val entries = (getValue("dependencies") as Map<*, *>)[id] as List<*>
            @Suppress("UNCHECKED_CAST")
            entries.filterIsInstance<MutableMap<String, Any?>>().single { it["modId"] == "minecraft" }["versionRange"] = exactMinecraft
        } } }

        dependencies {
            implementation(spongeMixin.resolve(project))
            compileOnly(mixinExtrasCommon.resolve(project))
            implementation(mixinExtrasForge.resolve(project))
        }

        tasks {
            named<Jar>(lowerCamelCaseGradleName(featureName, "jar")) {
                rename("^forge-pack[.]mcmeta$", "pack.mcmeta")
                manifest {
                    attributes(
                        "ForgeVariant" to "LexForge"
                    )
                }
            }
        }
    }

    val neoforgeBootstrapCommon = common("neoforge:bootstrap:common") {
        sourceSet.bytecode(21)
        dependsOn(commonMain)
    }

    val neoforgeBootstrap211 = neoforge("neoforge:bootstrap:21.1") {
        val mc = "1.21.1"
        dependsOn(*bootstrapSources.forVersion(mc).toTypedArray(), neoforgeBootstrapCommon)
        configurePlatform(mc)
        tasks.named(generateModsTomlTaskName) { enabled = false }
    }

    val neoforgeBootstrap261 = neoforge("neoforge:bootstrap:26.1") {
        val mc = "26.1.2"
        dependsOn(*bootstrapSources.forVersion(mc).toTypedArray(), neoforgeBootstrapCommon)
        configurePlatform(mc)
        tasks.named(generateModsTomlTaskName) { enabled = false }
    }

    val neoforgeMinecraftCommon = common("neoforge:minecraft:common") {
        sourceSet.bytecode(21)
        dependsOn(minecraft)
    }

    val neoforgeMinecraft211 = neoforge("neoforge:minecraft:21.1") {
        val mc = "1.21.1"
        dependsOn(*minecraftSources.forVersion(mc).toTypedArray(), neoforgeMinecraftCommon)
        mixins.from("src/neoforge/minecraft/21.1/main/$id.neoforge.21_1.mixins.json")
        configurePlatform(mc)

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
        val mc = "26.1.2"
        dependsOn(*minecraftSources.forVersion(mc).toTypedArray(), neoforgeMinecraftCommon)
        mixins.from("src/neoforge/minecraft/26.1/main/$id.neoforge.26_1.mixins.json")
        configurePlatform(mc)

        metadata {
            dependency {
                modId = "minecraft"
                type = CommonMetadata.Dependency.Type.Required
                version {
                    start = "26.1"
                    end = "27"
                }
            }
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


    // The Forge-family outer bootstrap owns the loader-independent Java API. The business
    // jars compile against it through the native source graph but do not ship a second copy.
    val bootstrapResources = listOf("META-INF/services/settingdust.preloading_tricks.api.PreloadingEntrypoint",
        "pack.mcmeta", "mod_sets.mixins.json")
    listOf(forgeMinecraft, neoforgeMinecraft211, neoforgeMinecraft261).forEach { member ->
        tasks.named<Jar>(member.jarTaskName) {
            excludeClassesFrom(commonMain.sourceSet)
            exclude(bootstrapResources)
            if (member is NeoforgeTarget) exclude("$id.minecraft.*.mixins.json", "$id.neoforge.mixins.json")
        }
    }

    tasks.matching { it.name == "finalSourcesJar" }.configureEach {
        (this as Jar).from(neoforgeMinecraft211.mixins, neoforgeMinecraft261.mixins)
    }

    packaging(dev = true) {
        val fabric = fabricContainer("fabricContainer") {
            id = "${project.property("id")}_container"
            modMenuParent = project.property("id").toString()
            minimumLoader = "0.18"
            minimumMinecraft = "1.20.1"
            members(fabric201, fabric211, fabric261)
        }
        fabric.dispatchesByMinecraftVersion("1.20.1", "1.21.1", "26.1.2")
        val forge = container("forgeContainer", MinecraftModLoader.forge) {
            includeTarget(forgeMinecraft)
            embedTarget(forgeBootstrap)
            contents { manifest.attributes("FMLModType" to "GAMELIBRARY") }
        }
        val neoMinecraftRange = "[1.21,1.22),[26.1,27)"
        tasks.matching { it.name == "neoforgeMergedGenerateModsToml" }.configureEach {
            inputs.property("modSetsMinecraftRange", neoMinecraftRange)
        }
        val merged = mergeForgeTargets("neoforgeMerged") {
            val games = listOf<ForgeLikeTarget>(neoforgeMinecraft211, neoforgeMinecraft261)
            members(*games.toTypedArray())
            // The first member compiling each source set supplies its classes at the lowest JVM level.
            val supplied = mutableSetOf<SourceSet>()
            val duplicates = games.associateWith { game ->
                val selected = minecraftSources.forVersion(game.minecraftVersion.get())
                val sources = listOf(minecraft.sourceSet, neoforgeMinecraftCommon.sourceSet) + selected.map { it.sourceSet }
                sources.filterNot { supplied.add(it) }
            }
            files { member ->
                excludeClassesFrom(*duplicates.getValue(member).toTypedArray(), compiledIn = member.sourceSet)
            }
            metadataSource = neoforgeMinecraft211
            minimumLoader = "1"
            compatibility = MinecraftRange("1.21", "27", endExclusive = true)
            val dependencyOwner = id
            val neoIconPath = "assets/$dependencyOwner/icon.png"
            metadata { withToml { withContents {
                // Cloche models a single interval. Keep the gap between the two supported series.
                val entries = (getValue("dependencies") as Map<*, *>)[dependencyOwner] as List<*>
                @Suppress("UNCHECKED_CAST")
                entries.filterIsInstance<MutableMap<String, Any?>>().single { it["modId"] == "minecraft" }["versionRange"] = neoMinecraftRange
                // NeoForge accepts both fields for cross-version mods; older clients read logoFile.
                this["iconFile"] = neoIconPath
            } } }
            contents {
                manifest.attributes("ForgeVariant" to "NeoForge")
            }
        }
        tasks.named("neoforgeMergedGenerateModsToml") { inputs.property("neoIconPath", "assets/$id/icon.png") }
        val neo = container("neoforgeContainer", MinecraftModLoader.neoforge) {
            includePart(merged, project.group.toString(), "${project.name}-neoforge-merged", project.version.toString())
            dispatchesByMinecraftVersion("1.21.1", "26.1.2")
            embedTarget(neoforgeBootstrap211)
            embedTarget(neoforgeBootstrap261) {
                excludeClassesFrom(commonMain.sourceSet, neoforgeBootstrapCommon.sourceSet)
            }
            contents { manifest.attributes("FMLModType" to "GAMELIBRARY") }
        }
        finalJar {
            parts(fabric, forge, neo)
            // The Forge bootstrap supplies the Java 17 copy.
            files { part -> if (part === neo) excludeClassesFrom(commonMain.sourceSet) }
        }
    }
    // The older clients retain their named container, without leaking a self-project dependency into test.
    val fabricRunContainer = configurations.detachedConfiguration(
        dependencies.project(mapOf("path" to ":", "configuration" to "fabricContainerDevRuntimeElements"))
    )

    fun MinecraftTarget.configureClient(mc: String, part: String? = null) {
        configurePlatform(mc)
        // Unsupported-version probes load the untouched distribution as a user-installed mod.
        val probeDir = layout.buildDirectory.dir("compatibility-probes/$featureName")
        val installProbe = if (part != null) null else tasks.register<Copy>(lowerCamelCaseGradleName("install", featureName, "distribution")) {
            from(tasks.named<Jar>("finalJar").flatMap { it.archiveFile })
            into(probeDir.map { it.dir("mods") })
            rename { "mod-sets.jar" }
        }
        runs {
            client {
                if (installProbe != null) {
                    workingDirectory.set(probeDir)
                    beforeRun(installProbe.name)
                }
                jvmArguments("-Dmixin.debug.verbose=true", "-Dmixin.debug.export=true", "-Dclasstransform.dumpClasses=true")
                if (this@configureClient is FabricTarget) {
                    val mods = if (part == null) fabricPreloadingDistribution else files(fabricPreloadingDistribution, fabricRunContainer)
                    jvmArguments.add(mods.elements.map { "-Dfabric.addMods=${it.joinToString(File.pathSeparator) { entry -> entry.asFile.absolutePath }}" })
                }
                if (this@configureClient is ForgeLikeTarget) env("MOD_CLASSES", "")
            }
        }
        // Fabric test inherits main. A self-project runtimePart would conflict with its native test variant.
        developmentTarget(project) { if (part != null && this@configureClient !is FabricTarget) runtimePart(part) }
    }
    fun FabricTarget.configureGameTests(mc: String, java: Int, production: FabricTarget) {
        val feature = featureName
        val testDir = layout.buildDirectory.dir("gametest/fabric-$mc")
        val gameDir = testDir.map { it.dir("run") }
        tasks.matching { it.name == lowerCamelCaseGradleName("run", feature, "test") }.configureEach {
            doFirst { gameDir.get().asFile.mkdirs() }
        }
        metadata {
            name.set("ModSets GameTests")
            entrypoint("fabric-gametest") { value.set("settingdust.mod_sets.gametest.ModSetsGameTests") }
            dependency { modId.set("mod_sets") }
            dependency { modId.set("fabric-gametest-api-v1") }
        }
        test {
            tasks.named<earth.terrarium.cloche.tasks.GenerateFabricModJson>(lowerCamelCaseGradleName("generate", feature, "testModJson")) {
                modId.set("mod_sets_gametest")
            }
            sourceSet.java.srcDirs("src/gameTest/common/java", "src/gameTest/fabric/${if (java < 25) "legacy" else "modern"}/java")
            sourceSet.bytecode(java)
            dependencies {
                modImplementation(fabricGameTest.resolve(this@configureGameTests, project))
                compileOnly(files(tasks.named<Jar>(production.jarTaskName).flatMap { it.archiveFile }))
            }
        }
        runs {
            test {
                workingDirectory.set(gameDir)
                val mods = files(fabricPreloadingDistribution, tasks.named<Jar>("finalJar").flatMap { it.archiveFile })
                jvmArguments.add(mods.elements.map { "-Dfabric.addMods=${it.joinToString(File.pathSeparator) { entry -> entry.asFile.absolutePath }}" })
                jvmArguments("-Dmodsets.gametest.minecraft=$mc")
                if (java == 25) jvmArguments("-Dfabric-api.gametest.filter=mod_sets_gametest:*")
                jvmArguments("-Dfabric-api.gametest.report-file=${testDir.get().file("results.xml").asFile.absolutePath}")
            }
        }
    }
    fabric("version:fabric:20.1") {
        configureClient("1.20.1", "fabricContainer")
        configureGameTests("1.20.1", 17, fabric201)
    }
    fabric("version:fabric:21.1") {
        configureClient("1.21.1", "fabricContainer")
        configureGameTests("1.21.1", 21, fabric211)
    }
    fabric("version:fabric:26.1") {
        configureClient("26.1.2", "fabricContainer")
        configureGameTests("26.1.2", 25, fabric261)
    }
    forge("version:forge:20.1") {
        configureClient("1.20.1", "forgeContainer")
        val srgGame = tasks.named<net.msrandom.minecraftcodev.forge.task.ResolvePatchedMinecraft>("resolveVersionForge201PatchedMinecraft").flatMap { it.output }
        val testSources = provider { sourceSets.getByName("versionForge201Test") }
        val namedTests = tasks.register<Jar>("jarForge201GameTests") {
            archiveClassifier.set("forge-201-gametest-named")
            destinationDirectory.set(layout.buildDirectory.dir("libs/intermediates"))
            from(testSources.map { it.output })
        }
        val productionRemap = tasks.named<net.msrandom.minecraftcodev.remapper.task.RemapJar>("versionForge201RemapJar")
        val srgTests = tasks.register<net.msrandom.minecraftcodev.remapper.task.RemapJar>("remapForge201GameTests") {
            archiveClassifier.set("forge-201-gametest-srg")
            destinationDirectory.set(layout.buildDirectory.dir("libs/intermediates"))
            input.set(namedTests.flatMap { it.archiveFile })
            mappings.set(productionRemap.flatMap { it.mappings })
            targetNamespace.set("srg")
            classpath.from(testSources.map { it.compileClasspath })
        }
        configurations.named(lowerCamelCaseGradleName(featureName, "legacyClasspath")) { exclude("org.jetbrains.kotlin") }
        metadata { name.set("ModSets GameTests"); dependency { modId.set("mod_sets") } }
        test {
            sourceSet.java.srcDirs("src/gameTest/common/java", "src/gameTest/forge/java")
            sourceSet.resources.srcDir("src/gameTest/forge/resources")
            sourceSet.bytecode(17)
            // Run Forge userdev against SRG with the same mod JARs a player installs.
            configurations.named(sourceSet.runtimeClasspathConfigurationName) {
                exclude(project.group.toString(), project.name) // Exercise the unmodified finalJar installed in mods/.
                exclude("me.fzzyhmstrs", "fzzy_config")
                exclude("thedarkcolour", "kotlinforforge")
            }
            configurations.named("versionForge201TestLegacyClasspath") {
                exclude("org.jetbrains.kotlin")
                // BootstrapLauncher and Cloche must see the same transformed FML module.
                attributes.attribute(Attribute.of("earth.terrarium.cloche.noNameMappingService", Boolean::class.javaObjectType), true)
            }
            tasks.named<net.msrandom.minecraftcodev.runs.task.WriteClasspathFile>("writeVersionForge201TestLegacyClasspath") {
                // Forge userdev takes the first forge-<version> match, including client-extra if it comes first.
                val original = classpath.from.toList()
                classpath.setFrom(srgGame, files(original).filter { !it.name.startsWith("forge-1.20.1-") },
                    files(original).filter { it.name.endsWith("-client-extra.jar") })
                inputs.property("forgeUserdevClasspathOrder", provider { classpath.files.map { it.absolutePath } })
            }
            tasks.named<JavaCompile>(sourceSet.compileJavaTaskName) {
                classpath += files(forgeMinecraft.sourceSet.output, forgeBootstrap.sourceSet.output)
            }
            tasks.named<earth.terrarium.cloche.tasks.GenerateForgeModsToml>("generateVersionForge201TestModsToml") {
                modId.set("mod_sets_gametest")
                withToml { withContents {
                    val entries = (getValue("dependencies") as Map<*, *>)["mod_sets_gametest"] as List<*>
                    @Suppress("UNCHECKED_CAST")
                    entries.filterIsInstance<MutableMap<String, Any?>>().single { it["modId"] == "minecraft" }["versionRange"] = "[1.20.1]"
                } }
            }
        }
        runs {
            test {
                val testDir = layout.buildDirectory.dir("gametest/forge-1.20.1")
                workingDirectory.set(testDir)
                val runtimeMods = configurations.detachedConfiguration(
                    fzzy.resolve(this@forge, project).excludeNeoForgeKff(), forgeKff.resolve(project)
                )
                val klfRelease = configurations.detachedConfiguration(kotlinForge.resolve(this@forge, project))
                val install = tasks.register<Copy>("installForge201GameTestDistribution") {
                    from(tasks.named<Jar>("finalJar").flatMap { it.archiveFile }) { rename { "mod-sets.jar" } }
                    from(fabricPreloadingDistribution)
                    from(klfRelease)
                    from(runtimeMods.incoming.artifactView { componentFilter { id -> id is org.gradle.api.artifacts.component.ModuleComponentIdentifier && (id.group == "me.fzzyhmstrs" && id.module == "fzzy_config" || id.group == "thedarkcolour" && id.module == "kotlinforforge") } }.files)
                    into(testDir.map { it.dir("mods") })
                }
                beforeRun(install.name)
                beforeRun(srgTests.name)
                env("MOD_CLASSES", "mod_sets_gametest%%${srgTests.get().archiveFile.get().asFile.absolutePath}")
                jvmArguments("-Dforge.enabledGameTestNamespaces=mod_sets_gametest")
            }
        }
    }
    fun NeoforgeTarget.configureNeoGameTests(mc: String, java: Int, game: NeoforgeTarget, bootstrap: NeoforgeTarget) {
        val feature = featureName
        // The test extends main, whose dev container is a variant of this same project.
        // Run the unmodified distribution instead; leave client runtime selection untouched.
        configurations.matching { it.name.startsWith("${feature}Test") }.configureEach {
            exclude(group = project.group.toString(), module = project.name)
            if (java == 21) exclude(group = "thedarkcolour", module = "kotlinforforge-neoforge")
        }
        if (java == 21) configurations.matching { it.name == lowerCamelCaseGradleName(feature, "testLegacyClasspath") }.configureEach {
            attributes.attribute(Attribute.of("net.neoforged.distribution", String::class.java), "server")
            attributes.attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.LIBRARY))
        }
        val testDir = layout.buildDirectory.dir("gametest/neoforge-$mc")
        val sources = "src/gameTest/neoforge/${if (java == 21) "legacy" else "modern"}"
        metadata { name.set("ModSets GameTests"); dependency { modId.set("mod_sets") } }
        test {
            sourceSet.java.srcDirs("src/gameTest/common/java", "$sources/java")
            sourceSet.resources.srcDir("$sources/resources")
            sourceSet.bytecode(java)
            if (java == 21) {
                legacyClasspath(kotlinForge.resolve(this@configureNeoGameTests, project).coordinate())
                // Fzzy needs KFF; its aggregate also nests Kotlin modules already supplied by KLF.
                listOf("kfflang", "kfflib").forEach {
                    legacyClasspath("thedarkcolour:$it-neoforge:5.4.0")
                }
            }
            dependencies {
                if (java == 21) modRuntimeOnly("thedarkcolour:kffmod-neoforge:5.4.0")
                if (java == 25) {
                    implementation("${platformLoader.resolve(this@configureNeoGameTests, project).coordinate()}:universal@jar")
                    runtimeOnly(kotlinForge.resolve(this@configureNeoGameTests, project).coordinate())
                    runtimeOnly("$preloading@jar")
                }
                modRuntimeOnly(fzzy.resolve(this@configureNeoGameTests, project))
                compileOnly(files(tasks.named<Jar>(game.jarTaskName).flatMap { it.archiveFile },
                    tasks.named<Jar>(bootstrap.jarTaskName).flatMap { it.archiveFile }))
            }
            tasks.named<earth.terrarium.cloche.tasks.GenerateForgeModsToml>(lowerCamelCaseGradleName("generate", feature, "testModsToml")) {
                modId.set("mod_sets_gametest")
                withToml { withContents {
                    val entries = (getValue("dependencies") as Map<*, *>)["mod_sets_gametest"] as List<*>
                    entries.filterIsInstance<MutableMap<String, Any?>>().single { it["modId"] == "minecraft" }["versionRange"] = "[$mc]"
                } }
            }
        }
        runs {
            test {
                workingDirectory.set(testDir)
                val install = tasks.register<Copy>(lowerCamelCaseGradleName("install", feature, "gameTestDistribution")) {
                    from(tasks.named<Jar>("finalJar").flatMap { it.archiveFile }) { rename { "mod-sets.jar" } }
                    if (java == 21) from(configurations.detachedConfiguration(project.dependencies.create("$preloading@jar")))
                    into(testDir.map { it.dir("mods") })
                }
                beforeRun(install.name)
                val outputs = sourceSets.named("${feature}Test").get().output
                val metadataDir = layout.buildDirectory.dir("generated/metadata/$feature/test")
                val roots = files(outputs.classesDirs, outputs.resourcesDir, metadataDir)
                env("MOD_CLASSES", roots.files.joinToString(File.pathSeparator) { "mod_sets_gametest%%${it.absolutePath}" })
                if (java == 21) jvmArguments("-Dneoforge.enabledGameTestNamespaces=mod_sets_gametest")
                else {
                    jvmArguments("-Dmodsets.gametest.minecraft=$mc")
                    args("--tests", "mod_sets_gametest:*", "--report", "results.xml")
                }
            }
        }
    }
    neoforge("version:neoforge:21.1") {
        configureClient("1.21.1", "neoforgeContainer")
        configureNeoGameTests("1.21.1", 21, neoforgeMinecraft211, neoforgeBootstrap211)
    }
    neoforge("version:neoforge:26.1") {
        configureClient("26.1.2", "neoforgeContainer")
        configureNeoGameTests("26.1.2", 25, neoforgeMinecraft261, neoforgeBootstrap261)
    }
    val fabric263 = fabric("version:fabric:26.3") {
        configureClient("26.3")
        configureGameTests("26.3", 25, fabric261)
    }
    neoforge("version:neoforge:26.3") {
        configureClient("26.3")
        configureNeoGameTests("26.3", 25, neoforgeMinecraft261, neoforgeBootstrap261)
    }

    // The 26.x jars share a screen factory. Only the Gui provider needs newer Minecraft APIs.
    val guiOwner = sourceSets.create("guiScreenOwner") {
        kotlin.srcDir("src/minecraft/26.3/main/kotlin")
        compileClasspath = fabric263.sourceSet.compileClasspath + fabric261.sourceSet.output.classesDirs
        bytecode(25)
    }
    listOf(fabric261, neoforgeMinecraft261).forEach { target ->
        tasks.named<Jar>(target.jarTaskName) { from(guiOwner.output) }
    }

    // Version targets run the packaged mod; only production targets contribute to the common API stub.
    val rootCommon = commonTargets.getByName("common")
    targets.filter { it.name.startsWith("version:") }.forEach {
        it.dependsOn.remove(rootCommon)
    }
}

// Exercise the exact production scanner without resolving a Minecraft runtime.
val compileSubfolderModsTest by tasks.registering(JavaCompile::class) {
    source("src/common/common/main/java/settingdust/mod_sets/SubfolderMods.java", "src/standaloneTest/java")
    classpath = files()
    destinationDirectory.set(layout.buildDirectory.dir("classes/subfolderModsTest"))
    options.release.set(17)
}

val subfolderModsTest by tasks.registering(JavaExec::class) {
    group = "verification"
    description = "Check subfolder service discovery and disabled module routing."
    classpath = files(compileSubfolderModsTest.flatMap { it.destinationDirectory })
    mainClass.set("settingdust.mod_sets.SubfolderModsTest")
}

tasks.named("check") { dependsOn(subfolderModsTest) }
