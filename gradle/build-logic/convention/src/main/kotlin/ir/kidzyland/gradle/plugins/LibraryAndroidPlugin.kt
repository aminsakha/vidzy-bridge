package ir.kidzyland.gradle.plugins

import com.android.build.api.dsl.LibraryExtension
import ir.kidzyland.gradle.SDKVersions
import ir.kidzyland.gradle.configureKotlinAndroid
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class LibraryAndroidPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.library")
                apply("com.google.devtools.ksp")
            }

            extensions.configure<LibraryExtension> {
                configureKotlinAndroid()

                defaultConfig {
                    compileSdk = SDKVersions.COMPILE_SDK
                    minSdk = SDKVersions.MIN_SDK
                }

                testOptions { targetSdk = SDKVersions.TARGET_SDK }

                lint { targetSdk = SDKVersions.TARGET_SDK }

                buildFeatures {
                    buildConfig = false
                }
            }


        }
    }
}
