plugins {
  id("ir.vidzy.gradle.android.library")
  alias(libs.plugins.hilt.android)
}

android {
  namespace = "ir.vidzy.downloader"

  defaultConfig { consumerProguardFiles("consumer-rules.pro") }

  buildTypes {
    release {
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }

  buildFeatures { buildConfig = true }
}

dependencies {
  implementation(project(":domain"))
  implementation(project(":core:ui"))

  implementation(libs.core.ktx)
  implementation(libs.app.compat)
  implementation(libs.material)
  testImplementation(libs.junit)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.espresso.core)

  // media 3 - exo player
  implementation(libs.androidx.media3.ui)
  implementation(libs.androidx.media3.exoplayer)
  implementation(libs.androidx.media3.exoplayer.hls)

  // hilt
  implementation(libs.hilt.android)
  kapt(libs.hilt.compiler)
  kapt(libs.hilt.androidx.compiler)
}
