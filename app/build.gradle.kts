import com.android.build.gradle.api.ApplicationVariant
import com.android.build.gradle.api.BaseVariantOutput
import com.android.build.gradle.internal.api.BaseVariantOutputImpl
import com.android.build.gradle.internal.dsl.BaseAppModuleExtension

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.google.services)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kotlin.parcelize)
}

@Suppress("UNCHECKED_CAST")
val buildVersions = rootProject.extra["build_versions"] as Map<String, Int>
val compileSdkValue = buildVersions.getValue("compile_sdk")
val minSdkValue = buildVersions.getValue("min_sdk")
val targetSdkValue = buildVersions.getValue("target_sdk")

val versionMajor = 5
val versionMinor = 7
val versionPatch = 0
val versionDebug = 1

val baseVersionName = "Vidzy_${versionMajor}.${versionMinor}.${versionPatch}"
val baseVersionCode = versionMajor * 10000 + versionMinor * 100 + versionPatch

val ADTRACE_KEY: String by project
val BAZAAR_PACKAGE: String by project
val OPEN_VIDEO_DEEP_LINK: String by project
val PAYMENT_REDIRECT_URL: String by project
val PAYMENT_SINGLE_REDIRECT_URL: String by project
val BAZAAR_RSA_KEY: String by project
val MYKET_RSA_KEY: String by project

android {
    namespace = "ir.vidzy.app"
    compileSdk = compileSdkValue

    defaultConfig {
        applicationId = "ir.vidzy.app"
        minSdk = minSdkValue
        targetSdk = targetSdkValue
        versionCode = baseVersionCode
        versionName = baseVersionName
        setProperty("archivesBaseName", "${versionName}_${versionCode}")

        buildConfigField("String", "ADTRACE_KEY", ADTRACE_KEY)
        buildConfigField("String", "BAZAAR_PACKAGE", BAZAAR_PACKAGE)
        buildConfigField("String", "PAYMENT_REDIRECT_URL", PAYMENT_REDIRECT_URL)
        buildConfigField("String", "PAYMENT_SINGLE_REDIRECT_URL", PAYMENT_SINGLE_REDIRECT_URL)
        buildConfigField("String", "OPEN_VIDEO_DEEP_LINK", OPEN_VIDEO_DEEP_LINK)

        vectorDrawables { useSupportLibrary = true }

        renderscriptTargetApi = targetSdkValue
        renderscriptSupportModeEnabled = true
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
            versionNameSuffix = ".debug.$versionDebug"
            applicationIdSuffix = ".debug"
            resValue("string", "app_version", "${baseVersionName}${versionNameSuffix}")
        }

        getByName("release") {
            resValue("string", "app_version", baseVersionName)

            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = signingConfigs.getByName("release")

            ndk { debugSymbolLevel = "SYMBOL_TABLE" }
        }
    }

    flavorDimensions += "version"
    productFlavors {
        create("bazaar") {
            dimension = "version"
            versionNameSuffix = ".bazaar"
            buildConfigField("String", "MARKET_PAGE", "\"bazaar://details?id=ir.vidzy.app\"")
            buildConfigField("String", "BAZAAR_RSA_KEY", BAZAAR_RSA_KEY)
        }
        create("myket") {
            dimension = "version"
            versionNameSuffix = ".myket"
            buildConfigField("String", "MARKET_PAGE", "\"myket://details?id=ir.vidzy.app\"")

            val marketApplicationId = "ir.mservices.market"
            val marketBindAddress = "ir.mservices.market.InAppBillingService.BIND"
            manifestPlaceholders.putAll(
                mapOf(
                    "marketApplicationId" to marketApplicationId,
                    "marketBindAddress" to marketBindAddress,
                    "marketPermission" to "${marketApplicationId}.BILLING",
                )
            )
            buildConfigField("String", "IAB_PUBLIC_KEY", MYKET_RSA_KEY)
        }
        create("playstore") {
            dimension = "version"
            versionNameSuffix = ".playstore"
            buildConfigField("String", "MARKET_PAGE", "\"market://details?id=ir.vidzy.app\"")
        }
        create("direct") {
            dimension = "version"
            versionNameSuffix = ".direct"
            buildConfigField(
                "String",
                "MARKET_PAGE",
                "\"https://podspace.pod.ir/api/files/DRTWAIAQC1S9RH8N\"",
            )
        }
        create("tv") {
            dimension = "version"
            applicationIdSuffix = ".tv"
            versionNameSuffix = ".tv"
            buildConfigField("String", "MARKET_PAGE", "\"bazaar://details?id=ir.vidzy.app.tv\"")
        }
    }

    buildFeatures {
        buildConfig = true
        dataBinding = true
        viewBinding = true
        compose = true
        aidl = true
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kapt { correctErrorTypes = true }

extensions.configure<BaseAppModuleExtension>("android") {
    @Suppress("UnstableApiUsage")
    applicationVariants.all(
        object : Action<ApplicationVariant> {
            override fun execute(variant: ApplicationVariant) {
                variant.outputs.all(
                    object : Action<BaseVariantOutput> {
                        override fun execute(output: BaseVariantOutput) {
                            if (output is BaseVariantOutputImpl) {
                                output.outputFileName =
                                    "${variant.versionName}_${variant.versionCode}.apk"
                            }
                        }
                    }
                )
            }
        }
    )
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":data"))
    implementation(project(":core:ui"))
    implementation(project(":blurDialog"))
    implementation(project(":vidzyProgress"))
    implementation(project(":vidzyDotsIndicator"))

    implementation(libs.kotlin.stdlib)
    implementation(libs.core.ktx)
    implementation(libs.activity.ktx)
    implementation(libs.fragment.ktx)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.compose.animation)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)

    implementation(platform(libs.firebase.bom))
    implementation(libs.bundles.firebase)

    implementation(libs.play.services.auth)

    implementation(libs.adtrace)
    implementation(libs.install.referrer)

    implementation(project(":logger"))

    implementation(libs.app.compat)
    implementation(libs.material)
    implementation(libs.constraint.layout)
    implementation(libs.cardview)
    implementation(libs.recyclerview)
    implementation(libs.swiperefreshlayout)
    implementation(libs.viewpager2)
    implementation(libs.otp.view)
    implementation(libs.lottie)

    implementation(libs.lifecycle.runtime)
    kapt(libs.lifecycle.compiler)
    implementation(libs.lifecycle.combine.livedata)

    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
    kapt(libs.hilt.androidx.compiler)

    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    implementation(libs.bundles.glide)
    kapt(libs.glide.compiler)

    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.exoplayer.hls)

    add("bazaarImplementation", libs.bazaar.poolakey)
    implementation(libs.bazaar.auth)

    add("myketImplementation", libs.myket.billing)

    implementation(libs.bundles.play.review)

    implementation(libs.persian.date)

    implementation(libs.slider)

    implementation(libs.qr.generator)

    implementation(libs.skeleton)
    implementation(libs.shimmer)

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.13")
    testImplementation("androidx.test:core:1.6.1")

    implementation(libs.paging.runtime)
    implementation(libs.yoyo.animation) { artifact { type = "aar" } }
    implementation(libs.yoyo.easing) { artifact { type = "aar" } }

    debugImplementation(platform(libs.androidx.compose.bom))
    debugImplementation(libs.androidx.ui)
    debugImplementation(libs.androidx.ui.graphics)
    debugImplementation(libs.androidx.ui.tooling.preview)
    debugImplementation(libs.androidx.material3)
    debugImplementation(libs.material.icons.extended)
    debugImplementation(libs.androidx.activity.compose)
    debugImplementation(libs.androidx.navigation.compose)
    debugImplementation(libs.androidx.hilt.navigation.compose)
    debugImplementation(libs.kotlinx.collections.immutable)
    debugImplementation(libs.retrofit.moshi.converter)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
