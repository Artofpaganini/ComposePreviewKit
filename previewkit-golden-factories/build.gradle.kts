import com.previewkit.golden.GoldenOutputTask

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.ksp)
}

dependencies {
    ksp(project(":previewkit-ksp"))
    ksp(project(":previewkit-golden-provider"))
    implementation(project(":previewkit-annotations"))
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.androidx.annotation)
}

ksp {
    arg("previewkit.enabled", "true")
    arg("previewMock.factories", "androidx.compose.ui.unit.Dp:com.previewkit.golden.goldenDp,com.previewkit.golden.GoldenFactoryTone:com.previewkit.golden.goldenFactoryTone")
}

kotlin {
    jvmToolchain(21)
}

val goldenGeneratedDir = layout.buildDirectory.dir("generated/ksp/main")
val goldenBaselineDir = layout.projectDirectory.dir("golden")

val goldenCheck = tasks.register<GoldenOutputTask>("goldenCheck") {
    group = "verification"
    description = "Diff KSP generated factory output against golden baselines"
    generatedRoot.set(goldenGeneratedDir)
    goldenRoot.set(goldenBaselineDir)
    updateBaselines.set(false)
    dependsOn("kspKotlin")
}

val goldenUpdate = tasks.register<GoldenOutputTask>("goldenUpdate") {
    group = "verification"
    description = "Refresh golden baselines from current KSP generated factory output"
    generatedRoot.set(goldenGeneratedDir)
    goldenRoot.set(goldenBaselineDir)
    updateBaselines.set(true)
    dependsOn("kspKotlin")
}

tasks.named("build") {
    dependsOn(goldenCheck)
}

