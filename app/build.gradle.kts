plugins {
    id("ir.kidzyland.gradle.android.application")
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.google.services)
    alias(libs.plugins.ksp)
}

android {
    namespace = "ir.kidzyland.story"

    defaultConfig {
        applicationId = "ir.kidzyland.story"
    }
}

// apk, aab name
base.archivesName.set("${android.defaultConfig.versionName}_${android.defaultConfig.versionCode}")

dependencies {
    // Project Modules
    implementation(project(":core:ui"))
    implementation(project(":data"))
    implementation(project(":domain"))

    // Kotlin & Core
    implementation(libs.kotlin.stdlib)
    implementation(libs.core.ktx)

    // Firebase & Analytics
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.messaging)
    implementation(libs.install.referrer)
    implementation(libs.adtrace)

    // Async
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    // Dependency Injection
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    ksp(libs.hilt.androidx.compiler)

    // Media & Player
    implementation(libs.bundles.media3)

}

// Custom APK naming
androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            val versionName = output.versionName.orNull ?: variant.name
            val versionCode = output.versionCode.orNull ?: 0
            output.outputFileName.set("${versionName}_${versionCode}.apk")
        }
    }
}
