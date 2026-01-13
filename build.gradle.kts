import com.ncorti.ktfmt.gradle.KtfmtExtension
import org.gradle.api.tasks.Delete

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.kapt) apply false
    alias(libs.plugins.kotlin.parcelize) apply false
    alias(libs.plugins.hilt.android) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.ktfmt) apply false
}

val buildVersions = mapOf(
    "minSdk" to 21,
    "compileSdk" to 36,
    "targetSdk" to 36
)

extra["buildVersions"] = buildVersions

subprojects {
    pluginManager.apply("com.ncorti.ktfmt.gradle")
    extensions.configure<KtfmtExtension>("ktfmt") {
        kotlinLangStyle()
    }
}
