package ir.vidzy.data.model.entity

import androidx.room.*

@Entity(
    tableName = "BannerEntity",
    indices = [
        Index(
            value = ["bannerType", "orderValue"],
            name = "index_BannerEntity_bannerType_orderValue"
        )
    ]
)
data class BannerEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "entityId")
    val entityId: Long? = null,
    @ColumnInfo(name = "postId")
    val postId: Long? = null,
    @ColumnInfo(name = "name")
    val name: String? = null,
    @ColumnInfo(name = "description")
    val description: String? = null,
    @ColumnInfo(name = "orderValue")
    val orderValue: String? = null,
    @ColumnInfo(name = "bannerType")
    val bannerType: String? = null,
    @ColumnInfo(name = "desktopImage")
    val desktopImage: String? = null,
    @ColumnInfo(name = "mobileImage")
    val mobileImage: String? = null,
    @ColumnInfo(name = "link")
    val link: String? = null,
    @ColumnInfo(name = "jsonAnimation")
    val jsonAnimation: String? = null,
    @ColumnInfo(name = "videoHash")
    val videoHash: String? = null
)
