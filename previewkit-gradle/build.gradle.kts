import com.vanniktech.maven.publish.GradlePlugin
import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.SourcesJar
import org.gradle.api.tasks.testing.logging.TestLogEvent
import org.gradle.api.publish.maven.tasks.PublishToMavenRepository
import org.gradle.plugins.signing.Sign

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.maven.publish)
    `java-gradle-plugin`
}

// PreviewKit Maven Central publication setup (shared boilerplate)
val POM_URL = "https://github.com/ArtofPaganini/ComposePreviewKit"
val POM_SCM_CONNECTION = "scm:git:github.com/ArtofPaganini/ComposePreviewKit.git"
val POM_SCM_URL = "https://github.com/ArtofPaganini/ComposePreviewKit/tree/master"
val LICENSE_NAME = "Apache-2.0"
val LICENSE_URL = "https://www.apache.org/licenses/LICENSE-2.0"
val DEVELOPER_ID = "artofpaganini"
val DEVELOPER_NAME = "Viktar Dabrou"

val kotlinVersion = libs.versions.kotlin.get()
val kspVersion = libs.versions.ksp.get()

dependencies {
    compileOnly("org.jetbrains.kotlin:kotlin-gradle-plugin:$kotlinVersion")
    implementation("com.google.devtools.ksp:symbol-processing-gradle-plugin:$kspVersion")
    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation(gradleTestKit())
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    systemProperty("previewkit.engineRoot", rootDir.absolutePath)
    testLogging {
        events(TestLogEvent.PASSED, TestLogEvent.FAILED, TestLogEvent.SKIPPED)
    }
}

gradlePlugin {
    plugins {
        create("previewkit") {
            id = "io.github.artofpaganini.previewkit"
            implementationClass = "com.previewkit.gradle.PreviewKitPlugin"
        }
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

tasks.named<ProcessResources>("processResources") {
    val expanded = mapOf("previewkitVersion" to version.toString())
    inputs.properties(expanded)
    filesMatching("previewkit-plugin.properties") {
        expand(expanded)
    }
}

kotlin {
    jvmToolchain(21)
}

mavenPublishing {
    configure(GradlePlugin(javadocJar = JavadocJar.Empty(), sourcesJar = SourcesJar.Sources()))
    coordinates("io.github.artofpaganini", "previewkit-gradle", version.toString())
    publishToMavenCentral(automaticRelease = true)
    pom {
        name = "PreviewKit Gradle Plugin"
        description = "Gradle plugin wiring PreviewKit KSP generation into a module"
        inceptionYear = "2026"
        url = POM_URL
        licenses {
            license {
                name = LICENSE_NAME
                url = LICENSE_URL
                distribution = "repo"
            }
        }
        developers {
            developer {
                id = DEVELOPER_ID
                name = DEVELOPER_NAME
            }
        }
        scm {
            url = POM_URL
            connection = POM_SCM_CONNECTION
            developerConnection = POM_SCM_CONNECTION
        }
    }
}

tasks.withType<PublishToMavenRepository>().configureEach {
    dependsOn(tasks.withType<Sign>())
}
