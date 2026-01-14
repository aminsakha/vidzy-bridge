plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.hilt.android)
}

val buildVersions = rootProject.extra["buildVersions"] as Map<String, Int>

android {
    namespace = "ir.kidzyland.data"
    compileSdk = buildVersions.getValue("compileSdk")

    defaultConfig {
        minSdk = buildVersions.getValue("minSdk")
        targetSdk = buildVersions.getValue("targetSdk")

        buildConfigField("String", "AUTH_KEY", project.property("AUTH_KEY") as String)
        buildConfigField("String", "AUTH_VALUE", project.property("AUTH_VALUE") as String)
    }

    flavorDimensions += "version"
    productFlavors {
        create("bazaar") {
            dimension = "version"
        }
        create("myket") {
            dimension = "version"
        }
        create("podbox") {
            dimension = "version"
        }
        create("playstore") {
            dimension = "version"
        }
        create("direct") {
            dimension = "version"
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    api(project(":domain"))
    api(project(":connectivitymanager"))

    implementation(libs.kotlin.stdlib)
    implementation(libs.adtrace)

    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.messaging)

    implementation(libs.coroutines.core)

    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.moshi)
    implementation(libs.okhttp.logging)

    implementation(libs.eventbus)

    implementation(libs.room.runtime)
    kapt(libs.room.compiler)
    implementation(libs.room.ktx)

    implementation(libs.gson)

    implementation(libs.paging.runtime)

    api(libs.resumable.upload.java)
    api(libs.resumable.upload.android)
}
