package ir.kidzyland.gradle.plugins

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.gradle.AppExtension
import com.android.build.gradle.internal.api.BaseVariantOutputImpl
import ir.kidzyland.gradle.AppVersion
import ir.kidzyland.gradle.SDKVersions
import ir.kidzyland.gradle.configureKotlinAndroid
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class ApplicationPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.application")
                apply("org.jetbrains.kotlin.android")
                apply("org.jetbrains.kotlin.plugin.parcelize")
                apply("kotlin-kapt")
            }

            val adtraceKey = findProperty("ADTRACE_KEY")?.toString() ?: ""

            extensions.configure<ApplicationExtension> {
                configureKotlinAndroid()

                defaultConfig {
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

                    signingConfigs {
                        val keystoreFile = rootProject.file("story.keystore")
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
                    create("direct") {
                        dimension = "version"
                        versionNameSuffix = ".direct"
                    }
                }

                buildFeatures {
                    viewBinding = true
                    dataBinding = true
                    buildConfig = true
                }

                testOptions { unitTests.isIncludeAndroidResources = true }
            }

            extensions.configure<AppExtension> {
                applicationVariants.all {
                    outputs.all {
                        val outputImpl = this as BaseVariantOutputImpl
                        outputImpl.outputFileName = "${versionName}_${versionCode}.apk"
                    }
                }
            }

            dependencies {}
        }
    }
}
