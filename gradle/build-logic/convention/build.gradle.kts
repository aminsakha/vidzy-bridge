import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins { `kotlin-dsl` }

group = "ir.kidzyland.gradle"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin { compilerOptions { jvmTarget = JvmTarget.JVM_17 } }

dependencies { compileOnly(libs.spotless.gradlePlugin) }

tasks {
    validatePlugins {
        enableStricterValidation = true
        failOnWarning = true
    }
}

gradlePlugin {
    plugins {
        register("spotless") {
            id = "ir.kidzyland.gradle.spotless"
            implementationClass = "ir.kidzyland.gradle.plugins.SpotlessPlugin"
        }
    }
}
