import ir.kidzyland.gradle.AppVersion

plugins {
    id("ir.kidzyland.gradle.android.library")
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.hilt.android)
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
    implementation(project(":domain"))

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(libs.coroutines.core)

    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.moshi)
    implementation(libs.okhttp.logging)

    implementation(libs.room.runtime)
    ksp(libs.room.compiler)
    implementation(libs.room.ktx)

    implementation(libs.gson)

    implementation(libs.paging.runtime)

    implementation(libs.resumable.upload.java)
    implementation(libs.resumable.upload.android)

    implementation(libs.retrofit.converter.gson)

    constraints {
        val coreVersion = "1.15.0"
        implementation("androidx.core:core:$coreVersion")
        implementation("androidx.core:core-ktx:$coreVersion")
    }
}
