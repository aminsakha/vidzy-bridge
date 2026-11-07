pluginManagement {
    includeBuild("gradle/build-logic")

    repositories {
        // CI_MAVEN_REPOS (GitLab CI/CD variable): ordered, comma- or space-separated Maven URLs
        // tried before everything below. When unset (local builds), Myket comes first instead.
        val ciRepos = providers.environmentVariable("CI_MAVEN_REPOS").orNull
            ?.split(Regex("[,\\s]+"))?.filter { it.isNotEmpty() }.orEmpty()
        if (ciRepos.isEmpty()) maven { url = uri("https://maven.myket.ir") }
        ciRepos.forEach { repo ->
            maven {
                url = uri(repo)
                isAllowInsecureProtocol = repo.startsWith("http://")
            }
        }
        google()
        mavenCentral()
        gradlePluginPortal()
        maven { url = uri("https://jitpack.io") }
    }
}

dependencyResolutionManagement {
    repositories {
        // CI_MAVEN_REPOS (GitLab CI/CD variable): ordered, comma- or space-separated Maven URLs
        // tried before everything below. When unset (local builds), Myket comes first instead.
        val ciRepos = providers.environmentVariable("CI_MAVEN_REPOS").orNull
            ?.split(Regex("[,\\s]+"))?.filter { it.isNotEmpty() }.orEmpty()
        if (ciRepos.isEmpty()) maven { url = uri("https://maven.myket.ir") }
        ciRepos.forEach { repo ->
            maven {
                url = uri(repo)
                isAllowInsecureProtocol = repo.startsWith("http://")
            }
        }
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
