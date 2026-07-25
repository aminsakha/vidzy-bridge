plugins {
    id("ir.vidzy.gradle.jvm.library")
    `java-library`
}

dependencies {
    api(project(":core:domain"))
    implementation(libs.kotlin.stdlib)
    implementation(libs.coroutines.core)
    implementation(libs.hilt.core)
    implementation(libs.paging.common)
}
