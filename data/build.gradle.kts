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
    implementation(project(":domain"))
    implementation(libs.kotlin.stdlib)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(platform(libs.firebase.bom))
    implementation(libs.bundles.firebase)

    implementation(libs.adtrace)

    implementation(libs.coroutines.core)

    api(libs.bundles.retrofit)
    api(libs.okhttp.logging)

    implementation(libs.room.runtime)
    ksp(libs.room.compiler)
    implementation(libs.room.ktx)

    implementation(libs.paging.runtime)
}
