import java.util.Base64

plugins {
    java
}

group = rootProject.group
version = rootProject.version

val geyserApiVersion = "2.11.0"

dependencies {
    compileOnly("org.geysermc.geyser:api:$geyserApiVersion-SNAPSHOT")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

val packStagingDir = layout.buildDirectory.dir("bedrock-pack")
val packOutputDir = layout.buildDirectory.dir("generated-resources")

val prepareBedrockPack = tasks.register<Sync>("prepareBedrockPack") {
    from("src/main/bedrock-pack") {
        exclude("**/*.b64")
    }
    into(packStagingDir)
}

val decodeWagonTexture = tasks.register("decodeWagonTexture") {
    dependsOn(prepareBedrockPack)
    doLast {
        val source = file("src/main/bedrock-pack/textures/entity/real_wagon.png.b64")
        val target = packStagingDir.get().file("textures/entity/real_wagon.png").asFile
        target.parentFile.mkdirs()
        target.writeBytes(Base64.getDecoder().decode(source.readText().trim()))
    }
}

val decodeGrizzlyTexture = tasks.register("decodeGrizzlyTexture") {
    dependsOn(prepareBedrockPack)
    doLast {
        val source = file("src/main/bedrock-pack/textures/entity/grizzly.png.b64")
        val target = packStagingDir.get().file("textures/entity/grizzly.png").asFile
        target.parentFile.mkdirs()
        target.writeBytes(Base64.getDecoder().decode(source.readText().trim()))
    }
}

val packageBedrockPack = tasks.register<Zip>("packageBedrockPack") {
    dependsOn(decodeWagonTexture, decodeGrizzlyTexture)
    from(packStagingDir)
    archiveFileName.set("real-wagon-bedrock.mcpack")
    destinationDirectory.set(packOutputDir)
}

tasks {
    compileJava {
        options.encoding = "UTF-8"
        options.release.set(21)
    }

    processResources {
        dependsOn(packageBedrockPack)
        from(packageBedrockPack) {
            into("")
        }
        filesMatching("extension.yml") {
            expand(
                "id" to "vanillafixes",
                "name" to "VanillaFixesRealWagon",
                "api" to geyserApiVersion,
                "version" to project.version.toString(),
                "author" to "Cescolone"
            )
        }
    }
}
