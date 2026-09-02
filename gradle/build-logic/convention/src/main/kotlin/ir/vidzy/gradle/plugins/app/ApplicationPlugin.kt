package ir.vidzy.gradle.plugins.app

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.gradle.AppExtension
import com.android.build.gradle.internal.api.BaseVariantOutputImpl
import ir.vidzy.gradle.SDKVersions
import ir.vidzy.gradle.AppVersion
import ir.vidzy.gradle.configureKotlinAndroid
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.plugin.KaptExtension

class ApplicationPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.application")
                apply("org.jetbrains.kotlin.android")
                apply("org.jetbrains.kotlin.plugin.parcelize")
                apply("org.jetbrains.kotlin.kapt")
            }

            // Get properties from gradle.properties
            val adtraceKey = findProperty("ADTRACE_KEY")?.toString() ?: ""
            val bazaarPackage = findProperty("BAZAAR_PACKAGE")?.toString() ?: ""
            val openVideoDeepLink = findProperty("OPEN_VIDEO_DEEP_LINK")?.toString() ?: ""
            val paymentRedirectUrl = findProperty("PAYMENT_REDIRECT_URL")?.toString() ?: ""
            val paymentSingleRedirectUrl = findProperty("PAYMENT_SINGLE_REDIRECT_URL")?.toString() ?: ""
            val bazaarRsaKey = findProperty("BAZAAR_RSA_KEY")?.toString() ?: ""
            val myketRsaKey = findProperty("MYKET_RSA_KEY")?.toString() ?: ""

            extensions.configure<ApplicationExtension> {
                namespace = "ir.vidzy.app"
                configureKotlinAndroid()

                defaultConfig {
                    applicationId = "ir.vidzy.app"
                    targetSdk = SDKVersions.TARGET_SDK
                    minSdk = SDKVersions.MIN_SDK

                    versionCode = AppVersion.versionCode
                    versionName = AppVersion.versionName

                    // apk, aab name
                    setProperty("archivesBaseName", versionName + "_" + versionCode)

                    // svg support
                    vectorDrawables { useSupportLibrary = true }

                    renderscriptTargetApi = SDKVersions.TARGET_SDK
                    renderscriptSupportModeEnabled = true

                    multiDexEnabled = true

                    buildConfigField("String", "ADTRACE_KEY", adtraceKey)
                    buildConfigField("String", "BAZAAR_PACKAGE", bazaarPackage)
                    buildConfigField("String", "PAYMENT_REDIRECT_URL", paymentRedirectUrl)
                    buildConfigField("String", "PAYMENT_SINGLE_REDIRECT_URL", paymentSingleRedirectUrl)
                    buildConfigField("String", "OPEN_VIDEO_DEEP_LINK", openVideoDeepLink)

                    signingConfigs {
                        val keystoreFile = rootProject.file("vidzy.keystore")
                        if (keystoreFile.exists()) {
                            // use same keystore for signing debug and release builds
                            getByName("debug") {
                                storeFile = keystoreFile
                                storePassword = System.getenv("KEYSTORE_PASSWORD")
                                keyAlias = System.getenv("KEY_NAME")
                                keyPassword = System.getenv("KEY_PASSWORD")
                            }

                            create("release") {
                                storeFile = keystoreFile
                                storePassword = System.getenv("KEYSTORE_PASSWORD")
                                keyAlias = System.getenv("KEY_NAME")
                                keyPassword = System.getenv("KEY_PASSWORD")
                                enableV1Signing = true
                                enableV2Signing = true
                            }
                        }
                    }
                }

                buildTypes {
                    debug {
                        signingConfig = signingConfigs.findByName("debug")

                        versionNameSuffix = ".${AppVersion.VERSION_DEBUG}.debug"
                        applicationIdSuffix = ".debug"

                        isDebuggable = true
                        resValue("string", "app_version", "${defaultConfig.versionName}${versionNameSuffix}")
                    }

                    release {
                        signingConfig = signingConfigs.findByName("release")
                        versionNameSuffix = ".release"
                        isMinifyEnabled = true
                        proguardFiles(
                            getDefaultProguardFile("proguard-android-optimize.txt"),
                            "proguard-rules.pro",
                        )
                        ndk { debugSymbolLevel = "SYMBOL_TABLE" }
                        isDebuggable = false
                        resValue("string", "app_version", "${defaultConfig.versionName}")
                    }
                }

                flavorDimensions += "version"
                productFlavors {
                    create("bazaar") {
                        dimension = "version"
                        versionNameSuffix = ".bazaar"
                        buildConfigField("String", "MARKET_PAGE", "\"bazaar://details?id=ir.vidzy.app\"")
                        buildConfigField("String", "BAZAAR_RSA_KEY", bazaarRsaKey)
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
                        buildConfigField("String", "IAB_PUBLIC_KEY", myketRsaKey)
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
                }

                buildFeatures {
                    buildConfig = true
                    dataBinding = true
                    viewBinding = true
                    compose = true
                    aidl = true
                }
            }

            extensions.configure<AppExtension> {
                applicationVariants.all {
                    outputs.all {
                        val outputImpl = this as BaseVariantOutputImpl
                        outputImpl.outputFileName = "${versionName}_${versionCode}.apk"
                    }
                }
            }

            extensions.configure<KaptExtension> {
                correctErrorTypes = true
            }

            dependencies {}
        }
    }
}
