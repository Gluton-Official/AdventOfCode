plugins {
    kotlin("jvm") version "2.5.0-RC2"
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-io-core:0.9.3")
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.8.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    implementation("io.github.cdimascio:dotenv-kotlin:6.5.1")
    val ktorVersion = "3.6.2"
    implementation("io.ktor:ktor-client-core:$ktorVersion")
    implementation("io.ktor:ktor-client-cio:$ktorVersion")
    implementation("com.github.ajalt.mordant:mordant:3.1.1")

    implementation(kotlin("test"))
}

kotlin {
    sourceSets {
        main {
            kotlin.srcDir("src")
            resources.srcDir("../resources")
        }
    }
    compilerOptions {
        freeCompilerArgs.addAll(
            "-Xcompanion-blocks-and-extensions",
            "-Xfull-value-classes",
            "-Xexplicit-context-arguments",
            "-Xcollection-literals",
        )
    }
}

tasks.withType<JavaExec>().configureEach {
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}
