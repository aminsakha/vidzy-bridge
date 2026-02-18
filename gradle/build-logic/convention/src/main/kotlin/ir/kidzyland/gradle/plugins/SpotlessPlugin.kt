package ir.kidzyland.gradle.plugins

import com.diffplug.gradle.spotless.SpotlessExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class SpotlessPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.diffplug.spotless")

            extensions.configure<SpotlessExtension> {
                // Enable ratchet to only format changed files
                if (project.hasProperty("spotlessRatchetFrom")) {
                    ratchetFrom(project.property("spotlessRatchetFrom") as String)
                }

                // Kotlin files
                kotlin {
                    target("**/*.kt")
                    targetExclude("**/build/**/*.kt")
                    ktfmt().kotlinlangStyle()
                }

                // Kotlin Script files
                kotlinGradle {
                    target("**/*.gradle.kts")
                    targetExclude("**/build/**/*.gradle.kts")
                    ktfmt().kotlinlangStyle()
                }

                // Markdown files
                format("markdown") {
                    target("**/*.md")
                    targetExclude("**/build/**/*.md")
                    prettier()
                        .configFile(rootProject.file(".prettierrc.json"))
                        .npmInstallCache(rootProject.file(".gradle/spotless-prettier-cache"))
                }

                // XML files
                format("xml") {
                    target("**/*.xml")
                    targetExclude("**/build/**/*.xml", "**/.*/**/*.xml")
                    indentWithSpaces(4)
                    trimTrailingWhitespace()
                    endWithNewline()
                }
            }

            // Register tasks for checking and applying formatting
            tasks.register("spotlessCheckAll") {
                group = "formatting"
                description = "Check formatting for all files in the project"
                dependsOn("spotlessCheck")
            }

            tasks.register("spotlessApplyAll") {
                group = "formatting"
                description = "Apply formatting to all files in the project"
                dependsOn("spotlessApply")
            }
        }
    }
}
