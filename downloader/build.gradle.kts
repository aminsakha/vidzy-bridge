import ir.vidzy.gradle.SDKVersions

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "ir.vidzy.downloader"
    compileSdk = SDKVersions.COMPILE_SDK

    defaultConfig {
        minSdk = SDKVersions.MIN_SDK

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    flavorDimensions += "version"
    productFlavors {
        create("bazaar") {
            dimension = "version"
            buildConfigField("String", "MARKET_PAGE", "\"bazaar://details?id=ir.vidzy.app\"")
        }
        create("myket") {
            dimension = "version"
            buildConfigField("String", "MARKET_PAGE", "\"myket://details?id=ir.vidzy.app\"")
        }
        create("playstore") {
            dimension = "version"
            buildConfigField("String", "MARKET_PAGE", "\"market://details?id=ir.vidzy.app\"")
        }
        create("direct") {
            dimension = "version"
            buildConfigField(
                "String",
                "MARKET_PAGE",
                "\"https://podspace.pod.ir/api/files/DRTWAIAQC1S9RH8N\"",
            )
        }
        create("tv") {
            dimension = "version"
            buildConfigField("String", "MARKET_PAGE", "\"bazaar://details?id=ir.vidzy.app.tv\"")
        }
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation(project(":data"))
    implementation(project(":domain"))
    implementation(project(":core:ui"))

    implementation(libs.core.ktx)
    implementation(libs.app.compat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // compose
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.animation)
    implementation(libs.lifecycle.runtime)
    implementation(libs.compose.ui.tooling.preview)

    debugImplementation(libs.activity.compose)
    debugImplementation(libs.compose.ui.tooling)

    // media 3 - exo player
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.exoplayer.hls)

    // hilt
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
    kapt(libs.hilt.androidx.compiler)
}
