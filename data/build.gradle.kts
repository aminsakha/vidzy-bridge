plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.hilt.android)
}

@Suppress("UNCHECKED_CAST")
val buildVersions = rootProject.extra["build_versions"] as Map<String, Int>

val DEFAULT_QUALITY: String by project
val TESTER_MOBILE_NUMBER: String by project
val TESTER_USER_ID: String by project
val TESTER_USERNAME: String by project
val TESTER_REFRESH_TOKEN: String by project

android {
    namespace = "ir.vidzy.data"
    compileSdk = buildVersions.getValue("compile_sdk")

    defaultConfig {
        minSdk = buildVersions.getValue("min_sdk")
        targetSdk = buildVersions.getValue("target_sdk")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "TESTER_MOBILE_NUMBER", TESTER_MOBILE_NUMBER)
        buildConfigField("String", "TESTER_USER_ID", TESTER_USER_ID)
        buildConfigField("String", "TESTER_USERNAME", TESTER_USERNAME)
        buildConfigField("String", "TESTER_REFRESH_TOKEN", TESTER_REFRESH_TOKEN)
        buildConfigField("String", "DEFAULT_QUALITY", DEFAULT_QUALITY)
    }

    buildTypes {
        getByName("release") {
            // no-op, defined to mirror Groovy structure
        }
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
                "\"https://podspace.pod.ir/api/files/DRTWAIAQC1S9RH8N\""
            )
        }
        create("tv") {
            dimension = "version"
            buildConfigField("String", "MARKET_PAGE", "\"bazaar://details?id=ir.vidzy.app.tv\"")
        }
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":logger"))

    implementation(libs.kotlin.stdlib)

    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)

    implementation(platform(libs.firebase.bom))
    implementation(libs.bundles.firebase)

    implementation(libs.adtrace)

    implementation(libs.coroutines.core)

    api(libs.bundles.retrofit)
    api(libs.okhttp.logging)

    implementation(libs.room.runtime)
    kapt(libs.room.compiler)
    implementation(libs.room.ktx)

    implementation(project(":objectcache"))

    implementation(libs.paging.runtime)
}
