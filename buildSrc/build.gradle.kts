import java.util.Properties

plugins {
    `kotlin-dsl`
}

repositories {
    maven("https://settingdust-maven.web.app/maven/")
    gradlePluginPortal()
    mavenCentral()
    maven("https://maven.msrandom.net/repository/cloche")
}

kotlin {
    jvmToolchain(25)
}

val checkoutClasspath = providers.gradleProperty("clocheClasspathMetadata")
sourceSets.main { java.srcDir("src/checkout/java") }

dependencies {
    if (checkoutClasspath.isPresent) {
        val metadata = Properties().apply { file(checkoutClasspath.get()).inputStream().use { load(it) } }
        implementation(files(requireNotNull(metadata.getProperty("implementation-classpath")).split(File.pathSeparator)))
    } else {
        implementation("earth.terrarium:cloche:0.2.14+terrarium.0.19.16")
        implementation("net.msrandom:minecraft-codev-core:0.1.3+terrarium.0.7.4")
        implementation("net.msrandom:minecraft-codev-fabric:0.1.8+terrarium.0.7.2")
        implementation("net.msrandom:minecraft-codev-forge:0.1.9+terrarium.0.9.2")
        implementation("net.msrandom:minecraft-codev-includes:0.1.3+terrarium.0.6.5")
        implementation("net.msrandom:minecraft-codev-runs:0.1.3+terrarium.0.7.2")
    }
    implementation(gradleApi())
    implementation("com.google.code.gson:gson:2.15.0")
    implementation("com.gradleup.shadow:shadow-gradle-plugin:9.6.1")
    implementation("com.palantir.git-version:com.palantir.git-version.gradle.plugin:5.2.0")

    // Build logic compiles with Gradle’s embedded Kotlin; the mod build uses its own compiler.
    val modKotlin = "2.5.0"
    runtimeOnly("org.jetbrains.kotlin:kotlin-gradle-plugin:$modKotlin")
    runtimeOnly("org.jetbrains.kotlin:kotlin-serialization:$modKotlin")
}
