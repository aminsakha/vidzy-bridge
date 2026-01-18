plugins {
    alias(libs.plugins.android.library)
}

val buildVersions = rootProject.extra["build_versions"] as Map<String, Int>

android {
    namespace = "com.iainconnor.objectcache"
    compileSdk = buildVersions.getValue("compile_sdk")

    defaultConfig {
        minSdk = buildVersions.getValue("min_sdk")
        targetSdk = buildVersions.getValue("target_sdk")
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(libs.gson)
    implementation(libs.disklrucache)
}
