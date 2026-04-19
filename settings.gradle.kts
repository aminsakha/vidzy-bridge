pluginManagement {
    includeBuild("gradle/build-logic")

    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        maven("https://jitpack.io")
        maven("https://maven.myket.ir")
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
        maven("https://maven.myket.ir")
    }
}

rootProject.name = "Story"

include(
    ":core:ui",
    ":domain",
    ":data",
    ":app",
    ":slider",
    ":PagingRecyclerView",
    ":storyProgress",
    ":audiowaveform",
)
