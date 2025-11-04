import java.text.SimpleDateFormat
import java.util.*

var envVersion: String = System.getenv("VERSION") ?: "0.0.1"
if (envVersion.startsWith("v"))
    envVersion = envVersion.trimStart('v')

plugins {
    id("idea")
    id("java")
    id("maven-publish")

    alias(neoforged.plugins.moddev)
}

base {
    archivesName = "spatial"
    group = "dev.compactmods"
    version = envVersion
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

neoForge {
    version = neoforged.versions.neoforge.get()

    unitTest {
        enable()
    }

    mods.register("spatial") {
        this.modSourceSets.add(sourceSets.main.get())
        this.modSourceSets.add(sourceSets.test.get())
    }

    runs.register("gameTestServer") {
        this.type = "gameTestServer"
        gameDirectory.set(file("runs/gametest"))

        systemProperty("neoforge.enabledGameTestNamespaces", "spatial")

        this.sourceSet = sourceSets.test.get()
    }
}

dependencies {
    testImplementation(neoforged.testframework)

    testImplementation("org.junit.jupiter:junit-jupiter:5.11.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.withType<ProcessResources>().configureEach {
    val replaceProperties: Map<String, Any> = mapOf(
        "minecraft_version" to mojang.versions.minecraft.get(),
        "neo_version_range" to neoforged.versions.neoforgeRange.get(),
        "minecraft_version_range" to mojang.versions.minecraftRange.get(),
        "loader_version_range" to "[1,)"
    )

    inputs.properties(replaceProperties)
    filesMatching("META-INF/neoforge.mods.toml") {
        expand(replaceProperties)
    }
}

tasks.withType<Jar> {
    val gitVersion = providers.exec {
        commandLine("git", "rev-parse", "HEAD")
    }.standardOutput.asText.get()

    manifest {
        val now = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ").format(Date())
        attributes(
            mapOf(
                "Automatic-Module-Name" to "spatial",
                "Specification-Title" to "Spatial",
                "Specification-Version" to "1", // We are version 1 of ourselves
                "Implementation-Title" to "Spatial",
                "Implementation-Timestamp" to now,
                "FMLModType" to "GAMELIBRARY",
                "Minecraft-Version" to mojang.versions.minecraft.get(),
                "Commit-Hash" to gitVersion
            )
        )
    }
}

val PACKAGES_URL = System.getenv("GH_PKG_URL") ?: "https://maven.pkg.github.com/compactmods/spatial"
publishing {
    publications.register<MavenPublication>("spatial") {
        from(components.getByName("java"))
    }

    repositories {
        // GitHub Packages
        maven(PACKAGES_URL) {
            name = "GitHubPackages"
            credentials {
                username = System.getenv("GITHUB_ACTOR")
                password = System.getenv("GITHUB_TOKEN")
            }
        }
    }
}