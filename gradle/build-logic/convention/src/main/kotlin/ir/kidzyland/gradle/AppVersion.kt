package ir.kidzyland.gradle

object AppVersion {
    const val VERSION_MAJOR = 4
    const val VERSION_MINOR = 3
    const val VERSION_PATCH = 0
    const val VERSION_DEBUG = 100

    val versionCode = VERSION_MAJOR * 10000 + VERSION_MINOR * 100 + VERSION_PATCH
    val versionName = "Parandeh_$VERSION_MAJOR.$VERSION_MINOR.$VERSION_PATCH"
}
