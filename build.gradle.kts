plugins {
    id("java")
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.21"
}

group = "dev.lumas.prism_mc"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    maven("https://maven.canvasmc.io/releases/")
    maven("https://nexus.prism-mc.org/repository/maven-releases/")
    maven("https://repo.nexomc.com/releases")
    maven("https://jitpack.io")
    maven("https://repo.codemc.io/repository/maven-public/")
}

dependencies {
    paperweight.devBundle("io.canvasmc.canvas", "26.2.build.+")
    compileOnly("org.prism_mc.prism:prism-paper-api:4.4")
    compileOnly("com.nexomc:nexo:1.29.1") { isTransitive = false }
    compileOnly("com.github.Zrips:Jobs:v5.2.6.2") {
        isTransitive = false
    }
    compileOnly("com.ghostchu:quickshop-api:6.2.0.11") {
        isTransitive = false
    }
}
