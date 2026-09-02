package ir.vidzy.tv.common.model

import ir.vidzy.domain.model.Video

data class FilmDetailModel(
    val entityId: Long,
    val title: String?,
    val description: String?,
    val ageRange: Int?,
    val isFaved: Boolean?,
)

fun Video.toFilmDetailModel(): FilmDetailModel =
    FilmDetailModel(
        title = name,
        description = description,
        ageRange = ageRange,
        isFaved = isFaved,
        entityId = entityId,
    )
