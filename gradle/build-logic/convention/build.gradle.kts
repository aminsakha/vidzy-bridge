import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins { `kotlin-dsl` }

group = "ir.vidzy.gradle"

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
            id = "ir.vidzy.gradle.android.application"
            implementationClass = "ir.vidzy.gradle.plugins.app.ApplicationPlugin"
        }
        register("androidTv") {
            id = "ir.vidzy.gradle.android.tv"
            implementationClass = "ir.vidzy.gradle.plugins.tv.TvPlugin"
        }
        register("androidLibrary") {
            id = "ir.vidzy.gradle.android.library"
            implementationClass = "ir.vidzy.gradle.plugins.LibraryAndroidPlugin"
        }
        register("jvmLibrary") {
            id = "ir.vidzy.gradle.jvm.library"
            implementationClass = "ir.vidzy.gradle.plugins.LibraryJvmPlugin"
        }
        register("spotless") {
            id = "ir.vidzy.gradle.spotless"
            implementationClass = "ir.vidzy.gradle.plugins.SpotlessPlugin"
        }
    }
}
