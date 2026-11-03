package ir.vidzy.gradle

object TvVersion {
    const val VERSION_MAJOR = 2
    const val VERSION_MINOR = 0
    const val VERSION_PATCH = 2
    const val VERSION_DEBUG = 30

    val versionCode = VERSION_MAJOR * 10000 + VERSION_MINOR * 100 + VERSION_PATCH
    val versionName = "VidzyTV_$VERSION_MAJOR.$VERSION_MINOR.$VERSION_PATCH"
}
