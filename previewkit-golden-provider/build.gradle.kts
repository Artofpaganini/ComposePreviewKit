plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(project(":previewkit-config-api"))
    implementation(libs.kotlinpoet)
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

kotlin {
    jvmToolchain(21)
}
