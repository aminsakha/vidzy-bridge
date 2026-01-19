package ir.vidzy.tv.coreUi.model

data class AvatarsModel(
    val categoryName: String,
    val categoryIcon: String,
    val categoryAvatars: MutableList<String> // avatar has
)