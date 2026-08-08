plugins { id("ir.vidzy.gradle.jvm.library") }

dependencies {
    // Project Modules
    api(project(":core:domain"))

    // Kotlin & Coroutines
    implementation(libs.kotlin.stdlib)
    implementation(libs.coroutines.core)

    // Dependency Injection (Hilt)
    implementation(libs.hilt.core)

    // Paging
    implementation(libs.paging.common)
}
