plugins {
    id("ir.kidzyland.gradle.jvm.library")
}

dependencies {
    implementation(libs.kotlin.stdlib)
    implementation(libs.coroutines.core)
    implementation(libs.hilt.core)
    implementation(libs.paging.common)
}
