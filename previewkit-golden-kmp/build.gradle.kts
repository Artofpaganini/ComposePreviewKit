import com.previewkit.golden.GoldenOutputTask

plugins {
    id("org.jetbrains.kotlin.multiplatform") version "2.4.21"
    id("com.android.kotlin.multiplatform.library") version "9.5.3"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21"
    id("org.jetbrains.compose") version "1.12.2"
    id("com.google.devtools.ksp") version "2.3.14"
    id("io.github.artofpaganini.previewkit")
}

kotlin {
    jvmToolchain(21)

    android {
        namespace = "com.previewkit.goldenkmp"
        compileSdk = 37
        minSdk = 30
    }

    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation("org.jetbrains.compose.runtime:runtime:1.12.2")
            implementation("org.jetbrains.compose.ui:ui-tooling-preview:1.12.2")
        }
        androidMain.dependencies {
            implementation("androidx.annotation:annotation:1.11.0")
        }
    }
}

previewToolkit {
    registry.set("com.previewkit.goldenkmp.GoldenKmpPreviewRegistry")
    defaultBox.set("com.previewkit.goldenkmp.GoldenKmpBox")
}

val goldenGeneratedDir = layout.buildDirectory.dir("previewkit")
val goldenReportDir = layout.buildDirectory.dir("reports/previewkit")
val goldenBaselineDir = layout.projectDirectory.dir("golden")

val goldenCheck = tasks.register<GoldenOutputTask>("goldenCheck") {
    group = "verification"
    description = "Diff PreviewKit plugin published output against golden baselines"
    generatedRoot.set(goldenGeneratedDir)
    reportRoot.set(goldenReportDir)
    goldenRoot.set(goldenBaselineDir)
    updateBaselines.set(false)
    dependsOn("generatePreviews")
}

val goldenUpdate = tasks.register<GoldenOutputTask>("goldenUpdate") {
    group = "verification"
    description = "Refresh golden baselines from PreviewKit plugin published output"
    generatedRoot.set(goldenGeneratedDir)
    reportRoot.set(goldenReportDir)
    goldenRoot.set(goldenBaselineDir)
    updateBaselines.set(true)
    dependsOn("generatePreviews")
}

tasks.named("build") {
    dependsOn(goldenCheck)
}
