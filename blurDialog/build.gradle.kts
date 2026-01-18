group = "com.github.amanzan"

plugins {
    alias(libs.plugins.android.library)
}

val buildVersions = rootProject.extra["build_versions"] as Map<String, Int>

android {
    namespace = "fr.tvbarthel.lib.blurdialogfragment"
    compileSdk = buildVersions.getValue("compile_sdk")

    defaultConfig {
        minSdk = buildVersions.getValue("min_sdk")
        targetSdk = buildVersions.getValue("target_sdk")
        renderscriptTargetApi = buildVersions.getValue("target_sdk")
        renderscriptSupportModeEnabled = true
    }

    buildTypes {
        getByName("debug") {
            // no additional config
        }
        getByName("release") {
            // no additional config
        }
        maybeCreate("uitest")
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
