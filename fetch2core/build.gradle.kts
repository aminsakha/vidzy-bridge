plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

val buildVersions = rootProject.extra["build_versions"] as Map<String, Int>

android {
    namespace = "com.tonyodev.fetch2core"
    compileSdk = buildVersions.getValue("compile_sdk")

    defaultConfig {
        minSdk = buildVersions.getValue("min_sdk")
        targetSdk = buildVersions.getValue("target_sdk")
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

    sourceSets {
        getByName("main").java.srcDir("src/main/kotlin")
        getByName("androidTest").java.srcDir("src/androidTest/kotlin")
    }

    lint {
        abortOnError = false
    }
}

dependencies {
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))
    api(libs.kotlin.stdlib)
}
