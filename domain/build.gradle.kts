plugins { id("ir.vidzy.gradle.jvm.library") }

dependencies {
    // Kotlin & Coroutines
    implementation(libs.kotlin.stdlib)
    implementation(libs.coroutines.core)

    // Dependency Injection (Hilt)
    implementation(libs.hilt.core)

    // Paging
    implementation(libs.paging.common)
}
