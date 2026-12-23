plugins {
    idea
    java
    id("gg.essential.loom") version "0.10.0.+"
    id("dev.architectury.architectury-pack200") version "0.1.3"
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

val minecraftVersion: String = property("minecraft_version").toString()
val modVersion: String = property("mod_version").toString()
val modCompatibleVersion: String = property("mod_compatible_version").toString()
val voicechatCompatibilityVersion: String = property("voicechat_compatibility_version").toString()
val mavenGroup: String = property("maven_group").toString()
val configbuilderVersion: String = property("configbuilder_version").toString()
val concentusVersion: String = property("concentus_version").toString()
val opus4jVersion: String = property("opus4j_version").toString()
val rnnoise4jVersion: String = property("rnnoise4j_version").toString()
val lame4jVersion: String = property("lame4j_version").toString()
val speex4jVersion: String = property("speex4j_version").toString()

group = mavenGroup
version = modVersion

base {
    archivesName.set("voicechat-forge")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(8))
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

loom {
    launchConfigs {
        "client" {
            property("mixin.debug", "true")
            arg("--tweakClass", "org.spongepowered.asm.launch.MixinTweaker")
        }
    }
    forge {
        pack200Provider.set(dev.architectury.pack200.java.Pack200Adapter())
        mixinConfig("mixins.voicechat.json")
    }
    mixin {
        defaultRefmapName.set("mixins.voicechat.refmap.json")
    }
}

val generatedJavaDir = layout.buildDirectory.dir("generated/java")

val generateJava by tasks.registering(Copy::class) {
    val templateProperties = mapOf(
        "compatibility_version" to voicechatCompatibilityVersion,
        "mod_compatible_version" to modCompatibleVersion,
        "minecraft_version" to minecraftVersion
    )
    inputs.properties(templateProperties)
    from("src/template/java")
    into(generatedJavaDir)
    expand(templateProperties)
}

sourceSets.main {
    java {
        srcDir(generatedJavaDir)
    }
    resources {
        srcDir("../common-resources")
    }
    output.setResourcesDir(sourceSets.main.flatMap { it.java.classesDirectory })
}

repositories {
    mavenCentral()
    maven("https://maven.maxhenkel.de/repository/public")
    maven("https://repo.spongepowered.org/maven/")
    maven("https://maven.architectury.dev/")
}

val shadowImpl: Configuration by configurations.creating {
    configurations.implementation.get().extendsFrom(this)
}

dependencies {
    minecraft("com.mojang:minecraft:1.8.9")
    mappings("de.oceanlabs.mcp:mcp_stable:22-1.8.9")
    forge("net.minecraftforge:forge:1.8.9-11.15.1.2318-1.8.9")

    shadowImpl(project(":api"))
    shadowImpl("org.spongepowered:mixin:0.7.11-SNAPSHOT") {
        isTransitive = false
    }
    annotationProcessor("org.spongepowered:mixin:0.8.5-SNAPSHOT")
    implementation("org.jetbrains:annotations:23.0.0")

    shadowImpl("de.maxhenkel.configbuilder:configbuilder:$configbuilderVersion")
    shadowImpl("org.concentus:Concentus:$concentusVersion")
    shadowImpl("de.maxhenkel.opus4j:opus4j:$opus4jVersion")
    shadowImpl("de.maxhenkel.rnnoise4j:rnnoise4j:$rnnoise4jVersion")
    shadowImpl("de.maxhenkel.lame4j:lame4j:$lame4jVersion")
    shadowImpl("de.maxhenkel.speex4j:speex4j:$speex4jVersion")
}

tasks.withType<JavaCompile>().configureEach {
    dependsOn(generateJava)
    options.encoding = "UTF-8"
}

tasks.named<Jar>("jar") {
    archiveClassifier.set("without-deps")
    destinationDirectory.set(layout.buildDirectory.dir("intermediates"))
    manifest.attributes(
        "FMLCorePluginContainsFMLMod" to "true",
        "ForceLoadAsMod" to "true",
        "TweakClass" to "org.spongepowered.asm.launch.MixinTweaker",
        "MixinConfigs" to "mixins.voicechat.json"
    )
}

tasks.processResources {
    val templateProperties = mapOf(
        "mod_version" to modVersion,
        "api_version" to project(":api").version.toString(),
        "minecraft_version" to minecraftVersion
    )
    inputs.properties(templateProperties)
    filesMatching("mcmod.info") {
        expand(templateProperties)
    }
}

tasks.shadowJar {
    destinationDirectory.set(layout.buildDirectory.dir("intermediates"))
    archiveClassifier.set("non-obfuscated-with-deps")
    configurations = listOf(shadowImpl)
    relocate("org.concentus", "de.maxhenkel.voicechat.concentus")
    exclude("META-INF/versions/**")
    mergeServiceFiles()
    manifest.attributes(
        "FMLCorePluginContainsFMLMod" to "true",
        "ForceLoadAsMod" to "true",
        "TweakClass" to "org.spongepowered.asm.launch.MixinTweaker",
        "MixinConfigs" to "mixins.voicechat.json"
    )
}

val remapJar by tasks.named<net.fabricmc.loom.task.RemapJarTask>("remapJar") {
    archiveClassifier.set("")
    from(tasks.shadowJar)
    input.set(tasks.shadowJar.get().archiveFile)
}

tasks.assemble.configure {
    dependsOn(remapJar)
}
