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
    implementation(libs.activity.ktx)
    implementation(libs.fragment.ktx)

    // Firebase & Analytics
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.messaging)
    implementation(libs.install.referrer)
    implementation(libs.adtrace)

    // UI Components (Legacy View System)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)
    implementation(libs.cardview)
    implementation(libs.recyclerview)
    implementation(libs.viewpager2)
    implementation(libs.otp.view)
    implementation(libs.lottie)
    implementation(libs.yoyo) { artifact { type = "aar" } }
    implementation(libs.yoyo.easing) { artifact { type = "aar" } }
    implementation(libs.blur.view)
    implementation(libs.skeleton)
    implementation(libs.shimmer)

    // Compose (incremental View + Compose interoperability)
    implementation(libs.compose.navigation)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.coil3.compose)

    // Lifecycle & Async
    implementation(libs.lifecycle.runtime)
    ksp(libs.lifecycle.compiler)
    implementation(libs.lifecycle.combine.livedata)
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)
    implementation(libs.coroutines.guava)

    // Dependency Injection
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    ksp(libs.hilt.androidx.compiler)

    // Media & Player
    implementation(libs.bundles.media3)

    // Image Loading
    implementation(libs.glide)
    ksp(libs.glide.compiler)

    // Google Play Services
    implementation(libs.play.services.auth)
    implementation(libs.play.services.ads.identifier)

    // Pagination
    implementation(libs.paging.runtime)

    // Utilities
    implementation(libs.persian.date)
    implementation(libs.weak.handler)

    // Debug Tools
    debugImplementation(libs.kotlinx.collections.immutable)
    debugImplementation(libs.okhttp.logging)
    debugImplementation(libs.gson)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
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