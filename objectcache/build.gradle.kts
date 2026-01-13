plugins {
    alias(libs.plugins.android.library)
}

val buildVersions = rootProject.extra["buildVersions"] as Map<String, Int>

android {
    namespace = "com.iainconnor.objectcache"
    compileSdk = buildVersions.getValue("compileSdk")

    defaultConfig {
        minSdk = buildVersions.getValue("minSdk")
        targetSdk = buildVersions.getValue("targetSdk")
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
