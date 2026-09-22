import ir.kidzyland.gradle.AppVersion

plugins {
    id("ir.kidzyland.gradle.android.library")
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "ir.kidzyland.data"

    defaultConfig {
        buildConfigField("String", "VERSION_NAME", "\"${AppVersion.versionName}\"")
        buildConfigField("String", "AUTH_KEY", project.property("AUTH_KEY") as String)
        buildConfigField("String", "AUTH_VALUE", project.property("AUTH_VALUE") as String)
    }

    buildFeatures {
        buildConfig = true
        resValues = true
    }
}

dependencies {
    // Project Modules
    implementation(project(":domain"))

    // Dependency Injection
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // Async
    implementation(libs.coroutines.core)

    // Networking
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.moshi)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)
    implementation(libs.gson)

    // Database
    implementation(libs.room.runtime)
    ksp(libs.room.compiler)
    implementation(libs.room.ktx)

    // Pagination
    implementation(libs.paging.runtime)

    // Testing
    testImplementation(libs.junit)

    // Upload
    implementation(libs.resumable.upload.java)
    implementation(libs.resumable.upload.android)

    constraints {
        val coreVersion = "1.15.0"
        implementation("androidx.core:core:$coreVersion")
        implementation("androidx.core:core-ktx:$coreVersion")
    }
}
