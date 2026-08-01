plugins {
    id("ir.vidzy.gradle.jvm.library")
}

dependencies {
    api(project(":core:domain"))
    implementation(libs.coroutines.core)
    implementation(libs.hilt.core)
    implementation(libs.paging.common)
}
