pluginManagement {
    includeBuild("gradle/build-logic")

    repositories {
        maven { url = uri("https://maven.myket.ir") }
        google()
        mavenCentral()
        gradlePluginPortal()
        maven { url = uri("https://jitpack.io") }
    }
}

dependencyResolutionManagement {
    repositories {
        maven { url = uri("https://maven.myket.ir") }
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
    // Gradle automatically maps gradle/libs.versions.toml to the default 'libs' catalog.
}

rootProject.name = "Vidzy"

include(":app")

include(":data")

include(":domain")

include(":logger")

include(":blurDialog")

include(":fetch2core")

include(":fetch2")

include(":vidzyProgress")

include(":vidzyDotsIndicator")

include(":tv")

include(":core:ui")

include(":downloader")
