package ir.kidzyland.story.model

import ir.kidzyland.domain.models.BannerType


data class BannerModel(
    val id: Int,
    val entityId: Int,
    val bannerType: BannerType,
    val description: String?,
    val file: String?,
    val fileType: String?,
    val image: String?,
    var link: String?,
    val order: String?,
    val title: String?,
    val productIds: List<Int>?,
    val timelineId: Int?
)
