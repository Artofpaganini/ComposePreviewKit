plugins {
    id("org.jetbrains.kotlin.multiplatform") version "2.4.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21"
    id("org.jetbrains.compose") version "1.12.2"
    id("io.github.artofpaganini.previewkit")
}

kotlin {
    jvmToolchain(21)

    jvm()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation("org.jetbrains.compose.runtime:runtime:1.12.2")
            implementation("org.jetbrains.compose.ui:ui-tooling-preview:1.12.2")
        }
    }
}

previewToolkit {
    enabled.set(true)
    defaultBox.set("com.previewkit.sample.SampleBox")
    kspArg("previewkit.registry", "com.previewkit.sample.SamplePreviewRegistry")
}
