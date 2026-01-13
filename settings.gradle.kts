import org.gradle.api.initialization.resolve.RepositoriesMode

pluginManagement {
    repositories {
        maven("https://maven.myket.ir")
        google()
        mavenCentral()
        gradlePluginPortal()
        maven("https://jitpack.io")
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven("https://maven.myket.ir")
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

rootProject.name = "Story"
include(
    ":app",
    ":logger",
    ":keyboardvisibility",
    ":domain",
    ":data",
    ":slider",
    ":shadowLayout",
    ":connectivitymanager",
    ":blurDialog",
    ":PagingRecyclerView",
    ":objectcache",
    ":fetch2",
    ":fetch2core"
)
