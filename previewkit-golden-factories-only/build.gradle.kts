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

kotlin {
    jvmToolchain(21)

    sourceSets {
        main {
            kotlin.srcDir(layout.projectDirectory.dir("../previewkit-golden-factories/src/main/kotlin"))
        }
    }
}

ksp {
    arg("previewkit.enabled", "true")
    arg("previewkit.generate", "FACTORIES_ONLY")
    arg("previewMock.factories", "androidx.compose.ui.unit.Dp:com.previewkit.golden.goldenDp,com.previewkit.golden.GoldenFactoryTone:com.previewkit.golden.goldenFactoryTone")
}

val goldenGeneratedDir = layout.buildDirectory.dir("generated/ksp/main")
val goldenBaselineDir = layout.projectDirectory.dir("golden")

val goldenCheck = tasks.register<GoldenOutputTask>("goldenCheck") {
    group = "verification"
    description = "Diff KSP generated FACTORIES_ONLY output against golden baselines"
    generatedRoot.set(goldenGeneratedDir)
    goldenRoot.set(goldenBaselineDir)
    updateBaselines.set(false)
    dependsOn("kspKotlin")
}

val goldenUpdate = tasks.register<GoldenOutputTask>("goldenUpdate") {
    group = "verification"
    description = "Refresh FACTORIES_ONLY golden baselines from current KSP generated output"
    generatedRoot.set(goldenGeneratedDir)
    goldenRoot.set(goldenBaselineDir)
    updateBaselines.set(true)
    dependsOn("kspKotlin")
}

tasks.named("build") {
    dependsOn(goldenCheck)
}
