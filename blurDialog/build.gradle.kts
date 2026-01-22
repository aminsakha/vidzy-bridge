plugins {
    alias(libs.plugins.android.library)
}

group = "com.github.amanzan"

val buildVersions = rootProject.extra["buildVersions"] as Map<String, Int>

android {
    namespace = "fr.tvbarthel.lib.blurdialogfragment"
    compileSdk = buildVersions.getValue("compileSdk")

    defaultConfig {
        minSdk = buildVersions.getValue("minSdk")
        targetSdk = buildVersions.getValue("targetSdk")
        renderscriptTargetApi = buildVersions.getValue("targetSdk")
        renderscriptSupportModeEnabled = true
    }

    buildTypes {
        getByName("debug")
        getByName("release")
        maybeCreate("uitest")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))
    implementation(libs.appcompat)
}
