package ir.kidzyland.data.models.response

import ir.kidzyland.domain.models.PodSpaceUploadFile

data class PodSpaceUploadFileResultDTO(
    val hash: String? = null,
    val name: String,
    val progress: Int = 0,
)

fun PodSpaceUploadFileResultDTO.toDomain() = PodSpaceUploadFile(hash, name, progress)
