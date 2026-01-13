plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.kapt)
}

val buildVersions = rootProject.extra["buildVersions"] as Map<String, Int>

android {
    namespace = "com.tonyodev.fetch2"
    compileSdk = buildVersions.getValue("compileSdk")

    defaultConfig {
        minSdk = buildVersions.getValue("minSdk")
        targetSdk = buildVersions.getValue("targetSdk")
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    sourceSets {
        getByName("main").java.srcDirs("src/main/kotlin")
        getByName("androidTest").java.srcDirs("src/androidTest/kotlin")
    }

    lint {
        abortOnError = false
    }
}

dependencies {
    implementation(libs.kotlin.stdlib)
    implementation(libs.core.ktx)

    implementation(libs.room.runtime)
    kapt(libs.room.compiler)

    api(project(":fetch2core"))
}
