plugins {
    java
    id("gg.essential.loom") version "0.10.0.+"
    id("dev.architectury.architectury-pack200") version "0.1.3"
}

group = "com.ghostsoul"
version = "1.0"

java { toolchain.languageVersion.set(JavaLanguageVersion.of(8)) }

loom {
    forge { pack200Provider.set(dev.architectury.pack200.java.Pack200Adapter()) }
}

repositories { mavenCentral() }

dependencies {
    minecraft("com.mojang:minecraft:1.8.9")
    mappings("de.oceanlabs.mcp:mcp_stable:22-1.8.9")
    forge("net.minecraftforge:forge:1.8.9-11.15.1.2318-1.8.9")
}

sourceSets.main { output.setResourcesDir(sourceSets.main.flatMap { it.java.classesDirectory }) }

tasks.withType(JavaCompile::class) { options.encoding = "UTF-8" }

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("mcmod.info") { expand("version" to project.version) }
}

tasks.jar {
    archiveClassifier.set("dev")
    destinationDirectory.set(layout.buildDirectory.dir("intermediates"))
}

val remapJar by tasks.named<net.fabricmc.loom.task.RemapJarTask>("remapJar") {
    archiveClassifier.set("")
    input.set(tasks.jar.get().archiveFile)
}

tasks.assemble.get().dependsOn(tasks.remapJar)
