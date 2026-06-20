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

  buildFeatures { compose = true }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.compose.animation)
  implementation(libs.coil)
  implementation(libs.lifecycle.runtime)
    implementation(libs.androidx.ui.tooling.preview)

    debugImplementation(libs.androidx.activity.compose)
    debugImplementation(libs.androidx.ui.tooling)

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
}
