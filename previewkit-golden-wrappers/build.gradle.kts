import com.previewkit.golden.GoldenOutputTask

plugins {
    id("com.android.library")
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.previewkit.golden"
    compileSdk = libs.versions.compileSdk.get().toInt()
    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
    }
}

dependencies {
    ksp(project(":previewkit-ksp"))
    ksp(project(":previewkit-golden-provider"))
    implementation(project(":previewkit-annotations"))
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.androidx.annotation)
}

ksp {
    arg("previewkit.enabled", "true")
    arg("previewkit.generate", "FACTORIES_AND_WRAPPERS")
    arg("previewMock.factories", "androidx.compose.ui.unit.Dp:com.previewkit.golden.goldenDp,com.previewkit.golden.GoldenFactoryTone:com.previewkit.golden.goldenFactoryTone")
    arg("previewkit.registry", "com.previewkit.golden.GoldenPreviewRegistry")
}

kotlin {
    jvmToolchain(21)
}

val goldenGeneratedDir = layout.buildDirectory.dir("generated/ksp/debug")
val goldenBaselineDir = layout.projectDirectory.dir("golden")

val goldenCheck = tasks.register<GoldenOutputTask>("goldenCheck") {
    group = "verification"
    description = "Diff KSP generated factory and wrapper output against golden baselines"
    generatedRoot.set(goldenGeneratedDir)
    goldenRoot.set(goldenBaselineDir)
    updateBaselines.set(false)
    dependsOn("kspDebugKotlin")
}

val goldenUpdate = tasks.register<GoldenOutputTask>("goldenUpdate") {
    group = "verification"
    description = "Refresh golden baselines from current KSP generated factory and wrapper output"
    generatedRoot.set(goldenGeneratedDir)
    goldenRoot.set(goldenBaselineDir)
    updateBaselines.set(true)
    dependsOn("kspDebugKotlin")
}

tasks.named("build") {
    dependsOn(goldenCheck)
}
