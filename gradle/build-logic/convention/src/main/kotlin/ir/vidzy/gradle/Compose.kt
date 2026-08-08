package ir.vidzy.gradle

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

internal fun Project.configureCompose(commonExtension: CommonExtension) {
    commonExtension.apply {
        buildFeatures.compose = true

        extensions.configure<KotlinAndroidProjectExtension> {
            compilerOptions.freeCompilerArgs.addAll(
                "-opt-in=coil.annotation.ExperimentalCoilApi",
                "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            )
        }

        dependencies {
            val bom = libs.findLibrary("androidx-compose-bom").get()
            add("implementation", platform(bom))
            add("implementation", libs.findLibrary("androidx-ui").get())
            add("implementation", libs.findLibrary("androidx-ui-graphics").get())
            add("implementation", libs.findLibrary("androidx-compose-foundation").get())
            add("implementation", libs.findLibrary("androidx-material3").get())
            add("implementation", libs.findLibrary("androidx-compose-animation").get())
            add("implementation", libs.findLibrary("androidx-ui-tooling-preview").get())
            add("debugImplementation", libs.findLibrary("androidx-ui-tooling").get())
            add("implementation", libs.findLibrary("androidx-material3-window-size").get())
            add(
                "implementation",
                libs.findLibrary("androidx-material3-adaptive-navigation-suite").get()
            )

            libs.findLibrary("androidx-activity-compose").ifPresent {
                add("implementation", it)
            }
            libs.findLibrary("androidx-lifecycle-viewmodel-compose").ifPresent {
                add("implementation", it)
            }
        }
    }
}
