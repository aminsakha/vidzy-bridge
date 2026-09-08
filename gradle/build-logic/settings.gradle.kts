dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.myket.ir")
    }
    versionCatalogs { create("libs") { from(files("../libs.versions.toml")) } }
}

rootProject.name = "build-logic"

include(":convention")
