import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.bundling.AbstractArchiveTask
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.language.jvm.tasks.ProcessResources

val mcVersion = property("minecraft_version").toString()
val modVersion = property("mod_version").toString()
val mavenGroup = property("maven_group").toString()
val archivesBaseName = property("archives_base_name").toString()
val minecraftDependency = property("minecraft_dependency").toString()
val loaderVersion = property("loader_version").toString()
val fabricVersion = property("fabric_version").toString()

version = "$modVersion+mc$mcVersion"
group = mavenGroup

tasks.withType(AbstractArchiveTask::class.java).configureEach {
    archiveBaseName.set(archivesBaseName)
}

repositories {
    maven("https://maven.fabricmc.net/") { name = "Fabric" }
    mavenCentral()
}

val cpBuild = (extra["cpBuild"] as Map<*, *>).mapKeys { it.key.toString() }
fun cfg(key: String): String = cpBuild[key]?.toString() ?: error("Missing cpBuild['$key']")
fun cfgBool(key: String): Boolean = cpBuild[key]?.toString()?.toBooleanStrictOrNull() ?: error("Missing cpBuild['$key']")

val loomExtension = extensions.getByName("loom")
fun invokeNoArg(target: Any, name: String): Any? {
    val method = target.javaClass.methods.firstOrNull { it.name == name && it.parameterCount == 0 } ?: return null
    return method.invoke(target)
}

val javaReleaseVersion = (findProperty("java_release_version")?.toString() ?: cfg("javaRelease")).toInt()
val javaToolchainVersion = (findProperty("java_toolchain_version")?.toString() ?: "25").toInt()

val sourceSets = extensions.getByType(SourceSetContainer::class.java)
val modmenuStub = sourceSets.create("modmenuStub") {
    java.srcDir(rootProject.file("stubs/modmenu/java"))
}

dependencies {
    add("minecraft", "com.mojang:minecraft:$mcVersion")
    if (cfgBool("includeMappings")) {
        val officialMappings = invokeNoArg(loomExtension, "officialMojangMappings")
        if (officialMappings != null) {
            add("mappings", officialMappings)
        }
    }
    add(cfg("loaderConfiguration"), "net.fabricmc:fabric-loader:$loaderVersion")
    add(cfg("fabricApiConfiguration"), "net.fabricmc.fabric-api:fabric-api:$fabricVersion")
}

modmenuStub.compileClasspath += configurations.getByName("compileClasspath")

tasks.named<JavaCompile>("compileJava") {
    dependsOn(tasks.named("compileModmenuStubJava"))
    classpath += modmenuStub.output
}

tasks.withType(JavaCompile::class.java).configureEach {
    options.release.set(javaReleaseVersion)
    options.encoding = "UTF-8"
}

extensions.configure(JavaPluginExtension::class.java) {
    withSourcesJar()
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(javaToolchainVersion))
    }
    sourceCompatibility = JavaVersion.toVersion(javaReleaseVersion)
    targetCompatibility = JavaVersion.toVersion(javaReleaseVersion)
}

tasks.named<ProcessResources>("processResources") {
    val mixinCompat = "JAVA_$javaReleaseVersion"
    inputs.property("version", project.version.toString())
    inputs.property("minecraft_dependency", minecraftDependency)
    inputs.property("loader_version", loaderVersion)
    inputs.property("java_version", javaReleaseVersion.toString())
    inputs.property("mixin_compat", mixinCompat)

    filesMatching("fabric.mod.json") {
        expand(
            "version" to project.version.toString(),
            "minecraft_dependency" to minecraftDependency,
            "loader_version" to loaderVersion,
            "java_version" to javaReleaseVersion.toString()
        )
    }
    filesMatching("crosshairplus.mixins.json") {
        expand("mixin_compat" to mixinCompat)
    }
}

tasks.named<org.gradle.jvm.tasks.Jar>("jar") {
    from(rootProject.file("LICENSE")) {
        rename { "${it}_$archivesBaseName" }
    }
}
