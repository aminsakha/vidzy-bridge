package ir.kidzyland.story.model


data class CampaignGuidModel(
    val title: String,
    val guidDescription: String?,
    val categoryId: String,
    val link: String?,
    val buttonTitle: String?,
    val isActive: Boolean?,
    val goalCount: Int?,
)
