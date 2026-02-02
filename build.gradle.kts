plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "1.9.21"
    id("org.jetbrains.intellij") version "1.17.2"
}

group = "com.artificyal.adonisjs"
version = "1.0.0"

repositories {
    mavenCentral()
}

// Configure Gradle IntelliJ Plugin
intellij {
    version.set("2023.3.3") // Target IDE version
    type.set("IC") // IntelliJ Community Edition

    // Plugin Dependencies. Uses `platformPlugins` property from the Gradle IntelliJ Plugin
    plugins.set(listOf("org.jetbrains.plugins.terminal"))
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    kotlinOptions.jvmTarget = "17"
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

tasks {
    instrumentCode {
        enabled = false
    }

    patchPluginXml {
        sinceBuild.set("233")
        untilBuild.set("253.*")
    }
}
