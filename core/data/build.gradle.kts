plugins {
    id("ir.vidzy.gradle.jvm.library")
}

dependencies {
    api(project(":core:domain"))
    api(libs.retrofit)
    implementation(libs.gson)
}
