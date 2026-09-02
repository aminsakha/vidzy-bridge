package ir.vidzy.data.model.response

import ir.vidzy.domain.model.ChallengeOption

data class FormOptionDto(
    val id: Long,
    val title: String,
    val type: String,
    val order: Int,
    val config: ConfigDto? = null,
)

internal fun FormOptionDto.toDomain(): ChallengeOption =
    ChallengeOption(
        id = id,
        title = title,
        type = type,
        imageUrl = config?.imageUrl,
        maxFileSize = config?.maxFileSize,
        limitFileSize = config?.limitFileSize,
    )
