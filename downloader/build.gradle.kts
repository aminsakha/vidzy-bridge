plugins {
    id("ir.vidzy.gradle.android.library")
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "ir.vidzy.downloader"
    buildFeatures { buildConfig = true }
    defaultConfig { consumerProguardFiles("consumer-rules.pro") }
}

dependencies {
    // Project Modules
    implementation(project(":domain"))
    implementation(project(":core:ui"))

    // AndroidX Core & UI
    implementation(libs.core.ktx)
    implementation(libs.app.compat)
    implementation(libs.material)

    // Dependency Injection (Hilt)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    ksp(libs.hilt.androidx.compiler)

    // Media 3 - Exo Player
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.exoplayer.hls)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
