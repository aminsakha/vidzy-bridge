plugins {
    id("ir.kidzyland.gradle.android.library.compose")
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "ir.kidzyland.core.ui"

    buildFeatures { buildConfig = true }
}

configurations.configureEach {
    resolutionStrategy.force(
        "androidx.compose.material3:material3-android:${libs.versions.composeMaterial3.get()}",
    )
}

dependencies {
    // AndroidX & Lifecycle
    implementation(libs.androidx.runtime)
    implementation(libs.lifecycle.runtime)

    // Dependency Injection
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    ksp(libs.hilt.androidx.compiler)

    // Coroutines
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    // Analytics & Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.messaging)
    implementation(libs.install.referrer)
    implementation(libs.adtrace)

    // Date & Time
    implementation(libs.persian.date)

    // Image Loading
    implementation(libs.coil3.compose)

    // Design System
    implementation(libs.compose.shimmer)
    implementation(libs.compose.pager.indicator)
}
