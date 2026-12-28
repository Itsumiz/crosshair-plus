plugins {
    id("net.fabricmc.fabric-loom-remap")
    id("dev.kikugie.stonecutter")
}

extra["cpBuild"] = mapOf(
    "loaderConfiguration" to "modImplementation",
    "fabricApiConfiguration" to "modImplementation",
    "includeMappings" to true,
    "javaRelease" to 21
)

apply(from = rootProject.file("gradle/shared.gradle.kts"))
