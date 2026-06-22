plugins {
    id("ir.kidzyland.gradle.jvm.library")
    alias(libs.plugins.kotlin.kapt)
}

dependencies {
    implementation(libs.kotlin.stdlib)
    implementation(libs.coroutines.core)
    implementation(libs.hilt.core)
    implementation(libs.paging.common)
}
