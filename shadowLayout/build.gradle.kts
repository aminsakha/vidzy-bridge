plugins {
    alias(libs.plugins.android.library)
}

val buildVersions = rootProject.extra["buildVersions"] as Map<String, Int>

version = "1.0.2"

android {
    namespace = "com.gigamole.library"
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

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))
    implementation(libs.appcompat)
}
