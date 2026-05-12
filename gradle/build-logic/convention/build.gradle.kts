import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins { `kotlin-dsl` }

group = "ir.kidzyland.gradle"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin { compilerOptions { jvmTarget = JvmTarget.JVM_17 } }

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.spotless.gradlePlugin)
}

tasks {
    validatePlugins {
        enableStricterValidation = true
        failOnWarning = true
    }
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "ir.kidzyland.gradle.android.application"
            implementationClass = "ir.kidzyland.gradle.plugins.ApplicationPlugin"
        }
        register("androidLibrary") {
            id = "ir.kidzyland.gradle.android.library"
            implementationClass = "ir.kidzyland.gradle.plugins.LibraryAndroidPlugin"
        }
        register("jvmLibrary") {
            id = "ir.kidzyland.gradle.jvm.library"
            implementationClass = "ir.kidzyland.gradle.plugins.LibraryJvmPlugin"
        }
        register("spotless") {
            id = "ir.kidzyland.gradle.spotless"
            implementationClass = "ir.kidzyland.gradle.plugins.SpotlessPlugin"
        }
    }
}
