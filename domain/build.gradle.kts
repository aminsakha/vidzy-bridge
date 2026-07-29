plugins {
    id("ir.kidzyland.gradle.jvm.library")
}

dependencies {
    // Kotlin
    implementation(libs.kotlin.stdlib)

    // Async
    implementation(libs.coroutines.core)

    // Dependency Injection
    implementation(libs.hilt.core)

    // Pagination
    implementation(libs.paging.common)
}
