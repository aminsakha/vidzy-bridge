package ir.vidzy.tv.coreUi.model

import ir.vidzy.domain.model.PromotionType

data class PromotionModel(
    val id: String,
    val title: String?,
    val description: String?,
    val link: String?,
    val hash: String,
    val type: PromotionType
)