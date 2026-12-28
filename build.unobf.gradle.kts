plugins {
    id("net.fabricmc.fabric-loom")
    id("dev.kikugie.stonecutter")
}

extra["cpBuild"] = mapOf(
    "loaderConfiguration" to "implementation",
    "fabricApiConfiguration" to "implementation",
    "includeMappings" to false,
    "javaRelease" to 25
)

apply(from = rootProject.file("gradle/shared.gradle.kts"))
