package ir.kidzyland.data.models.response.challenge

import ir.kidzyland.domain.models.challenge.Config

data class ConfigDTO(
    val imageUrl: String? = null,
    val maxFileSize: Long? = null,
    val limitFileSize: Boolean? = null,
    val helper: String? = null
)

internal fun ConfigDTO.toDomain(): Config = Config(
    imageUrl = imageUrl,
    maxFileSize = maxFileSize,
    limitFileSize = limitFileSize,
    helper = helper
)
