plugins {
    id("ir.vidzy.gradle.android.tv")
    alias(libs.plugins.google.services)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.compose.compiler)
}

// apk, aab name
base.archivesName.set("${android.defaultConfig.versionName}_${android.defaultConfig.versionCode}")

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    // Project Modules
    implementation(project(":core:ui"))
    implementation(project(":domain"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    debugImplementation(libs.androidx.ui.tooling)
    runtimeOnly(project(":data"))
    implementation(project(":downloader"))

    // AndroidX Core & UI
    implementation(libs.core.ktx)
    implementation(libs.app.compat)
    implementation(libs.material)

    // Jetpack Compose
    implementation(libs.androidx.compose.tv.foundation)
    implementation(libs.androidx.material3.tv)
    implementation(libs.androidx.material3.android)
    implementation(libs.androidx.compose.animation.core)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)

    // Dependency Injection (Hilt)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    ksp(libs.hilt.androidx.compiler)

    // Coroutines & Concurrency
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)
    implementation(libs.kotlinx.collections.immutable)

    // Networking & Serialization
    implementation(libs.gson)

    // Media & Imaging
    implementation(libs.coil)
    implementation(libs.coil.net)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.exoplayer.hls)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.messaging)
    implementation(libs.play.services.auth)

    // UI Widgets & Animations
    implementation(libs.lottie.compose)
    implementation(libs.compose.shimmer)
    implementation(libs.dotsindicator)
    implementation(libs.paging.compose)

    // Utilities
    implementation(libs.dexter)
    implementation(libs.qrose)
    implementation(libs.qrose.oned)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.test.manifest)
}
android {
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
}

// Custom APK naming
androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            val versionName = output.versionName.orNull ?: variant.name
            val versionCode = output.versionCode.orNull ?: 0
            // CI only: ".<ref-slug>" so APKs from different branches/tags are told apart.
            val refSlug = System.getenv("CI_COMMIT_REF_SLUG")?.let { ".$it" } ?: ""
            output.outputFileName.set("${versionName}_${versionCode}${refSlug}.apk")
        }
    }
}