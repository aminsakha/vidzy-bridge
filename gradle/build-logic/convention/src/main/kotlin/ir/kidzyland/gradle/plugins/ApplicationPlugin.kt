package ir.kidzyland.gradle.plugins

import com.android.build.api.dsl.ApplicationExtension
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
            }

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
                }

                buildTypes {
                    debug {
                        signingConfig = signingConfigs.findByName("debug")

                        versionNameSuffix = ".${AppVersion.VERSION_DEBUG}.debug"
                        applicationIdSuffix = ".debug"

                        isDebuggable = true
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
            }

            dependencies {}
        }
    }
}
