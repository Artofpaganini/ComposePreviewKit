plugins {
    id("org.jetbrains.kotlin.jvm") version "2.4.21"
}

dependencies {
    implementation("io.github.artofpaganini:previewkit-config-api:0.1.8")
    implementation("com.squareup:kotlinpoet:2.4.0")
}

kotlin {
    jvmToolchain(21)
}
