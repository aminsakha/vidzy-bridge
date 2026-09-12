package ir.vidzy.data.mapper.home

import ir.vidzy.domain.model.home.HomeSectionType
import java.util.Locale

internal fun String?.toHomeSectionType(): HomeSectionType =
    when (this?.trim()?.lowercase(Locale.ROOT)) {
        "character" -> HomeSectionType.Character
        "film" -> HomeSectionType.Film
        "serial" -> HomeSectionType.Serial
        "content" -> HomeSectionType.Content
        else -> HomeSectionType.Unknown
    }
