plugins {
    id("ir.vidzy.gradle.android.application")
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.ksp)
}

// apk, aab name
base.archivesName.set("${android.defaultConfig.versionName}_${android.defaultConfig.versionCode}")

dependencies {
    // Project Modules
    implementation(project(":domain"))
    runtimeOnly(project(":data"))
    implementation(project(":downloader"))
    implementation(project(":core:ui"))

    // AndroidX Core & UI
    implementation(libs.kotlin.stdlib)
    implementation(libs.core.ktx)
    implementation(libs.activity.ktx)
    implementation(libs.fragment.ktx)
    implementation(libs.fragment.compose)
    implementation(libs.app.compat)
    implementation(libs.material)
    implementation(libs.constraint.layout)
    implementation(libs.recyclerview)

    // Jetpack Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.material.icons.extended)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.ui.tooling)
    implementation(libs.androidx.ui.test.manifest)
    implementation(libs.compose.pager.indicator)

    // Lifecycle & Paging
    implementation(libs.lifecycle.runtime)
    ksp(libs.lifecycle.compiler)
    implementation(libs.lifecycle.combine.livedata)
    implementation(libs.paging.runtime)
    implementation(libs.paging.compose)

    // Dependency Injection (Hilt)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    ksp(libs.hilt.androidx.compiler)

    // Coroutines & Concurrency
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)
    implementation(libs.kotlinx.collections.immutable)

    // Networking & Serialization
    implementation(libs.gson)
    implementation(libs.retrofit.moshi.converter)

    // Media & Imaging
    implementation(libs.bundles.glide)
    ksp(libs.glide.compiler)
    implementation(libs.coil)
    implementation(libs.coil.net)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.ui.compose.material3)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.exoplayer.hls)
    implementation(libs.liquid.glass)

    // Firebase & Play Services
    implementation(platform(libs.firebase.bom))
    implementation(libs.bundles.firebase)
    implementation(libs.play.services.auth)
    implementation(libs.bundles.play.review)

    // Monetization & Markets
    implementation(libs.adtrace)
    implementation(libs.install.referrer)
    add("bazaarImplementation", libs.bazaar.poolakey)
    add("myketImplementation", libs.myket.billing)

    // UI Widgets & Animations
    implementation(libs.otp.view)
    implementation(libs.lottie)
    implementation(libs.lottie.compose)
    implementation(libs.slider)
    implementation(libs.skeleton)
    implementation(libs.compose.shimmer)
    implementation(libs.yoyo.animation) { artifact { type = "aar" } }
    implementation(libs.yoyo.easing) { artifact { type = "aar" } }

    // Utilities
    implementation(libs.persian.date)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.junit)
    testImplementation(libs.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
}

// Custom APK naming
androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            val versionName = output.versionName.orNull ?: variant.name
            val versionCode = output.versionCode.orNull ?: 0
            output.outputFileName.set("${versionName}_${versionCode}.apk")
        }
    }
}
