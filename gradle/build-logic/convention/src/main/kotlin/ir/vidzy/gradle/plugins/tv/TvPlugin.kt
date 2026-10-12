package ir.vidzy.gradle.plugins.tv

import com.android.build.api.dsl.ApplicationExtension
import ir.vidzy.gradle.SDKVersions
import ir.vidzy.gradle.TvVersion
import ir.vidzy.gradle.configureCompose
import ir.vidzy.gradle.configureKotlinAndroid
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType

class TvPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.application")
                apply("org.jetbrains.kotlin.plugin.compose")
                apply("org.jetbrains.kotlin.plugin.parcelize")
            }

            // Get properties from gradle.properties
            val paymentRedirectUrl = findProperty("PAYMENT_REDIRECT_URL")?.toString() ?: ""
            val paymentSingleRedirectUrl = findProperty("PAYMENT_SINGLE_REDIRECT_URL")?.toString() ?: ""
            val debugImageBaseUrl = findProperty("DEBUG_IMAGE_BASE_URL")?.toString() ?: ""
            val debugFileBaseUrl = findProperty("DEBUG_FILE_BASE_URL")?.toString() ?: ""
            val imageBaseUrl = findProperty("IMAGE_BASE_URL")?.toString() ?: ""
            val fileBaseUrl = findProperty("FILE_BASE_URL")?.toString() ?: ""

            val extension = extensions.getByType<ApplicationExtension>()
            configureCompose(extension)

            extensions.configure<ApplicationExtension> {
                namespace = "ir.vidzy.app.tv"
                configureKotlinAndroid()

                defaultConfig {
                    applicationId = "ir.vidzy.app.tv"
                    targetSdk = SDKVersions.TARGET_SDK
                    minSdk = SDKVersions.MIN_SDK

                    versionCode = TvVersion.versionCode
                    versionName = TvVersion.versionName

                    // svg support
                    vectorDrawables { useSupportLibrary = true }

                    renderscriptTargetApi = SDKVersions.TARGET_SDK
                    renderscriptSupportModeEnabled = true

                    multiDexEnabled = true

                    buildConfigField("String", "PAYMENT_REDIRECT_URL", paymentRedirectUrl)
                    buildConfigField("String", "PAYMENT_SINGLE_REDIRECT_URL", paymentSingleRedirectUrl)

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

                lint {
                    checkReleaseBuilds = false
                    abortOnError = false
                }

                buildTypes {
                    debug {
                        signingConfig = signingConfigs.findByName("debug")

                        versionNameSuffix = ".${TvVersion.VERSION_DEBUG}.debug"
                        applicationIdSuffix = ".debug"

                        isDebuggable = true
                        resValue("string", "app_version", "${defaultConfig.versionName}${versionNameSuffix}")

                        buildConfigField("String", "IMAGE_BASE_URL", debugImageBaseUrl)
                        buildConfigField("String", "VIDEO_BASE_URL", debugFileBaseUrl)
                    }

                    release {
                        signingConfig = signingConfigs.findByName("release")
                        isMinifyEnabled = true
                        isShrinkResources = true
                        proguardFiles(
                            getDefaultProguardFile("proguard-android-optimize.txt"),
                            "proguard-rules.pro",
                        )
                        ndk { debugSymbolLevel = "SYMBOL_TABLE" }
                        isDebuggable = false
                        resValue("string", "app_version", "${defaultConfig.versionName}")

                        buildConfigField("String", "IMAGE_BASE_URL", imageBaseUrl)
                        buildConfigField("String", "VIDEO_BASE_URL", fileBaseUrl)
                    }
                }

                flavorDimensions += "version"
                productFlavors {
                    create("tv") {
                        dimension = "version"
                        buildConfigField("String", "MARKET_PAGE", "\"bazaar://details?id=ir.vidzy.app.tv\"")
                    }
                }

                buildFeatures {
                    buildConfig = true
                    resValues = true
                    compose = true
                }
            }
        }
    }
}
