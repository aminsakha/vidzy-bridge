plugins {
    id("ir.vidzy.gradle.android.library.compose")
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "ir.kidzyland.core.ui"

    buildFeatures { buildConfig = true }

    defaultConfig { consumerProguardFiles("consumer-rules.pro") }
}

dependencies {
    // AndroidX & Lifecycle
    implementation(libs.lifecycle.runtime)

    // Jetpack Compose
    implementation(libs.compose.shimmer)

    // Dependency Injection (Hilt)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    ksp(libs.hilt.androidx.compiler)

    // Coroutines & Concurrency
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    // Media & Imaging
    implementation(libs.coil)

    // Firebase & Analytics
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.messaging)
    implementation(libs.install.referrer)
    implementation(libs.adtrace)

    // Utilities
    implementation(libs.persian.date)
}
