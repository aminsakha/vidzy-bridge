pluginManagement {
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
    ":domain",
    ":data",
    ":app",
    ":keyboardvisibility",
    ":slider",
    ":connectivitymanager",
    ":blurDialog",
    ":PagingRecyclerView",
    ":fetch2",
    ":fetch2core",
    ":storyProgress",
    ":audiowaveform"
)
