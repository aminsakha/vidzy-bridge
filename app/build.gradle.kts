plugins {
    id("ir.kidzyland.gradle.android.application")
    id("ir.kidzyland.gradle.android.application.compose")
    alias(libs.plugins.google.services)
    alias(libs.plugins.hilt.android)
}

android {
    namespace = "ir.kidzyland.story"

    defaultConfig {
        applicationId = "ir.kidzyland.story"
    }
}

dependencies {
    implementation(project(":core:ui"))
    implementation(project(":data"))
    implementation(project(":domain"))

    implementation(libs.kotlin.stdlib)
    implementation(libs.core.ktx)
    implementation(libs.activity.ktx)
    implementation(libs.fragment.ktx)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.messaging)
    implementation(libs.install.referrer)
    implementation(libs.adtrace)

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)
    implementation(libs.cardview)
    implementation(libs.recyclerview)
    implementation(libs.viewpager2)
    implementation(libs.otp.view)
    implementation(libs.lottie)

    // Compose (incremental View + Compose interoperability)
    implementation(libs.compose.navigation)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.coil3.compose)

    debugImplementation(libs.kotlinx.collections.immutable)
    debugImplementation(libs.okhttp.logging)
    debugImplementation(libs.gson)

    implementation(libs.yoyo) { artifact { type = "aar" } }
    implementation(libs.yoyo.easing) { artifact { type = "aar" } }

    implementation(libs.lifecycle.runtime)
    kapt(libs.lifecycle.compiler)
    implementation(libs.lifecycle.combine.livedata)

    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
    kapt(libs.hilt.androidx.compiler)

    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)
    implementation(libs.coroutines.guava)

    implementation(libs.play.services.auth)

    implementation(libs.glide)
    kapt(libs.glide.compiler)

    implementation(libs.weak.handler)
    implementation(libs.blur.view)

    implementation(libs.play.services.ads.identifier)

    implementation(libs.paging.runtime)
    implementation(libs.skeleton)
    implementation(libs.shimmer)

    // media3
    implementation(libs.bundles.media3)

    // data
    implementation(libs.persian.date)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
}
