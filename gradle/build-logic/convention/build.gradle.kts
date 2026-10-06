import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins { `kotlin-dsl` }

group = "ir.vidzy.gradle"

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
        register("androidApplication") {
            id = "ir.vidzy.gradle.android.application"
            implementationClass = "ir.vidzy.gradle.plugins.app.ApplicationPlugin"
        }
        register("androidApplicationCompose") {
            id = "ir.vidzy.gradle.android.application.compose"
            implementationClass = "ir.vidzy.gradle.plugins.app.ApplicationComposePlugin"
        }
        register("androidTv") {
            id = "ir.vidzy.gradle.android.tv"
            implementationClass = "ir.vidzy.gradle.plugins.tv.TvPlugin"
        }
        register("androidLibrary") {
            id = "ir.vidzy.gradle.android.library"
            implementationClass = "ir.vidzy.gradle.plugins.LibraryAndroidPlugin"
        }
        register("androidLibraryCompose") {
            id = "ir.vidzy.gradle.android.library.compose"
            implementationClass = "ir.vidzy.gradle.plugins.LibraryAndroidComposePlugin"
        }
        register("jvmLibrary") {
            id = "ir.vidzy.gradle.jvm.library"
            implementationClass = "ir.vidzy.gradle.plugins.LibraryJvmPlugin"
        }
        register("androidHilt") {
            id = "ir.vidzy.gradle.android.hilt"
            implementationClass = "ir.vidzy.gradle.plugins.HiltPlugin"
        }
    }
}
