import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins { `kotlin-dsl` }

group = "ir.kidzyland.gradle"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin { compilerOptions { jvmTarget = JvmTarget.JVM_17 } }

dependencies {
    implementation(libs.android.gradlePlugin)
    implementation(libs.kotlin.gradlePlugin)
    implementation(libs.compose.gradlePlugin)
}

tasks {
    validatePlugins {
        enableStricterValidation = true
        failOnWarning = true
    }
}

gradlePlugin {
    plugins {
        register("androidApplicationCompose") {
            id = "ir.kidzyland.gradle.android.application.compose"
            implementationClass = "ir.kidzyland.gradle.plugins.ApplicationComposePlugin"
        }
        register("androidApplication") {
            id = "ir.kidzyland.gradle.android.application"
            implementationClass = "ir.kidzyland.gradle.plugins.ApplicationPlugin"
        }
        register("androidLibraryCompose") {
            id = "ir.kidzyland.gradle.android.library.compose"
            implementationClass = "ir.kidzyland.gradle.plugins.LibraryAndroidComposePlugin"
        }
        register("androidLibrary") {
            id = "ir.kidzyland.gradle.android.library"
            implementationClass = "ir.kidzyland.gradle.plugins.LibraryAndroidPlugin"
        }
        register("jvmLibrary") {
            id = "ir.kidzyland.gradle.jvm.library"
            implementationClass = "ir.kidzyland.gradle.plugins.LibraryJvmPlugin"
        }
    }
}
