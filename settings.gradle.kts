// #region Plugin Management

pluginManagement {
    repositories {
        maven("https://settingdust-maven.web.app/maven/")
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.msrandom.net/repository/cloche")
    }
}

// #endregion

// #region Project Settings

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "ModSets"

// #endregion