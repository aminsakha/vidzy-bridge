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
    implementation(libs.coil)
    implementation(libs.compose.shimmer)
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
}
