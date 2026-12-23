plugins {
    `kotlin-dsl`
}

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(21)
}

sourceSets {
    main {
        kotlin {
            srcDir("../../buildSrc/src/main/kotlin/com/previewkit/golden")
        }
    }
}
