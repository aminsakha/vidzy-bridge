plugins {
    alias(libs.plugins.android.library)
}

version = "1.0.2"

val buildVersions = rootProject.extra["build_versions"] as Map<String, Int>

android {
    namespace = "com.gigamole.library"
    compileSdk = buildVersions.getValue("compile_sdk")

    defaultConfig {
        minSdk = buildVersions.getValue("min_sdk")
        targetSdk = buildVersions.getValue("target_sdk")
    }

    buildTypes {
        getByName("release") {
            // no additional config
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))
    implementation(libs.app.compat)
}
