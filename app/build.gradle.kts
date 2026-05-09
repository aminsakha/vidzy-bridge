plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.google.services)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.compose.compiler)
}

val adtraceKey = project.property("ADTRACE_KEY") as String

fun String.asStringLiteral(): String = "\"${trim('"')}\""

android {
    namespace = "ir.kidzyland.story"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "ir.kidzyland.story"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = rootProject.extra["version_code"] as Int
        versionName = rootProject.extra["version_name"] as String

        setProperty("archivesBaseName", versionName)

        buildConfigField("String", "ADTRACE_KEY", adtraceKey.asStringLiteral())

        vectorDrawables { useSupportLibrary = true }

        renderscriptTargetApi = libs.versions.targetSdk.get().toInt()
        renderscriptSupportModeEnabled = true
        multiDexEnabled = true
    }

    signingConfigs {
        create("release") {
            storeFile = file("/vidzy.keystore")
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = System.getenv("KEY_NAME")
            keyPassword = System.getenv("KEY_PASSWORD")
            enableV1Signing = true
            enableV2Signing = true
        }
    }

    buildTypes {
        getByName("debug") {
            versionNameSuffix = ".${rootProject.extra["version_debug"] as Int}.debug"
            applicationIdSuffix = ".debug"
            resValue("string", "app_version", "${defaultConfig.versionName}${versionNameSuffix}")

            isMinifyEnabled = false
            isDebuggable = true
        }
        getByName("release") {
            isMinifyEnabled = true

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }

    flavorDimensions += "version"
    productFlavors {
        create("bazaar") {
            dimension = "version"
            versionNameSuffix = ".bazaar"
        }
        create("myket") {
            dimension = "version"
            versionNameSuffix = ".myket"
        }
        create("podbox") {
            dimension = "version"
            versionNameSuffix = ".podbox"
        }
        create("playstore") {
            dimension = "version"
            versionNameSuffix = ".playstore"
        }
        create("direct") {
            dimension = "version"
            versionNameSuffix = ".direct"
        }
    }

    buildFeatures {
        viewBinding = true
        dataBinding = true
        buildConfig = true
        compose = true
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin { jvmToolchain(17) }
}

dependencies {
    implementation(project(":core:ui"))
    implementation(project(":data"))
    implementation(project(":domain"))
    implementation(project(":slider"))
    implementation(project(":PagingRecyclerView"))
    implementation(project(":storyProgress"))
    implementation(project(":audiowaveform"))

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
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.compose.animation)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.navigation)
    implementation(libs.hilt.navigation.compose)
    debugImplementation(libs.compose.ui.tooling)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.compose.navigation)

    debugImplementation(libs.kotlinx.collections.immutable)
    debugImplementation(libs.okhttp.logging)
    debugImplementation(libs.gson)

    implementation(libs.yoyo) { artifact { type = "aar" } }
    implementation(libs.yoyo.easing) { artifact { type = "aar" } }

    implementation(libs.lifecycle.runtime)
    implementation(libs.lifecycle.runtime.compose)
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

    // media3
    implementation(libs.bundles.media3)

    // data
    implementation(libs.persian.date)

    // audio waveform
    //    implementation(libs.audio.waveform)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
}

android.applicationVariants.all {
    outputs.all {
        val outputImpl = this as com.android.build.gradle.internal.api.BaseVariantOutputImpl
        val versionName = versionName
        val versionCode = versionCode
        outputImpl.outputFileName = "${versionName}_${versionCode}.apk"
    }
}
