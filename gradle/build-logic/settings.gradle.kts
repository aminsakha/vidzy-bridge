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
        gradlePluginPortal()
    }
    versionCatalogs { create("libs") { from(files("../libs.versions.toml")) } }
}

rootProject.name = "build-logic"

include(":convention")
