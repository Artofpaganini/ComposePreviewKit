@file:Suppress("UnstableApiUsage")

rootProject.name = "previewkit"

// Android SDK location: set sdk.dir in local.properties or ANDROID_HOME (CI runners have it preinstalled).

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    }
}

include(":previewkit-annotations")
include(":previewkit-config-api")
include(":previewkit-ksp")
include(":previewkit-gradle")
include(":previewkit-golden-provider")
include(":previewkit-golden-factories")
include(":previewkit-golden-factories-only")
include(":previewkit-golden-wrappers")
includeBuild("previewkit-golden-kmp")
val ideaExcluded = gradle.parent != null ||
    (System.getenv("CI") != null && System.getenv("PREVIEWKIT_RELEASE") != "true")
if (!ideaExcluded) {
    include(":previewkit-idea")
}
