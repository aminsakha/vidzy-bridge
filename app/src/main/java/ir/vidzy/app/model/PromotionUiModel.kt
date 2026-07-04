package ir.vidzy.app.model

import ir.vidzy.domain.model.Banner
import ir.vidzy.domain.model.BannerType

data class PromotionUiModel(
    val id: String,
    val title: String?,
    val description: String?,
    val link: String?,
    val hash: String,
    val type: BannerType,
)

internal fun Banner.toPromotionModel(): PromotionUiModel {
    return PromotionUiModel(
        id = id,
        title = "",
        description = "",
        link = link,
        hash = imageHash,
        type = type,
    )
}
