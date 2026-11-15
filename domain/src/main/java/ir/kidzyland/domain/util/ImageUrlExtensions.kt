package ir.kidzyland.domain.util

fun String?.toImageUrl(imageBaseUrl: String): String? =
    this?.takeIf(String::isNotBlank)?.let { path ->
        if (path.startsWith("http://") || path.startsWith("https://")) path else imageBaseUrl + path
    }
