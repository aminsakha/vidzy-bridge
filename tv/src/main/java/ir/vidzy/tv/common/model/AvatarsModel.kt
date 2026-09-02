package ir.vidzy.tv.common.model

data class AvatarsModel(
    val categoryName: String,
    val categoryIcon: String,
    val categoryAvatars: MutableList<String>, // avatar has
)
