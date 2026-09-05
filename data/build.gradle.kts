plugins {
    id("ir.vidzy.gradle.android.library")
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "ir.vidzy.data"
    buildFeatures { buildConfig = true }
}

dependencies {
    // Project Modules
    implementation(project(":domain"))
    implementation(project(":core:data"))

    // AndroidX Core & Paging
    implementation(libs.kotlin.stdlib)
    implementation(libs.paging.runtime)

    // Dependency Injection (Hilt)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // Coroutines & Concurrency
    implementation(libs.coroutines.core)

    // Networking & Serialization
    api(libs.bundles.retrofit)
    api(libs.okhttp.logging)

    // Persistence (Room)
    implementation(libs.room.runtime)
    ksp(libs.room.compiler)
    implementation(libs.room.ktx)

    // Firebase & Analytics
    implementation(platform(libs.firebase.bom))
    implementation(libs.bundles.firebase)
    implementation(libs.adtrace)

    // Test
    testImplementation(libs.junit)
}
