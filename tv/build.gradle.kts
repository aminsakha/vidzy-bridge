plugins {
    id("ir.vidzy.gradle.android.tv")
    id("ir.vidzy.gradle.android.application.compose")
    alias(libs.plugins.google.services)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

dependencies {
    implementation(project(":core:ui"))
    implementation(project(":domain"))
    runtimeOnly(project(":data"))
    implementation(project(":downloader"))

    implementation(libs.core.ktx)
    implementation(libs.app.compat)
    implementation(libs.androidx.compose.tv.foundation)
    implementation(libs.androidx.material3.tv)
    implementation(libs.androidx.material3.android)
    implementation(libs.androidx.compose.animation.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.test.manifest)

    // DI
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    ksp(libs.hilt.androidx.compiler)

    // Async
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    // Image Loading
    implementation(libs.coil)
    implementation(libs.coil.net)

    // Permissions
    implementation(libs.dexter)

    // Slider
    implementation(libs.dotsindicator)

    // Navigation
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.gson)

    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // Async
    implementation(libs.kotlinx.collections.immutable)

    //  Lottie
    implementation(libs.lottie.compose)

    // Shimmer
    implementation(libs.compose.shimmer)

    // Paging
    implementation(libs.paging.compose)

    // Media 3
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.exoplayer.hls)

    //  Qr code
    implementation(libs.qrose)
    implementation(libs.qrose.oned)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.messaging)

    implementation(libs.play.services.auth)
    //  implementation(libs.playservice.ads)
}
