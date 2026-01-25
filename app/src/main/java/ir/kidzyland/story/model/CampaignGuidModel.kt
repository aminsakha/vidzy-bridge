package ir.kidzyland.story.model


data class CampaignGuidModel(
    val title: String,
    val guidDescription: String?,
    val tagTreeId: String,
    val tagTreeName: String,
    val link: String?,
    val buttonTitle: String?,
    val isActive: Boolean?,
    val goalCount: Int?,
)
