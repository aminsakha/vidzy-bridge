plugins {
    alias(libs.plugins.android.library)
}

group = "com.github.amanzan"


android {
    namespace = "fr.tvbarthel.lib.blurdialogfragment"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        renderscriptTargetApi = libs.versions.compileSdk.get().toInt()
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
