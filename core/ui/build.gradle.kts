plugins {
    id("ir.kidzyland.gradle.android.library.compose")
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "ir.kidzyland.core.ui"

    buildFeatures { buildConfig = true }
}

dependencies {
    implementation(libs.androidx.runtime)
    implementation(libs.lifecycle.runtime)

    // hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    ksp(libs.hilt.androidx.compiler)

    // coroutine
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    // analytics
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.messaging)
    implementation(libs.install.referrer)
    implementation(libs.adtrace)

    // date and time
    implementation(libs.persian.date)
    implementation(libs.coil3.compose)
}
