package ir.vidzy.domain.model.home

data class HomeSectionEntity(
    val entityId: Long,
    val title: String,
    val thumbnailImageHash: String?,
    val imageHash: String?,
)
