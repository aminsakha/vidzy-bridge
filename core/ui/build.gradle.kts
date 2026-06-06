plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kotlin.kapt)
}

val adtraceKey = project.property("ADTRACE_KEY") as String

fun String.asStringLiteral(): String = "\"${trim('"')}\""

android {
    namespace = "ir.kidzyland.core.ui"
    compileSdk = libs.versions.compileSdk.get().toInt()

    buildFeatures { buildConfig = true }

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()

        buildConfigField("String", "ADTRACE_KEY", adtraceKey.asStringLiteral())
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin { jvmToolchain(17) }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation("androidx.compose.runtime:runtime")
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.animation)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.lifecycle.runtime)

    // Required by Studio Compose Preview host (ComposeViewAdapter) for activity owners.
    debugImplementation(libs.activity.compose)
    debugImplementation(libs.compose.ui.tooling)

    // hilt
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
    kapt(libs.hilt.androidx.compiler)

    // coroutine
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    // analytics
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.messaging)
    implementation(libs.install.referrer)
    implementation(libs.adtrace)

    // date and time
    implementation(libs.persian.date)
    implementation(libs.coil3.compose)
}
