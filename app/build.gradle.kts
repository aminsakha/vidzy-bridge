plugins {
    id("ir.vidzy.gradle.android.application")
    id("ir.vidzy.gradle.android.application.compose")
    alias(libs.plugins.google.services)
    alias(libs.plugins.hilt.android)
}

dependencies {
    implementation(project(":domain"))
    runtimeOnly(project(":data"))
    implementation(project(":downloader"))
    implementation(project(":core:ui"))

    implementation(libs.kotlin.stdlib)
    implementation(libs.core.ktx)
    implementation(libs.activity.ktx)
    implementation(libs.fragment.ktx)
    implementation(libs.fragment.compose)

    implementation(platform(libs.firebase.bom))
    implementation(libs.bundles.firebase)

    implementation(libs.play.services.auth)

    implementation(libs.adtrace)
    implementation(libs.install.referrer)

    implementation(libs.app.compat)
    implementation(libs.material)
    implementation(libs.constraint.layout)
    implementation(libs.cardview)
    implementation(libs.recyclerview)
    implementation(libs.viewpager2)
    implementation(libs.otp.view)
    implementation(libs.lottie)
    implementation(libs.lottie.compose)

    implementation(libs.lifecycle.runtime)
    kapt(libs.lifecycle.compiler)
    implementation(libs.lifecycle.combine.livedata)

    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
    kapt(libs.hilt.androidx.compiler)
    implementation(libs.gson)

    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    implementation(libs.bundles.glide)
    kapt(libs.glide.compiler)

    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.ui.compose.material3)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.exoplayer.hls)
    implementation(libs.liquid.glass)

    add("bazaarImplementation", libs.bazaar.poolakey)

    add("myketImplementation", libs.myket.billing)

    implementation(libs.bundles.play.review)

    implementation(libs.persian.date)

    implementation(libs.slider)

    implementation(libs.qr.generator)

    implementation(libs.skeleton)
    implementation(libs.shimmer)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.junit)
    testImplementation(libs.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)

    implementation(libs.paging.runtime)
    implementation(libs.paging.compose)
    implementation(libs.coil)
    implementation(libs.coil.net)
    implementation(libs.compose.shimmer)
    implementation(libs.compose.pager.indicator)
    implementation(libs.yoyo.animation) { artifact { type = "aar" } }
    implementation(libs.yoyo.easing) { artifact { type = "aar" } }

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.material.icons.extended)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.kotlinx.collections.immutable)
    implementation(libs.retrofit.moshi.converter)
    implementation(libs.androidx.ui.tooling)
    implementation(libs.androidx.ui.test.manifest)
}
