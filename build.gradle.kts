import org.gradle.api.artifacts.dsl.RepositoryHandler
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.kapt) apply false
    alias(libs.plugins.kotlin.parcelize) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.hilt.android) apply false
}

extra["build_versions"] = mapOf(
    "min_sdk" to 21,
    "compile_sdk" to 36,
    "target_sdk" to 36
)

fun RepositoryHandler.addRepos() {
    maven { url = uri("https://maven.myket.ir") }
    google()
    mavenCentral()
    maven { url = uri("https://jitpack.io") }
}

allprojects {
    repositories {
        addRepos()
    }
}

subprojects {
    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }
}
