plugins {
    kotlin("jvm")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Read the version from the single source of truth in Main.kt.
val appVersion: String = file("src/main/kotlin/com/example/desktop/Main.kt")
    .readText()
    .lineSequence()
    .first { "APP_VERSION" in it && "const val" in it }
    .substringAfter('"')
    .substringBefore('"')

version = appVersion

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(project(":core"))
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.9.0")
    implementation("com.google.code.gson:gson:2.11.0")

    // JavaFX Media: bundled GStreamer-lite + MP3 decoder, no system codec dependency.
    implementation("org.openjfx:javafx-base:21.0.7:linux")
    implementation("org.openjfx:javafx-graphics:21.0.7:linux")
    implementation("org.openjfx:javafx-media:21.0.7:linux")
}

compose.desktop {
    application {
        mainClass = "com.example.desktop.MainKt"
        jvmArgs += listOf(
            "-Dfile.encoding=UTF-8"
        )
    }
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        freeCompilerArgs.add("-Xjvm-default=all")
    }
}

val appJar = tasks.register<Jar>("appJar") {
    archiveFileName.set("nour-companion.jar")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    manifest {
        attributes(
            "Main-Class" to "com.example.desktop.MainKt",
            "Implementation-Title" to "Nour Companion",
            "Implementation-Version" to appVersion,
            "Enable-Native-Access" to "ALL-UNNAMED"
        )
    }
    from(sourceSets.main.get().output)
}

val stageApp = tasks.register<Sync>("stageApp") {
    dependsOn(appJar)
    from(appJar.flatMap { it.archiveFile })
    from(configurations.runtimeClasspath) {
        into("lib")
        exclude("*-sources.jar", "*-javadoc.jar")
    }
    into(layout.buildDirectory.dir("app"))
}

tasks.build {
    dependsOn(stageApp)
}
