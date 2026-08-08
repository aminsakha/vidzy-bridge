package ir.vidzy.gradle.plugins

import com.android.build.gradle.LibraryExtension
import ir.vidzy.gradle.*
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.*

class LibraryAndroidPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.library")
                apply("com.google.devtools.ksp")
                apply("ir.vidzy.gradle.android.hilt")
            }

            extensions.configure<LibraryExtension> {
                configureKotlinAndroid()

                defaultConfig {
                    compileSdk = SDKVersions.COMPILE_SDK
                    minSdk = SDKVersions.MIN_SDK
                }

                testOptions { targetSdk = SDKVersions.TARGET_SDK }

                lint { targetSdk = SDKVersions.TARGET_SDK }

                buildFeatures { buildConfig = false }
            }

            extensions.findByType<LibraryExtension>()?.apply {
                val isTv = project.name.contains("tv", ignoreCase = true)
                defaultConfig {
                    val vName = if (isTv) TvVersion.versionName else AppVersion.versionName
                    val vCode = if (isTv) TvVersion.versionCode else AppVersion.versionCode

                    buildConfigField("String", "VERSION_NAME", "\"$vName\"")
                    buildConfigField("int", "VERSION_CODE", "$vCode")
                }
            }

            dependencies { add("testImplementation", kotlin("test")) }
        }
    }
}
