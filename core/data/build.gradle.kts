plugins {
    id("ir.vidzy.gradle.jvm.library")
    `java-library`
}

dependencies {
    api(project(":core:domain"))
    api(libs.retrofit)
    implementation(libs.kotlin.stdlib)
    implementation(libs.gson)
}
