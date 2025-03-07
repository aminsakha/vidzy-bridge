package ir.kidzyland.domain.models

data class CampaignGuid(
    val title: String,
    val guidDescription: String?,
    val categoryId: String,
    val link: String?,
    val buttonTitle: String?,
    val isActive: Boolean?,
    val goalCount: Int?,
)