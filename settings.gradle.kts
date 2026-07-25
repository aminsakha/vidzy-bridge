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
}

rootProject.name = "Vidzy"

include(":app")

include(":data")

include(":domain")

include(":tv")

include(":core:ui")

include(":core:domain")

include(":core:data")

include(":downloader")
