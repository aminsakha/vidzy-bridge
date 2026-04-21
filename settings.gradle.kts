pluginManagement {
    includeBuild("gradle/build-logic")

    repositories {
        maven("https://maven.myket.ir")
        //        google()
        //        mavenCentral()
        //        gradlePluginPortal()
        //        maven("https://jitpack.io")

    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven("https://maven.myket.ir")
        //        google()
        //        mavenCentral()
        //        maven("https://jitpack.io")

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
