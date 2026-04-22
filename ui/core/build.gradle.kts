plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kotlin.kapt)
}

@Suppress("UNCHECKED_CAST")
val buildVersions = rootProject.extra["build_versions"] as Map<String, Int>

val adtraceKey = project.property("ADTRACE_KEY") as String
fun String.asStringLiteral(): String = "\"${trim('"')}\""

android {
    namespace = "ir.kidzyland.core.ui"
    compileSdk = buildVersions.getValue("compile_sdk")

    buildFeatures { buildConfig = true }

    defaultConfig {
        minSdk = buildVersions.getValue("min_sdk")
        targetSdk = buildVersions.getValue("target_sdk")
        consumerProguardFiles("consumer-rules.pro")

        buildConfigField("String", "ADTRACE_KEY", adtraceKey.asStringLiteral())
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.animation)
    implementation(libs.lifecycle.runtime)
    implementation(libs.compose.ui.tooling.preview)

    debugImplementation(libs.activity.compose)
    debugImplementation(libs.compose.ui.tooling)

    //hilt
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
    kapt(libs.hilt.androidx.compiler)

    //coroutine
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    //analytics
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.messaging)
    implementation(libs.install.referrer)
    implementation(libs.adtrace)

    //date and time
    implementation(libs.persian.date)
}
