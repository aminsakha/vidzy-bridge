package model.dto

import ir.kidzyland.domain.models.PodSpaceUploadFile

data class PodSpaceUploadFileResult(
    val hash: String? = null,
    val name: String,
    val progress: Int = 0,
)

fun PodSpaceUploadFileResult.toDomain() = PodSpaceUploadFile(hash, name, progress)
