import com.android.build.gradle.api.ApkVariantOutput
import org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.google.services)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.compose.compiler)
}

val buildVersions = rootProject.extra["buildVersions"] as Map<String, Int>
val versionMajor = 4
val versionMinor = 0
val versionPatch = 0
val versionDebug = 1
val adtraceKey = project.property("ADTRACE_KEY") as String

fun String.asStringLiteral(): String = "\"${trim('"')}\""

android {
    namespace = "ir.kidzyland.story"
    compileSdk = buildVersions.getValue("compileSdk")

    defaultConfig {
        applicationId = "ir.kidzyland.story"
        minSdk = buildVersions.getValue("minSdk")
        targetSdk = buildVersions.getValue("targetSdk")
        versionCode = versionMajor * 10000 + versionMinor * 100 + versionPatch
        versionName = "Parandeh_${versionMajor}.${versionMinor}.${versionPatch}"
        setProperty("archivesBaseName", versionName)
        buildConfigField("String", "ADTRACE_KEY", adtraceKey.asStringLiteral())

        vectorDrawables {
            useSupportLibrary = true
        }

        renderscriptTargetApi = 34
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
            versionNameSuffix = ".${versionDebug}.debug"
            applicationIdSuffix = ".debug"
            resValue("string", "app_version", "${defaultConfig.versionName}${versionNameSuffix}")
            manifestPlaceholders["deepLinkRouterHost"] = "web-sandbox.parandehapp.ir"
            isMinifyEnabled = false
            isDebuggable = true
        }
        getByName("release") {
            manifestPlaceholders["deepLinkRouterHost"] = "web.parandehapp.ir"
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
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

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(JVM_17)
        }
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.0"
    }
}

android.applicationVariants.all {
    outputs
        .filterIsInstance<ApkVariantOutput>()
        .forEach { output ->
            output.outputFileName = "${versionName}_${versionCode}.apk"
        }
}

dependencies {
    implementation(project(":data"))
    implementation(project(":slider"))
    implementation(project(":keyboardvisibility"))
    implementation(project(":blurDialog"))
    implementation(project(":PagingRecyclerView"))
    implementation(project(":fetch2"))
    implementation(project(":fetch2"))
    implementation(project(":storyProgress"))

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
    implementation(libs.browser)
    implementation(libs.otp.view)
    implementation(libs.lottie)
    implementation(libs.shadow.layout)
    implementation(libs.onboarding)

    //Compose
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.ui.tooling)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.material3)
    implementation(libs.compose.foundation)
    implementation(libs.compose.bom)
    implementation(libs.activity.compose)
    implementation(libs.compose.navigation)
    implementation(libs.hilt.navigation.compose)

    implementation(libs.retrofit.converter.gson)

    implementation(libs.yoyo) {
        artifact { type = "aar" }
    }
    implementation(libs.yoyo.easing) {
        artifact { type = "aar" }
    }

    implementation(libs.lifecycle.runtime)
    kapt(libs.lifecycle.compiler)
    implementation(libs.lifecycle.combine.livedata)

    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
    kapt(libs.hilt.androidx.compiler)

    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.moshi)
    implementation(libs.okhttp.logging)
    implementation(libs.network.connection)

    implementation(libs.play.services.auth)

    implementation(libs.room.runtime)
    kapt(libs.room.compiler)

    implementation(libs.exo.player)
    implementation(libs.exo.player.extension.mediasession)
    implementation(libs.exo.player.core)
    implementation(libs.exo.player.hls)

    implementation(libs.glide)
    kapt(libs.glide.compiler)

    implementation(libs.weak.handler)
    implementation(libs.blur.view)

    implementation(libs.play.services.ads.identifier)

    implementation(libs.paging.runtime)


    //Compose
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.exoplayer.hls)
    implementation(libs.media3.exoplayer.dash)
    implementation(libs.media3.session)
    implementation(libs.media3.common.ktx)
    implementation(libs.media3.ui)
    //Guava
    implementation(libs.kotlinx.coroutines.guava)

    //data
    implementation(libs.persian.date)

    //audio waveform
    implementation(libs.audio.waveform)
}
