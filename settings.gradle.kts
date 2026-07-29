pluginManagement {
    includeBuild("gradle/build-logic")

    repositories {
        maven("https://jitpack.io")
        maven("https://maven.myket.ir")
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven("https://jitpack.io")
        maven("https://maven.myket.ir")
        google()
        mavenCentral()
    }
}

rootProject.name = "Story"

include(":core:ui", ":domain", ":data", ":app")
