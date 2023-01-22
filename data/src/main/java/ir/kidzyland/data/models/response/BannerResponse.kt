package ir.kidzyland.data.models.response

data class BannerResponse(
    val entities: List<BannerItem>?
)

data class BannerItem(
    val id: Int,
    val entityId: Int,
    val fields: BannerFields?,
    val productIds: List<Int>?,
    val timelineId: Int?
)

data class BannerFields(
    val bannerType: FieldValue?,
    val description: FieldValue?,
    val `file`: FieldValue?,
    val fileType: FieldValue?,
    val image: FieldValue?,
    val link: FieldValue?,
    val order: FieldValue?,
    val title: FieldValue?
)