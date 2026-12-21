@file:Suppress("UnstableApiUsage")

plugins {
    id("com.android.library") version "9.5.3"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21"
    id("io.github.artofpaganini.previewkit")
}

android {
    namespace = "com.previewkit.sample.android"
    compileSdk = 37
    defaultConfig {
        minSdk = 30
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.08.00"))
    implementation("androidx.compose.runtime:runtime")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.annotation:annotation:1.11.0")
}

previewToolkit {
    enabled.set(true)
    mockProviders(":provider")
    kspArg("previewkit.registry", "com.previewkit.sample.android.SampleAndroidPreviewRegistry")
}

tasks.configureEach {
    if (name.startsWith("lint")) enabled = false
}

val checkNoComposeMultiplatformDependencies = tasks.register("checkNoComposeMultiplatformDependencies") {
    group = "verification"
    description = "Fail when Compose Multiplatform artifacts leak into the Android-only sample runtime classpath"
    doLast {
        val runtimeClasspath = configurations.getByName("debugRuntimeClasspath")
        val coordinates = runtimeClasspath.incoming.resolutionResult.allComponents
            .mapNotNull { component -> component.moduleVersion?.let { version -> "${version.group}:${version.name}" } }
            .sorted()
        println("debugRuntimeClasspath (${coordinates.size} artifact(s)):")
        coordinates.forEach { artifact -> println("  $artifact") }
        val violations = coordinates.filter { artifact -> artifact.startsWith("org.jetbrains.compose") }
        if (violations.isNotEmpty()) {
            throw GradleException(
                "Compose Multiplatform artifacts found on debugRuntimeClasspath: " + violations.joinToString(separator = ", "),
            )
        }
        println("PreviewKit android-only sample: no Compose Multiplatform artifacts on debugRuntimeClasspath")
    }
}

tasks.named("check") {
    dependsOn(checkNoComposeMultiplatformDependencies)
}
