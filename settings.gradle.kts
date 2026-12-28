pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.kikugie.dev/releases")
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.9"
}

stonecutter {
    create(rootProject) {
        version("1.21.11", "1.21.11").buildscript("build.remap.gradle.kts")
        version("26.1.2", "26.1.2").buildscript("build.unobf.gradle.kts")
        version("26.3", "26.3").buildscript("build.unobf.gradle.kts")
        vcsVersion = "1.21.11"
    }
}

rootProject.name = "crosshairplus"
